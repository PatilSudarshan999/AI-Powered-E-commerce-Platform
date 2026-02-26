package com.example.Ecom_AI.model.dto;

// this is DTO data transfer object which just transfer the data from controller to service and service to client
public record OrderItemRequest (
    int productId,
    int quantity
) {}
