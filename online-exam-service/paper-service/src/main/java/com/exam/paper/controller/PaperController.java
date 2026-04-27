package com.exam.paper.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.core.Result;
import com.exam.paper.entity.Question;
import com.exam.paper.entity.Paper;
import com.exam.paper.mapper.QuestionMapper;
import com.exam.paper.service.QuestionService;
import com.exam.paper.service.PaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/paper")
public class PaperController {
    @Autowired
    private QuestionService questionService;
    @Autowired
    private PaperService paperService;
    @Autowired
    private QuestionMapper questionMapper;

    @GetMapping("/question/page")
    public Result<Page<Question>> getQuestionPage(@RequestParam int current, @RequestParam int size, @RequestParam(required = false) String content) {
        Page<Question> page = new Page<>(current, size);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (content != null && !content.isEmpty()) wrapper.like(Question::getContent, content);
        wrapper.orderByDesc(Question::getCreateTime);
        return Result.success(questionService.page(page, wrapper));
    }

    @GetMapping("/list")
    public Result<List<Paper>> listPapers() {
        return Result.success(paperService.list());
    }

    @GetMapping("/content/{id}")
    public Result<List<Question>> getPaperContent(@PathVariable Long id) {
        List<Question> questions = questionMapper.selectQuestionsByPaperId(id);
        if (questions == null || questions.isEmpty()) {
            questions = questionService.list(new LambdaQueryWrapper<Question>().last("LIMIT 5"));
        }
        return Result.success(questions);
    }
}