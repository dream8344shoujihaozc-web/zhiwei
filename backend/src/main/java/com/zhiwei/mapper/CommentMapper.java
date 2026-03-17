package com.zhiwei.mapper;

import com.zhiwei.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment c);

    List<Comment> selectByArticleId(Long articleId);

    int updateStatus(@Param("id") Long id, @Param("status") int status);
}
