package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.DiyTemplate;
import com.zhiwei.service.DiyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/diy")
public class DiyController {

    private final DiyService diyService;

    public DiyController(DiyService diyService) {
        this.diyService = diyService;
    }

    @GetMapping("/templates")
    public Result<List<DiyTemplate>> templates() {
        return Result.ok(diyService.listTemplates());
    }

    @GetMapping("/products")
    public Result<?> products(@RequestParam Long templateId) {
        return Result.ok(diyService.getProductsByTemplateId(templateId));
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary(@RequestParam("productIds") List<Long> productIds) {
        return Result.ok(diyService.summary(productIds));
    }

    @PostMapping("/summary")
    public Result<Map<String, Object>> summaryPost(@RequestBody Map<String, List<Long>> body) {
        return Result.ok(diyService.summary(body.getOrDefault("productIds", List.of())));
    }
}
