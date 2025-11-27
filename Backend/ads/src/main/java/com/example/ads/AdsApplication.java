package com.example.ads;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class AdsApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdsApplication.class, args);
    }
}
