package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 支付接口 - 仅预留，不实现真实支付。
 */
@RestController
@RequestMapping("/api/pay")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long orderId = body.get("orderId") instanceof Number ? ((Number) body.get("orderId")).longValue() : Long.parseLong(String.valueOf(body.get("orderId")));
        String channel = (String) body.get("channel");
        return Result.ok(paymentService.createPay(orderId, channel, userId(req)));
    }

    @PostMapping("/notify")
    public Result<Map<String, Object>> notify(@RequestParam(required = false) String orderNo,
                                              @RequestParam(required = false) String channel,
                                              @RequestBody(required = false) Map<String, String> params,
                                              HttpServletRequest req) {
        return Result.ok(paymentService.notify(orderNo != null ? orderNo : "", channel != null ? channel : "", params != null ? params : Map.of()));
    }
}
