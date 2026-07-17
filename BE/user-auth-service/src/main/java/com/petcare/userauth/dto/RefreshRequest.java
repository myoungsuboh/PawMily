package com.petcare.userauth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * POST /api/v1/auth/token/refresh 요청 본문.
 *
 * <p><b>스펙 외 엔드포인트</b>: 1_spack.md 의 35개 API 목록에는 없으나 아래가 요구한다.
 * <ul>
 *   <li>00-ORCHESTRATOR Task 2.1 — "JWT 토큰 발급 및 <b>갱신</b> 로직"
 *   <li>skills/frontEnd/http-client-api-standard.md 규칙 3 —
 *       "인증 만료를 받으면 토큰 갱신을 1회 시도하고, 성공하면 원래 요청을 재시도한다"
 *   <li>skills/security/jwt-jwt-refresh-rotation.md 전체 — 회전 자체가 갱신 경로를 전제
 *   <li>skills/security/spring-security-security-backend.md 규칙 3 — "리프레시 토큰은 회전 방식으로 재발급"
 * </ul>
 * 이 엔드포인트가 없으면 로그인 응답의 refreshToken 이 쓸 데가 없어진다.
 * → _workspace/decisions.md DEC-05
 */
public record RefreshRequest(
        @NotBlank(message = "refreshToken 은 필수입니다")
        String refreshToken) {}
