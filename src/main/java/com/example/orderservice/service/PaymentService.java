package com.example.orderservice.service;

import com.example.orderservice.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    public boolean processPayment(Order order) {
        logger.info("Processing payment for order: {}", order.getId());
        
        try {
            // Simulate payment processing delay - ideal for Virtual Threads
            Thread.sleep(500);
            
            BigDecimal amount = order.getTotalAmount();
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return false;
            }
            
            // Simulate 90% success rate
            boolean success = Math.random() > 0.1;
            logger.info("Payment {} for order: {}", success ? "successful" : "failed", order.getId());
            return success;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Payment interrupted for order: {}", order.getId());
            return false;
        }
    }

    public boolean processRefund(Order order) {
        logger.info("Processing refund for order: {}", order.getId());
        try {
            Thread.sleep(300);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
