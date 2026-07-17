package com.petcare.careprogress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-06 돌봄 진행 서비스
 *
 * <p>책임 Aggregate: DailyLog (AGG-05), WalkRecord (AGG-06)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class CareProgressApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareProgressApplication.class, args);
    }
}