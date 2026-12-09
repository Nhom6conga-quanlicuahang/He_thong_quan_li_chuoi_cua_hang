
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.dto.SupplierDebtSummaryDTO;
import com.nhom6conga.foodchain.modules.director.dto.SupplierDebtDetailDTO;
import com.nhom6conga.foodchain.modules.director.dto.SupplierPaymentDetailDTO;
import com.nhom6conga.foodchain.modules.director.entity.HoaDon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DirectorSupplierDebtRepository
        extends JpaRepository<HoaDon, Long> {

    // Tổng hợp công nợ theo nhà cung cấp
    @Query(value = """
        SELECT
            ncc.ma_nha_cung_cap AS maNhaCungCap,
            ncc.ma_ncc_code AS maNccCode,
            ncc.ten_nha_cung_cap AS tenNhaCungCap,

            COALESCE(SUM(cn.tong_phai_tra), 0) AS tongPhaiTra,
            COALESCE(SUM(cn.da_thanh_toan), 0) AS daThanhToan,
            COALESCE(SUM(cn.con_phai_tra), 0) AS conPhaiTra,

            COUNT(DISTINCT pn.ma_phieu_nhap) AS soPhieuNhap,

            SUM(
                CASE
                    WHEN cn.con_phai_tra > 0 THEN 1
                    ELSE 0
                END
            ) AS soKhoanNo

        FROM cong_no_ncc cn

        JOIN nha_cung_cap ncc
            ON cn.ma_nha_cung_cap = ncc.ma_nha_cung_cap

        JOIN phieu_nhap pn
            ON cn.ma_phieu_nhap = pn.ma_phieu_nhap

        WHERE pn.loai_nhap = 'MUA_NCC'
          AND pn.trang_thai = 'DA_XAC_NHAN'
          AND pn.ngay_nhap >= :tuNgay
          AND pn.ngay_nhap < :denNgay

        GROUP BY
            ncc.ma_nha_cung_cap,
            ncc.ma_ncc_code,
            ncc.ten_nha_cung_cap

        ORDER BY conPhaiTra DESC
        """, nativeQuery = true)
    List<SupplierDebtSummaryDTO> getDebtSummary(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );

    // Chi tiết từng khoản công nợ theo phiếu nhập
    @Query(value = """
        SELECT
            pn.so_chung_tu AS soChungTu,

            DATE_FORMAT(
                pn.ngay_nhap,
                '%d/%m/%Y %H:%i'
            ) AS ngayNhap,

            ncc.ma_ncc_code AS maNccCode,
            ncc.ten_nha_cung_cap AS tenNhaCungCap,

            cn.tong_phai_tra AS tongPhaiTra,
            cn.da_thanh_toan AS daThanhToan,
            cn.con_phai_tra AS conPhaiTra,
            cn.trang_thai AS trangThai

        FROM cong_no_ncc cn

        JOIN nha_cung_cap ncc
            ON cn.ma_nha_cung_cap = ncc.ma_nha_cung_cap

        JOIN phieu_nhap pn
            ON cn.ma_phieu_nhap = pn.ma_phieu_nhap

        WHERE pn.loai_nhap = 'MUA_NCC'
          AND pn.trang_thai = 'DA_XAC_NHAN'
          AND pn.ngay_nhap >= :tuNgay
          AND pn.ngay_nhap < :denNgay

        ORDER BY pn.ngay_nhap DESC
        """, nativeQuery = true)
    List<SupplierDebtDetailDTO> getDebtDetails(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );

    // Lịch sử thanh toán đã được xác nhận
    @Query(value = """
        SELECT
            tt.so_phieu_chi AS soPhieuChi,

            DATE_FORMAT(
                tt.ngay_thanh_toan,
                '%d/%m/%Y %H:%i'
            ) AS ngayThanhToan,

            ncc.ma_ncc_code AS maNccCode,
            ncc.ten_nha_cung_cap AS tenNhaCungCap,

            tt.so_tien AS soTien,
            COALESCE(tt.ma_giao_dich_ngan_hang, '') AS maGiaoDichNganHang,
            tt.trang_thai AS trangThai

        FROM thanh_toan_ncc tt

        JOIN cong_no_ncc cn
            ON tt.ma_cong_no = cn.ma_cong_no

        JOIN nha_cung_cap ncc
            ON cn.ma_nha_cung_cap = ncc.ma_nha_cung_cap

        WHERE tt.trang_thai = 'DA_XAC_NHAN'
          AND tt.ngay_thanh_toan >= :tuNgay
          AND tt.ngay_thanh_toan < :denNgay

        ORDER BY tt.ngay_thanh_toan DESC
        """, nativeQuery = true)
    List<SupplierPaymentDetailDTO> getPaymentDetails(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );
}
