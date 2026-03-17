package com.zhiwei.entity;

import lombok.Data;

@Data
public class PromotionRule {
    private Long id;
    private Long promotionId;
    private String ruleKey;
    private String ruleValue;
}
