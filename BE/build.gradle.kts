// 펫돌봄 백엔드 — 루트 빌드 (9개 서비스 공통 설정)
//
// 적용 skills:
//   skills/backEnd/MVC-architecture-layering.md — 레이어 분리 (controller/service/repository)
//   skills/core/dependency-dependency-management.md — 규칙 3 (버전 핀), 규칙 2 (최소 의존)
//
// Tech Stack 근거: 3_architecture.md §2 — 모든 Backend/Worker 서비스 = Spring Boot

plugins {
    java
    id("org.springframework.boot") version "3.5.3" apply false
}

val springBootVersion: String by project
val javaVersion: String by project
val mybatisVersion: String by project

allprojects {
    group = "com.petcare"
    version = "0.1.0"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(javaVersion.toInt())
        }
    }

    dependencies {
        // Spring Boot BOM — 하위 의존성 버전을 일괄 고정 (dependency-management 규칙 3: 재현성)
        // platform() 은 선언한 configuration 에만 적용되므로, 버전 없이 의존성을 쓰는
        // 모든 configuration 에 각각 적용해야 한다 (특히 lombok 이 있는 compileOnly/annotationProcessor).
        val bom = platform("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
        "implementation"(bom)
        "compileOnly"(bom)
        "annotationProcessor"(bom)
        "runtimeOnly"(bom)
        "testImplementation"(bom)
        "testCompileOnly"(bom)
        "testAnnotationProcessor"(bom)
        "testRuntimeOnly"(bom)

        // 모든 서비스 공통 (3_architecture.md §2 배포/연결 기준)
        "implementation"("org.springframework.boot:spring-boot-starter-web")           // HTTPS/REST 수신
        "implementation"("org.springframework.boot:spring-boot-starter-validation")    // skills/backEnd/validation-validation-bean.md
        "implementation"("org.springframework.boot:spring-boot-starter-actuator")      // 헬스체크 (3_architecture 구현 체크리스트)

        // 데이터 영속화 — 주 데이터베이스 DB-01 (JDBC/TCP). 9개 서비스 전부 연결됨 (§4 Connection Map).
        // MyBatis: skills/backEnd/RestController-spring-boot-rest.md 규칙 4
        //   "DB 접근은 MyBatis Mapper XML로 분리하고 동적 쿼리를 사용한다"
        "implementation"("org.mybatis.spring.boot:mybatis-spring-boot-starter:$mybatisVersion")
        "runtimeOnly"("org.postgresql:postgresql")

        // 캐시 및 실시간 데이터 저장소 DB-02 (RESP/TCP). 9개 서비스 전부 연결됨 (§4).
        "implementation"("org.springframework.boot:spring-boot-starter-data-redis")

        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")

        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testImplementation"("org.mybatis.spring.boot:mybatis-spring-boot-starter-test:$mybatisVersion")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        // 린트: 컴파일 경고를 표면화 (Verify 1 "빌드 및 린트 검사")
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-processing", "-parameters"))
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        testLogging {
            events("passed", "skipped", "failed")
        }
    }
}
