package com.zhiwei.mapper;

import com.zhiwei.entity.Brand;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BrandMapper {

    List<Brand> selectAll();

    Brand selectById(Long id);

    int insert(Brand brand);

    int updateById(Brand brand);

    int deleteById(Long id);
}
