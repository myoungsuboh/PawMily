// SVC-04 돌봄 예약 서비스
// 책임 Aggregate: CareBooking (AGG-02), PreMeeting, RecurringCareBooking (AGG-03)
// 3_architecture.md §2 기준 — Tech Stack: Spring Boot

dependencies {
    // 데이터 영속화 — 주 데이터베이스 (DB-01, JDBC/TCP)
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("org.postgresql:postgresql")

    // 캐시 및 실시간 데이터 저장소 (DB-02, RESP/TCP)
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("care-booking-service.jar")
}