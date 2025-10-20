package com.question.dati.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.question.dati.entity.UserSession;
import org.apache.ibatis.annotations.Param;

public interface UserSessionMapper extends BaseMapper<UserSession> {
    UserSession findActiveSessionByUserId(@Param("userId") Long userId);
    
    int updateByUserIdAndSessionId(@Param("userId") Long userId, 
                                   @Param("sessionId") String sessionId, 
                                   @Param("isActive") Boolean isActive);
}