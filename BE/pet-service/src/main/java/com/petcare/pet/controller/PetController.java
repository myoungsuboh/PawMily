package com.petcare.pet.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.common.security.AuthenticatedUser;
import com.petcare.pet.domain.Pet;
import com.petcare.pet.dto.PetCreateRequest;
import com.petcare.pet.dto.PetResponse;
import com.petcare.pet.dto.PetUpdateRequest;
import com.petcare.pet.service.PetService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 펫 API — SVC-10 펫 관리 서비스 (Pet / AGG-08 소유).
 *
 * <p>배치 근거: _workspace/decisions.md DEC-02.
 * (1_spack.md 는 PATCH /pets 를 결제 정산 서비스로 적고 있으나 생성 버그 — 충돌 A)
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 컨트롤러는 검증·호출·변환만.
 */
@RestController
@RequestMapping("/api/v1/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    /**
     * POST /api/v1/pets — 펫 프로필 등록 (story_01_1).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [pet_owner], 201 Created.
     * 에러: 400 INVALID_INPUT / 401 AUTH_REQUIRED / 409 DUPLICATE_PET / 500
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PetResponse>> register(
            @Valid @RequestBody PetCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requireOwner(requester);

        // 남의 ownerId 로 펫을 등록하지 못하게 한다.
        // 스펙의 요청 본문에 ownerId 가 있으나, 신뢰 경계 밖의 값이므로 토큰과 대조한다
        // (skills/backEnd/validation-validation-bean.md 규칙 1: 입력은 신뢰하지 않는다).
        if (!request.ownerId().equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        Pet created = petService.register(request.toDomain());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(PetResponse.from(created)));
    }

    /**
     * PATCH /api/v1/pets/{petId} — 펫 프로필 수정 (story_01_1).
     *
     * <p>스펙: 🔒 인증 필요, 역할 [pet_owner], 소유권 검사 {@code Pet.ownerId == requester.userId}.
     * 에러: 400 / 401 / 403 FORBIDDEN_OWNER / 404 PET_NOT_FOUND / 409 DUPLICATE_PET / 500
     */
    @PatchMapping("/{petId}")
    public ResponseEntity<ApiResponse<PetResponse>> update(
            @PathVariable UUID petId,
            @Valid @RequestBody PetUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requireOwner(requester);
        Pet updated = petService.update(petId, request.toDomain(), requester.userId());
        return ResponseEntity.ok(ApiResponse.ok(PetResponse.from(updated)));
    }

    /**
     * GET /api/v1/pets?ownerId={id} — 보호자의 펫 목록.
     *
     * <p><b>스펙 외 엔드포인트</b>: 35개 API 목록에 없으나 SCREEN-03 마이 펫 화면의 설명
     * "등록된 펫 목록을 <b>표시</b>하고 펫 프로필을 등록 및 수정하는 화면"이 목록 조회를 요구한다.
     * 등록/수정 API 만으로는 화면에 목록을 그릴 수 없다. → _workspace/decisions.md DEC-09
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PetResponse>>> listMyPets(
            @RequestParam UUID ownerId,
            @AuthenticationPrincipal AuthenticatedUser requester) {

        requireOwner(requester);
        // 남의 펫 목록을 볼 수 없다
        if (!ownerId.equals(requester.userId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        List<PetResponse> pets = petService.findByOwner(ownerId).stream()
                .map(PetResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(pets));
    }

    /**
     * 인증 + 역할 검사.
     *
     * <p>스펙: 펫 등록/수정의 필요 역할은 [pet_owner]. admin 도 허용해 운영 대응이 가능하게 한다.
     */
    private void requireOwner(AuthenticatedUser requester) {
        if (requester == null) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        if (!requester.isPetOwner() && !requester.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }
    }
}
