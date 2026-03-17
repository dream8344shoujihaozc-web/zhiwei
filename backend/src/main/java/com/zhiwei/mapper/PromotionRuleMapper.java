package com.zhiwei.mapper;

import com.zhiwei.entity.PromotionRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PromotionRuleMapper {
    int insert(@Param("promotionId") Long promotionId, @Param("ruleKey") String ruleKey, @Param("ruleValue") String ruleValue);
    List<PromotionRule> selectByPromotionId(Long promotionId);
    int deleteByPromotionId(Long promotionId);
}
