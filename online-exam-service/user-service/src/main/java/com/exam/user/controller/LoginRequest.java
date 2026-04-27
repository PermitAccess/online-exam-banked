package com.exam.user.controller; // 必须有这一行，且路径完全一致

import lombok.Data; // 如果你用了 @Data 注解

@Data
public class LoginRequest {    // 必须是 public，名字必须一字不差
    private String username;
    private String password;
}