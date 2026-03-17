package com.zhiwei.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DiyIncompatiblePairMapper {
    int existsPair(@Param("id1") Long id1, @Param("id2") Long id2);
}
