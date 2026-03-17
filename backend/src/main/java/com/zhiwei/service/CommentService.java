package com.zhiwei.service;

import com.zhiwei.entity.Comment;
import com.zhiwei.mapper.CommentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentMapper commentMapper;
    private final SensitiveFilterService sensitiveFilterService;

    public CommentService(CommentMapper commentMapper, SensitiveFilterService sensitiveFilterService) {
        this.commentMapper = commentMapper;
        this.sensitiveFilterService = sensitiveFilterService;
    }

    public List<Comment> listByArticle(Long articleId) {
        return commentMapper.selectByArticleId(articleId);
    }

    public Comment add(Comment c) {
        if (c.getParentId() == null) c.setParentId(0L);
        c.setStatus(1);
        c.setContent(sensitiveFilterService.filter(c.getContent()));
        commentMapper.insert(c);
        return c;
    }
}
