package com.exam.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("invigilation_log")
public class InvigilationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long examId;
    private Long userId;
    private String username;
    private String type;
    private String details;
    private Integer status; // 【新增】处理状态：0-未处理，1-已处理
    private Date createTime;
}