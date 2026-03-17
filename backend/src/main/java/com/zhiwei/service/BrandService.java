package com.zhiwei.service;

import com.zhiwei.entity.Brand;
import com.zhiwei.mapper.BrandMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {

    private final BrandMapper brandMapper;

    public BrandService(BrandMapper brandMapper) {
        this.brandMapper = brandMapper;
    }

    public List<Brand> list() {
        return brandMapper.selectAll();
    }

    public Brand create(Brand brand) {
        if (brand.getSort() == null) brand.setSort(0);
        brandMapper.insert(brand);
        return brand;
    }

    public void update(Brand brand) {
        brandMapper.updateById(brand);
    }

    public void delete(Long id) {
        brandMapper.deleteById(id);
    }
}
