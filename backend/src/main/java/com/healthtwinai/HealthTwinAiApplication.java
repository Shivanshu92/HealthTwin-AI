package com.healthtwinai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class HealthTwinAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthTwinAiApplication.class, args);
    }
}
