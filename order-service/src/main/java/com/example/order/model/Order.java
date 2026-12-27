package com.example.order.model;
import java.time.LocalDateTime;
public record Order(Long id, Long userId, Long productId, LocalDateTime createdAt) {}
