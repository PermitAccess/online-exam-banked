package com.exam.message.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.core.Result;
import com.exam.message.entity.Message;
import com.exam.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // 发送(新增)消息
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody Message message) {
        messageService.save(message);
        return Result.success("消息发送成功");
    }

    // 获取某个用户的所有消息
    @GetMapping("/list/{userId}")
    public Result<List<Message>> getUserMessages(@PathVariable Long userId) {
        List<Message> list = messageService.list(
                new LambdaQueryWrapper<Message>().eq(Message::getUserId, userId)
        );
        return Result.success(list);
    }
}