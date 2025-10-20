package com.question.dati.util;

import com.question.dati.entity.User;
import com.question.dati.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 安全工具类，用于验证用户权限
 */
@Component
public class SecurityUtil {
    
    private static UserService userService;
    
    @Autowired
    public SecurityUtil(UserService userService) {
        SecurityUtil.userService = userService;
    }
    
    /**
     * 验证用户是否为管理员
     * @param userId 用户ID
     * @return true表示是管理员，false表示不是管理员
     */
    public static boolean isAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        
        User user = userService.getUserById(userId);
        return user != null && user.getIsAdmin() == 1;
    }
    
    /**
     * 验证用户是否为管理员
     * @param user 用户对象
     * @return true表示是管理员，false表示不是管理员
     */
    public static boolean isAdmin(User user) {
        if (user == null) {
            return false;
        }
        
        return isAdmin(user.getId());
    }
}