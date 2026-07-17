// SVC-11 알림 워커
// 책임 Aggregate: Notification (AGG-11)
// 3_architecture.md §2 기준 — Tech Stack: Spring Boot
//
// 공통 의존성(Web/Validation/Actuator/MyBatis/PostgreSQL/Redis/Lombok)은
// 루트 build.gradle.kts 의 subprojects 블록에 정의되어 있다.

dependencies {
    // SVC-11 알림 워커 (3_architecture.md External Dependencies: Email Service, FCM)
    // 실제 발송 로직은 Phase 12 에서 구현
    implementation("org.springframework.boot:spring-boot-starter-mail")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("notification-worker.jar")
}