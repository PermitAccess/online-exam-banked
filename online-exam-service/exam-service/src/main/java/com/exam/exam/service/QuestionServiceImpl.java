package com.exam.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.exam.entity.Question;
import com.exam.exam.mapper.QuestionMapper;
import org.springframework.stereotype.Service;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {
}