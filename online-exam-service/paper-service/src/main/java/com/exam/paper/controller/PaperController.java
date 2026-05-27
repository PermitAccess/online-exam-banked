package com.exam.paper.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.core.Result;
import com.exam.paper.entity.Question;
import com.exam.paper.entity.Paper;
import com.exam.paper.entity.PaperQuestion;
import com.exam.paper.domain.PaperSolution;
import com.exam.paper.domain.QuestionSlot;
import com.exam.paper.mapper.QuestionMapper;
import com.exam.paper.mapper.PaperQuestionMapper;
import com.exam.paper.service.QuestionService;
import com.exam.paper.service.PaperService;
import org.optaplanner.core.api.solver.SolverJob;
import org.optaplanner.core.api.solver.SolverManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 试卷服务控制器
 * 统一前缀: /paper (由网关转发)
 */
@RestController
@RequestMapping("/paper")
public class PaperController {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private PaperService paperService;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private PaperQuestionMapper paperQuestionMapper;

    // 注入 OptaPlanner 求解管理器
    @Autowired
    private SolverManager<PaperSolution, Long> solverManager;

    /**
     * 【核心功能】AI 智能组卷接口 (兼容版)
     */
    @PostMapping("/intelligent-generate")
    public Result<List<Question>> intelligentGenerate(@RequestBody Map<String, Object> params) {
        System.out.println("========== 智能组卷任务启动 ==========");
        System.out.println(">>> 1. 接收到前端参数：" + params);

        String title = (String) params.get("title");

        // 2. 【终极修复：双管齐下抓参数】
        int count = 10; // 默认值
        try {
            if (params.get("count") != null && !params.get("count").toString().isEmpty()) {
                count = Integer.parseInt(params.get("count").toString());
                System.out.println(">>> 成功读取到 count 参数：" + count);
            } else if (params.get("singleCount") != null && !params.get("singleCount").toString().isEmpty()) {
                count = Integer.parseInt(params.get("singleCount").toString());
                System.out.println(">>> 成功读取到 singleCount 参数：" + count);
            } else {
                System.out.println(">>> 警告：未找到题数参数，将使用默认值 10");
            }
        } catch (Exception e) {
            System.out.println(">>> 解析题数异常：" + e.getMessage());
        }

        System.out.println(">>> 2. 最终决定抽取的题目数量：" + count);

        // 3. 去数据库查题（支持分类和题型筛选）
        LambdaQueryWrapper<Question> qw = new LambdaQueryWrapper<>();
        if (params.containsKey("categoryId") && params.get("categoryId") != null) {
            qw.eq(Question::getCategoryId, Long.valueOf(params.get("categoryId").toString()));
            System.out.println(">>> 筛选分类ID：" + params.get("categoryId"));
        }
        if (params.containsKey("type") && params.get("type") != null) {
            qw.eq(Question::getType, Integer.valueOf(params.get("type").toString()));
            System.out.println(">>> 筛选题型：" + params.get("type"));
        }
        List<Question> pool = questionService.list(qw);
        System.out.println(">>> 3. 从数据库实际查到的题目总数：" + pool.size());

        // 4. 精准报错拦截
        if (pool.size() < count) {
            String errorMsg = "题库不足！要求抽 " + count + " 道，但题库只有 " + pool.size() + " 道。";
            System.out.println(">>> 4. 组卷被拦截：" + errorMsg);
            System.out.println("======================================");
            return Result.error(500, errorMsg);
        }

        // 5. 初始化规划槽位
        System.out.println(">>> 4. 题库数量充足，开始初始化 AI 引擎...");
        List<QuestionSlot> slots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            slots.add(new QuestionSlot(i));
        }

        // 6. 构建 OptaPlanner 规划问题
        PaperSolution problem = new PaperSolution(pool, slots);

        // 7. 提交给 AI 引擎求解 (使用当前时间戳作为 JobId)
        SolverJob<PaperSolution, Long> solverJob = solverManager.solve(System.currentTimeMillis(), problem);

