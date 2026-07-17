package com.petcare.userauth.domain;

/**
 * 소셜 로그인 제공자.
 *
 * <p>1_spack.md ENT-18 User.socialProvider — {@code enum: KAKAO|GOOGLE}
 * <p>3_architecture.md SVC-08 External Dependencies: Google OAuth, Kakao OAuth
 */
public enum SocialProvider {
    KAKAO,
    GOOGLE
}
