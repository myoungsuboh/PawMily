// SVC-08 사용자 인증 서비스
// 책임 Aggregate: User (AGG-09), AuthToken
// 3_architecture.md §2 기준 — Tech Stack: Spring Boot
//
// 공통 의존성(Web/Validation/Actuator/MyBatis/PostgreSQL/Redis/Lombok)은
// 루트 build.gradle.kts 의 subprojects 블록에 정의되어 있다.

// 버전은 gradle.properties 에 핀 (skills/core/dependency-dependency-management.md 규칙 3)
val jjwtVersion: String by project
val googleApiClientVersion: String by project

dependencies {
    // 공통 응답 포맷 / 전역 예외 처리
    implementation(project(":common"))

    // 인증/인가 — skills/security/spring-security-security-backend.md 규칙 1
    //   "인증은 JWT 토큰 기반으로 하고 JwtAuthenticationFilter 에서 토큰을 검증한다"
    implementation("org.springframework.boot:spring-boot-starter-security")

    // JWT 발급/검증 — skills/security/jwt-jwt-refresh-rotation.md
    implementation("io.jsonwebtoken:jjwt-api:$jjwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:$jjwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jjwtVersion")

    // Google ID token 검증 — 3_architecture.md SVC-08 External Dependencies: Google OAuth
    // (Kakao 는 별도 SDK 없이 REST API 호출 — spring-web 의 RestClient 사용)
    implementation("com.google.api-client:google-api-client:$googleApiClientVersion")

    testImplementation("org.springframework.security:spring-security-test")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("user-auth-service.jar")
}