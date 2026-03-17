package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Brand;
import com.zhiwei.service.BrandService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/brand")
public class AdminBrandController {

    private final BrandService brandService;

    public AdminBrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping("/list")
    public Result<List<Brand>> list(HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        return Result.ok(brandService.list());
    }

    @PostMapping("/save")
    public Result<Brand> save(@RequestBody Brand brand, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        if (brand.getId() == null) return Result.ok(brandService.create(brand));
        brandService.update(brand);
        return Result.ok(brand);
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        brandService.delete(body.get("id"));
        return Result.ok(null);
    }
}
