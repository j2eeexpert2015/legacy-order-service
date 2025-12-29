package com.example.orderservice.service;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ExecutorService orderProcessingExecutor;

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = Order.builder()
                .id(1L)
                .customerName("Test")
                .customerEmail("test@example.com")
                .productName("Product")
                .quantity(2)
                .price(new BigDecimal("50.00"))
                .status(OrderStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("Should process Order using instanceof pattern")
    void shouldProcessOrder() {
        String result = orderService.processOrderData(testOrder);
        assertThat(result).contains("Processing order: 1");
    }

    @Test
    @DisplayName("Should process String using instanceof pattern")
    void shouldProcessString() {
        String result = orderService.processOrderData("ORD-123");
        assertThat(result).contains("Looking up order: ORD-123");
    }

    @Test
    @DisplayName("Should return status message using switch")
    void shouldReturnStatusMessage() {
        assertThat(orderService.getStatusMessage(OrderStatus.PENDING)).contains("pending");
        assertThat(orderService.getStatusMessage(OrderStatus.SHIPPED)).contains("shipped");
    }

    @Test
    @DisplayName("Should get first order from list")
    void shouldGetFirstOrder() {
        Order first = Order.builder().id(1L).build();
        Order second = Order.builder().id(2L).build();
        List<Order> orders = Arrays.asList(first, second);

        Order result = orderService.getFirstOrder(orders);
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should get last order from list")
    void shouldGetLastOrder() {
        Order first = Order.builder().id(1L).build();
        Order second = Order.builder().id(2L).build();
        List<Order> orders = Arrays.asList(first, second);

        Order result = orderService.getLastOrder(orders);
        assertThat(result.getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should return null for empty list")
    void shouldReturnNullForEmptyList() {
        assertThat(orderService.getFirstOrder(Collections.emptyList())).isNull();
        assertThat(orderService.getLastOrder(Collections.emptyList())).isNull();
    }

    @Test
    @DisplayName("Should calculate VIP discount")
    void shouldCalculateVipDiscount() {
        BigDecimal discount = orderService.calculateDiscount("VIP-001", testOrder);
        BigDecimal expected = testOrder.getTotalAmount().multiply(new BigDecimal("0.20"));
        assertThat(discount).isEqualByComparingTo(expected);
    }

    @Test
    @DisplayName("Should return zero for regular customer")
    void shouldReturnZeroForRegular() {
        BigDecimal discount = orderService.calculateDiscount("REG-001", testOrder);
        assertThat(discount).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
