package com.zhiwei.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DiyCompatibilityRuleMapper {

    int deleteByProductId(@Param("productId") Long productId);

    int insert(@Param("productId") Long productId, @Param("templateId") Long templateId);

    List<Long> selectTemplateIdsByProductId(@Param("productId") Long productId);
}
