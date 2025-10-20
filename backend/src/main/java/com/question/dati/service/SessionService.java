package com.question.dati.service;

import com.question.dati.entity.UserSession;
import com.question.dati.mapper.UserSessionMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class SessionService {
    
    @Autowired
    private UserSessionMapper userSessionMapper;
    
    /**
     * 踢出用户已存在的会话
     * @param userId 用户ID
     */
    public void kickOutExistingSession(Long userId) {
        UserSession existingSession = userSessionMapper.findActiveSessionByUserId(userId);
        if (existingSession != null) {
            // 标记会话为非活跃
            existingSession.setIsActive(false);
            userSessionMapper.updateById(existingSession);
        }
    }
    
    /**
     * 创建新会话
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param request HTTP请求
     */
    public void createSession(Long userId, String sessionId, HttpServletRequest request) {
        // 踢出已存在的会话
        kickOutExistingSession(userId);
        
        UserSession userSession = new UserSession();
        userSession.setUserId(userId);
        userSession.setSessionId(sessionId);
        userSession.setDeviceId(generateDeviceId(request));
        userSession.setLoginTime(LocalDateTime.now());
        userSession.setLastActive(LocalDateTime.now());
        userSession.setIsActive(true);
        userSessionMapper.insert(userSession);
    }
    
    /**
     * 生成设备标识
     * @param request HTTP请求
     * @return 设备标识
     */
    public String generateDeviceId(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();
        return DigestUtils.md5DigestAsHex((userAgent + ipAddress).getBytes());
    }
    
    /**
     * 更新会话活跃时间
     * @param userId 用户ID
     * @param sessionId 会话ID
     */
    public void updateSessionLastActive(Long userId, String sessionId) {
        UserSession session = new UserSession();
        session.setLastActive(LocalDateTime.now());
        userSessionMapper.update(session, 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserSession>()
                .eq("user_id", userId)
                .eq("session_id", sessionId));
    }
    
    /**
     * 使会话失效
     * @param userId 用户ID
     * @param sessionId 会话ID
     */
    public void invalidateSession(Long userId, String sessionId) {
        userSessionMapper.updateByUserIdAndSessionId(userId, sessionId, false);
    }
}