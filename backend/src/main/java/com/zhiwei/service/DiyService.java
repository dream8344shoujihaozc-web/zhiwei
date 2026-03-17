package com.zhiwei.service;

import com.zhiwei.entity.Product;
import com.zhiwei.entity.DiyTemplate;
import com.zhiwei.mapper.DiyTemplateMapper;
import com.zhiwei.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class DiyService {

    private final DiyTemplateMapper diyTemplateMapper;
    private final ProductMapper productMapper;

    public DiyService(DiyTemplateMapper diyTemplateMapper, ProductMapper productMapper) {
        this.diyTemplateMapper = diyTemplateMapper;
        this.productMapper = productMapper;
    }

    public List<DiyTemplate> listTemplates() {
        return diyTemplateMapper.selectAll();
    }

    public List<Product> getProductsByTemplateId(Long templateId) {
        if (templateId == null) return Collections.emptyList();
        return productMapper.selectByDiyTemplateId(templateId);
    }

    /**
     * 根据选中的 productId 列表计算总价并做简单库存校验（兼容性规则可扩展）
     */
    public Map<String, Object> summary(List<Long> productIds) {
        BigDecimal total = BigDecimal.ZERO;
        List<Map<String, Object>> items = new ArrayList<>();
        for (Long pid : productIds) {
            if (pid == null) continue;
            Product p = productMapper.selectById(pid);
            if (p != null && p.getStatus() != null && p.getStatus() == 1 && p.getStock() != null && p.getStock() > 0) {
                total = total.add(p.getPrice());
                Map<String, Object> m = new HashMap<>();
                m.put("productId", p.getId());
                m.put("name", p.getName());
                m.put("price", p.getPrice());
                m.put("stock", p.getStock());
                items.add(m);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("items", items);
        result.put("compatible", true);
        return result;
    }
}
