package com.petcare.pet.dto;

import com.petcare.pet.domain.Pet;
import com.petcare.pet.domain.PetGender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * POST /api/v1/pets 요청 본문.
 *
 * <p>제약은 1_spack.md 의 요청 본문 표를 그대로 옮긴 것이다:
 * <pre>
 * | ownerId        | uuid    | O | | 펫 보호자 고유 식별자 |
 * | name           | string  | O | len&lt;=20 | 펫 이름 |
 * | species        | string  | O | | 펫 종 |
 * | birthDate      | date    | O | YYYY-MM-DD | 펫 생년월일 |
 * | gender         | enum    | - | MALE|FEMALE|UNKNOWN |
 * | neutered       | boolean | - | |
 * | personality    | string  | - | len&lt;=255 |
 * | walkHabits     | string  | - | len&lt;=255 |
 * | notes          | string  | - | len&lt;=500 |
 * | medicalHistory | string  | - | len&lt;=500 |
 * </pre>
 *
 * <p>skills/backEnd/validation-validation-bean.md 규칙 4:
 * "제약(필수·길이·범위·형식)을 코드 흐름에 흩뿌리지 말고, 입력 모델에 선언적으로 붙여 한곳에서 읽히게 한다"
 * <p>POL-09: 필수 정보(이름, 종, 생년월일)가 유효하지 않으면 저장을 거부한다.
 */
public record PetCreateRequest(
        @NotNull(message = "ownerId 는 필수입니다")
        UUID ownerId,

        @NotBlank(message = "펫 이름은 필수입니다")
        @Size(max = 20, message = "펫 이름은 20자를 넘을 수 없습니다")
        String name,

        @NotBlank(message = "펫 종은 필수입니다")
        @Size(max = 50, message = "펫 종은 50자를 넘을 수 없습니다")
        String species,

        @Size(max = 50, message = "품종은 50자를 넘을 수 없습니다")
        String breed,

        @NotNull(message = "생년월일은 필수입니다")
        // 태어나지 않은 펫은 등록할 수 없다 — 스펙의 'YYYY-MM-DD' 형식 제약에 더해 상식적 방어
        @PastOrPresent(message = "생년월일은 미래일 수 없습니다")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate birthDate,

        PetGender gender,

        Boolean neutered,

        @Size(max = 255, message = "성격은 255자를 넘을 수 없습니다")
        String personality,

        @Size(max = 255, message = "산책 습관은 255자를 넘을 수 없습니다")
        String walkHabits,

        @Size(max = 500, message = "주의할 점은 500자를 넘을 수 없습니다")
        String notes,

        @Size(max = 500, message = "병력 메모는 500자를 넘을 수 없습니다")
        String medicalHistory,

        String profileImageUrl) {

    /**
     * 도메인 모델로 변환.
     *
     * <p>DB 가 NOT NULL 을 요구하지만 스펙상 선택(-)인 필드는 여기서 기본값을 준다:
     * gender → UNKNOWN, neutered → false.
     */
    public Pet toDomain() {
        return Pet.builder()
                .ownerId(ownerId)
                .name(name.trim())
                .species(species.trim())
                .breed(breed)
                .birthDate(birthDate)
                .gender(gender != null ? gender : PetGender.UNKNOWN)
                .neutered(neutered != null ? neutered : Boolean.FALSE)
                .personality(personality)
                .walkHabits(walkHabits)
                .notes(notes)
                .medicalHistory(medicalHistory)
                .profileImageUrl(profileImageUrl)
                .build();
    }
}
