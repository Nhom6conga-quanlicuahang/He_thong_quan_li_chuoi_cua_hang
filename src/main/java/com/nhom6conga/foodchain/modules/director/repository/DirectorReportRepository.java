
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.dto.RevenueByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.RevenueChartDTO;
import com.nhom6conga.foodchain.modules.director.dto.PaymentMethodSummaryDTO;

import com.nhom6conga.foodchain.modules.director.dto.KhuVucOptionDTO;

import com.nhom6conga.foodchain.modules.director.entity.HoaDon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDateTime;
import java.util.List;


public interface DirectorReportRepository
        extends JpaRepository<HoaDon, Long> {

    @Query(value = """
        SELECT tt.phuong_thuc AS phuongThuc,
               COUNT(tt.ma_thanh_toan) AS soGiaoDich,
               COALESCE(SUM(tt.so_tien), 0) AS tongTien
        FROM thanh_toan tt
        JOIN hoa_don hd ON hd.ma_hoa_don = tt.ma_hoa_don
        JOIN cua_hang ch ON ch.ma_cua_hang = hd.ma_cua_hang
        JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
        WHERE tt.trang_thai = 'DA_THANH_TOAN'
          AND hd.ngay_lap >= :tuNgay
          AND hd.ngay_lap < :denNgay
          AND (:maKhuVuc IS NULL OR kv.ma_khu_vuc = :maKhuVuc)
        GROUP BY tt.phuong_thuc
        ORDER BY tt.phuong_thuc
        """, nativeQuery = true)
    List<PaymentMethodSummaryDTO> getPaymentMethodSummary(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("maKhuVuc") Long maKhuVuc
    );

    /**
     * Báo cáo doanh thu thực tế theo từng cửa hàng.
     * Có thể lọc theo khu vực và khoảng thời gian.
     * Doanh thu đã trừ các khoản hoàn tiền thành công.
     */
    @Query(value = """
        SELECT
            ch.ten_cua_hang AS tenCuaHang,
            kv.ten_khu_vuc AS tenKhuVuc,
            COUNT(hd.ma_hoa_don) AS soHoaDon,
            SUM(
                hd.tong_thanh_toan
                - COALESCE(ht.tong_hoan, 0)
            ) AS tongDoanhThu

        FROM hoa_don hd

        JOIN cua_hang ch
            ON hd.ma_cua_hang = ch.ma_cua_hang

        JOIN khu_vuc kv
            ON ch.ma_khu_vuc = kv.ma_khu_vuc

        LEFT JOIN (
            SELECT
                pt.ma_hoa_don,
                SUM(pht.so_tien) AS tong_hoan
            FROM phieu_tra_hang pt
            JOIN phieu_hoan_tien pht
                ON pt.ma_tra_hang = pht.ma_tra_hang
            WHERE pht.trang_thai = 'DA_HOAN'
            GROUP BY pt.ma_hoa_don
        ) ht
            ON hd.ma_hoa_don = ht.ma_hoa_don

        WHERE hd.trang_thai IN (
            'DA_THANH_TOAN',
            'HOAN_MOT_PHAN',
            'DA_HOAN'
        )
        AND hd.ngay_lap >= :tuNgay
        AND hd.ngay_lap < :denNgay
        AND (
            :maKhuVuc IS NULL
            OR kv.ma_khu_vuc = :maKhuVuc
        )

        GROUP BY
            ch.ma_cua_hang,
            ch.ten_cua_hang,
            kv.ma_khu_vuc,
            kv.ten_khu_vuc

        ORDER BY tongDoanhThu DESC
        """, nativeQuery = true)
    List<RevenueByStoreDTO> getRevenueByStore(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("maKhuVuc") Long maKhuVuc
    );

    /**
     * Báo cáo doanh thu theo từng ngày.
     * Có thể lọc theo khu vực và khoảng thời gian.
     */

    @Query(value = """
        SELECT
            CASE
                WHEN :nhomTheo = 'GIO'
                    THEN DATE_FORMAT(hd.ngay_lap, '%H:00')
                WHEN :nhomTheo = 'NGAY'
                    THEN DATE_FORMAT(hd.ngay_lap, '%d/%m')
                ELSE DATE_FORMAT(hd.ngay_lap, '%m/%Y')
            END AS nhan,

            SUM(
                hd.tong_thanh_toan
                - COALESCE(ht.tong_hoan, 0)
            ) AS tongDoanhThu

        FROM hoa_don hd

        LEFT JOIN (
            SELECT
                pt.ma_hoa_don,
                SUM(pht.so_tien) AS tong_hoan
            FROM phieu_tra_hang pt
            JOIN phieu_hoan_tien pht
                ON pt.ma_tra_hang = pht.ma_tra_hang
            WHERE pht.trang_thai = 'DA_HOAN'
            GROUP BY pt.ma_hoa_don
        ) ht
            ON hd.ma_hoa_don = ht.ma_hoa_don

        JOIN cua_hang ch
            ON hd.ma_cua_hang = ch.ma_cua_hang

        JOIN khu_vuc kv
            ON ch.ma_khu_vuc = kv.ma_khu_vuc

        WHERE hd.trang_thai IN (
            'DA_THANH_TOAN',
            'HOAN_MOT_PHAN',
            'DA_HOAN'
        )
        AND hd.ngay_lap >= :tuNgay
        AND hd.ngay_lap < :denNgay
        AND (
            :maKhuVuc IS NULL
            OR kv.ma_khu_vuc = :maKhuVuc
        )

        GROUP BY
            CASE
                WHEN :nhomTheo = 'GIO'
                    THEN DATE_FORMAT(hd.ngay_lap, '%H:00')
                WHEN :nhomTheo = 'NGAY'
                    THEN DATE_FORMAT(hd.ngay_lap, '%d/%m')
                ELSE DATE_FORMAT(hd.ngay_lap, '%m/%Y')
            END

        ORDER BY MIN(hd.ngay_lap)
        """, nativeQuery = true)
    List<RevenueChartDTO> getRevenueChart(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("maKhuVuc") Long maKhuVuc,
            @Param("nhomTheo") String nhomTheo
    );


    @Query(value = """
        SELECT
            ma_khu_vuc AS maKhuVuc,
            ten_khu_vuc AS tenKhuVuc
        FROM khu_vuc
        WHERE trang_thai = 'HOAT_DONG'
        ORDER BY ten_khu_vuc
        """, nativeQuery = true)
    List<KhuVucOptionDTO> getAllKhuVuc();
    /**
     * Đếm số cửa hàng đang hoạt động.
     * Nếu có chọn khu vực thì chỉ đếm cửa hàng thuộc khu vực đó.
     */
    @Query(value = """
        SELECT COUNT(*)
        FROM cua_hang ch
        WHERE ch.trang_thai = 'HOAT_DONG'
        AND (
            :maKhuVuc IS NULL
            OR ch.ma_khu_vuc = :maKhuVuc
        )
        """, nativeQuery = true)
    Long countCuaHangHoatDong(
            @Param("maKhuVuc") Long maKhuVuc
    );
    @Query(value = """
        SELECT COUNT(DISTINCT lh.ma_lo_hang)
        FROM lo_hang lh
        JOIN ton_kho tk
            ON tk.ma_lo_hang = lh.ma_lo_hang
        JOIN kho k
            ON k.ma_kho = lh.ma_kho
        JOIN cua_hang ch
            ON ch.ma_cua_hang = k.ma_cua_hang
        JOIN khu_vuc kv
            ON kv.ma_khu_vuc = ch.ma_khu_vuc
        WHERE lh.trang_thai = 'DANG_SU_DUNG'
        AND lh.han_su_dung IS NOT NULL
        AND lh.han_su_dung >= CURDATE()
        AND lh.han_su_dung <= DATE_ADD(CURDATE(), INTERVAL 15 DAY)
        AND tk.so_luong > 0
        AND (:maKhuVuc IS NULL
            OR kv.ma_khu_vuc = :maKhuVuc)
        """, nativeQuery = true)
    Long countLoHangSapHetHan(
        @Param("maKhuVuc") Long maKhuVuc
    );
    /**
     * Lấy danh sách chi tiết các lô hàng sắp hết hạn.
     */
    @Query(value = """
        SELECT
            lh.ma_lo_code AS maLoCode,
            sp.ma_san_pham_code AS maSanPhamCode,
            sp.ten_san_pham AS tenSanPham,
            dv.ten_don_vi AS tenDonVi,
            lh.han_su_dung AS hanSuDung,
            tk.so_luong AS soLuong,
            k.ten_kho AS tenKho,
            ch.ten_cua_hang AS tenCuaHang,
            kv.ten_khu_vuc AS tenKhuVuc

        FROM lo_hang lh

        JOIN san_pham sp
            ON sp.ma_san_pham = lh.ma_san_pham

        JOIN don_vi_tinh dv
            ON dv.ma_don_vi = sp.ma_don_vi

        JOIN ton_kho tk
            ON tk.ma_lo_hang = lh.ma_lo_hang
            AND tk.ma_kho = lh.ma_kho
            AND tk.ma_san_pham = lh.ma_san_pham

        JOIN kho k
            ON k.ma_kho = lh.ma_kho

        JOIN cua_hang ch
            ON ch.ma_cua_hang = k.ma_cua_hang

        JOIN khu_vuc kv
            ON kv.ma_khu_vuc = ch.ma_khu_vuc

        WHERE lh.trang_thai = 'DANG_SU_DUNG'
        AND lh.han_su_dung IS NOT NULL
        AND lh.han_su_dung >= CURDATE()
        AND lh.han_su_dung <= DATE_ADD(CURDATE(), INTERVAL 15 DAY)
        AND tk.so_luong > 0
        AND (
            :maKhuVuc IS NULL
            OR kv.ma_khu_vuc = :maKhuVuc
        )

        ORDER BY lh.han_su_dung ASC
        """, nativeQuery = true)

    List<ExpiryLotDetailProjection> getLoHangSapHetHan(
        @Param("maKhuVuc") Long maKhuVuc
    );
    /**
     * Projection nhận dữ liệu chi tiết lô hàng.
     */
    interface ExpiryLotDetailProjection {
        String getMaLoCode();
        String getMaSanPhamCode();
        String getTenSanPham();
        String getTenDonVi();
        java.time.LocalDate getHanSuDung();
        java.math.BigDecimal getSoLuong();
        String getTenKho();
        String getTenCuaHang();
        String getTenKhuVuc();
    }
}
