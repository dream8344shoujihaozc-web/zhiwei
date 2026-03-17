package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Brand;
import com.zhiwei.service.BrandService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/brand")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping("/list")
    public Result<List<Brand>> list() {
        return Result.ok(brandService.list());
    }
}
