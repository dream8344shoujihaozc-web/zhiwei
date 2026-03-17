package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Article;
import com.zhiwei.service.ArticleService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/article")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest req,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        return Result.ok(articleService.list(keyword, null, page, size));
    }

    @PostMapping("/save")
    public Result<Article> save(@RequestBody Article article, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        if (article.getId() == null) {
            article.setAuthorId((Long) req.getAttribute("userId"));
            return Result.ok(articleService.create(article));
        }
        articleService.update(article);
        return Result.ok(articleService.getById(article.getId()));
    }
}
