package com.zhiwei.service;

import com.zhiwei.entity.*;
import com.zhiwei.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderLogMapper orderLogMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final LogisticsMapper logisticsMapper;
    private final PromotionService promotionService;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, OrderLogMapper orderLogMapper,
                        CartItemMapper cartItemMapper, ProductMapper productMapper, LogisticsMapper logisticsMapper,
                        PromotionService promotionService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderLogMapper = orderLogMapper;
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.logisticsMapper = logisticsMapper;
        this.promotionService = promotionService;
    }

    @Transactional
    public Order create(Long userId, String receiverName, String receiverPhone, String receiverAddress, String remark) {
        List<CartItem> items = cartItemMapper.selectByUserId(userId);
        if (items == null || items.isEmpty()) throw new RuntimeException("购物车为空");
        BigDecimal totalAmount = BigDecimal.ZERO;
        Long merchantId = null;
        for (CartItem ci : items) {
            Product p = productMapper.selectById(ci.getProductId());
            if (p == null || p.getStock() < ci.getQuantity()) throw new RuntimeException("库存不足: " + (p != null ? p.getName() : ""));
            totalAmount = totalAmount.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
            if (merchantId == null) merchantId = p.getMerchantId();
        }
        BigDecimal discount = promotionService.calcDiscount(merchantId, totalAmount);
        BigDecimal payAmount = totalAmount.subtract(discount).max(BigDecimal.ZERO);
        String orderNo = "ZW" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setDiscountAmount(discount);
        order.setStatus("PENDING_PAY");
        order.setPayStatus(0);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setRemark(remark);
        orderMapper.insert(order);

        for (CartItem ci : items) {
            Product p = productMapper.selectById(ci.getProductId());
            int updated = productMapper.decreaseStock(p.getId(), ci.getQuantity());
            if (updated == 0) throw new RuntimeException("库存不足: " + p.getName());
            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setProductImage(p.getMainImage());
            oi.setPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setTotal(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
            orderItemMapper.insert(oi);
        }
        cartItemMapper.deleteByUserId(userId);
        orderLogMapper.insert(order.getId(), "PENDING_PAY", "创建订单", null);
        return order;
    }

    public List<Order> myOrders(Long userId, int page, int size) {
        int offset = (page - 1) * size;
        return orderMapper.selectByUserId(userId, offset, size);
    }

    public List<Order> merchantOrders(Long merchantId, int page, int size) {
        int offset = (page - 1) * size;
        return orderMapper.selectByMerchantId(merchantId, offset, size);
    }

    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    public List<OrderItem> getItems(Long orderId) {
        return orderItemMapper.selectByOrderId(orderId);
    }

    public void ship(Long orderId, Long merchantId, String company, String trackingNo, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getMerchantId().equals(merchantId)) throw new RuntimeException("无权限");
        if (!"PAID".equals(o.getStatus()) && !"PENDING_SHIP".equals(o.getStatus())) throw new RuntimeException("订单状态不允许发货");
        orderMapper.updateStatus(orderId, "SHIPPED", null, null, null, null);
        orderLogMapper.insert(orderId, "SHIPPED", "已发货", operatorName);
        Logistics log = new Logistics();
        log.setOrderId(orderId);
        log.setCompany(company);
        log.setTrackingNo(trackingNo);
        log.setStatus("SHIPPED");
        logisticsMapper.insert(log);
    }

    public List<OrderLog> getLogs(Long orderId) {
        return orderLogMapper.selectByOrderId(orderId);
    }

    public Logistics getLogistics(Long orderId) {
        return logisticsMapper.selectByOrderId(orderId);
    }

    public void updateAddress(Long orderId, String receiverName, String receiverPhone, String receiverAddress, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw new RuntimeException("订单不存在");
        orderMapper.updateAddress(orderId, receiverName, receiverPhone, receiverAddress);
        orderLogMapper.insert(orderId, o.getStatus(), "修改收货地址", operatorName);
    }

    public void updateStatus(Long orderId, String status, Integer payStatus, LocalDateTime payTime, String payChannel, String payTradeNo, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw new RuntimeException("订单不存在");
        orderMapper.updateStatus(orderId, status, payStatus, payTime, payChannel, payTradeNo);
        orderLogMapper.insert(orderId, status, "状态变更为：" + status, operatorName);
    }

    public void updateLogistics(Long orderId, String company, String trackingNo, String status, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw new RuntimeException("订单不存在");
        Logistics log = logisticsMapper.selectByOrderId(orderId);
        if (log == null) {
            throw new RuntimeException("请先发货再更新物流信息");
        }
        log.setCompany(company);
        log.setTrackingNo(trackingNo);
        log.setStatus(status != null ? status : "SHIPPED");
        logisticsMapper.update(log);
        orderLogMapper.insert(orderId, o.getStatus(), "更新物流信息", operatorName);
    }

    public void refund(Long orderId, java.math.BigDecimal refundAmount, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw new RuntimeException("订单不存在");
        if (refundAmount == null || refundAmount.compareTo(java.math.BigDecimal.ZERO) <= 0)
            throw new RuntimeException("退款金额必须大于0");
        if (refundAmount.compareTo(o.getPayAmount()) > 0) throw new RuntimeException("退款金额不能大于实付金额");
        orderMapper.updateRefund(orderId, refundAmount);
        orderLogMapper.insert(orderId, o.getStatus(), "退款 ¥" + refundAmount, operatorName);
    }

    public void markPaid(Long orderId, String operatorName) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw new RuntimeException("订单不存在");
        if (!"PENDING_PAY".equals(o.getStatus())) throw new RuntimeException("当前状态不可标记支付");
        orderMapper.updateStatus(orderId, "PAID", 1, LocalDateTime.now(), "manual", "manual");
        orderLogMapper.insert(orderId, "PAID", "标记已支付", operatorName);
    }

    public java.util.List<Order> adminOrderList(String keyword, String status, int page, int size) {
        int offset = (page - 1) * size;
        return orderMapper.selectAll(keyword, status, offset, size);
    }

    public long adminOrderCount(String keyword, String status) {
        return orderMapper.countAllWithFilter(keyword, status);
    }

    public void rating(Long orderId, Long userId, int rating) {
        if (rating < 1 || rating > 5) throw new RuntimeException("评分必须在1-5之间");
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw new RuntimeException("订单不存在或无权限");
        if (!"SHIPPED".equals(o.getStatus()) && !"COMPLETED".equals(o.getStatus())) {
            throw new RuntimeException("仅已发货或已完成的订单可评价");
        }
        if (o.getRating() != null) {
            throw new RuntimeException("已评价，不能重复评分");
        }
        orderMapper.updateRating(orderId, userId, rating);
        orderLogMapper.insert(orderId, o.getStatus(), "买家评分 " + rating + " 星", null);
    }
}
