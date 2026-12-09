package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.ChuoiCuaHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChuoiCuaHangRepository
        extends JpaRepository<ChuoiCuaHang, Long> {

    Optional<ChuoiCuaHang> findFirstByOrderByMaChuoiAsc();

    Optional<ChuoiCuaHang> findByMaSoThue(String maSoThue);
}