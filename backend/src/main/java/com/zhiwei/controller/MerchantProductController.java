package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Brand;
import com.zhiwei.entity.Category;
import com.zhiwei.entity.Product;
import com.zhiwei.mapper.BrandMapper;
import com.zhiwei.mapper.CategoryMapper;
import com.zhiwei.mapper.DiyCompatibilityRuleMapper;
import com.zhiwei.service.ProductService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchant/product")
public class MerchantProductController {

    private final ProductService productService;
    private final CategoryMapper categoryMapper;
    private final DiyCompatibilityRuleMapper diyCompatibilityRuleMapper;
    private final BrandMapper brandMapper;

    public MerchantProductController(ProductService productService, CategoryMapper categoryMapper, DiyCompatibilityRuleMapper diyCompatibilityRuleMapper, BrandMapper brandMapper) {
        this.productService = productService;
        this.categoryMapper = categoryMapper;
        this.diyCompatibilityRuleMapper = diyCompatibilityRuleMapper;
        this.brandMapper = brandMapper;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest req,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Map<String, Object> map = productService.list(keyword, null, null, page, size, null, null, userId(req));
        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) map.get("list");
        if (list != null) {
            for (Product p : list) {
                if (p.getId() != null)
                    p.setDiyTemplateIds(diyCompatibilityRuleMapper.selectTemplateIdsByProductId(p.getId()));
                if (p.getCategoryId() != null) {
                    Category c = categoryMapper.selectById(p.getCategoryId());
                    if (c != null) p.setCategoryName(c.getName());
                }
                if (p.getBrandId() != null) {
                    Brand b = brandMapper.selectById(p.getBrandId());
                    if (b != null) p.setBrandName(b.getName());
                }
            }
        }
        return Result.ok(map);
    }

    @PostMapping("/save")
    public Result<Product> save(@RequestBody Product product, HttpServletRequest req) {
        product.setMerchantId(userId(req));
        if (product.getId() == null) {
            Product created = productService.create(product);
            saveDiyRules(created.getId(), product.getDiyTemplateIds());
            return Result.ok(productService.getById(created.getId()));
        }
        productService.update(product);
        saveDiyRules(product.getId(), product.getDiyTemplateIds());
        return Result.ok(productService.getById(product.getId()));
    }

    private void saveDiyRules(Long productId, List<Long> templateIds) {
        if (productId == null) return;
        diyCompatibilityRuleMapper.deleteByProductId(productId);
        if (templateIds != null && !templateIds.isEmpty()) {
            for (Long templateId : templateIds) {
                if (templateId != null) diyCompatibilityRuleMapper.insert(productId, templateId);
            }
        }
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        Product p = productService.getById(body.get("id"));
        if (p == null || !p.getMerchantId().equals(userId(req))) {
            return Result.fail("无权限");
        }
        productService.delete(p.getId());
        return Result.ok(null);
    }
}
