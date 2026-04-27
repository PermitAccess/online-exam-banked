package com.exam.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.exam.entity.Exam; // 必须导包
import com.exam.exam.mapper.ExamMapper; // 必须导包
import org.springframework.stereotype.Service;

@Service
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {
}