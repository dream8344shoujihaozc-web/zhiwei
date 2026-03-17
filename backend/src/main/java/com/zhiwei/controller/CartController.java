package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.CartItem;
import com.zhiwei.service.CartService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<List<CartItem>> list(HttpServletRequest req) {
        return Result.ok(cartService.list(userId(req)));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long productId = body.get("productId") instanceof Number ? ((Number) body.get("productId")).longValue() : Long.parseLong(String.valueOf(body.get("productId")));
        int quantity = body.get("quantity") != null ? ((Number) body.get("quantity")).intValue() : 1;
        cartService.add(userId(req), productId, quantity);
        return Result.ok(null);
    }

    @PostMapping("/remove")
    public Result<Void> remove(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        cartService.remove(userId(req), body.get("id"));
        return Result.ok(null);
    }

    @PostMapping("/updateQuantity")
    public Result<Void> updateQuantity(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long id = body.get("id") instanceof Number ? ((Number) body.get("id")).longValue() : Long.parseLong(String.valueOf(body.get("id")));
        int quantity = body.get("quantity") != null ? ((Number) body.get("quantity")).intValue() : 1;
        cartService.updateQuantity(userId(req), id, quantity);
        return Result.ok(null);
    }
}
