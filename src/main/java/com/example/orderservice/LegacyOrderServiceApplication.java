package com.example.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class LegacyOrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegacyOrderServiceApplication.class, args);
    }
}
