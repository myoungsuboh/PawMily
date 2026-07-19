package com.petcare.carebooking.dao;

import com.petcare.carebooking.domain.PreMeeting;
import com.petcare.carebooking.domain.PreMeetingStatus;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 사전 미팅 영속성 (MyBatis). SQL 은 mapper/PreMeetingMapper.xml. */
@Mapper
public interface PreMeetingDao {

    void insert(PreMeeting meeting);

    /** 단건 조회 (없으면 null) — 소유권·상태 검사용. */
    PreMeeting findById(@Param("id") UUID id);

    /**
     * PENDING → 목표 상태(ACCEPTED/CANCELLED) 낙관적 전이 (CAS). status='PENDING' 일 때만 갱신.
     * @return 갱신된 행 수(0 이면 이미 처리됨)
     */
    int updateStatus(
            @Param("id") UUID id,
            @Param("newStatus") PreMeetingStatus newStatus,
            @Param("updatedBy") UUID updatedBy);
}
