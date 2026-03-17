package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Category;
import com.zhiwei.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/category")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public Result<List<Category>> list(HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        return Result.ok(categoryService.list());
    }

    @PostMapping("/save")
    public Result<Category> save(@RequestBody Category category, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        if (category.getId() == null) return Result.ok(categoryService.create(category));
        categoryService.update(category);
        return Result.ok(categoryService.getById(category.getId()));
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        categoryService.delete(body.get("id"));
        return Result.ok(null);
    }
}
