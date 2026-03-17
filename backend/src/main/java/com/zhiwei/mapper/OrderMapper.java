package com.zhiwei.mapper;

import com.zhiwei.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderMapper {

    int insert(Order order);

    Order selectById(Long id);

    Order selectByOrderNo(String orderNo);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("payStatus") Integer payStatus, @Param("payTime") java.time.LocalDateTime payTime, @Param("payChannel") String payChannel, @Param("payTradeNo") String payTradeNo);

    List<Order> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    List<Order> selectByMerchantId(@Param("merchantId") Long merchantId, @Param("offset") int offset, @Param("limit") int limit);

    long countByMerchantId(@Param("merchantId") Long merchantId);

    java.math.BigDecimal sumPayAmountByMerchantId(@Param("merchantId") Long merchantId);

    long countAll();

    java.math.BigDecimal sumPayAmount();

    List<java.util.Map<String, Object>> selectTrendByDays(@Param("days") int days);

    List<java.util.Map<String, Object>> selectTrendByDaysByMerchantId(@Param("merchantId") Long merchantId, @Param("days") int days);

    int updateAddress(@Param("id") Long id, @Param("receiverName") String receiverName, @Param("receiverPhone") String receiverPhone, @Param("receiverAddress") String receiverAddress);

    int updateRefund(@Param("id") Long id, @Param("refundAmount") java.math.BigDecimal refundAmount);

    List<Order> selectAll(@Param("keyword") String keyword, @Param("status") String status, @Param("offset") int offset, @Param("limit") int limit);

    long countAllWithFilter(@Param("keyword") String keyword, @Param("status") String status);

    int updateRating(@Param("id") Long id, @Param("userId") Long userId, @Param("rating") Integer rating);
}
