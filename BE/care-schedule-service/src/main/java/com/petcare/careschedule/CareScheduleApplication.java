package com.petcare.careschedule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-05 돌봄 일정 서비스
 *
 * <p>책임 Aggregate: CareSchedule (AGG-04)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class CareScheduleApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareScheduleApplication.class, args);
    }
}