package com.zhiwei.mapper;

import com.zhiwei.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {

    int insert(Product product);

    Product selectById(Long id);

    int updateById(Product product);

    int deleteById(Long id);

    List<Product> selectList(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                             @Param("brandId") Long brandId, @Param("status") Integer status,
                             @Param("auditStatus") Integer auditStatus, @Param("merchantId") Long merchantId,
                             @Param("offset") int offset, @Param("limit") int limit);

    long countList(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                   @Param("brandId") Long brandId, @Param("status") Integer status,
                   @Param("auditStatus") Integer auditStatus, @Param("merchantId") Long merchantId);

    int decreaseStock(@Param("id") Long id, @Param("qty") int qty);

    List<Product> selectByDiyTemplateId(@Param("templateId") Long templateId);
}
