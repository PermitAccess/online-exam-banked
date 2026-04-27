package com.exam.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.exam.entity.Notice;
import com.exam.exam.mapper.NoticeMapper;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}