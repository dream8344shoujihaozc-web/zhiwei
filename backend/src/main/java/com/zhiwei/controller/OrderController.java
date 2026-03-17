package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Order;
import com.zhiwei.entity.OrderItem;
import com.zhiwei.service.OrderService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @PostMapping("/create")
    public Result<Order> create(@RequestBody Map<String, String> body, HttpServletRequest req) {
        String receiverName = body.get("receiverName");
        String receiverPhone = body.get("receiverPhone");
        String receiverAddress = body.get("receiverAddress");
        String remark = body.get("remark");
        if (receiverName == null || receiverPhone == null || receiverAddress == null) {
            return Result.fail("请填写收货信息");
        }
        return Result.ok(orderService.create(userId(req), receiverName, receiverPhone, receiverAddress, remark));
    }

    @GetMapping("/my")
    public Result<List<Order>> my(HttpServletRequest req,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(orderService.myOrders(userId(req), page, size));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id, HttpServletRequest req) {
        Order o = orderService.getById(id);
        if (o == null || !o.getUserId().equals(userId(req))) return Result.fail("无权限");
        Map<String, Object> map = new HashMap<>();
        map.put("order", o);
        map.put("items", orderService.getItems(id));
        map.put("logistics", orderService.getLogistics(id));
        return Result.ok(map);
    }

    @PostMapping("/updateAddress")
    public Result<Void> updateAddress(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Order o = orderService.getById(orderId);
        if (o == null || !o.getUserId().equals(userId(req))) return Result.fail("无权限");
        if ("SHIPPED".equals(o.getStatus()) || "COMPLETED".equals(o.getStatus())) {
            return Result.fail("已发货或已完成订单不能修改地址");
        }
        orderService.updateAddress(orderId, (String) body.get("receiverName"), (String) body.get("receiverPhone"), (String) body.get("receiverAddress"), "买家");
        return Result.ok(null);
    }

    @PostMapping("/rating")
    public Result<Void> rating(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Object r = body.get("rating");
        int rating = r instanceof Number ? ((Number) r).intValue() : Integer.parseInt(String.valueOf(r));
        orderService.rating(orderId, userId(req), rating);
        return Result.ok(null);
    }
}
