package com.petcare.common.mybatis;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

/**
 * PostgreSQL {@code text[]} ↔ {@code List<String>} 변환.
 *
 * <p>시터 검색 결과의 {@code careTypesOffered} 처럼 {@code array_agg(...)} 로 집계된 배열을
 * 한 번의 쿼리로 가져오기 위해 사용한다 (N+1 회피). MyBatis 는 배열 핸들러를 기본 제공하지 않는다.
 *
 * <p>{@code @MappedTypes} 를 붙이지 않는다 — List 는 다른 용도로도 쓰이므로 전역 등록하면 충돌한다.
 * resultMap 에서 {@code typeHandler} 로 명시 지정해 쓴다.
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
            throws SQLException {
        Array array = ps.getConnection().createArrayOf("text", parameter.toArray());
        ps.setArray(i, array);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toList(rs.getArray(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toList(rs.getArray(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toList(cs.getArray(columnIndex));
    }

    private List<String> toList(Array array) throws SQLException {
        if (array == null) {
            return List.of();
        }
        Object raw = array.getArray();
        if (raw instanceof String[] strings) {
            // array_agg 는 NULL 원소를 포함할 수 있으므로 걸러낸다
            return Arrays.stream(strings).filter(java.util.Objects::nonNull).toList();
        }
        return List.of();
    }
}
