package com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.controllers;

import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models.CartItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class MockController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 1. Khởi tạo tồn kho cho demo
    @PostMapping("/init-stock")
    public String initStock(@RequestParam String productId, @RequestParam int amount) {
        redisTemplate.opsForValue().set("stock:" + productId, amount);
        return "Initialized stock for " + productId + ": " + amount;
    }

    // 2. Thêm vào giỏ hàng (Giả lập PU2)
    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam String userId, @RequestParam String productId, 
                            @RequestParam String name, @RequestParam double price, @RequestParam int quantity) {
        CartItem item = new CartItem(productId, name, quantity, price);
        redisTemplate.opsForList().rightPush("cart:" + userId, item);
        return "Added to cart for user " + userId;
    }

    // 3. Xem tồn kho hiện tại
    @GetMapping("/view-stock/{productId}")
    public Map<String, Object> viewStock(@PathVariable String productId) {
        Object stock = redisTemplate.opsForValue().get("stock:" + productId);
        Map<String, Object> res = new HashMap<>();
        res.put("productId", productId);
        res.put("stock", stock);
        return res;
    }
}
