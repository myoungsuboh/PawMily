package com.petcare.careschedule.dao;

import com.petcare.careschedule.domain.CareSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * CareSchedule 데이터 접근.
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 1: Controller → Service → DAO → Mapper(XML)
 */
@Mapper
public interface CareScheduleDao {

    void insert(CareSchedule schedule);
}
