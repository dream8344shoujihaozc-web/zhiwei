package com.zhiwei.mapper;

import com.zhiwei.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CartItemMapper {

    List<CartItem> selectByUserId(@Param("userId") Long userId);

    CartItem selectByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    int insert(CartItem item);

    int updateQuantity(@Param("id") Long id, @Param("quantity") int quantity);

    int deleteById(Long id);

    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int deleteByUserId(Long userId);
}
