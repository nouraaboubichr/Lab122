package com.example.product.service;
import com.example.product.model.Product;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
public class ProductStore {
  private final Map<Long, Product> records = new ConcurrentHashMap<>();
  private final AtomicLong ids = new AtomicLong(1);
  public List<Product> list() { return records.values().stream().sorted(Comparator.comparing(Product::id)).toList(); }
  public Product find(long id) { return records.get(id); }
  public Product create(Product input) {
    Product result = new Product(ids.getAndIncrement(), input.name(), input.price());
    records.put(result.id(), result);
    return result;
  }
}
