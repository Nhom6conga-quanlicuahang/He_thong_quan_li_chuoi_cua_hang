package com.nhom6conga.foodchain.modules.warehouse_staff.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice(basePackages = "com.nhom6conga.foodchain.modules.warehouse_staff")
public class WarehouseStaffLookupAdvice {

    private final JdbcTemplate jdbcTemplate;

    public WarehouseStaffLookupAdvice(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @ModelAttribute("khoNames")
    public Map<Long, String> khoNames() {
        Map<Long, String> map = new HashMap<>();
        jdbcTemplate.query("SELECT ma_kho, ten_kho FROM kho", rs -> {
            map.put(rs.getLong("ma_kho"), rs.getString("ten_kho"));
        });
        return map;
    }

    @ModelAttribute("nhanVienNames")
    public Map<Long, String> nhanVienNames() {
        Map<Long, String> map = new HashMap<>();
        jdbcTemplate.query("SELECT ma_nhan_vien, ho_ten FROM nhan_vien", rs -> {
            map.put(rs.getLong("ma_nhan_vien"), rs.getString("ho_ten"));
        });
        return map;
    }
}
