package com.zhiwei.mapper;

import com.zhiwei.entity.Promotion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PromotionMapper {

    int insert(Promotion p);

    List<Promotion> selectActive(@Param("merchantId") Long merchantId, @Param("at") LocalDateTime at);

    List<Promotion> selectByMerchant(Long merchantId);
}
