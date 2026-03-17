package com.zhiwei.service;

import com.zhiwei.entity.Order;
import com.zhiwei.mapper.OrderLogMapper;
import com.zhiwei.mapper.OrderMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付服务 - 仅预留接口，不接入真实支付。
 */
@Service
public class PaymentService {

    private final OrderMapper orderMapper;
    private final OrderLogMapper orderLogMapper;

    public PaymentService(OrderMapper orderMapper, OrderLogMapper orderLogMapper) {
        this.orderMapper = orderMapper;
        this.orderLogMapper = orderLogMapper;
    }

    public Map<String, Object> createPay(Long orderId, String channel, Long userId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权限");
        }
        if (!"PENDING_PAY".equals(o.getStatus())) {
            throw new RuntimeException("订单状态不允许支付");
        }
        Map<String, Object> data = new HashMap<>();
        // 模拟支付：直接将订单更新为已支付
        String ch = channel != null && !channel.isEmpty() ? channel : "MOCK";
        orderMapper.updateStatus(orderId, "PAID", 1, LocalDateTime.now(), ch, "MOCK_" + System.currentTimeMillis());
        orderLogMapper.insert(orderId, "PAID", "买家模拟支付成功", "买家");
        data.put("payStatus", "SUCCESS");
        data.put("message", "模拟支付成功");
        return data;
    }

    public Map<String, Object> notify(String orderNo, String channel, Map<String, String> params) {
        Order o = orderMapper.selectByOrderNo(orderNo);
        if (o == null) {
            throw new RuntimeException("订单不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("payStatus", "PENDING");
        data.put("message", "支付回调接口已预留，暂未实现真实支付");
        return data;
    }
}
