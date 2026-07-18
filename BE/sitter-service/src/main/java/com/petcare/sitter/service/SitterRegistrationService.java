package com.petcare.sitter.service;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.sitter.dao.SitterRegistrationDao;
import com.petcare.sitter.domain.Sitter;
import com.petcare.sitter.domain.SitterStatus;
import com.petcare.sitter.dto.SitterStatusResponse;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 시터 등록 신청·심사 (story_05_1).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 로직은 서비스에
 * <p>skills/db/transaction-transaction-locking.md 규칙 1: 트랜잭션 경계는 서비스 계층에
 *
 * <p>도메인 이벤트 SitterRegistered(EVT-15), SitterApproved(EVT-14) 발행은 Phase 12 에서 추가.
 */
@Service
public class SitterRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(SitterRegistrationService.class);

    private final SitterRegistrationDao dao;

    public SitterRegistrationService(SitterRegistrationDao dao) {
        this.dao = dao;
    }

    /**
     * 시터 등록 신청 (POST /api/v1/sitters/registrations).
     *
     * @param sitter   PENDING 상태의 새 시터 (userId·name·experience·careStyle·location)
     * @param petTypes 돌봄 가능 동물 종류 (필수, 1개 이상)
     * @return {sitterId, status=PENDING}
     * @throws BusinessException ALREADY_REGISTERED (409)
     */
    @Transactional
    public SitterStatusResponse register(Sitter sitter, List<String> petTypes) {
        // 409: 이미 시터로 등록되었거나 심사 중 (2_ddd AGG-10 'userId is unique')
        if (dao.existsByUserId(sitter.getUserId())) {
            throw new BusinessException(ErrorCode.ALREADY_REGISTERED);
        }

        sitter.setId(UUID.randomUUID());
        try {
            dao.insertSitter(sitter);
        } catch (DuplicateKeyException e) {
            // 사전 조회와 INSERT 사이 경합 — DB 부분 유니크 ux_sitters_user 가 최종 방어선
            // (validation-bean 규칙 5: 계층별 방어)
            log.warn("시터 등록 경합: userId={}", sitter.getUserId());
            throw new BusinessException(ErrorCode.ALREADY_REGISTERED, e);
        }

        // 중복 종류를 제거한다 — 자식 테이블 유니크(ux_sitter_pet_types)를 위반해 500 이 나지 않도록.
        // 사용자가 같은 종류를 두 번 골라도 조용히 합친다 (입력 정규화).
        List<String> distinctPetTypes = petTypes.stream().map(String::trim).distinct().toList();
        dao.insertPetTypes(sitter.getId(), distinctPetTypes);

        log.info("시터 등록 신청: sitterId={}, userId={}", sitter.getId(), sitter.getUserId());
        return new SitterStatusResponse(sitter.getId(), sitter.getStatus());
    }

    /**
     * 심사 상태 변경 (PATCH /api/v1/sitters/{sitterId}/status).
     *
     * <p>상태 전이 규칙: 심사는 PENDING 인 신청에 대한 1회 결정이다.
     * PENDING → APPROVED | REJECTED 만 허용하고, 이미 결정된(APPROVED/REJECTED) 시터의 재전이는
     * INVALID_STATUS_TRANSITION(400) 으로 막는다.
     *
     * <p>이 불변식은 <b>DB compare-and-set</b>(mapper 의 {@code WHERE ... AND status='PENDING'})으로
     * 원자적으로 강제된다. 서비스 검사(canTransition)는 빠른 실패용이고, 동시성 방어는 UPDATE 가 한다.
     *
     * @param target    APPROVED 또는 REJECTED (컨트롤러가 PENDING 을 걸러냄)
     * @param updatedBy 심사한 운영자(admin) id — 감사 컬럼 updated_by 에 기록 (soft-delete-audit 규칙 2)
     * @throws BusinessException SITTER_NOT_FOUND (404) / INVALID_STATUS_TRANSITION (400)
     */
    @Transactional
    public SitterStatusResponse changeStatus(UUID sitterId, SitterStatus target, UUID updatedBy) {
        Sitter sitter = dao.findStatusById(sitterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SITTER_NOT_FOUND));

        // 빠른 실패: 이미 결정된 시터면 여기서 거절 (UPDATE 를 시도하지 않음)
        if (!canTransition(sitter.getStatus(), target)) {
            log.warn("유효하지 않은 상태 변경: sitterId={}, {} -> {}", sitterId, sitter.getStatus(), target);
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        // CAS: WHERE status='PENDING'. find 와 update 사이에 다른 요청이 먼저 결정했다면 0행이 된다.
        // find 로 존재는 확인했으므로, 0행 = 그 사이 상태가 PENDING 을 벗어남 → 재전이 거절.
        int updated = dao.updateStatus(sitterId, target.name(), updatedBy);
        if (updated == 0) {
            log.warn("심사 경합 — 다른 요청이 먼저 상태를 변경함: sitterId={}", sitterId);
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION);
        }

        log.info("시터 심사: sitterId={}, {} -> {} (by {})", sitterId, sitter.getStatus(), target, updatedBy);
        return new SitterStatusResponse(sitterId, target);
    }

    /**
     * 심사 상태 전이가 유효한가.
     *
     * <p>PENDING 인 신청만 승인/거절할 수 있다. 이미 결정된 시터는 재전이 불가 (충돌 P).
     */
    private boolean canTransition(SitterStatus current, SitterStatus target) {
        return current == SitterStatus.PENDING
                && (target == SitterStatus.APPROVED || target == SitterStatus.REJECTED);
    }
}
