package com.petcare.userauth.mybatis;

import com.petcare.userauth.domain.UserRole;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

/**
 * {@link UserRole} ↔ DB 문자열 변환.
 *
 * <p><b>기본 EnumTypeHandler 를 쓰면 안 되는 이유</b>: 기본 핸들러는 {@code name()} 을 저장하므로
 * {@code PET_OWNER} 가 들어가는데, DB 는 소문자 {@code pet_owner} 만 허용한다
 * (V1__init_schema.sql 의 {@code ck_users_role} CHECK 제약, 1_spack.md ENT-18).
 * 그대로 두면 INSERT 가 제약 위반으로 실패하고, SELECT 는 {@code valueOf("pet_owner")} 에서 터진다.
 *
 * <p>따라서 wire/DB 값인 {@link UserRole#value()} 를 기준으로 변환한다.
 */
@MappedTypes(UserRole.class)
public class UserRoleTypeHandler extends BaseTypeHandler<UserRole> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, UserRole parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, parameter.value());
    }

    @Override
    public UserRole getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return toRole(rs.getString(columnName));
    }

    @Override
    public UserRole getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return toRole(rs.getString(columnIndex));
    }

    @Override
    public UserRole getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return toRole(cs.getString(columnIndex));
    }

    private UserRole toRole(String raw) {
        return raw == null ? null : UserRole.from(raw);
    }
}
