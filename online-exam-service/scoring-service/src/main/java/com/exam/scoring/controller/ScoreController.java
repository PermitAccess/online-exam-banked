package com.exam.scoring.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.core.Result;
import com.exam.api.client.QuestionClient;
import com.exam.api.client.ExamClient;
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
    private QuestionClient questionClient;

    @Autowired
    private ExamClient examClient;

    private static final int PASS_SCORE = 60;

    @GetMapping("/check-attempt/{examId}")
    public Result<Map<String, Object>> checkAttempt(
            @PathVariable Long examId,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId) {
        Long userId = headerUserId != null ? Long.valueOf(headerUserId) : 1L;

        // 统计已交卷次数
        long attemptCount = scoreService.count(new LambdaQueryWrapper<Score>()
                .eq(Score::getExamId, examId)
                .eq(Score::getUserId, userId));

        // 调用 exam-service 获取 maxAttempts
        int maxAttempts = 1; // 默认只能考一次
        try {
            Result<Map<String, Object>> examRes = examClient.getExamInfo(examId);
            if (examRes.getCode() == 200 && examRes.getData() != null) {
                Object rawMax = examRes.getData().get("maxAttempts");
                if (rawMax != null) {
                    maxAttempts = Integer.parseInt(rawMax.toString());
                }
            }
        } catch (Exception e) {
            // Feign 调用失败时使用默认值
        }

        boolean canTake = attemptCount < maxAttempts;
        Map<String, Object> result = new HashMap<>();
        result.put("canTake", canTake);
        result.put("attemptsUsed", (int) attemptCount);
        result.put("maxAttempts", maxAttempts);
        if (!canTake) {
            result.put("reason", "已达到最大作答次数(" + maxAttempts + "次)，无法再次参加");
        }
        return Result.success(result);
    }

    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId) {
        Long examId = Long.valueOf(payload.get("examId").toString());
        Map<String, String> userAnswers = (Map<String, String>) payload.get("answers");
        Long userId = payload.get("userId") != null
                ? Long.valueOf(payload.get("userId").toString())
                : (headerUserId != null ? Long.valueOf(headerUserId) : 1L);

        // 检查是否已超过最大作答次数
        long existingAttempts = scoreService.count(new LambdaQueryWrapper<Score>()
                .eq(Score::getExamId, examId)
                .eq(Score::getUserId, userId));
        int maxAttempts = 1;
        try {
            Result<Map<String, Object>> examRes = examClient.getExamInfo(examId);
            if (examRes.getCode() == 200 && examRes.getData() != null) {
                Object rawMax = examRes.getData().get("maxAttempts");
                if (rawMax != null) {
                    maxAttempts = Integer.parseInt(rawMax.toString());
                }
            }
        } catch (Exception ignored) {}
        if (existingAttempts >= maxAttempts) {
            Map<String, Object> reject = new HashMap<>();
            reject.put("totalScore", 0);
            reject.put("isPass", 0);
            reject.put("rejected", true);
            reject.put("reason", "已达到最大作答次数，本次提交无效");
            return Result.success(reject);
        }

        int totalScore = 0;

        for (Map.Entry<String, String> entry : userAnswers.entrySet()) {
            Long questionId = Long.valueOf(entry.getKey());
            String userChoice = entry.getValue();

            Result<Map<String, Object>> res = questionClient.getQuestionInfo(questionId);

            if (res.getCode() == 200 && res.getData() != null) {
                Map<String, Object> q = res.getData();
                String correctAnswer = (String) q.get("answer");
                Object rawScore = q.get("score");
                int questionScore = rawScore != null ? Integer.parseInt(rawScore.toString()) : 10;
                Object rawType = q.get("type");
                int questionType = rawType != null ? Integer.parseInt(rawType.toString()) : 1;

                boolean isCorrect = false;
                if (questionType == 2) {
                    if (correctAnswer != null && userChoice != null) {
                        isCorrect = userChoice.trim().equalsIgnoreCase(correctAnswer.trim());
                    }
                } else if (questionType == 3) {
                    // 主观题：基于关键词要点匹配评分
                    if (correctAnswer != null && !correctAnswer.trim().isEmpty() && userChoice != null) {
                        String[] keywords = correctAnswer.split("[;；]");
                        int totalKeywords = 0;
                        int matchedKeywords = 0;
                        for (String kw : keywords) {
                            String keyword = kw.trim();
                            if (!keyword.isEmpty()) {
                                totalKeywords++;
                                if (userChoice.toLowerCase().contains(keyword.toLowerCase())) {
                                    matchedKeywords++;
                                }
                            }
                        }
                        if (totalKeywords > 0) {
                            int earned = Math.round((float) matchedKeywords / totalKeywords * questionScore);
                            totalScore += earned;
                        }
                    }
                } else {
                    if (correctAnswer != null && correctAnswer.equalsIgnoreCase(userChoice)) {
                        isCorrect = true;
                    }
                }

                if (isCorrect) {
                    totalScore += questionScore;
                }
            }
        }

        Score score = new Score();
        score.setExamId(examId);
        score.setUserId(userId);
        score.setTotalScore(totalScore);
        score.setIsPass(totalScore >= PASS_SCORE ? 1 : 0);
        score.setCreateTime(new Date());
        scoreService.save(score);

        Map<String, Object> result = new HashMap<>();
        result.put("totalScore", totalScore);
        result.put("isPass", totalScore >= PASS_SCORE ? 1 : 0);
        return Result.success(result);
    }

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

    @GetMapping("/check-force-submit/{examId}")
    public Result<Map<String, Object>> checkForceSubmit(
            @PathVariable Long examId,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestParam int lastKnownCount) {
        Long userId = headerUserId != null ? Long.valueOf(headerUserId) : 1L;
        long currentCount = scoreService.count(new LambdaQueryWrapper<Score>()
                .eq(Score::getExamId, examId)
                .eq(Score::getUserId, userId));
        Map<String, Object> result = new HashMap<>();
        result.put("forceSubmitted", currentCount > lastKnownCount);
        result.put("currentCount", (int) currentCount);
        return Result.success(result);
    }

    @GetMapping("/my-list")
    public Result<List<Score>> getMyScores(@RequestHeader(value = "X-User-Id", required = false) String headerUserId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (headerUserId != null) {
            wrapper.eq(Score::getUserId, Long.valueOf(headerUserId));
        }
        wrapper.orderByDesc(Score::getCreateTime);
        return Result.success(scoreService.list(wrapper));
    }

    @GetMapping("/all")
    public Result<List<Score>> getAllScores(@RequestParam(required = false) Long examId) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (examId != null) wrapper.eq(Score::getExamId, examId);
        return Result.success(scoreService.list(wrapper));
    }
}