package com.exam.exam.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.exam.entity.InvigilationLog;
import com.exam.exam.mapper.InvigilationLogMapper;
import org.springframework.stereotype.Service;

// 注意：这里是 class，且带上 @Service 注解
@Service
public class InvigilationLogServiceImpl extends ServiceImpl<InvigilationLogMapper, InvigilationLog> implements InvigilationLogService {
}