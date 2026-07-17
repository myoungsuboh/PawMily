/**
 * 단일 HTTP 클라이언트.
 *
 * skills/frontEnd/http-client-api-standard.md
 *  - 규칙 1: 클라이언트 인스턴스를 한 번만 만들어 전체에서 공유한다
 *  - 규칙 2: 인증 토큰은 요청 인터셉터가 한곳에서 붙인다 (호출부가 직접 헤더를 박지 않는다)
 *  - 규칙 3: 401 이면 갱신을 1회 시도하고 성공 시 원 요청 재시도. 동시 401 이어도 갱신은 한 번만
 *  - 규칙 4: 서버 공통 래퍼({success, data, error})를 여기서 한 번만 벗겨낸다
 *  - 규칙 5: 5xx·네트워크 오류는 전역 알림, 4xx 는 호출 화면이 인라인 처리
 */
import axios, { AxiosError, type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'

import { SERVICE } from '@/api/endpoints'

/** 서버 공통 응답 래퍼 (BE: com.petcare.common.api.ApiResponse) */
interface ApiEnvelope<T> {
  success: boolean
  data?: T
  error?: ApiErrorBody
}

export interface ApiErrorBody {
  code: string
  message: string
  fields?: { field: string; message: string }[]
}

/** 호출부가 4xx 를 인라인 처리할 때 쓰는 에러 타입 (규칙 5) */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
    readonly fields?: { field: string; message: string }[],
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

/**
 * 액세스 토큰은 메모리에만 둔다.
 *
 * localStorage 금지 — skills/security/jwt-jwt-refresh-rotation.md 규칙 5,
 * skills/frontEnd/routing-routing-auth.md 규칙 3.
 * 리프레시 토큰은 서버가 내려주는 HttpOnly 쿠키에 있으므로 JS 가 만질 수 없다.
 */
let accessToken: string | null = null

export const setAccessToken = (token: string | null): void => {
  accessToken = token
}

export const getAccessToken = (): string | null => accessToken

/** 5xx·네트워크 오류를 전역으로 알리기 위한 훅 (규칙 5). main.ts 에서 주입한다. */
type GlobalErrorHandler = (message: string) => void
let onGlobalError: GlobalErrorHandler = () => {}
export const setGlobalErrorHandler = (handler: GlobalErrorHandler): void => {
  onGlobalError = handler
}

/** 갱신 실패로 로그아웃해야 할 때 호출 (규칙 3). */
type SessionExpiredHandler = () => void
let onSessionExpired: SessionExpiredHandler = () => {}
export const setSessionExpiredHandler = (handler: SessionExpiredHandler): void => {
  onSessionExpired = handler
}

// baseURL 을 두지 않는다 — FE 는 8개 서비스에 각각 붙으므로(3_architecture.md §4)
// 각 API 모듈이 SERVICE.* 로 전체 URL 을 만들어 넘긴다.
// 인스턴스는 반드시 하나여야 인터셉터가 모든 호출에 적용된다 (규칙 1).
const client: AxiosInstance = axios.create({
  timeout: 10_000,
  // 리프레시 토큰 HttpOnly 쿠키를 주고받기 위해 필요
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

// ── 규칙 2: 토큰은 인터셉터가 붙인다 ──
client.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

/**
 * 규칙 3: 동시에 여러 요청이 401 을 받아도 갱신은 한 번만 수행한다.
 * 진행 중인 갱신 Promise 를 공유해 중복 갱신을 막는다.
 * (리프레시 토큰은 1회용이라 동시에 두 번 쓰면 재사용 탐지에 걸려 로그아웃된다 —
 *  BE 의 jwt-refresh-rotation 규칙 1,2 와 직결)
 */
let refreshPromise: Promise<void> | null = null

const refreshOnce = async (): Promise<void> => {
  if (!refreshPromise) {
    // 갱신은 인터셉터 재귀를 피하려고 client 가 아닌 순수 axios 로 호출한다
    refreshPromise = axios
      .post<ApiEnvelope<{ accessToken: string }>>(
        `${SERVICE.userAuth}/api/v1/auth/token/refresh`,
        {},
        { withCredentials: true, timeout: 10_000 },
      )
      .then((res) => {
        const token = res.data?.data?.accessToken
        if (!token) throw new Error('갱신 응답에 accessToken 이 없습니다')
        setAccessToken(token)
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}

// ── 규칙 4: 응답 언랩 / 규칙 3: 401 갱신 후 재시도 / 규칙 5: 에러 분담 ──
client.interceptors.response.use(
  (response) => {
    const envelope = response.data as ApiEnvelope<unknown>
    // 공통 래퍼를 여기서 한 번만 벗긴다 → 호출부는 .data 를 다시 파고들지 않는다
    if (envelope && typeof envelope === 'object' && 'success' in envelope) {
      return { ...response, data: envelope.data }
    }
    return response
  },
  async (error: AxiosError<ApiEnvelope<unknown>>) => {
    const original = error.config as InternalAxiosRequestConfig & { _retried?: boolean }

    // 네트워크 단절·타임아웃 → 사용자가 손쓸 수 없음 → 전역 알림 (규칙 5)
    if (!error.response) {
      onGlobalError('네트워크 연결을 확인해 주세요.')
      return Promise.reject(error)
    }

    const status = error.response.status
    const body = error.response.data?.error

    // 규칙 3: 401 이면 갱신 1회 시도 후 원 요청 재시도. 즉시 로그아웃하지 않는다.
    const isRefreshCall = original?.url?.includes('/auth/token/refresh')
    if (status === 401 && original && !original._retried && !isRefreshCall) {
      original._retried = true
      try {
        await refreshOnce()
        return client(original)
      } catch {
        // 갱신까지 실패했을 때만 로그아웃
        onSessionExpired()
        return Promise.reject(error)
      }
    }

    // 5xx → 사용자가 손쓸 수 없음 → 전역 알림 (규칙 5)
    if (status >= 500) {
      onGlobalError(body?.message ?? '요청을 처리할 수 없습니다. 잠시 후 다시 시도해 주세요.')
    }

    // 4xx → 호출한 화면이 인라인으로 처리하도록 타입화해서 전달 (규칙 5)
    return Promise.reject(
      new ApiError(status, body?.code ?? 'UNKNOWN', body?.message ?? '요청에 실패했습니다', body?.fields),
    )
  },
)

export default client
