// SVC-11 알림 워커
// 책임 Aggregate: Notification (AGG-11)
// 3_architecture.md §2 기준 — Tech Stack: Spring Boot

dependencies {
    // 데이터 영속화 — 주 데이터베이스 (DB-01, JDBC/TCP)
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("org.postgresql:postgresql")

    // 캐시 및 실시간 데이터 저장소 (DB-02, RESP/TCP)
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    // SVC-11 알림 워커 전용 (3_architecture.md External Dependencies: Email, FCM)
    // Phase 12 에서 실제 발송 로직 구현 시 사용
    implementation("org.springframework.boot:spring-boot-starter-mail")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("notification-worker.jar")
}