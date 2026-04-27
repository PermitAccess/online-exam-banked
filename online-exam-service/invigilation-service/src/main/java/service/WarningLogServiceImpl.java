package com.exam.invigilation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.invigilation.entity.WarningLog;
import com.exam.invigilation.mapper.WarningLogMapper;
import com.exam.invigilation.service.WarningLogService;
import org.springframework.stereotype.Service;

@Service
public class WarningLogServiceImpl extends ServiceImpl<WarningLogMapper, WarningLog> implements WarningLogService {
}