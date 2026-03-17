package com.zhiwei.service;

import com.zhiwei.entity.CartItem;
import com.zhiwei.entity.Product;
import com.zhiwei.mapper.CartItemMapper;
import com.zhiwei.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public CartService(CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    public List<CartItem> list(Long userId) {
        List<CartItem> items = cartItemMapper.selectByUserId(userId);
        for (CartItem item : items) {
            int stock = item.getStock() != null ? item.getStock() : 0;
            if (stock >= 1 && item.getQuantity() != null && item.getQuantity() > stock) {
                cartItemMapper.updateQuantity(item.getId(), stock);
                item.setQuantity(stock);
            }
        }
        return items;
    }

    @Transactional
    public void add(Long userId, Long productId, int quantity) {
        Product p = productMapper.selectById(productId);
        if (p == null || (p.getStatus() != null && p.getStatus() != 1)) throw new RuntimeException("商品不可用");
        int stock = p.getStock() != null ? p.getStock() : 0;
        if (stock <= 0) throw new RuntimeException("商品暂无库存");
        CartItem exist = cartItemMapper.selectByUserAndProduct(userId, productId);
        int newQty = exist != null ? exist.getQuantity() + quantity : quantity;
        if (newQty > stock) newQty = stock;
        if (exist != null) {
            cartItemMapper.updateQuantity(exist.getId(), newQty);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(newQty);
            cartItemMapper.insert(item);
        }
    }

    public void remove(Long userId, Long id) {
        if (cartItemMapper.deleteByIdAndUser(id, userId) == 0) throw new RuntimeException("无权限或不存在");
    }

    @Transactional
    public void updateQuantity(Long userId, Long cartItemId, int quantity) {
        if (quantity < 1) throw new RuntimeException("数量至少为 1");
        List<CartItem> list = cartItemMapper.selectByUserId(userId);
        CartItem item = list.stream().filter(i -> i.getId().equals(cartItemId)).findFirst().orElse(null);
        if (item == null) throw new RuntimeException("购物车项不存在");
        Product p = productMapper.selectById(item.getProductId());
        if (p == null || (p.getStatus() != null && p.getStatus() != 1)) throw new RuntimeException("商品已下架");
        int stock = p.getStock() != null ? p.getStock() : 0;
        if (stock <= 0) throw new RuntimeException("商品暂无库存");
        if (quantity > stock) quantity = stock;
        cartItemMapper.updateQuantity(cartItemId, quantity);
    }

    public void clearByUserId(Long userId) {
        cartItemMapper.deleteByUserId(userId);
    }
}
