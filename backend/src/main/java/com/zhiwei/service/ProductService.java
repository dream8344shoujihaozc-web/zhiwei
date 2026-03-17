package com.zhiwei.service;

import com.zhiwei.entity.Product;
import com.zhiwei.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public Map<String, Object> list(String keyword, Long categoryId, Long brandId, Integer page, Integer size, Integer status, Integer auditStatus, Long merchantId) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 10 : Math.min(size, 100);
        int offset = (p - 1) * s;
        List<Product> list = productMapper.selectList(keyword, categoryId, brandId, status, auditStatus, merchantId, offset, s);
        long total = productMapper.countList(keyword, categoryId, brandId, status, auditStatus, merchantId);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    public Product getById(Long id) {
        return productMapper.selectById(id);
    }

    public Product create(Product product) {
        if (product.getStatus() == null) product.setStatus(0);
        if (product.getAuditStatus() == null) product.setAuditStatus(0);
        if (product.getStock() == null) product.setStock(0);
        productMapper.insert(product);
        return product;
    }

    public void update(Product product) {
        productMapper.updateById(product);
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    public void audit(Long id, int auditStatus, String remark) {
        Product p = new Product();
        p.setId(id);
        p.setAuditStatus(auditStatus);
        p.setAuditRemark(remark);
        if (auditStatus == 1) {
            // 审核通过：上架
            p.setStatus(1);
        } else if (auditStatus == 2) {
            // 审核拒绝：强制下架
            p.setStatus(0);
        }
        productMapper.updateById(p);
    }
}
