package com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.controllers;

import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models.Order;
import com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestParam String userId) {
        try {
            Order order = orderService.checkout(userId);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
