package com.exam.api.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String realName;
    private Integer role; // 角色：0-考生，1-教师/监考员，2-管理员
}