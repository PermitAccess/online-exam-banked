package com.exam.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.core.Result;
import com.exam.user.entity.User;
import com.exam.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Date;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<List<User>> list(@RequestParam(required = false) String username, @RequestParam(required = false) Integer role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if(username != null && !username.isEmpty()) wrapper.like(User::getUsername, username);
        if(role != null) wrapper.eq(User::getRole, role);
        return Result.success(userService.list(wrapper));
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody User user) {
        user.setUpdateTime(new Date());
        userService.updateById(user);
        return Result.success("操作成功");
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> loginData = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
        return Result.success(loginData);
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error(400, "用户名或密码不能为空");
        }
        long count = userService.count(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            return Result.error(400, "该用户名已被注册");
        }
        user.setRole(1);
        user.setStatus(1);
        user.setCreateTime(new Date());
        userService.save(user);
        return Result.success("注册成功");
    }

    // 【本次新增：删除用户接口】
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        // 安全保护：防止误删超级管理员 super (ID为3)
        if (id == 3L) {
            return Result.error(400, "最高权限管理员账号不可删除！");
        }
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error(500, "删除失败，用户可能已不存在");
        }
    }

    @GetMapping("/status")
    public Result<String> getStatus() { return Result.success("user-service 运行正常"); }

    @GetMapping("/info")
    public Result<User> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        io.jsonwebtoken.Claims claims = com.exam.common.utils.JwtUtils.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        User user = userService.getById(userId);
        if (user == null) return Result.error(404, "用户不存在");
        user.setPassword(null);
        return Result.success(user);
    }
}