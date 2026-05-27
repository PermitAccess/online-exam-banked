package com.exam.user.service; // 【按照你的要求修改了包名】

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.common.exception.BaseException;
import com.exam.common.utils.JwtUtils;
import com.exam.user.entity.User;
import com.exam.user.mapper.UserMapper;
import com.exam.user.service.UserService;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public Map<String, Object> login(String username, String password) {
        // 1. 查询用户
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));

        // 2. 校验密码
        if (user == null || !user.getPassword().equals(password)) {
            throw new BaseException(400, "用户名或密码错误");
        }

        // 3. 准备 JWT Payload
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        claims.put("role", user.getRole());

        // 4. 生成 Token
        String token = JwtUtils.createToken(claims);

        // 5. 【核心修复】将前端跳转所需的 role 封装进 Map 返回
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("role", user.getRole());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());

        return result;
    }
}