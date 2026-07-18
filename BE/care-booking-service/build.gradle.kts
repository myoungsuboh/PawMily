// SVC-04 돌봄 예약 서비스
// 책임 Aggregate: CareBooking (AGG-02), PreMeeting, RecurringCareBooking (AGG-03)
// 3_architecture.md §2 기준 — Tech Stack: Spring Boot
//
// 공통 의존성(Web/Validation/Actuator/MyBatis/PostgreSQL/Redis/Lombok)은
// 루트 build.gradle.kts 의 subprojects 블록에 정의되어 있다.

dependencies {
    // 공통 응답 포맷 / 전역 예외 처리 / JWT 검증 필터 / CORS / 타입 핸들러
    implementation(project(":common"))
}


tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("care-booking-service.jar")
}