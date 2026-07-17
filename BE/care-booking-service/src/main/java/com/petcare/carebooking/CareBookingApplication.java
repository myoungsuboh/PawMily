package com.petcare.carebooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-04 돌봄 예약 서비스
 *
 * <p>책임 Aggregate: CareBooking (AGG-02), PreMeeting, RecurringCareBooking (AGG-03)
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class CareBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareBookingApplication.class, args);
    }
}