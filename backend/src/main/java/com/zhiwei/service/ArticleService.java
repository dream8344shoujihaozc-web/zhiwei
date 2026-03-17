package com.zhiwei.service;

import com.zhiwei.entity.Article;
import com.zhiwei.mapper.ArticleMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ArticleService {

    private final ArticleMapper articleMapper;

    public ArticleService(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    public Map<String, Object> list(String keyword, Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<Article> list = articleMapper.selectList(keyword, status, offset, size);
        long total = articleMapper.countList(keyword, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    public Article getById(Long id) {
        return articleMapper.selectById(id);
    }

    public Article create(Article a) {
        if (a.getStatus() == null) a.setStatus(1);
        articleMapper.insert(a);
        return a;
    }

    public void update(Article a) {
        articleMapper.updateById(a);
    }
}
