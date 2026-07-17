# 펫돌봄 (Pet Care)

펫 보호자와 검증된 펫시터를 연결하는 돌봄 예약·진행·정산 플랫폼.

이 저장소는 `00-ORCHESTRATOR.md` 의 단계별 계획에 따라 구현됩니다.
설계 명세는 [`1_spack.md`](1_spack.md)(API/엔티티/정책), [`2_ddd.md`](2_ddd.md)(도메인 모델),
[`3_architecture.md`](3_architecture.md)(서비스/DB/기술스택)에 있습니다.

## 구성

| 구성요소 | 기술 | 위치 |
|---|---|---|
| 모바일 웹 프론트엔드 (SVC-02) | Vue 3 + Vuetify + Pinia | [`FE/web`](FE/web) |
| 모바일 앱 (SVC-01) | — 미구현 | [`FE/app/README.md`](FE/app/README.md) 참조 |
| 백엔드 서비스 9종 | Spring Boot 3.5.3 / Java 21 | [`BE/`](BE) |
| 주 데이터베이스 (DB-01) | PostgreSQL 16 (+PostGIS) | docker-compose |
| 캐시/실시간 저장소 (DB-02) | Redis 7.2 | docker-compose |
| 스키마 마이그레이션 | Flyway | [`BE/db-migration/migrations`](BE/db-migration/migrations) |

### 백엔드 서비스와 담당 도메인

| 디렉토리 | 서비스 | 책임 Aggregate | 로컬 포트 |
|---|---|---|---|
| `BE/user-auth-service` | 사용자 인증 (SVC-08) | User | 8081 |
| `BE/pet-service` | 펫 관리 (SVC-10) | Pet | 8082 |
| `BE/sitter-service` | 시터 관리 (SVC-09) | Sitter, Review | 8083 |
| `BE/care-booking-service` | 돌봄 예약 (SVC-04) | CareBooking, PreMeeting, RecurringCareBooking | 8084 |
| `BE/care-schedule-service` | 돌봄 일정 (SVC-05) | CareSchedule | 8085 |
| `BE/care-progress-service` | 돌봄 진행 (SVC-06) | DailyLog, WalkRecord | 8086 |
| `BE/payment-service` | 결제 정산 (SVC-03) | Payment | 8087 |
| `BE/dispute-service` | 분쟁 관리 (SVC-07) | Dispute | 8088 |
| `BE/notification-worker` | 알림 워커 (SVC-11) | Notification | 8089 |

> `3_architecture.md` 는 모든 백엔드를 8080 으로 명시하지만 이는 **컨테이너 내부 포트** 기준입니다.
> 로컬에서 9개를 동시에 띄우려면 호스트 포트가 달라야 하므로 위처럼 분리했습니다 (`.env` 로 조정 가능).

## 사전 요구사항

- **JDK 21** (Temurin 21 LTS 확인됨)
- **Docker + Docker Compose** (PostgreSQL·Redis 구동용)
- **Node.js 18.18+** (Vite 6 기준. 18.20.4 에서 동작 확인)

## 실행 방법

### 1. 환경변수 준비

```bash
cp .env.example .env
```

`.env` 를 열어 값을 채웁니다. 최소한 `POSTGRES_PASSWORD`, `REDIS_PASSWORD`, `JWT_SECRET` 은
직접 만든 랜덤 값으로 바꾸세요. **`.env` 는 절대 커밋하지 마세요** (`.gitignore` 로 제외되어 있습니다).

### 2. 데이터베이스 기동

```bash
docker compose -f docker-compose.dev.yml up -d
docker compose -f docker-compose.dev.yml ps      # 둘 다 (healthy) 확인
```

### 3. 스키마 마이그레이션 적용

```bash
docker compose -f docker-compose.dev.yml --profile migrate run --rm flyway migrate
```

> 마이그레이션은 **이 경로 한 곳에서만** 실행합니다. 9개 서비스가 DB 하나를 공유하므로
> 각 서비스는 `spring.flyway.enabled=false` 로 두었습니다 (동시 실행 충돌 방지).
> 이미 적용된 `V1__` 파일은 수정하지 말고 `V2__` 를 추가하세요 (Flyway 체크섬).

### 4. 백엔드 빌드 · 실행

```bash
cd BE
./gradlew build                          # 9개 서비스 전체 빌드
./gradlew :user-auth-service:bootRun     # 개별 서비스 실행
```

헬스체크: `http://localhost:8081/actuator/health` → `{"status":"UP"}`

### 5. 프론트엔드 실행

```bash
cd FE/web
npm install
npm run dev        # http://localhost:5173
```

기타: `npm run build` (타입체크+빌드), `npm run lint`

## ⚠️ Windows + WSL 사용 시 주의

Docker 를 **WSL2 안에서** 돌리고 Spring Boot 를 **Windows 에서** 실행하는 구성이라면,
WSL2 는 유휴 상태가 되면 스스로 종료되면서 DB 컨테이너까지 함께 내려갑니다.
그러면 Windows 쪽 애플리케이션이 `Connection to 127.0.0.1:5432 refused` 로 실패합니다.

WSL 을 깨워둔 채로 유지하세요:

```powershell
Start-Process wsl.exe -ArgumentList "-u","root","-d","Ubuntu","--","bash","-c","while true; do sleep 3600; done" -WindowStyle Hidden
```

또한 JDBC/Redis 호스트는 `localhost` 가 아니라 **`127.0.0.1`** 을 사용합니다.
Windows 에서 `localhost` 는 IPv6(`::1`)로 먼저 해석되는데 WSL2 포워딩은 IPv4 경로가 확실하기 때문입니다.
(`.env.example` 기본값이 이미 `127.0.0.1` 입니다.)

## 설계 결정 기록

코드만 봐서는 알 수 없는 선택들은 [`_workspace/decisions.md`](_workspace/decisions.md) 에 근거와 함께 기록되어 있습니다
(문서화 표준 규칙 6: 중요한 기술 결정은 ADR 로 남긴다).
명세 문서 간 충돌과 그 해소 방식은 [`_workspace/spec-conflicts.md`](_workspace/spec-conflicts.md) 에 있습니다.

## 개발 규칙

`skills/` 디렉토리의 규칙을 따릅니다. 코드를 쓰기 전에 해당 규칙을 먼저 읽으세요.
DB 컨벤션(snake_case 복수형 테이블, `id` PK, 논리 삭제, 금액은 고정소수점),
레이어 분리(Controller→Service→Repository), 시크릿 외부 주입 등이 여기서 나옵니다.
