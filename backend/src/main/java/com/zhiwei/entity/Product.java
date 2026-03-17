package com.zhiwei.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Product {
    private Long id;
    private Long merchantId;
    private Long categoryId;
    private Long brandId;
    private String name;
    private String subtitle;
    private String mainImage;
    private String images;
    private String detail;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private Integer auditStatus;
    private String auditRemark;
    private Integer sort;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** 分类名称，详情查询时填充，非表字段 */
    private String categoryName;
    /** 品牌名称，列表展示用，非表字段 */
    private String brandName;
    /** 商家名称，后台审核时展示，非表字段 */
    private String merchantName;
    /** DIY 配件类型 id 列表，商家列表/编辑时填充，非表字段 */
    private List<Long> diyTemplateIds;
}
