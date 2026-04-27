package com.exam.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;     // 接收人ID
    private String title;    // 标题
    private String content;  // 内容
    private Integer isRead;  // 状态：0未读，1已读
    private Date createTime;
}