// 펫돌봄 백엔드 — Gradle 멀티 프로젝트
// 3_architecture.md §2 의 Backend/Worker 서비스 9개를 각각 독립 배포 단위로 구성.
// (SVC-01 모바일 앱 / SVC-02 모바일 웹은 FE/ 에 별도 존재)

rootProject.name = "petcare-backend"

// ── Backend API 서비스 (3_architecture.md §2) ──
include("user-auth-service")      // SVC-08 사용자 인증 서비스   — owns User (AGG-09)
include("pet-service")            // SVC-10 펫 관리 서비스       — owns Pet (AGG-08)
include("sitter-service")         // SVC-09 시터 관리 서비스     — owns Sitter (AGG-10), Review
include("care-booking-service")   // SVC-04 돌봄 예약 서비스     — owns CareBooking (AGG-02), PreMeeting, RecurringCareBooking (AGG-03)
include("care-schedule-service")  // SVC-05 돌봄 일정 서비스     — owns CareSchedule (AGG-04)
include("care-progress-service")  // SVC-06 돌봄 진행 서비스     — owns DailyLog (AGG-05), WalkRecord (AGG-06)
include("payment-service")        // SVC-03 결제 정산 서비스     — owns Payment (AGG-01)
include("dispute-service")        // SVC-07 분쟁 관리 서비스     — owns Dispute (AGG-07)

// ── Background Worker ──
include("notification-worker")    // SVC-11 알림 워커            — owns Notification (AGG-11)
