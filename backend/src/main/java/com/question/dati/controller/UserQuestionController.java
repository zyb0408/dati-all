package com.question.dati.controller;

import com.question.dati.entity.Question;
import com.question.dati.entity.Subject;
import com.question.dati.entity.User;
import com.question.dati.response.Result;
import com.question.dati.service.QuestionService;
import com.question.dati.service.SubjectService;
import com.question.dati.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 普通用户题目管理接口
 * 用于普通用户管理自己的题目
 */
@Slf4j
@RestController
@RequestMapping("/api/user/question")
@Tag(name = "用户题目接口", description = "普通用户题目管理接口")
public class UserQuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private SubjectService subjectService;

    // 获取当前用户的所有题目（分页）
    @GetMapping("/list")
    @Operation(summary = "获取我的题目列表", description = "分页获取当前用户创建的所有题目")
    public Result<List<Question>> getMyQuestions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "学科ID") @RequestParam(required = false) Long subjectId,
            @Parameter(description = "难度等级") @RequestParam(required = false) Integer difficulty,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        log.info("获取题目列表 - 用户ID: {}, 页码: {}, 每页数量: {}, 学科ID: {}, 难度: {}", 
                 currentUser.getId(), pageNum, pageSize, subjectId, difficulty);
        
        List<Question> questions = questionService.getUserQuestions(currentUser.getId(), pageNum, pageSize, subjectId, difficulty);
        return Result.success(questions);
    }
    
    // 根据学科ID获取当前用户创建的题目
    @GetMapping("/subject/{subjectId}")
    @Operation(summary = "根据学科获取我的题目", description = "根据学科ID获取当前用户创建的题目列表")
    public Result<List<Question>> getMyQuestionsBySubject(
            @Parameter(description = "学科ID") @PathVariable Long subjectId,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查学科是否存在且属于当前用户
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return Result.error("学科不存在");
        }
        
        if (!subject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限访问该学科的题目");
        }
        
        List<Question> questions = questionService.getQuestionsBySubjectAndUser(subjectId, currentUser.getId());
        return Result.success(questions);
    }
    
    // 添加题目
    @PostMapping("/")
    @Operation(summary = "添加题目", description = "添加新题目")
    public Result<Boolean> addQuestion(
            @Parameter(description = "题目信息") @RequestBody Question question,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 设置用户ID
        question.setUserId(currentUser.getId());
        
        // 检查学科是否存在且属于当前用户
        Subject subject = subjectService.getSubjectById(question.getSubjectId());
        if (subject == null) {
            return Result.error("学科不存在");
        }
        
        if (!subject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限在该学科下添加题目");
        }
        
        // 检查配额（普通用户最多创建1000个题目）
        if (!questionService.canCreateQuestion(currentUser.getId(), 1000)) {
            return Result.error("已达到题目创建上限（最多1000个）");
        }
        
        questionService.addQuestion(question);
        return Result.success(true);
    }
    
    // 更新题目
    @PutMapping("/")
    @Operation(summary = "更新题目", description = "更新题目信息")
    public Result<Boolean> updateQuestion(
            @Parameter(description = "题目信息") @RequestBody Question question,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        Question existingQuestion = questionService.getQuestionById(question.getId());
        if (existingQuestion == null) {
            return Result.error("题目不存在");
        }
        
        if (!existingQuestion.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限更新该题目");
        }
        
        // 检查学科是否存在且属于当前用户
        Subject subject = subjectService.getSubjectById(question.getSubjectId());
        if (subject == null) {
            return Result.error("学科不存在");
        }
        
        if (!subject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限在该学科下更新题目");
        }
        
        questionService.updateQuestion(question);
        return Result.success(true);
    }
    
    // 删除题目
    @DeleteMapping("/{id}")
    @Operation(summary = "删除题目", description = "根据题目ID删除题目")
    public Result<Boolean> deleteQuestion(
            @Parameter(description = "题目ID") @PathVariable Long id,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        Question existingQuestion = questionService.getQuestionById(id);
        if (existingQuestion == null) {
            return Result.error("题目不存在");
        }
        
        if (!existingQuestion.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限删除该题目");
        }
        
        questionService.deleteQuestion(id);
        return Result.success(true);
    }
    
    // 批量导入题目
    @PostMapping("/batch")
    @Operation(summary = "批量导入题目", description = "批量导入题目")
    public Result<Boolean> importQuestions(
            @Parameter(description = "题目列表") @RequestBody List<Question> questions,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        try {
            // 检查配额（普通用户最多创建1000个题目）
            if (!questionService.canCreateQuestion(currentUser.getId(), 1000)) {
                return Result.error("已达到题目创建上限（最多1000个）");
            }
            
            // 设置用户ID并检查学科权限
            for (Question question : questions) {
                question.setUserId(currentUser.getId());
                
                // 检查学科是否存在且属于当前用户
                Subject subject = subjectService.getSubjectById(question.getSubjectId());
                if (subject == null) {
                    return Result.error("学科不存在: " + question.getSubjectId());
                }
                
                if (!subject.getUserId().equals(currentUser.getId())) {
                    return Result.error("无权限在学科下添加题目: " + question.getSubjectId());
                }
            }
            
            // 批量导入题目
            questionService.importQuestions(questions);
            log.info("批量导入题目成功");
            return Result.success(true);
        } catch (Exception e) {
            log.error("批量导入题目失败: " + e.getMessage());
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}