package com.exam.exam.controller;

import com.exam.common.core.Result;
import com.exam.exam.entity.Notice; // 对应第4行
import com.exam.exam.service.NoticeService; // 对应第5行：确保这里能引用到Service
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exam/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService; // 对应第17行：报错消失的关键

    @GetMapping("/list")
    public Result<List<Notice>> list() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notice::getCreateTime);
        return Result.success(noticeService.list(wrapper));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody Notice notice) {
        noticeService.saveOrUpdate(notice);
        return Result.success("操作成功");
    }
}