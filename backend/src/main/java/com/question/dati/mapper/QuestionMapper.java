package com.question.dati.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.question.dati.entity.Question;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface QuestionMapper extends BaseMapper<Question> {
    // 自定义按条件随机抽题（XML实现）
    List<Question> selectRandomByCondition(@Param("subjectId") Long subjectId, @Param("difficulty") Integer difficulty, @Param("limit") Integer limit);
    
    // 自定义按条件和用户ID随机抽题（XML实现）
    List<Question> selectRandomByConditionAndUser(@Param("subjectId") Long subjectId, @Param("difficulty") Integer difficulty, @Param("userId") Long userId, @Param("limit") Integer limit);
}