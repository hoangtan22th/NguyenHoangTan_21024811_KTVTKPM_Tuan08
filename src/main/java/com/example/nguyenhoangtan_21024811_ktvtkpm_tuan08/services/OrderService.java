package com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.services;

import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models.CartItem;
import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models.Order;
import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models.OrderItem;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String CART_PREFIX = "cart:";
    private static final String STOCK_PREFIX = "stock:";
    private static final String ORDER_PREFIX = "order:";

    public Order checkout(String userId) {
        String cartKey = CART_PREFIX + userId;
        
        // 1. Lấy giỏ hàng từ Redis
        List<Object> rawCart = redisTemplate.opsForList().range(cartKey, 0, -1);
        if (rawCart == null || rawCart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        List<CartItem> cartItems = rawCart.stream()
                .map(obj -> objectMapper.convertValue(obj, CartItem.class))
                .collect(Collectors.toList());

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0;

        // 2. Kiểm tra và giảm tồn kho (Real-time on Data Grid)
        // Note: Trong thực tế nên dùng Lua script để đảm bảo tính nguyên tử cho toàn bộ transaction
        for (CartItem item : cartItems) {
            String stockKey = STOCK_PREFIX + item.getProductId();
            
            // Atomic decrement
            Long remainingStock = redisTemplate.opsForValue().decrement(stockKey, item.getQuantity());
            
            if (remainingStock == null || remainingStock < 0) {
                // Revert stock if failed
                redisTemplate.opsForValue().increment(stockKey, item.getQuantity());
                
                // Rollback previously decremented items in this transaction
                for (OrderItem rolledBackItem : orderItems) {
                    redisTemplate.opsForValue().increment(STOCK_PREFIX + rolledBackItem.getProductId(), rolledBackItem.getQuantity());
                }
                
                throw new RuntimeException("Sản phẩm " + item.getProductName() + " đã hết hàng!");
            }

            orderItems.add(new OrderItem(item.getProductId(), item.getProductName(), item.getQuantity(), item.getPrice()));
            totalAmount += item.getPrice() * item.getQuantity();
        }

        // 3. Tạo đơn hàng
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUserId(userId);
        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);
        order.setCreatedAt(LocalDateTime.now());

        // 4. Lưu đơn hàng vào Redis (Data Grid)
        redisTemplate.opsForValue().set(ORDER_PREFIX + order.getId(), order);

        // 5. Xóa giỏ hàng sau khi checkout thành công
        redisTemplate.delete(cartKey);

        return order;
    }
}
