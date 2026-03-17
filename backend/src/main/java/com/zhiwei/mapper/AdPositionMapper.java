package com.zhiwei.mapper;

import com.zhiwei.entity.AdPosition;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AdPositionMapper {

    List<AdPosition> selectAll();

    AdPosition selectByCode(String code);
}
