package com.question.dati.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("subject")
public class Subject {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long userId; // 添加租户ID字段
    
    // 非数据库字段，用于存储该学科下未答题的数量
    @TableField(exist = false)
    private Integer unansweredCount = 0;
}