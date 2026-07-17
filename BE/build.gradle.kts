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

        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")

        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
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
