package com.exam.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.core.Result;
import com.exam.exam.entity.Question;
import com.exam.exam.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exam/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    // ====== 供前端调用的接口 ======
    @GetMapping("/page")
    public Result<Page<Question>> getPage(Page<Question> page) {
        return Result.success(questionService.page(page));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody Question question) {
        questionService.saveOrUpdate(question);
        return Result.success("保存成功");
    }

    // ====== 【新增】供评分服务 Feign 远程调用的内部接口 ======
    @GetMapping("/inner/{id}")
    public Result<Question> getQuestionInfo(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }
}