package com.example.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;

/**
 * Thread Pool Configuration
 * 
 * MIGRATION TO JAVA 21: Replace with Virtual Threads
 * 
 * Replace: new ThreadPoolExecutor(...) or Executors.newFixedThreadPool(n)
 * With:    Executors.newVirtualThreadPerTaskExecutor()
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {

    @Bean
    public ExecutorService orderProcessingExecutor() {
        return new ThreadPoolExecutor(
            10,
            50,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(100),
            r -> {
                Thread t = new Thread(r);
                t.setName("order-processor-" + t.getId());
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean
    public ExecutorService paymentExecutor() {
        return Executors.newFixedThreadPool(20, r -> {
            Thread t = new Thread(r);
            t.setName("payment-processor-" + t.getId());
            t.setDaemon(true);
            return t;
        });
    }
}
