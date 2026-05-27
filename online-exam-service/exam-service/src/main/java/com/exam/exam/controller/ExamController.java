package com.exam.exam.controller;

import com.exam.common.core.Result;
import com.exam.exam.entity.Exam;
import com.exam.exam.entity.Category;
import com.exam.exam.service.ExamService;
import com.exam.exam.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Date;

@RestController
@RequestMapping("/exam")
public class ExamController {
    @Autowired
    private ExamService examService;

    @Autowired(required = false)
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<Exam>> list() { return Result.success(examService.list()); }

    @GetMapping("/info/{id}")
    public Result<Exam> getExamInfo(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        if (exam == null) return Result.error(404, "考试不存在");
        return Result.success(exam);
    }

    @GetMapping("/inner/{id}")
    public Result<Exam> getExamInner(@PathVariable Long id) {
        return Result.success(examService.getById(id));
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody Exam exam) {
        if (exam.getId() == null) { exam.setCreatorId(1L); exam.setCreateTime(new Date()); }
        examService.saveOrUpdate(exam);
        return Result.success("操作成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        examService.removeById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/category/list")
    public Result<List<Category>> listCategories() {
        return Result.success(categoryService.list());
    }

    @PostMapping("/category/save")
    public Result<String> saveCategory(@RequestBody Category category) {
        categoryService.saveOrUpdate(category);
        return Result.success("保存成功");
    }

    @DeleteMapping("/category/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success("删除成功");
    }
}