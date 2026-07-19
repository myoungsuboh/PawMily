package com.petcare.careprogress.dao;

import com.petcare.careprogress.domain.DailyLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 돌봄일지 영속성 (MyBatis). SQL 은 mapper/DailyLogMapper.xml.
 *
 * <p>예약/시터 조회는 공용 {@link BookingAccessDao} 를 쓴다.
 */
@Mapper
public interface DailyLogDao {

    /** 돌봄일지 저장. */
    void insert(DailyLog log);
}
