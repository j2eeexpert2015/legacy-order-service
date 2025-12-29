package com.example.orderservice.controller;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
        Order created = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderService.getOrder(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/customer/{email}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable String email) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(email));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        try {
            Order updated = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (orderService.getOrder(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/process")
    public CompletableFuture<ResponseEntity<String>> processOrderAsync(@PathVariable Long id) {
        return orderService.getOrder(id)
                .map(order -> orderService.processOrderAsync(order)
                        .thenApply(ResponseEntity::ok))
                .orElse(CompletableFuture.completedFuture(ResponseEntity.notFound().build()));
    }

    @GetMapping("/status-message/{status}")
    public ResponseEntity<String> getStatusMessage(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getStatusMessage(status));
    }

    @GetMapping("/customer/{email}/first")
    public ResponseEntity<Order> getFirstOrder(@PathVariable String email) {
        List<Order> orders = orderService.getOrdersByCustomer(email);
        Order first = orderService.getFirstOrder(orders);
        return first != null ? ResponseEntity.ok(first) : ResponseEntity.notFound().build();
    }

    @GetMapping("/customer/{email}/last")
    public ResponseEntity<Order> getLastOrder(@PathVariable String email) {
        List<Order> orders = orderService.getOrdersByCustomer(email);
        Order last = orderService.getLastOrder(orders);
        return last != null ? ResponseEntity.ok(last) : ResponseEntity.notFound().build();
    }
}
