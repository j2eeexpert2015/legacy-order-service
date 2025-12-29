package com.example.orderservice.service;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ExecutorService orderProcessingExecutor;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository,
                        ExecutorService orderProcessingExecutor,
                        PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.orderProcessingExecutor = orderProcessingExecutor;
        this.paymentService = paymentService;
    }

    // ============================================================
    // PATTERN 1: Legacy instanceof - can use Pattern Matching (Java 16+)
    // ============================================================
    public String processOrderData(Object orderData) {
        if (orderData instanceof Order) {
            Order order = (Order) orderData;
            return "Processing order: " + order.getId();
        } else if (orderData instanceof String) {
            String orderId = (String) orderData;
            return "Looking up order: " + orderId;
        } else if (orderData instanceof Long) {
            Long id = (Long) orderData;
            return orderRepository.findById(id)
                    .map(o -> "Found order: " + o.getId())
                    .orElse("Order not found: " + id);
        }
        return "Unknown order data type";
    }

    // ============================================================
    // PATTERN 2: Legacy switch - can use Switch Expressions (Java 14+)
    // ============================================================
    public String getStatusMessage(OrderStatus status) {
        String message;
        switch (status) {
            case PENDING:
                message = "Your order is pending confirmation.";
                break;
            case CONFIRMED:
                message = "Your order has been confirmed.";
                break;
            case PROCESSING:
                message = "Your order is being processed.";
                break;
            case SHIPPED:
                message = "Your order has been shipped.";
                break;
            case DELIVERED:
                message = "Your order has been delivered.";
                break;
            case CANCELLED:
                message = "Your order has been cancelled.";
                break;
            default:
                message = "Unknown status.";
                break;
        }
        return message;
    }

    // ============================================================
    // PATTERN 3: List access - can use Sequenced Collections (Java 21)
    // ============================================================
    public Order getFirstOrder(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        return orders.get(0);  // Can use orders.getFirst() in Java 21
    }

    public Order getLastOrder(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        return orders.get(orders.size() - 1);  // Can use orders.getLast() in Java 21
    }

    // ============================================================
    // PATTERN 4: Complex conditional - can use Pattern Matching with guards
    // ============================================================
    public BigDecimal calculateDiscount(Object customer, Order order) {
        if (customer instanceof String) {
            String customerId = (String) customer;
            if (customerId.startsWith("VIP")) {
                return order.getTotalAmount().multiply(new BigDecimal("0.20"));
            } else if (customerId.startsWith("PREMIUM")) {
                return order.getTotalAmount().multiply(new BigDecimal("0.15"));
            }
        } else if (customer instanceof Long) {
            Long id = (Long) customer;
            if (id < 1000) {
                return order.getTotalAmount().multiply(new BigDecimal("0.10"));
            }
        }
        return BigDecimal.ZERO;
    }

    // ============================================================
    // CRUD Operations
    // ============================================================
    public Order createOrder(Order order) {
        order.setStatus(OrderStatus.PENDING);
        Order savedOrder = orderRepository.save(order);
        logger.info("Order created: {}", savedOrder.getId());
        return savedOrder;
    }

    public Optional<Order> getOrder(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByCustomer(String email) {
        return orderRepository.findByCustomerEmail(email);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    String.format("Cannot transition from %s to %s", order.getStatus(), newStatus));
        }
        
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
        logger.info("Order deleted: {}", id);
    }

    // Async operation - candidate for Virtual Threads
    public CompletableFuture<String> processOrderAsync(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            logger.info("Processing order asynchronously: {}", order.getId());
            try {
                Thread.sleep(1000);
                boolean success = paymentService.processPayment(order);
                if (success) {
                    order.setStatus(OrderStatus.CONFIRMED);
                    orderRepository.save(order);
                    return "Order processed: " + order.getId();
                }
                return "Payment failed for order: " + order.getId();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "Processing interrupted";
            }
        }, orderProcessingExecutor);
    }
}
