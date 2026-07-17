package com.petcare.userauth.service;

import java.util.UUID;

/**
 * 발급된 토큰 한 쌍.
 *
 * @param userId       사용자 식별자
 * @param accessToken  JWT 액세스 토큰 (클라이언트 메모리 보관)
 * @param refreshToken 리프레시 토큰 <b>원문</b>. 이 값은 클라이언트에게만 전달되고
 *                     서버에는 해시만 저장된다 (jwt-refresh-rotation 규칙 4)
 */
public record TokenPair(UUID userId, String accessToken, String refreshToken) {}
