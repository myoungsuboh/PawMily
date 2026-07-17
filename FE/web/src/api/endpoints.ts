/**
 * 백엔드 서비스별 base URL.
 *
 * <p>3_architecture.md §4 Connection Map 기준으로 모바일 웹은 <b>8개 백엔드 서비스에 각각</b>
 * 직접 연결한다 — 설계에 API 게이트웨이가 없다. 따라서 base URL 도 서비스마다 다르다.
 *
 * <p>⚠️ 호스트는 반드시 {@code localhost} (127.0.0.1 아님). FE 가 localhost:5173 에서 뜨므로,
 * API 를 127.0.0.1 로 부르면 브라우저가 '다른 사이트'로 보아 SameSite=Lax 인 리프레시 쿠키를
 * 보내지 않는다 → 새로고침 시 세션 복구가 실패한다. (호스트가 같으면 포트가 달라도 same-site)
 *
 * <p>3_architecture.md 는 모든 백엔드를 8080 으로 명시하지만 이는 컨테이너 내부 포트다.
 * 로컬에서 9개를 동시에 띄우려면 호스트 포트가 달라야 하므로 루트 .env 의 *_SERVICE_PORT 와 맞춘다.
 *
 * <p>주의: 클라이언트 인스턴스는 하나뿐이다 (skills/frontEnd/http-client-api-standard.md 규칙 1).
 * 서비스마다 axios 인스턴스를 새로 만들면 인터셉터(토큰 첨부·401 갱신·언랩)가 누락된다.
 * 그래서 client 는 baseURL 없이 두고, 각 API 모듈이 여기서 전체 URL 을 만들어 넘긴다.
 */
const url = (value: string | undefined, fallback: string): string => value ?? fallback

export const SERVICE = {
  /** SVC-08 사용자 인증 서비스 */
  userAuth: url(import.meta.env.VITE_USER_AUTH_API, 'http://localhost:8081'),
  /** SVC-10 펫 관리 서비스 */
  pet: url(import.meta.env.VITE_PET_API, 'http://localhost:8082'),
  /** SVC-09 시터 관리 서비스 */
  sitter: url(import.meta.env.VITE_SITTER_API, 'http://localhost:8083'),
  /** SVC-04 돌봄 예약 서비스 */
  careBooking: url(import.meta.env.VITE_CARE_BOOKING_API, 'http://localhost:8084'),
  /** SVC-05 돌봄 일정 서비스 */
  careSchedule: url(import.meta.env.VITE_CARE_SCHEDULE_API, 'http://localhost:8085'),
  /** SVC-06 돌봄 진행 서비스 */
  careProgress: url(import.meta.env.VITE_CARE_PROGRESS_API, 'http://localhost:8086'),
  /** SVC-03 결제 정산 서비스 */
  payment: url(import.meta.env.VITE_PAYMENT_API, 'http://localhost:8087'),
  /** SVC-07 분쟁 관리 서비스 */
  dispute: url(import.meta.env.VITE_DISPUTE_API, 'http://localhost:8088'),
} as const
