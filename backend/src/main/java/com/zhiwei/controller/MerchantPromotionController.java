package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Promotion;
import com.zhiwei.service.PromotionService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/merchant/promotion")
public class MerchantPromotionController {

    private final PromotionService promotionService;

    public MerchantPromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<List<Promotion>> list(HttpServletRequest req) {
        return Result.ok(promotionService.listByMerchant(userId(req)));
    }

    @PostMapping("/save")
    public Result<Promotion> save(@RequestBody Promotion promotion, HttpServletRequest req) {
        promotion.setMerchantId(userId(req));
        return Result.ok(promotionService.create(promotion));
    }
}
