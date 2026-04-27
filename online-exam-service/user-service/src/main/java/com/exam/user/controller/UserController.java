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

    // 获取用户列表
    @GetMapping("/list")
    public Result<List<User>> list(@RequestParam(required = false) String username, @RequestParam(required = false) Integer role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if(username != null && !username.isEmpty()) wrapper.like(User::getUsername, username);
        if(role != null) wrapper.eq(User::getRole, role);
        return Result.success(userService.list(wrapper));
    }

    // 更新用户信息
    @PutMapping("/update")
    public Result<String> update(@RequestBody User user) {
        user.setUpdateTime(new Date()); // 更新时间
        userService.updateById(user);
        return Result.success("操作成功");
    }

    // 登录接口
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> loginData = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
        return Result.success(loginData);
    }

    // 【核心新增：注册接口】
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error(400, "用户名或密码不能为空");
        }

        // 查重：防止用户名冲突
        long count = userService.count(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            return Result.error(400, "该用户名已被注册");
        }

        // 补全系统要求的默认字段
        user.setRole(1); // 默认角色：1-普通学生
        user.setStatus(1); // 默认状态：1-正常
        user.setCreateTime(new Date());

        userService.save(user);
        return Result.success("注册成功");
    }

    @GetMapping("/status")
    public Result<String> getStatus() { return Result.success("user-service 运行正常"); }
}