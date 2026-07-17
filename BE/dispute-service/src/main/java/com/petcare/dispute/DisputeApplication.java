package com.petcare.dispute;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-07 분쟁 관리 서비스
 *
 * <p>책임 Aggregate: Dispute (AGG-07)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class DisputeApplication {

    public static void main(String[] args) {
        SpringApplication.run(DisputeApplication.class, args);
    }
}