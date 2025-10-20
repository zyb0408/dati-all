package com.question.dati.controller;

import com.question.dati.entity.User;
import com.question.dati.response.Result;
import com.question.dati.service.SessionService;
import com.question.dati.service.UserService;
import com.question.dati.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

// 认证相关接口
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "用户认证相关接口")
public class AuthController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private SessionService sessionService;
    
    @Autowired
    private AuthenticationManager authenticationManager;

    // 用户登录
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录认证")
    public Result<Map<String, Object>> login(
            @Parameter(description = "登录信息") @RequestBody LoginRequest loginRequest,
            HttpSession session, HttpServletRequest httpRequest) {
        try {
            log.info("用户尝试登录: {}", loginRequest.getUsername());
            
            // 使用Spring Security进行认证
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            
            // 认证成功后，将用户信息存入session
            User user = userService.getUserByUsername(loginRequest.getUsername());
            
            // 对于普通用户，实施单设备登录策略
            if (user.getIsAdmin() != 1) {
                sessionService.createSession(user.getId(), session.getId(), httpRequest);
            }
            
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(300 * 60); // 设置session过期时间为300分钟
            
            // 设置认证信息到SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            log.info("用户登录成功: {}, 用户ID: {}", user.getUsername(), user.getId());

            // 返回用户信息
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("nickname", user.getNickname());
            userInfo.put("isAdmin", user.getIsAdmin());
            
            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("登录失败: " + loginRequest.getUsername(), e);
            return Result.success(new HashMap<>()); // 发生异常时也返回空的成功结果，避免暴露系统信息
        }
    }

    // 用户登出
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户退出登录")
    public Result<Map<String, Object>> logout(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            log.info("用户登出: {}", user.getUsername());
            // 对于普通用户，使会话失效
            if (user.getIsAdmin() != 1) {
                sessionService.invalidateSession(user.getId(), session.getId());
            }
        }
        
        // 清除Spring Security上下文
        SecurityContextHolder.clearContext();
        session.invalidate(); // 清除session
        return Result.success(new HashMap<>());
    }

    // 检查登录状态
    @GetMapping("/status")
    @Operation(summary = "检查登录状态", description = "检查当前用户登录状态")
    public Result<Map<String, Object>> checkLoginStatus(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            log.info("检查登录状态 - 用户已登录: {}", user.getUsername());
            // 从数据库获取最新的用户信息，确保权限信息是最新的
            User freshUser = userService.getUserById(user.getId());
            if (freshUser != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", freshUser.getId());
                userInfo.put("username", freshUser.getUsername());
                userInfo.put("nickname", freshUser.getNickname());
                userInfo.put("isAdmin", freshUser.getIsAdmin());
                return Result.success(userInfo);
            }
        } else {
            log.info("检查登录状态 - 用户未登录");
        }
        return Result.success(new HashMap<>()); // 未登录返回空结果
    }

    // 修改密码
    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "用户修改自己的密码")
    public Result<Boolean> changePassword(
            @Parameter(description = "修改密码信息") @RequestBody ChangePasswordRequest changePasswordRequest,
            HttpSession session) {
        try {
            // 检查用户是否登录
            User currentUser = (User) session.getAttribute("user");
            if (currentUser == null) {
                return Result.success(false); // 用户未登录
            }

            // 检查用户ID是否匹配
            if (!currentUser.getId().equals(changePasswordRequest.getUserId())) {
                return Result.success(false); // 不允许修改其他用户的密码
            }

            // 获取用户完整信息
            User user = userService.getUserById(currentUser.getId());
            if (user == null) {
                return Result.success(false); // 用户不存在
            }

            // 验证当前密码
            if (!BCrypt.checkpw(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
                return Result.success(false); // 当前密码错误
            }

            // 更新密码
            user.setPassword(BCrypt.hashpw(changePasswordRequest.getNewPassword(), BCrypt.gensalt()));
            userService.updateUser(user);

            // 更新session中的用户信息
            session.setAttribute("user", user);

            return Result.success(true); // 密码修改成功
        } catch (Exception e) {
            log.error("修改密码异常", e);
            return Result.success(false); // 发生异常
        }
    }

    // 登录请求数据传输对象
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    // 修改密码请求数据传输对象
    public static class ChangePasswordRequest {
        private Long userId;
        private String currentPassword;
        private String newPassword;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}