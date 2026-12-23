package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtKiemKe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface CtKiemKeRepository
        extends JpaRepository<CtKiemKe, Long> {

    // Lấy danh sách chi tiết kiểm kê theo mã phiếu
    List<CtKiemKe> findByMaKiemKe(Long maKiemKe);

    @Query(value = """
            SELECT ct.ma_san_pham AS maSanPham,
                   sp.ma_san_pham_code AS maSanPhamCode,
                   sp.ten_san_pham AS tenSanPham,
                   dv.ten_don_vi AS donVi,
                   lh.ma_lo_code AS maLoCode,
                   ct.so_luong_he_thong AS soLuongHeThong,
                   ct.so_luong_thuc_te AS soLuongThucTe,
                   ct.so_luong_thuc_te - ct.so_luong_he_thong AS chenhLech,
                   ct.ly_do_chenh_lech AS lyDoChenhLech
            FROM ct_kiem_ke ct
            JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
            JOIN don_vi_tinh dv ON dv.ma_don_vi = sp.ma_don_vi
            LEFT JOIN lo_hang lh ON lh.ma_lo_hang = ct.ma_lo_hang
            WHERE ct.ma_kiem_ke = :maKiemKe
            ORDER BY sp.ten_san_pham, lh.ma_lo_code
            """, nativeQuery = true)
    List<ChiTietKiemKeView> findChiTietHienThi(@Param("maKiemKe") Long maKiemKe);
}
