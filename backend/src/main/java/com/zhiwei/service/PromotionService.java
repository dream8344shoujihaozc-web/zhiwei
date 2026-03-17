package com.zhiwei.service;

import com.zhiwei.entity.Promotion;
import com.zhiwei.mapper.PromotionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PromotionService {

    private final PromotionMapper promotionMapper;

    public PromotionService(PromotionMapper promotionMapper) {
        this.promotionMapper = promotionMapper;
    }

    public List<Promotion> listByMerchant(Long merchantId) {
        return promotionMapper.selectByMerchant(merchantId);
    }

    public Promotion create(Promotion p) {
        if (p.getStatus() == null) p.setStatus(1);
        promotionMapper.insert(p);
        return p;
    }

    /**
     * 计算优惠金额（简化：仅做预留，可后续根据 promotion_rule 表实现满减等）
     */
    public BigDecimal calcDiscount(Long merchantId, BigDecimal totalAmount) {
        List<Promotion> list = promotionMapper.selectActive(merchantId, LocalDateTime.now());
        if (list == null || list.isEmpty()) return BigDecimal.ZERO;
        for (Promotion pm : list) {
            if ("FULL_REDUCE".equals(pm.getType())) {
                // 预留：从 promotion_rule 读取满多少减多少
            }
        }
        return BigDecimal.ZERO;
    }
}
