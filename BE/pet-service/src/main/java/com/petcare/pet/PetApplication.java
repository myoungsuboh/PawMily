package com.petcare.pet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-10 펫 관리 서비스
 *
 * <p>책임 Aggregate: Pet (AGG-08)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class PetApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetApplication.class, args);
    }
}