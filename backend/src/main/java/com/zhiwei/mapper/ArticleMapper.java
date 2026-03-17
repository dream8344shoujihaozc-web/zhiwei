package com.zhiwei.mapper;

import com.zhiwei.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper {

    int insert(Article a);

    Article selectById(Long id);

    int updateById(Article a);

    List<Article> selectList(@Param("keyword") String keyword, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    long countList(@Param("keyword") String keyword, @Param("status") Integer status);
}