        try {
            // 等待计算结果（受 application.yml 中的 spent-limit 限制）
            PaperSolution bestSolution = solverJob.getFinalBestSolution();

            // 8. 提取 AI 选中的题目实体列表
            List<Question> selectedQuestions = bestSolution.getSlots().stream()
                    .map(QuestionSlot::getQuestion)
                    .collect(Collectors.toList());

            // 9. 将试卷结果保存到数据库
            Paper paper = new Paper();
            paper.setTitle(title);
            paper.setCreateTime(new Date());
            paperService.save(paper);

            // 9.1 保存试卷-题目关联记录
            for (int i = 0; i < selectedQuestions.size(); i++) {
                PaperQuestion pq = new PaperQuestion();
                pq.setPaperId(paper.getId());
                pq.setQuestionId(selectedQuestions.get(i).getId());
                pq.setSort(i + 1);
                paperQuestionMapper.insert(pq);
            }

            System.out.println(">>> 5. AI 组卷成功！最终得分：" + bestSolution.getScore());
            System.out.println("======================================");

            // 返回题目列表给前端
            return Result.success(selectedQuestions);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "AI 组卷任务异常：" + e.getMessage());
        }
    }

    // =================================================================
    // 以下原有 CRUD 接口保持完全不变
    // =================================================================

    @GetMapping("/question/page")
    public Result<Page<Question>> getQuestionPage(@RequestParam int current, @RequestParam int size,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer type) {
        Page<Question> page = new Page<>(current, size);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (content != null && !content.isEmpty()) {
            wrapper.like(Question::getContent, content);
        }
        if (categoryId != null) {
            wrapper.eq(Question::getCategoryId, categoryId);
        }
        if (type != null) {
            wrapper.eq(Question::getType, type);
        }
        wrapper.orderByDesc(Question::getCreateTime);
        return Result.success(questionService.page(page, wrapper));
    }

    @PostMapping("/question/save")
    public Result<String> saveQuestion(@RequestBody Question question) {
        boolean success = questionService.saveOrUpdate(question);
        return success ? Result.success("保存成功") : Result.error(500, "保存失败");
    }

    @GetMapping("/question/inner/{id}")
    public Result<Question> getQuestionInfo(@PathVariable Long id) {
        return Result.success(questionService.getById(id));
    }

    @DeleteMapping("/question/{id}")
    public Result<String> deleteQuestion(@PathVariable Long id) {
        boolean success = questionService.removeById(id);
        return success ? Result.success("删除成功") : Result.error(500, "删除失败");
    }

    @GetMapping("/list")
    public Result<List<Paper>> listPapers() {
        return Result.success(paperService.list());
    }

    @PostMapping("/save-generated")
    public Result<String> saveGeneratedPaper(@RequestBody Map<String, Object> params) {
        String title = (String) params.get("title");
        List<Map<String, Object>> questions = (List<Map<String, Object>>) params.get("questions");
        if (questions == null || questions.isEmpty()) {
            return Result.error(400, "试卷题目不能为空");
        }
        Paper paper = new Paper();
        paper.setTitle(title);
        paper.setCreateTime(new Date());
        paperService.save(paper);
        for (int i = 0; i < questions.size(); i++) {
            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(Long.valueOf(questions.get(i).get("id").toString()));
            pq.setSort(i + 1);
            paperQuestionMapper.insert(pq);
        }
        return Result.success("试卷保存成功");
    }

    @GetMapping("/content/{id}")
    public Result<List<Question>> getPaperContent(@PathVariable Long id) {
        List<Question> questions = questionMapper.selectQuestionsByPaperId(id);
        if (questions == null || questions.isEmpty()) {
            questions = questionService.list(new LambdaQueryWrapper<Question>().last("LIMIT 5"));
        }
        return Result.success(questions);
    }
}