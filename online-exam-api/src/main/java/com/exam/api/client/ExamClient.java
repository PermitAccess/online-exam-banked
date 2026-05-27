package com.exam.api.client;

import com.exam.common.core.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "exam-service", path = "/exam")
public interface ExamClient {

    @GetMapping("/inner/{id}")
    Result<Map<String, Object>> getExamInfo(@PathVariable("id") Long id);
}