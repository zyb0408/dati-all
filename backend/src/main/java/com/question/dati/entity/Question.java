package com.question.dati.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long subjectId;
    private Integer difficulty; // 1-简单，2-中等，3-困难
    private Integer type; // 1-选择题，2-判断题
    private String content;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;
    private String hint;
    @TableField(value = "user_id", insertStrategy = FieldStrategy.NOT_NULL)
    private Long userId; // 添加租户ID字段
    // 添加答题状态字段，用于标记题目是否已答
    @TableField(value = "answered", insertStrategy = FieldStrategy.NOT_NULL)
    private Integer answered = 0;
}