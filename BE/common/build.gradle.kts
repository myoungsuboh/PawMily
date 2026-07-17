// 공통 라이브러리 — 9개 서비스가 공유하는 응답 포맷 / 에러 처리
//
// 이 모듈은 실행 가능한 서비스가 아니라 라이브러리다.
// 루트에서 org.springframework.boot 플러그인이 모든 subproject 에 적용되므로
// 실행 가능한 bootJar 를 끄고 일반 jar 를 켠다.

plugins {
    `java-library`
}

tasks.named("bootJar") { enabled = false }
tasks.named("jar") { enabled = true }

val mybatisVersion: String by project
val jjwtVersion: String by project

dependencies {
    // 공통 예외 처리기가 @RestControllerAdvice 를 쓰므로 web 이 필요.
    // api() 로 노출해 이 모듈을 쓰는 서비스가 별도 선언 없이 사용할 수 있게 한다.
    api("org.springframework.boot:spring-boot-starter-web")
    api("org.springframework.boot:spring-boot-starter-validation")

    // UUID TypeHandler — 모든 테이블의 PK 가 UUID 이고 MyBatis 는 UUID 핸들러를 기본 제공하지 않는다
    api("org.mybatis.spring.boot:mybatis-spring-boot-starter:$mybatisVersion")

    // 리소스 서비스 공통 JWT 검증 (skills/security/spring-security-security-backend.md 규칙 1)
    // 8개 서비스가 같은 필터·CORS 정책을 공유한다
    api("org.springframework.boot:spring-boot-starter-security")
    api("io.jsonwebtoken:jjwt-api:$jjwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:$jjwtVersion")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jjwtVersion")
}
