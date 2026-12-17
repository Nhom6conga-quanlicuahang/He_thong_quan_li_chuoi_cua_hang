package com.nhom6conga.foodchain.modules.admin.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class VaiTroQuyenJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public VaiTroQuyenJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Long> findPermissionIdsByRoleId(Long maVaiTro) {
        return jdbcTemplate.query(
                "SELECT ma_quyen FROM vai_tro_quyen WHERE ma_vai_tro = ? ORDER BY ma_quyen",
                (resultSet, rowNumber) -> resultSet.getLong("ma_quyen"),
                maVaiTro);
    }

    public void deleteByRoleId(Long maVaiTro) {
        jdbcTemplate.update(
                "DELETE FROM vai_tro_quyen WHERE ma_vai_tro = ?", maVaiTro);
    }

    public void addPermission(Long maVaiTro, Long maQuyen) {
        jdbcTemplate.update(
                "INSERT INTO vai_tro_quyen (ma_vai_tro, ma_quyen) VALUES (?, ?)",
                maVaiTro, maQuyen);
    }
}
