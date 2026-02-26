package com.example.Ecom_AI.model.dto;

import java.math.BigDecimal;

public record OrderItemResponse (
    String productName,
    int quantity,
    BigDecimal totalPrice
) {}
