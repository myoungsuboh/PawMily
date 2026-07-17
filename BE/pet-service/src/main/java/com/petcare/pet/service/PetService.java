package com.petcare.pet.service;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.pet.dao.PetDao;
import com.petcare.pet.domain.Pet;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 펫 프로필 비즈니스 로직 (AGG-08).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 로직은 Service 레이어에만
 * <p>skills/db/transaction-transaction-locking.md 규칙 1: 트랜잭션 경계는 서비스 계층에
 */
@Service
public class PetService {

    private static final Logger log = LoggerFactory.getLogger(PetService.class);

    private final PetDao petDao;

    public PetService(PetDao petDao) {
        this.petDao = petDao;
    }

    /**
     * 펫 프로필 등록 (POST /api/v1/pets — story_01_1).
     *
     * <p>도메인 이벤트 EVT-01 PetProfileRegistered 에 해당. 이벤트 발행은 Phase 12 에서 추가.
     *
     * @throws BusinessException DUPLICATE_PET (409) — POL-07 위반
     */
    @Transactional
    public Pet register(Pet pet) {
        // POL-07: 동일한 사용자 계정 내에 이름과 종이 완전히 일치하는 펫이 이미 등록되어 있는 경우 중복 등록 방지
        if (petDao.existsByOwnerAndNameAndSpecies(pet.getOwnerId(), pet.getName(), pet.getSpecies(), null)) {
            throw new BusinessException(ErrorCode.DUPLICATE_PET);
        }

        pet.setId(UUID.randomUUID());
        try {
            petDao.insert(pet);
        } catch (DuplicateKeyException e) {
            // 사전 조회와 INSERT 사이에 동시 요청이 끼어든 경우.
            // 최종 방어선은 DB 부분 유니크 인덱스 ux_pets_owner_name_species 다
            // (skills/backEnd/validation-validation-bean.md 규칙 5: 계층별 방어).
            log.warn("펫 중복 등록 경합: ownerId={}", pet.getOwnerId());
            throw new BusinessException(ErrorCode.DUPLICATE_PET, e);
        }
        log.info("펫 등록: petId={}, ownerId={}", pet.getId(), pet.getOwnerId());
        return pet;
    }

    /**
     * 펫 프로필 수정 (PATCH /api/v1/pets/{petId} — story_01_1).
     *
     * <p>도메인 이벤트 EVT-02 PetProfileUpdated 에 해당.
     *
     * @param requesterId 소유권 검사용 — 1_spack.md: {@code Pet.ownerId == requester.userId}
     * @throws BusinessException PET_NOT_FOUND (404) / FORBIDDEN_OWNER (403) / DUPLICATE_PET (409)
     */
    @Transactional
    public Pet update(UUID petId, Pet changes, UUID requesterId) {
        Pet existing = petDao.findById(petId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PET_NOT_FOUND));

        // 소유권 검사 — 본인 소유 펫만 수정 가능 (403 FORBIDDEN_OWNER)
        if (!existing.isOwnedBy(requesterId)) {
            log.warn("타인 펫 수정 시도: petId={}, requesterId={}", petId, requesterId);
            throw new BusinessException(ErrorCode.FORBIDDEN_OWNER);
        }

        // POL-07: 이름/종이 바뀌면 중복 여부를 다시 본다 (자기 자신은 제외)
        String newName = changes.getName() != null ? changes.getName() : existing.getName();
        String newSpecies = changes.getSpecies() != null ? changes.getSpecies() : existing.getSpecies();
        boolean identityChanged =
                !newName.equals(existing.getName()) || !newSpecies.equals(existing.getSpecies());
        if (identityChanged
                && petDao.existsByOwnerAndNameAndSpecies(existing.getOwnerId(), newName, newSpecies, petId)) {
            throw new BusinessException(ErrorCode.DUPLICATE_PET);
        }

        changes.setId(petId);
        changes.setUpdatedBy(requesterId);
        try {
            if (petDao.update(changes) == 0) {
                throw new BusinessException(ErrorCode.PET_NOT_FOUND);
            }
        } catch (DuplicateKeyException e) {
            log.warn("펫 수정 중 중복 경합: petId={}", petId);
            throw new BusinessException(ErrorCode.DUPLICATE_PET, e);
        }

        log.info("펫 수정: petId={}", petId);
        return petDao.findById(petId).orElseThrow(() -> new BusinessException(ErrorCode.PET_NOT_FOUND));
    }

    /** 보호자의 펫 목록 (마이 펫 화면 SCREEN-03). */
    @Transactional(readOnly = true)
    public List<Pet> findByOwner(UUID ownerId) {
        return petDao.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public Pet findById(UUID petId) {
        return petDao.findById(petId).orElseThrow(() -> new BusinessException(ErrorCode.PET_NOT_FOUND));
    }
}
