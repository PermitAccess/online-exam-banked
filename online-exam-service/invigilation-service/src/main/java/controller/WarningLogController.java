package com.exam.invigilation.controller;

import com.exam.common.core.Result;
import com.exam.invigilation.entity.WarningLog;
import com.exam.invigilation.service.WarningLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invigilation/warning")
public class WarningLogController {

    @Autowired
    private WarningLogService warningLogService;

    @PostMapping("/record")
    public Result<String> recordWarning(@RequestBody WarningLog warningLog) {
        warningLogService.save(warningLog);
        return Result.success("异常行为已记录");
    }
}
