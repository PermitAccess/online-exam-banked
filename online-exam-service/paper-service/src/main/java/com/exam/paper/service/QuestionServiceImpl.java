package com.exam.paper.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.paper.entity.Question;
import com.exam.paper.mapper.QuestionMapper;
import org.springframework.stereotype.Service;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {
}