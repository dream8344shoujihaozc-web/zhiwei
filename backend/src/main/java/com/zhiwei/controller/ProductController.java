package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Category;
import com.zhiwei.entity.Product;
import com.zhiwei.mapper.CategoryMapper;
import com.zhiwei.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;
    private final CategoryMapper categoryMapper;

    public ProductController(ProductService productService, CategoryMapper categoryMapper) {
        this.productService = productService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(productService.list(keyword, categoryId, brandId, page, size, 1, 1, null));
    }

    @GetMapping("/detail/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        Product p = productService.getById(id);
        if (p == null) return Result.fail("商品不存在");
        if (p.getStatus() != null && p.getStatus() != 1) return Result.fail("商品已下架");
        if (p.getCategoryId() != null) {
            Category c = categoryMapper.selectById(p.getCategoryId());
            if (c != null) p.setCategoryName(c.getName());
        }
        return Result.ok(p);
    }
}
