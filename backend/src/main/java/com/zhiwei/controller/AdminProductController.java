package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Brand;
import com.zhiwei.entity.Product;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.BrandMapper;
import com.zhiwei.mapper.UserMapper;
import com.zhiwei.service.ProductService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/product")
public class AdminProductController {

    private final ProductService productService;
    private final UserMapper userMapper;
    private final BrandMapper brandMapper;

    public AdminProductController(ProductService productService, UserMapper userMapper, BrandMapper brandMapper) {
        this.productService = productService;
        this.userMapper = userMapper;
        this.brandMapper = brandMapper;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        if (!"admin".equals(role)) return Result.fail("无权限");
        Map<String, Object> map = productService.list(keyword, null, null, page, size, null, auditStatus, null);
        Object listObj = map.get("list");
        if (listObj instanceof java.util.List<?>) {
            @SuppressWarnings("unchecked")
            java.util.List<Product> list = (java.util.List<Product>) listObj;
            for (Product p : list) {
                if (p.getMerchantId() != null) {
                    User u = userMapper.selectById(p.getMerchantId());
                    if (u != null) {
                        p.setMerchantName(u.getNickname() != null ? u.getNickname() : u.getUsername());
                    }
                }
                if (p.getBrandId() != null) {
                    Brand b = brandMapper.selectById(p.getBrandId());
                    if (b != null) {
                        p.setBrandName(b.getName());
                    }
                }
            }
        }
        return Result.ok(map);
    }

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        if (!"admin".equals(role)) return Result.fail("无权限");
        Long id = body.get("id") instanceof Number ? ((Number) body.get("id")).longValue() : Long.parseLong(String.valueOf(body.get("id")));
        int status = body.get("status") instanceof Number ? ((Number) body.get("status")).intValue() : Integer.parseInt(String.valueOf(body.get("status")));
        String remark = (String) body.get("remark");
        productService.audit(id, status, remark);
        return Result.ok(null);
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Product product, HttpServletRequest req) {
        String role = (String) req.getAttribute("role");
        if (!"admin".equals(role)) return Result.fail("无权限");
        if (product.getId() == null) {
            return Result.fail("不支持直接新增商品，请在商家端创建");
        }
        productService.update(product);
        return Result.ok(null);
    }
}
