package com.question.dati.controller;

import com.question.dati.entity.User;
import com.question.dati.response.Result;
import com.question.dati.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// 管理员用户相关接口
@RestController
@RequestMapping("/api/admin/user")
@Tag(name = "管理员用户接口", description = "管理员用户管理相关接口")
public class AdminUserController {
    
    @Autowired
    private UserService userService;
    
    // 添加用户
    @PostMapping("/")
    @Operation(summary = "添加用户", description = "添加新用户（仅管理员）")
    public Result<Boolean> addUser(
            @Parameter(description = "用户信息") @RequestBody User user) {
        // 确保新用户密码被正确加密
        userService.addUser(user);
        return Result.success(true);
    }
    
    // 删除用户
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "根据ID删除用户（仅管理员）")
    public Result<Boolean> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success(true);
    }
    
    // 更新用户信息
    @PutMapping("/")
    @Operation(summary = "更新用户", description = "更新用户信息（仅管理员）")
    public Result<Boolean> updateUser(
            @Parameter(description = "用户信息") @RequestBody User user) {
        userService.updateUser(user);
        return Result.success(true);
    }
    
    // 获取所有用户列表
    @GetMapping("/list")
    @Operation(summary = "获取用户列表", description = "获取所有用户列表（仅管理员）")
    public Result<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return Result.success(users);
    }
    
    // 批量导入用户
    @PostMapping("/import")
    @Operation(summary = "批量导入用户", description = "从CSV文件批量导入用户（仅管理员）")
    public Result<Boolean> importUsers(
            @Parameter(description = "CSV文件") @RequestParam("file") MultipartFile file) {
        try {
            boolean success = userService.importUsersFromCSV(file);
            if (success) {
                return Result.success(true);
            } else {
                Result<Boolean> errorResult = new Result<>();
                errorResult.setCode(500);
                errorResult.setMessage("导入失败");
                return errorResult;
            }
        } catch (Exception e) {
            Result<Boolean> errorResult = new Result<>();
            errorResult.setCode(500);
            errorResult.setMessage("导入失败: " + e.getMessage());
            return errorResult;
        }
    }
}