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
@RequestMapping("/api/admin/order")
public class AdminOrderController {

    private final OrderService orderService;
    private final UserMapper userMapper;

    public AdminOrderController(OrderService orderService, UserMapper userMapper) {
        this.orderService = orderService;
        this.userMapper = userMapper;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    private String getOperatorName(HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return null;
        Long uid = userId(req);
        if (uid == null) return "管理员";
        var u = userMapper.selectById(uid);
        return u != null && u.getUsername() != null ? u.getUsername() : "管理员";
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(required = false) String keyword, @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        List<Order> list = orderService.adminOrderList(keyword, status, page, size);
        long total = orderService.adminOrderCount(keyword, status);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        return Result.ok(map);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Order o = orderService.getById(id);
        if (o == null) return Result.fail("订单不存在");
        Map<String, Object> map = new HashMap<>();
        map.put("order", o);
        map.put("items", orderService.getItems(id));
        map.put("logistics", orderService.getLogistics(id));
        map.put("logs", orderService.getLogs(id));
        return Result.ok(map);
    }

    @PostMapping("/markPaid")
    public Result<Void> markPaid(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Long orderId = body.get("orderId");
        orderService.markPaid(orderId, getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        String status = (String) body.get("status");
        orderService.updateStatus(orderId, status, null, null, null, null, getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/updateAddress")
    public Result<Void> updateAddress(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        orderService.updateAddress(orderId, (String) body.get("receiverName"), (String) body.get("receiverPhone"), (String) body.get("receiverAddress"), getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/updateLogistics")
    public Result<Void> updateLogistics(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        orderService.updateLogistics(orderId, (String) body.get("company"), (String) body.get("trackingNo"), (String) body.get("status"), getOperatorName(req));
        return Result.ok(null);
    }

    @PostMapping("/refund")
    public Result<Void> refund(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        Object amt = body.get("refundAmount");
        BigDecimal amount = amt instanceof Number ? BigDecimal.valueOf(((Number) amt).doubleValue()) : new BigDecimal(amt.toString());
        orderService.refund(orderId, amount, getOperatorName(req));
        return Result.ok(null);
    }
}
