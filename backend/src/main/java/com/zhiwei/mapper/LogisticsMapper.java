package com.zhiwei.mapper;

import com.zhiwei.entity.Logistics;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LogisticsMapper {

    int insert(Logistics logistics);

    Logistics selectByOrderId(Long orderId);

    int update(Logistics logistics);
}
