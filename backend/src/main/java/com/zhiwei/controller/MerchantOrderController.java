package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Order;
import com.zhiwei.mapper.UserMapper;
import com.zhiwei.service.OrderService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant/order")
public class MerchantOrderController {

    private final OrderService orderService;
    private final UserMapper userMapper;

    public MerchantOrderController(OrderService orderService, UserMapper userMapper) {
        this.orderService = orderService;
        this.userMapper = userMapper;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    private String getOperatorName(HttpServletRequest req) {
        Long uid = userId(req);
        if (uid == null) return "商家";
        var u = userMapper.selectById(uid);
        return u != null && u.getUsername() != null ? u.getUsername() : "商家";
    }

    @GetMapping("/list")
    public Result<List<Order>> list(HttpServletRequest req,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(orderService.merchantOrders(userId(req), page, size));
    }

    @PostMapping("/ship")
    public Result<Void> ship(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        String company = (String) body.get("company");
        String trackingNo = (String) body.get("trackingNo");
        String operatorName = getOperatorName(req);
        orderService.ship(orderId, userId(req), company != null ? company : "", trackingNo != null ? trackingNo : "", getOperatorName(req));
        return Result.ok(null);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id, HttpServletRequest req) {
        Order o = orderService.getById(id);
        if (o == null || !o.getMerchantId().equals(userId(req))) return Result.fail("无权限");
        Map<String, Object> map = new HashMap<>();
        map.put("order", o);
        map.put("items", orderService.getItems(id));
        map.put("logistics", orderService.getLogistics(id));
        map.put("logs", orderService.getLogs(id));
        return Result.ok(map);
    }

    @PostMapping("/markPaid")
    public Result<Void> markPaid(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        Long orderId = body.get("orderId");
        Order o = orderService.getById(orderId);
        if (o == null || !o.getMerchantId().equals(userId(req))) return Result.fail("无权限");
        orderService.markPaid(orderId, getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/updateAddress")
    public Result<Void> updateAddress(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Order o = orderService.getById(orderId);
        if (o == null || !o.getMerchantId().equals(userId(req))) return Result.fail("无权限");
        orderService.updateAddress(orderId, (String) body.get("receiverName"), (String) body.get("receiverPhone"), (String) body.get("receiverAddress"), getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/updateLogistics")
    public Result<Void> updateLogistics(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Order o = orderService.getById(orderId);
        if (o == null || !o.getMerchantId().equals(userId(req))) return Result.fail("无权限");
        orderService.updateLogistics(orderId, (String) body.get("company"), (String) body.get("trackingNo"), (String) body.get("status"), getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/refund")
    public Result<Void> refund(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Order o = orderService.getById(orderId);
        if (o == null || !o.getMerchantId().equals(userId(req))) return Result.fail("无权限");
        Object amt = body.get("refundAmount");
        BigDecimal amount = amt instanceof Number ? BigDecimal.valueOf(((Number) amt).doubleValue()) : new BigDecimal(amt.toString());
        orderService.refund(orderId, amount, getOperatorName(req));
        return Result.ok(null);
    }
}
