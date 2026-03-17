package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Ad;
import com.zhiwei.service.AdService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ad")
public class AdController {

    private final AdService adService;

    public AdController(AdService adService) {
        this.adService = adService;
    }

    @GetMapping("/list")
    public Result<List<Ad>> list(@RequestParam(required = false) Long positionId, @RequestParam(required = false) String code) {
        if (positionId != null) return Result.ok(adService.listByPosition(positionId));
        if (code != null) return Result.ok(adService.listByPositionCode(code));
        return Result.ok(List.of());
    }
}
