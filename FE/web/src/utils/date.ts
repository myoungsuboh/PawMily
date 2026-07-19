/**
 * 날짜 유틸 — 폼의 날짜 하한(min) 등 '오늘'을 다룰 때 사용.
 */

/**
 * 오늘 날짜를 <b>로컬(사용자 시간대) 기준</b> YYYY-MM-DD 로 반환한다.
 *
 * <p>주의: `new Date().toISOString().slice(0,10)` 은 UTC 달력일이라 시간대 경계에서 하루 어긋난다
 * (KST 오전에는 '어제'로 계산됨). `<input type="date">` 의 min 은 로컬 달력일이어야 하므로
 * 로컬 게터로 구성한다.
 */
export const todayLocalStr = (): string => {
  const d = new Date()
  const pad = (n: number): string => `${n}`.padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}
