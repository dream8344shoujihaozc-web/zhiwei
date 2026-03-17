package com.zhiwei.mapper;

import com.zhiwei.entity.DiyTemplate;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DiyTemplateMapper {

    List<DiyTemplate> selectAll();

    DiyTemplate selectById(Long id);
}
