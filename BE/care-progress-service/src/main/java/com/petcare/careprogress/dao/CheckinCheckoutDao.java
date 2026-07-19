package com.petcare.careprogress.dao;

import com.petcare.careprogress.domain.CheckType;
import com.petcare.careprogress.domain.CheckinCheckoutRecord;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 체크인/체크아웃 영속성 (MyBatis). SQL 은 mapper/CheckinCheckoutMapper.xml. */
@Mapper
public interface CheckinCheckoutDao {

    /** 해당 예약에 특정 유형(CHECKIN/CHECKOUT) 기록이 이미 있는지. */
    boolean existsType(@Param("bookingId") UUID bookingId, @Param("type") CheckType type);

    /** 체크인/체크아웃 기록 저장. */
    void insert(CheckinCheckoutRecord record);
}
