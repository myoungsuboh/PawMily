package com.petcare.userauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SVC-08 사용자 인증 서비스
 *
 * <p>책임 Aggregate: User (AGG-09), AuthToken
 *
 * <p>설계 근거: 3_architecture.md §2 Service Layer
 */
@SpringBootApplication
public class UserAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserAuthApplication.class, args);
    }
}