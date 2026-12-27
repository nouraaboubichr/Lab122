package com.example.order.service;
import com.example.order.model.Order;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongPredicate;
import java.time.LocalDateTime;
public class OrderStore {
    private final Map<Long,Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong(1);
    public List<Order> list() { return orders.values().stream().sorted(Comparator.comparing(Order::id)).toList(); }
    public Order create(Order input, LongPredicate userExists, LongPredicate productExists) {
        if (input.userId() == null || input.productId() == null)
            throw new IllegalArgumentException("userId and productId are required");
        if (!userExists.test(input.userId())) throw new NoSuchElementException("User not found");
        if (!productExists.test(input.productId())) throw new NoSuchElementException("Product not found");
        Order order = new Order(ids.getAndIncrement(), input.userId(), input.productId(), LocalDateTime.now());
        orders.put(order.id(), order);
        return order;
    }
}
