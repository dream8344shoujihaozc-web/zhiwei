package com.zhiwei.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SensitiveWordMapper {

    List<String> selectAllWords();
}
