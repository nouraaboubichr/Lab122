package com.example.order.controller;
import com.example.order.model.Order;
import com.example.order.service.OrderStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final RestTemplate restTemplate;
    private final OrderStore store = new OrderStore();
    @Value("${USER_SERVICE_URL}") private String userServiceUrl;
    @Value("${PRODUCT_SERVICE_URL}") private String productServiceUrl;
    public OrderController(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    @GetMapping public List<Order> getAll() { return store.list(); }
    private boolean exists(String url) {
        try {
            return restTemplate.getForEntity(url, Object.class).getStatusCode().is2xxSuccessful();
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Upstream service unavailable");
        }
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody Order input) {
        try {
            return store.create(input, id -> exists(userServiceUrl + "/api/users/" + id),
                id -> exists(productServiceUrl + "/api/products/" + id));
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
