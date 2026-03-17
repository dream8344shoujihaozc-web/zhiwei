package com.zhiwei.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderLogMapper {

    int insert(@Param("orderId") Long orderId, @Param("status") String status, @Param("remark") String remark, @Param("operatorName") String operatorName);

    java.util.List<com.zhiwei.entity.OrderLog> selectByOrderId(@Param("orderId") Long orderId);
}
