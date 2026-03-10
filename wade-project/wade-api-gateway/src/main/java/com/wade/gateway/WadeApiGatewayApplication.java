package com.wade.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class WadeApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(WadeApiGatewayApplication.class, args);
    }
}
