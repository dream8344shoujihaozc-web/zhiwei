package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.service.MerchantStatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant/stats")
public class MerchantStatsController {

    private final MerchantStatsService merchantStatsService;

    public MerchantStatsController(MerchantStatsService merchantStatsService) {
        this.merchantStatsService = merchantStatsService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(HttpServletRequest req) {
        return Result.ok(merchantStatsService.overview(userId(req)));
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days, HttpServletRequest req) {
        if (days < 1 || days > 90) days = 7;
        return Result.ok(merchantStatsService.trend(userId(req), days));
    }
}
