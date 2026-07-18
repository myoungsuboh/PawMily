package com.petcare.sitter.controller;

import com.petcare.common.api.ApiResponse;
import com.petcare.sitter.dto.SitterProfileResponse;
import com.petcare.sitter.dto.SitterSummary;
import com.petcare.sitter.service.SitterQueryService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 시터 API — SVC-09 시터 관리 서비스 (Sitter / AGG-10 소유).
 *
 * <p>배치 근거: DEC-02 — 두 API 모두 1_spack·3_architecture 가 시터 관리 서비스로 일치.
 * <p>두 엔드포인트 모두 🌐 익명 허용 (1_spack.md) — SitterSecurityConfig 에서 permitAll.
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 컨트롤러는 검증 위임·호출·변환만.
 * 검색 파라미터 검증(및 스펙 메시지)은 서비스에서 수행한다.
 */
@RestController
@RequestMapping("/api/v1/sitters")
public class SitterController {

    private final SitterQueryService sitterQueryService;

    public SitterController(SitterQueryService sitterQueryService) {
        this.sitterQueryService = sitterQueryService;
    }

    /**
     * GET /api/v1/sitters — 시터 검색 (story_03_1).
     *
     * <p>파라미터를 원시 문자열로 받아 서비스가 검증한다 — enum 바인딩 실패 시 스펙과 다른
     * 일반 메시지가 나가지 않게 하기 위함. 서비스가 잘못된 값에 "잘못된 검색 조건입니다"(400)를 던진다.
     *
     * @param region   필수, 검색 지역
     * @param date     필수, 돌봄 희망 날짜 (YYYY-MM-DD)
     * @param petType  필수, DOG|CAT|ETC
     * @param careType 선택, BOARDING|VISITING
     * @param sortBy   선택, REVIEW_COUNT|DISTANCE
     * @param filter   선택, 추가 필터(반복 파라미터)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SitterSummary>>> search(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String petType,
            @RequestParam(required = false) String careType,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) List<String> filter) {

        List<SitterSummary> sitters =
                sitterQueryService.search(region, date, petType, careType, sortBy, filter);
        return ResponseEntity.ok(ApiResponse.ok(sitters));
    }

    /**
     * GET /api/v1/sitters/{sitterId} — 시터 프로필 조회 (story_03_2).
     *
     * <p>에러: 404 SITTER_NOT_FOUND / 500. 익명 허용.
     */
    @GetMapping("/{sitterId}")
    public ResponseEntity<ApiResponse<SitterProfileResponse>> profile(@PathVariable UUID sitterId) {
        return ResponseEntity.ok(ApiResponse.ok(sitterQueryService.getProfile(sitterId)));
    }
}
