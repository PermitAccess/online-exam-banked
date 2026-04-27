package com.exam.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String answer;

    // 生产环境新增字段
    private Long categoryId; // 试题分类
    private Integer difficulty; // 难度
    private Integer type; // 题型
    private Integer score; // 分值

    private Date createTime;
}