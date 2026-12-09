package com.nhom6conga.foodchain.store.repository;

import com.nhom6conga.foodchain.store.entity.CuaHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuaHangRepository extends JpaRepository<CuaHang, Long> {

    List<CuaHang> findByTenCuaHangContainingIgnoreCaseOrMaCuaHangCodeContainingIgnoreCase(
            String tenCuaHang, String maCuaHangCode);

    List<CuaHang> findByTrangThai(CuaHang.TrangThai trangThai);

    // Có cửa hàng nào đã dùng mã này chưa? (dùng khi thêm mới)
    boolean existsByMaCuaHangCode(String maCuaHangCode);

    // Có cửa hàng KHÁC (ma_cua_hang <> id) đã dùng mã này chưa? (dùng khi cập nhật)
    boolean existsByMaCuaHangCodeAndMaCuaHangNot(String maCuaHangCode, Long id);
}
