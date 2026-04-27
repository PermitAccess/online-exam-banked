package com.exam.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.user.entity.User;
import java.util.Map;

public interface UserService extends IService<User> {
    // 【修改】返回值改为 Map，用于封装 token、role 和 username
    Map<String, Object> login(String username, String password);
}