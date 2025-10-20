package com.question.dati.controller;

import com.question.dati.entity.Subject;
import com.question.dati.entity.User;
import com.question.dati.response.Result;
import com.question.dati.service.SubjectService;
import com.question.dati.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 普通用户学科管理接口
 * 用于普通用户管理自己的学科
 */
@RestController
@RequestMapping("/api/user/subject")
@Tag(name = "用户学科接口", description = "普通用户学科管理接口")
public class UserSubjectController {
    
    @Autowired
    private SubjectService subjectService;
    
    // 获取当前用户的所有学科
    @GetMapping("/list")
    @Operation(summary = "获取我的学科列表", description = "获取当前用户创建的所有学科")
    public Result<List<Subject>> getMySubjects(HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        List<Subject> subjects = subjectService.getSubjectsByUserId(currentUser.getId());
        return Result.success(subjects);
    }
    
    // 获取当前用户的所有学科（包含统计信息）
    @GetMapping("/list-with-stats")
    @Operation(summary = "获取我的学科列表（含统计信息）", description = "获取当前用户创建的所有学科，包含未答题数量")
    public Result<List<Subject>> getMySubjectsWithStats(HttpSession session) {
        // 检查用户是否登录
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        List<Subject> subjects = subjectService.getAllSubjectsWithUnansweredCount(currentUser.getId());
        return Result.success(subjects);
    }
    
    // 添加学科
    @PostMapping("/")
    @Operation(summary = "添加学科", description = "添加新学科")
    public Result<Boolean> addSubject(
            @Parameter(description = "学科信息") @RequestBody Subject subject,
            HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        
        // 检查用户是否登录
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        // 设置用户ID
        subject.setUserId(currentUser.getId());
        
        // 检查配额（普通用户最多创建10个学科）
        if (!subjectService.canCreateSubject(currentUser.getId(), 10)) {
            return Result.error("已达到学科创建上限（最多10个）");
        }
        
        subjectService.addSubject(subject);
        return Result.success(true);
    }
    
    // 更新学科
    @PutMapping("/")
    @Operation(summary = "更新学科", description = "更新学科信息")
    public Result<Boolean> updateSubject(
            @Parameter(description = "学科信息") @RequestBody Subject subject,
            HttpSession session) {
        // 检查权限
        User currentUser = (User) session.getAttribute("user");
        
        // 检查用户是否登录
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        Subject existingSubject = subjectService.getSubjectById(subject.getId());
        if (existingSubject == null) {
            return Result.error("学科不存在");
        }
        
        // 检查是否是该用户创建的学科
        if (!existingSubject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限更新该学科");
        }
        
        subjectService.updateSubject(subject);
        return Result.success(true);
    }
    
    // 删除学科
    @DeleteMapping("/{id}")
    @Operation(summary = "删除学科", description = "根据ID删除学科")
    public Result<Boolean> deleteSubject(
            @Parameter(description = "学科ID") @PathVariable Long id,
            HttpSession session) {
        // 检查权限
        User currentUser = (User) session.getAttribute("user");
        
        // 检查用户是否登录
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        
        Subject existingSubject = subjectService.getSubjectById(id);
        if (existingSubject == null) {
            return Result.error("学科不存在");
        }
        
        // 检查是否是该用户创建的学科
        if (!existingSubject.getUserId().equals(currentUser.getId())) {
            return Result.error("无权限删除该学科");
        }
        
        subjectService.deleteSubject(id);
        return Result.success(true);
    }
}