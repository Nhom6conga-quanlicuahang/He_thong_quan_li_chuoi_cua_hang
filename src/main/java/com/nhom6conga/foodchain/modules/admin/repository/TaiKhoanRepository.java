package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    boolean existsByMaNhanVien(Long maNhanVien);

    boolean existsByMaKhachHang(Long maKhachHang);

    @Query(value = "SELECT COUNT(*) FROM nhan_vien WHERE ma_nhan_vien = :maNhanVien", nativeQuery = true)
    long countNhanVienId(@Param("maNhanVien") Long maNhanVien);

    @Query(value = "SELECT COUNT(*) FROM khach_hang WHERE ma_khach_hang = :maKhachHang", nativeQuery = true)
    long countKhachHangId(@Param("maKhachHang") Long maKhachHang);

    @Query(value = """
    SELECT DISTINCT CONCAT('ROLE_', vt.ma_vai_tro_code)
    FROM tai_khoan_vai_tro tv
    JOIN vai_tro vt ON vt.ma_vai_tro = tv.ma_vai_tro
    WHERE tv.ma_tai_khoan = :maTaiKhoan
      AND vt.trang_thai = 'HOAT_DONG'

    UNION

    SELECT DISTINCT CONCAT('PERM_', q.ma_quyen_code)
    FROM tai_khoan_vai_tro tv
    JOIN vai_tro vt ON vt.ma_vai_tro = tv.ma_vai_tro
    JOIN vai_tro_quyen vq ON vq.ma_vai_tro = vt.ma_vai_tro
    JOIN quyen q ON q.ma_quyen = vq.ma_quyen
    WHERE tv.ma_tai_khoan = :maTaiKhoan
      AND vt.trang_thai = 'HOAT_DONG'
    """, nativeQuery = true)
List<String> findAuthoritiesByMaTaiKhoan(
        @Param("maTaiKhoan") Long maTaiKhoan);
}
