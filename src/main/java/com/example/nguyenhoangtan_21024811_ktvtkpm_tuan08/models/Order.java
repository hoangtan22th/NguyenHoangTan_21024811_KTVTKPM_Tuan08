package com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order implements Serializable {
    private String id;
    private String userId;
    private List<OrderItem> items;
    private double totalAmount;
    private LocalDateTime createdAt;
}
