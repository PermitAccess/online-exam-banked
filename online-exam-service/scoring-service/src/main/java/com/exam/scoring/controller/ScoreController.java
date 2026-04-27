package com.exam.scoring.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.core.Result;
import com.exam.api.client.QuestionClient; // 【关键】导入刚刚建好的 Feign Client
import com.exam.scoring.entity.Score;
import com.exam.scoring.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/score")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private QuestionClient questionClient; // 【关键】使用 Feign Client，绝不直接碰考试库

    @PostMapping("/submit")
    public Result<String> submit(@RequestBody Map<String, Object> payload) {
        Long examId = Long.valueOf(payload.get("examId").toString());
        Map<String, String> userAnswers = (Map<String, String>) payload.get("answers");
        int totalScore = 0;

        for (Map.Entry<String, String> entry : userAnswers.entrySet()) {
            Long questionId = Long.valueOf(entry.getKey());
            String userChoice = entry.getValue();

            // 通过 OpenFeign 远程呼叫 exam-service 获取答案
            Result<Map<String, Object>> res = questionClient.getQuestionInfo(questionId);

            if (res.getCode() == 200 && res.getData() != null) {
                Map<String, Object> q = res.getData();
                String correctAnswer = (String) q.get("answer");
                Object rawScore = q.get("score");
                int questionScore = rawScore != null ? Integer.parseInt(rawScore.toString()) : 10;

                // 比对答案
                if (correctAnswer != null && correctAnswer.equalsIgnoreCase(userChoice)) {
                    totalScore += questionScore;
                }
            }
        }

        Score score = new Score();
        score.setExamId(examId);
        score.setUserId(1L);
        score.setTotalScore(totalScore);
        score.setIsPass(totalScore >= 60 ? 1 : 0);
        score.setCreateTime(new Date());
        scoreService.save(score);

        return Result.success("交卷成功");
    }

    // --- 保留下方其它接口 ---
    @PostMapping("/force-submit")
    public Result<String> forceSubmit(@RequestBody Map<String, Object> payload) {
        Long examId = Long.valueOf(payload.get("examId").toString());
        Long userId = payload.get("userId") != null ? Long.valueOf(payload.get("userId").toString()) : 1L;
        Score score = new Score();
        score.setExamId(examId);
        score.setUserId(userId);
        score.setTotalScore(0);
        score.setIsPass(0);
        score.setCreateTime(new Date());
        scoreService.save(score);
        return Result.success("强制收卷成功");
    }

    @GetMapping("/my-list")
    public Result<List<Score>> getMyScores() { return Result.success(scoreService.list()); }

    @GetMapping("/all")
    public Result<List<Score>> getAllScores(@RequestParam(required = false) Long examId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (examId != null) wrapper.eq(Score::getExamId, examId);
        return Result.success(scoreService.list(wrapper));
    }
}