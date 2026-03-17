package com.zhiwei.mapper;

import com.zhiwei.entity.Ad;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AdMapper {

    List<Ad> selectByPosition(@Param("positionId") Long positionId, @Param("at") LocalDateTime at);

    List<Ad> selectAll();
}
