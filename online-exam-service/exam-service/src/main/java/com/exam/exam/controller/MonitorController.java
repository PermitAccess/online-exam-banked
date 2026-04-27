package com.exam.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.core.Result;
import com.exam.exam.entity.InvigilationLog;
import com.exam.exam.service.InvigilationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/exam/invigilation")
public class MonitorController {

    @Autowired
    private InvigilationLogService logService;

    // 1. 系统大盘统计指标
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", 124);
        stats.put("questionCount", 1056);
        stats.put("activeExams", 5);
        stats.put("passRate", 82);
        return Result.success(stats);
    }

    // 2. 获取异常日志 (监考中心用)
    @GetMapping("/logs")
    public Result<List<InvigilationLog>> getLogs(@RequestParam Long examId) {
        LambdaQueryWrapper<InvigilationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InvigilationLog::getExamId, examId).orderByDesc(InvigilationLog::getCreateTime);
        return Result.success(logService.list(wrapper));
    }

    // 3. 【补全】异常上报接口 (解决第一个 404)
    @PostMapping("/report")
    public Result<String> report(@RequestBody InvigilationLog logRecord) {
        logRecord.setCreateTime(new Date());
        logRecord.setStatus(0); // 默认待处理
        logService.save(logRecord);
        return Result.success("上报成功");
    }

    // 4. 处理记录
    @PutMapping("/handle/{id}")
    public Result<String> handleLog(@PathVariable Long id) {
        InvigilationLog logRecord = logService.getById(id);
        if (logRecord != null) {
            logRecord.setStatus(1);
            logService.updateById(logRecord);
            return Result.success("已标记处理");
        }
        return Result.error(500, "记录不存在");
    }
}