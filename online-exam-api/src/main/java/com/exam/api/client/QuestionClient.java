package com.exam.api.client;

import com.exam.common.core.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

// 呼叫试卷服务获取题目信息（试题存储在 paper-service 的数据库中）
@FeignClient(name = "paper-service", path = "/paper/question")
public interface QuestionClient {

    // 内部接口：获取题目的正确答案和分值
    // 返回 Map 是为了防止不同服务间实体类找不到的依赖冲突
    @GetMapping("/inner/{id}")
    Result<Map<String, Object>> getQuestionInfo(@PathVariable("id") Long id);
}