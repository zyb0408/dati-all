package com.question.dati.controller;

import com.question.dati.entity.AnswerRecord;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

// 答题相关接口（用户端）
@RestController
@RequestMapping("/api/question")
@Tag(name = "题目接口", description = "答题相关接口")
public class QuestionController {
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private SubjectService subjectService;

    // 随机抽题
    @GetMapping("/random")
    @Operation(summary = "随机抽题", description = "根据学科和难度随机抽取题目")
    public Result<List<Question>> getRandomQuestions(
            @Parameter(description = "学科ID") @RequestParam(required = false) Long subjectId,
            @Parameter(description = "难度等级") @RequestParam(required = false) Integer difficulty,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        List<Question> questions;
        if (SecurityUtil.isAdmin(currentUser)) {
            // 管理员可以随机所有题目
            questions = questionService.getRandomQuestions(subjectId, difficulty);
        } else {
            // 普通用户只能随机自己的题目
            questions = questionService.getRandomQuestionsByUser(subjectId, difficulty, currentUser.getId());
        }
        return Result.success(questions);
    }
    
    // 根据学科ID获取题目列表
    @GetMapping("/subject/{subjectId}")
    @Operation(summary = "根据学科获取题目", description = "根据学科ID获取题目列表")
    public Result<List<Question>> getQuestionsBySubject(
            @Parameter(description = "学科ID") @PathVariable Long subjectId,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        Subject subject = subjectService.getSubjectById(subjectId);
        if (subject == null) {
            return Result.error("学科不存在");
        }
        
        if (!SecurityUtil.isAdmin(currentUser) && !subject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限访问该学科的题目");
        }
        
        List<Question> questions = questionService.getQuestionsBySubject(subjectId);
        return Result.success(questions);
    }
    
    // 根据难度获取题目列表
    @GetMapping("/difficulty/{difficulty}")
    @Operation(summary = "根据难度获取题目", description = "根据难度等级获取题目列表")
    public Result<List<Question>> getQuestionsByDifficulty(
            @Parameter(description = "难度等级(1-简单，2-中等，3-困难)") @PathVariable Integer difficulty,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        List<Question> questions;
        if (SecurityUtil.isAdmin(currentUser)) {
            // 管理员可以看到所有题目
            questions = questionService.getQuestionsByDifficulty(difficulty);
        } else {
            // 普通用户只能看到自己的题目
            questions = questionService.getQuestionsByDifficulty(difficulty)
                    .stream()
                    .filter(q -> q.getUserId().equals(currentUser.getId()))
                    .toList();
        }
        return Result.success(questions);
    }
    
    // 获取所有题目（分页）
    @GetMapping("/list")
    @Operation(summary = "获取题目列表", description = "分页获取所有题目")
    public Result<List<Question>> getAllQuestions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        List<Question> questions;
        if (SecurityUtil.isAdmin(currentUser)) {
            // 管理员可以看到所有题目
            questions = questionService.getAllQuestions(pageNum, pageSize);
        } else {
            // 普通用户只能看到自己的题目
            questions = questionService.getUserQuestions(currentUser.getId(), pageNum, pageSize);
        }
        return Result.success(questions);
    }
    
    // 保存答题记录
    @PostMapping("/record")
    @Operation(summary = "保存答题记录", description = "保存用户答题记录")
    public Result<Boolean> saveAnswerRecord(
            @Parameter(description = "答题记录信息") @RequestBody AnswerRecord record,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 自动设置当前用户ID
        record.setUserId(currentUser.getId());
        
        boolean success = questionService.saveAnswerRecord(record);
        return Result.success(success);
    }
    
    // 根据用户ID获取答题记录
    @GetMapping("/record/user/{userId}")
    @Operation(summary = "获取用户答题记录", description = "根据用户ID获取答题记录")
    public Result<List<AnswerRecord>> getAnswerRecordsByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限 - 用户只能查看自己的记录
        if (!currentUser.getId().equals(userId) && !SecurityUtil.isAdmin(currentUser)) {
            return Result.error("无权限查看其他用户的答题记录");
        }
        
        List<AnswerRecord> records = questionService.getAnswerRecordsByUserId(userId);
        return Result.success(records);
    }
    
    // 根据ID获取题目详情
    @GetMapping("/{id}")
    @Operation(summary = "获取题目详情", description = "根据题目ID获取题目详情")
    public Result<Question> getQuestionById(
            @Parameter(description = "题目ID") @PathVariable Long id,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        Question question = questionService.getQuestionById(id);
        
        // 检查权限
        if (!SecurityUtil.isAdmin(currentUser) && !question.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限访问该题目");
        }
        
        return Result.success(question);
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
        
        // 检查权限和配额
        // 设置用户ID
        question.setUserId(currentUser.getId());
        
        // 检查学科是否存在且属于当前用户（或用户是管理员）
        Subject subject = subjectService.getSubjectById(question.getSubjectId());
        if (subject == null) {
            return Result.error("学科不存在");
        }
        
        if (!SecurityUtil.isAdmin(currentUser) && !subject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限在该学科下添加题目");
        }
        
        // 检查配额（普通用户最多创建5000个题目）
        if (!SecurityUtil.isAdmin(currentUser)) {
            if (!questionService.canCreateQuestion(currentUser.getId(), 5000)) {
                return Result.error("已达到题目创建上限（最多5000个）");
            }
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
        
        if (!SecurityUtil.isAdmin(currentUser) && !existingQuestion.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限更新该题目");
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
        
        if (!SecurityUtil.isAdmin(currentUser) && !existingQuestion.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限删除该题目");
        }
        
        questionService.deleteQuestion(id);
        return Result.success(true);
    }
    
    // 一键恢复所有已答题目为未答状态
    @PostMapping("/reset-answered")
    @Operation(summary = "重置已答题目状态", description = "将用户所有已答题目状态重置为未答")
    public Result<Integer> resetAnsweredQuestions(HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 调用服务重置题目状态
        int resetCount = questionService.resetAnsweredQuestions(currentUser.getId());
        return Result.success(resetCount);
    }
    
    // 批量删除题目
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除题目", description = "根据题目ID列表批量删除题目")
    public Result<Boolean> deleteQuestionsBatch(
            @Parameter(description = "题目ID列表") @RequestBody List<Long> ids,
            HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 检查权限
        boolean success = questionService.deleteQuestionsByIdsAndUser(ids, currentUser.getId());
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("删除失败");
        }
    }
}