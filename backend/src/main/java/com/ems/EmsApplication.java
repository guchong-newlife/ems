package com.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Enterprise Employee Management System - Application Entry Point
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
public class EmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmsApplication.class, args);
        System.out.println("========================================");
        System.out.println("  EMS Backend Started Successfully!");
        System.out.println("  API Docs: http://localhost:8080/doc.html");
        System.out.println("  Swagger:  http://localhost:8080/swagger-ui.html");
        System.out.println("========================================");
    }
}
