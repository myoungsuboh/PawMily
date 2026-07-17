package com.petcare.common.mybatis;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.UUID;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

/**
 * {@link UUID} ↔ PostgreSQL {@code uuid} 변환.
 *
 * <p>MyBatis 는 java.util.UUID 용 TypeHandler 를 기본 제공하지 않는다.
 * 이 프로젝트의 모든 테이블은 UUID 를 PK 로 쓰므로(_workspace/db_schema.json,
 * skills/db/er-er-modeling.md 규칙 2) 공통 모듈에 한 번만 정의해 9개 서비스가 공유한다.
 *
 * <p>등록은 각 서비스 application.yml 의 {@code mybatis.type-handlers-package} 로 한다.
 */
@MappedTypes(UUID.class)
public class UuidTypeHandler extends BaseTypeHandler<UUID> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, UUID parameter, JdbcType jdbcType)
            throws SQLException {
        // PostgreSQL JDBC 는 uuid 컬럼에 setObject(UUID) 를 직접 지원한다.
        // Types.OTHER 를 명시해야 드라이버가 uuid 로 바인딩한다 (문자열로 넘기면 타입 불일치).
        ps.setObject(i, parameter, Types.OTHER);
    }

    @Override
    public UUID getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return rs.getObject(columnName, UUID.class);
    }

    @Override
    public UUID getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return rs.getObject(columnIndex, UUID.class);
    }

    @Override
    public UUID getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return cs.getObject(columnIndex, UUID.class);
    }
}
