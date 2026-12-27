package com.example.product.controller;
import com.example.product.model.Product;
import com.example.product.service.ProductStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductStore store = new ProductStore();
  @GetMapping public List<Product> getAll() { return store.list(); }
  @GetMapping("/{id}") public Product getById(@PathVariable long id) {
    Product record = store.find(id);
    if (record == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    return record;
  }
  @PostMapping @ResponseStatus(HttpStatus.CREATED)
  public Product create(@RequestBody Product input) { return store.create(input); }
}
