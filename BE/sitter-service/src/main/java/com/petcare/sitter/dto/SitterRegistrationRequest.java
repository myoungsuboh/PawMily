package com.petcare.sitter.dto;

import com.petcare.sitter.domain.Sitter;
import com.petcare.sitter.domain.SitterStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/**
 * POST /api/v1/sitters/registrations 요청 본문.
 *
 * <p>1_spack.md 요청 본문 표 그대로:
 * <pre>
 * | userId            | uuid   | O | | 사용자 고유 식별자 |
 * | name              | string | O | len&lt;=50  | 시터 이름 |
 * | experience        | string | O | len&lt;=255 | 경력 |
 * | careStyle         | string | - | len&lt;=500 | 돌봄 스타일 |
 * | availablePetTypes | array  | O | item: string | 돌봄 가능한 동물 종류 |
 * | location          | string | O | len&lt;=100 | 활동 지역 |
 * </pre>
 *
 * <p>skills/backEnd/validation-validation-bean.md 규칙 4: 제약을 입력 모델에 선언적으로.
 */
public record SitterRegistrationRequest(
        @NotNull(message = "userId 는 필수입니다")
        UUID userId,

        @NotBlank(message = "시터 이름은 필수입니다")
        @Size(max = 50, message = "이름은 50자를 넘을 수 없습니다")
        String name,

        @NotBlank(message = "경력은 필수입니다")
        @Size(max = 255, message = "경력은 255자를 넘을 수 없습니다")
        String experience,

        @Size(max = 500, message = "돌봄 스타일은 500자를 넘을 수 없습니다")
        String careStyle,

        // 상한을 둬 대량 입력이 거대한 배치 INSERT 로 전개되는 것을 막는다 (견고성).
        // 의미 있는 종류는 소수(강아지/고양이/기타)라 20 이면 충분하다.
        @NotEmpty(message = "돌봄 가능한 동물 종류를 하나 이상 선택하세요")
        @Size(max = 20, message = "돌봄 가능한 동물 종류가 너무 많습니다")
        List<@NotBlank @Size(max = 50) String> availablePetTypes,

        @NotBlank(message = "활동 지역은 필수입니다")
        @Size(max = 100, message = "활동 지역은 100자를 넘을 수 없습니다")
        String location) {

    /** PENDING 상태의 새 시터로 변환 (심사 대기). */
    public Sitter toDomain() {
        return Sitter.builder()
                .userId(userId)
                .name(name.trim())
                .experience(experience.trim())
                .careStyle(careStyle)
                .location(location.trim())
                .status(SitterStatus.PENDING)
                .build();
    }
}
