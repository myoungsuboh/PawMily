package com.petcare.sitter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-09 시터 관리 서비스
 *
 * <p>책임 Aggregate: Sitter (AGG-10), Review
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class SitterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SitterApplication.class, args);
    }
}