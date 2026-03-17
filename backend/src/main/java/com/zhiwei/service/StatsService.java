package com.zhiwei.service;

import com.zhiwei.mapper.OrderMapper;
import com.zhiwei.mapper.ProductMapper;
import com.zhiwei.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public StatsService(UserMapper userMapper, ProductMapper productMapper, OrderMapper orderMapper) {
        this.userMapper = userMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
    }

    public Map<String, Object> overview() {
        Map<String, Object> map = new HashMap<>();
        map.put("totalUsers", userMapper.countList(null, null));
        map.put("totalProducts", productMapper.countList(null, null, null, 1, 1, null));
        map.put("totalOrders", orderMapper.countAll());
        BigDecimal sales = orderMapper.sumPayAmount();
        map.put("totalSales", sales != null ? sales : BigDecimal.ZERO);
        return map;
    }

    /** 近 N 天每日订单数、销售额趋势，补全无数据日期为 0 */
    public List<Map<String, Object>> trend(int days) {
        List<Map<String, Object>> raw = orderMapper.selectTrendByDays(days);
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
