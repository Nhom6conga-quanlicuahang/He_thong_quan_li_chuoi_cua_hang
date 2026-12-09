
package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.BienDongTonKho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BienDongTonKhoRepository
        extends JpaRepository<BienDongTonKho, Long> {

    // Thống kê nhập, xuất và điều chỉnh theo từng sản phẩm
    @Query(value = """
        SELECT
            ma_san_pham,
            SUM(CASE
                WHEN loai_bien_dong = 'NHAP'
                THEN so_luong_thay_doi ELSE 0
            END) AS tong_nhap,
            SUM(CASE
                WHEN loai_bien_dong = 'XUAT'
                THEN ABS(so_luong_thay_doi) ELSE 0
            END) AS tong_xuat,
            SUM(CASE
                WHEN loai_bien_dong = 'DIEU_CHINH'
                THEN so_luong_thay_doi ELSE 0
            END) AS tong_dieu_chinh
        FROM bien_dong_ton_kho
        WHERE ma_kho = :maKho
          AND thoi_diem >= :tuNgay
          AND thoi_diem < :denNgay
        GROUP BY ma_san_pham
        """, nativeQuery = true)
    List<Object[]> thongKeNhapXuatDieuChinh(
            @Param("maKho") Long maKho,
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );

    // Lấy lịch sử biến động của một kho, mới nhất trước
    List<BienDongTonKho> findByMaKhoOrderByThoiDiemDesc(Long maKho);
}
