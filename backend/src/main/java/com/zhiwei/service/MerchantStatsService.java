package com.zhiwei.service;

import com.zhiwei.mapper.OrderMapper;
import com.zhiwei.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MerchantStatsService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    public MerchantStatsService(OrderMapper orderMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
    }

    public Map<String, Object> overview(Long merchantId) {
        Map<String, Object> map = new HashMap<>();
        map.put("totalOrders", orderMapper.countByMerchantId(merchantId));
        BigDecimal sales = orderMapper.sumPayAmountByMerchantId(merchantId);
        map.put("totalSales", sales != null ? sales : BigDecimal.ZERO);
        map.put("totalProducts", productMapper.countList(null, null, null, null, null, merchantId));
        return map;
    }

    public List<Map<String, Object>> trend(Long merchantId, int days) {
        List<Map<String, Object>> raw = orderMapper.selectTrendByDaysByMerchantId(merchantId, days);
        Map<String, Map<String, Object>> byDate = raw == null ? new HashMap<>() : raw.stream()
                .collect(Collectors.toMap(m -> String.valueOf(m.get("dateStr")), m -> m, (a, b) -> a));
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (int i = days - 1; i >= 0; i--) {
            String dateStr = LocalDate.now().minusDays(i).format(fmt);
            Map<String, Object> row = byDate.get(dateStr);
            if (row == null) {
                row = new HashMap<>();
                row.put("dateStr", dateStr);
                row.put("orderCount", 0L);
                row.put("sales", BigDecimal.ZERO);
            }
            result.add(row);
        }
        return result;
    }
}
