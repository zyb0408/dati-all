package com.question.dati.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_record")
public class AnswerRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("total_questions")
    private Integer totalQuestions;
    
    @TableField("correct_count")
    private Integer correctCount;
    
    private Integer score;
    
    @TableField("subject_id")
    private Long subjectId;
    
    private Integer difficulty;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}