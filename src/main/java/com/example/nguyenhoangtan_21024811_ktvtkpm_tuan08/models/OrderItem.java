package com.example.nguyenhoangtan_21024811_ktvtkpm_tuan08.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem implements Serializable {
    private String productId;
    private String productName;
    private int quantity;
    private double price;
}
