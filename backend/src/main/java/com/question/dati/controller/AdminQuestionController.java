package com.question.dati.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.question.dati.entity.Question;
import com.question.dati.entity.User;
import com.question.dati.response.Result;
import com.question.dati.service.QuestionService;
import com.question.dati.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

// 管理员题目管理接口
@Slf4j
@RestController
@RequestMapping("/api/admin/question")
@Tag(name = "管理员题目接口", description = "管理员题目管理相关接口")
public class AdminQuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private UserService userService;
    
    // 获取题目列表（带查询条件和分页）
    @GetMapping("/list")
    @Operation(summary = "获取题目列表", description = "根据条件获取题目列表（仅管理员）")
    public Result<Page<Question>> getQuestionList(
            @Parameter(description = "学科ID") @RequestParam(required = false) Long subjectId,
            @Parameter(description = "难度等级") @RequestParam(required = false) Integer difficulty,
            @Parameter(description = "题目类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        
        if (subjectId != null) {
            queryWrapper.eq("subject_id", subjectId);
        }
        
        if (difficulty != null) {
            queryWrapper.eq("difficulty", difficulty);
        }
        
        if (type != null) {
            queryWrapper.eq("type", type);
        }
        
        // 添加分页支持
        Page<Question> page = new Page<>(pageNum, pageSize);
        Page<Question> result = questionService.getQuestionsByPage(page, queryWrapper);
        return Result.success(result);
    }
    
    // 批量删除题目
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除题目", description = "批量删除题目（仅管理员）")
    public Result<Boolean> deleteQuestions(
            @Parameter(description = "题目ID列表") @RequestBody List<Long> ids) {
        // 实现批量删除逻辑
        boolean success = questionService.deleteQuestionsByIds(ids);
        return Result.success(success);
    }
    
    // 导入题目
    @PostMapping("/import")
    @Operation(summary = "导入题目", description = "批量导入题目（仅管理员）")
    public Result<Boolean> importQuestions(
            @Parameter(description = "题目列表") @RequestBody List<Question> questions,
            HttpSession session) {
        log.info("导入题目：{}", questions);
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        try {
            // 为每个题目设置用户ID和answered状态
            questions.forEach(question -> {
                question.setUserId(currentUser.getId());
                // 确保ID为null，表示是新记录
                question.setId(null);
                // 设置answered为0表示未答题
                question.setAnswered(0);
            });
            
            // 实现题目导入逻辑
            questionService.importQuestions(questions);
            log.info("批量导入题目成功");
            return Result.success(true);
        } catch (Exception e) {
            log.error("批量导入题目失败: " + e.getMessage());
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}