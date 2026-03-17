package com.zhiwei.mapper;

import com.zhiwei.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    int insert(OrderItem item);

    List<OrderItem> selectByOrderId(Long orderId);
}
