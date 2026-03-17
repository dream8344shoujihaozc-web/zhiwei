package com.zhiwei.mapper;

import com.zhiwei.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {

    List<Category> selectAll();

    Category selectById(Long id);

    int insert(Category category);

    int updateById(Category category);

    int deleteById(Long id);
}
