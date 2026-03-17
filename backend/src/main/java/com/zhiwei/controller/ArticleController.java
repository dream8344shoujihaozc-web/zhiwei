package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Article;
import com.zhiwei.service.ArticleService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(articleService.list(keyword, 1, page, size));
    }

    @GetMapping("/detail/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        Article a = articleService.getById(id);
        if (a == null) return Result.fail("不存在");
        return Result.ok(a);
    }
}
