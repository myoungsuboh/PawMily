package com.petcare.sitter.dao;

import com.petcare.sitter.domain.search.SitterSearchCriteria;
import com.petcare.sitter.dto.SitterSummary;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 시터 검색 (GET /sitters).
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 4: MyBatis Mapper XML + 동적 쿼리
 * <p>skills/backEnd/pagination-pagination-filtering.md 규칙 3(화이트리스트/바인딩), 4(기본 정렬), 5(상한)
 * <p>POL-17: 검색 2초 이내 — sitters(location,status) 인덱스 + 상한으로 보장
 */
@Mapper
public interface SitterSearchDao {

    List<SitterSummary> search(@Param("c") SitterSearchCriteria criteria);
}
