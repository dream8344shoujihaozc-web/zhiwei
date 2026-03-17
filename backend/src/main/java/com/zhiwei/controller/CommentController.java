package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Comment;
import com.zhiwei.service.CommentService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<List<Comment>> list(@RequestParam Long articleId) {
        return Result.ok(commentService.listByArticle(articleId));
    }

    @PostMapping("/add")
    public Result<Comment> add(@RequestBody Comment comment, HttpServletRequest req) {
        comment.setUserId(userId(req));
        return Result.ok(commentService.add(comment));
    }
}
