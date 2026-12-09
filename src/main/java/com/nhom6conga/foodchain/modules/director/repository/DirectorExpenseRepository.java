
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.dto.ExpenseByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.ExpenseDetailDTO;
import com.nhom6conga.foodchain.modules.director.entity.HoaDon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DirectorExpenseRepository
        extends JpaRepository<HoaDon, Long> {

    /**
     * Tổng hợp 4 loại chi theo từng cửa hàng.
     */
    @Query(value = """
        SELECT
            ch.ma_cua_hang AS maCuaHang,
            ch.ten_cua_hang AS tenCuaHang,

            COALESCE(SUM(
                CASE WHEN pc.loai_chi = 'NHA_CUNG_CAP'
                THEN pc.so_tien ELSE 0 END
            ), 0) AS chiNhaCungCap,

            COALESCE(SUM(
                CASE WHEN pc.loai_chi = 'CHI_PHI_HOAT_DONG'
                THEN pc.so_tien ELSE 0 END
            ), 0) AS chiPhiHoatDong,

            COALESCE(SUM(
                CASE WHEN pc.loai_chi = 'HOAN_TIEN'
                THEN pc.so_tien ELSE 0 END
            ), 0) AS hoanTien,

            COALESCE(SUM(
                CASE WHEN pc.loai_chi = 'KHAC'
                THEN pc.so_tien ELSE 0 END
            ), 0) AS chiKhac,

            COALESCE(SUM(pc.so_tien), 0) AS tongChi,

            COUNT(pc.ma_phieu_chi) AS soPhieuChi

        FROM cua_hang ch

        LEFT JOIN phieu_chi pc
            ON ch.ma_cua_hang = pc.ma_cua_hang
            AND pc.trang_thai = 'DA_CHI'
            AND pc.ngay_chi >= :tuNgay
            AND pc.ngay_chi < :denNgay

        GROUP BY
            ch.ma_cua_hang,
            ch.ten_cua_hang

        ORDER BY ch.ma_cua_hang
        """, nativeQuery = true)
    List<ExpenseByStoreDTO> getExpenseByStore(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );

    /**
     * Danh sách chi tiết các phiếu đã thực chi.
     */
    @Query(value = """
        SELECT
            pc.so_phieu_chi AS soPhieuChi,

            DATE_FORMAT(
                pc.ngay_chi,
                '%d/%m/%Y %H:%i'
            ) AS ngayChi,

            ch.ten_cua_hang AS tenCuaHang,

            pc.loai_chi AS loaiChi,

            COALESCE(pc.noi_dung, '') AS noiDung,

            pc.so_tien AS soTien,

            pc.phuong_thuc AS phuongThuc

        FROM phieu_chi pc

        JOIN cua_hang ch
            ON pc.ma_cua_hang = ch.ma_cua_hang

        WHERE pc.trang_thai = 'DA_CHI'
          AND pc.ngay_chi >= :tuNgay
          AND pc.ngay_chi < :denNgay

        ORDER BY pc.ngay_chi DESC
        """, nativeQuery = true)
    List<ExpenseDetailDTO> getExpenseDetails(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );
}
