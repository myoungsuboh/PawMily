package com.petcare.userauth.service.social;

/**
 * 소셜 제공자에서 검증해 온 계정 정보.
 *
 * @param socialId 제공자가 부여한 사용자 고유 ID (1_spack.md ENT-18 User.socialId)
 * @param email    제공자가 알려준 이메일 (ENT-18 User.email — 유니크)
 */
public record SocialAccount(String socialId, String email) {}
