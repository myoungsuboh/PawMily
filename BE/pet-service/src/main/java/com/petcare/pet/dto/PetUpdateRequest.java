package com.petcare.pet.dto;

import com.petcare.pet.domain.Pet;
import com.petcare.pet.domain.PetGender;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * PATCH /api/v1/pets/{petId} 요청 본문.
 *
 * <p>1_spack.md 상 모든 필드가 선택(-) 이다 — 부분 수정이므로 보낸 필드만 바뀐다.
 * 다만 <b>보낸 값은 유효해야 한다</b> (POL-09: 유효하지 않은 형식이면 저장 거부).
 *
 * <p>skills/backEnd/validation-validation-bean.md 규칙 4: 제약은 입력 모델에 선언적으로.
 * <p>Create 와 Update 의 제약이 다르므로(필수 여부) 별도 모델로 분리했다.
 */
public record PetUpdateRequest(
        // null 이면 '변경 안 함'. 값을 보냈다면 비어 있으면 안 된다 (2_ddd AGG-08 'name is not empty')
        @Size(min = 1, max = 20, message = "펫 이름은 1~20자여야 합니다")
        String name,

        @Size(min = 1, max = 50, message = "펫 종은 1~50자여야 합니다")
        String species,

        @Size(max = 50, message = "품종은 50자를 넘을 수 없습니다")
        String breed,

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

    /** 변경분만 담은 도메인 객체 — null 필드는 매퍼의 동적 쿼리가 건너뛴다. */
    public Pet toDomain() {
        return Pet.builder()
                .name(name != null ? name.trim() : null)
                .species(species != null ? species.trim() : null)
                .breed(breed)
                .birthDate(birthDate)
                .gender(gender)
                .neutered(neutered)
                .personality(personality)
                .walkHabits(walkHabits)
                .notes(notes)
                .medicalHistory(medicalHistory)
                .profileImageUrl(profileImageUrl)
                .build();
    }
}
