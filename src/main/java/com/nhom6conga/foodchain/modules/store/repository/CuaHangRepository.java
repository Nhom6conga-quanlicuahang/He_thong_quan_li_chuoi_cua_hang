package com.nhom6conga.foodchain.modules.store.repository;

import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CuaHangRepository extends JpaRepository<CuaHang, Long> {

    Optional<CuaHang> findByMaCuaHangCodeIgnoreCase(String maCuaHangCode);

    boolean existsByMaCuaHangCodeIgnoreCase(String maCuaHangCode);

    List<CuaHang> findAllByOrderByTenCuaHangAsc();

    List<CuaHang> findByTenCuaHangContainingIgnoreCaseOrMaCuaHangCodeContainingIgnoreCaseOrderByTenCuaHangAsc(
            String tenCuaHang, String maCuaHangCode);

    List<CuaHang> findByTrangThaiOrderByTenCuaHangAsc(String trangThai);
}
