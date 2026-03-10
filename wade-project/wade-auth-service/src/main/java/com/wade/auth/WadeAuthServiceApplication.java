package com.wade.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WadeAuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(WadeAuthServiceApplication.class, args);
    }
}
