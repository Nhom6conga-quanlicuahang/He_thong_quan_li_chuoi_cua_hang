
package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.entity.CuaHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DirectorMonitoringRepository
        extends JpaRepository<CuaHang, Long> {

    interface StoreMonitoringProjection {
        Long getMaCuaHang();
        String getMaCuaHangCode();
        String getTenCuaHang();
        String getTenKhuVuc();
        String getTrangThaiCuaHang();

        Long getSoKhoHoatDong();

        Long getNhanVienDangLam();
        Long getNhanVienTamNghi();
        Long getNhanVienDaNghi();

        Long getCaDangMo();
        Long getCaChoXacNhan();
        Long getCaDaDong();

        Long getSanPhamTonThap();
        Long getLoHangSapHetHan();
        Long getLoHangDaHetHan();

        Long getPhieuHangHongChoDuyet();
        Long getPhieuKiemKeChoXuLy();

        Long getPhieuNhapTrongTuan();
        Long getPhieuXuatTrongTuan();
    }

    @Query(value = """
        SELECT
            ch.ma_cua_hang AS maCuaHang,
            ch.ma_cua_hang_code AS maCuaHangCode,
            ch.ten_cua_hang AS tenCuaHang,
            kv.ten_khu_vuc AS tenKhuVuc,
            ch.trang_thai AS trangThaiCuaHang,

            (
                SELECT COUNT(*)
                FROM kho k
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND k.trang_thai = 'HOAT_DONG'
            ) AS soKhoHoatDong,

            (
                SELECT COUNT(*)
                FROM nhan_vien nv
                WHERE nv.ma_cua_hang = ch.ma_cua_hang
                  AND nv.trang_thai = 'DANG_LAM'
            ) AS nhanVienDangLam,

            (
                SELECT COUNT(*)
                FROM nhan_vien nv
                WHERE nv.ma_cua_hang = ch.ma_cua_hang
                  AND nv.trang_thai = 'TAM_NGHI'
            ) AS nhanVienTamNghi,

            (
                SELECT COUNT(*)
                FROM nhan_vien nv
                WHERE nv.ma_cua_hang = ch.ma_cua_hang
                  AND nv.trang_thai = 'DA_NGHI'
            ) AS nhanVienDaNghi,

            (
                SELECT COUNT(*)
                FROM ca_lam_thuc_te clt
                JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
                WHERE clv.ma_cua_hang = ch.ma_cua_hang
                  AND clt.ngay_lam = :ngay
                  AND clt.trang_thai = 'DANG_MO'
            ) AS caDangMo,

            (
                SELECT COUNT(*)
                FROM ca_lam_thuc_te clt
                JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
                WHERE clv.ma_cua_hang = ch.ma_cua_hang
                  AND clt.ngay_lam = :ngay
                  AND clt.trang_thai = 'CHO_XAC_NHAN'
            ) AS caChoXacNhan,

            (
                SELECT COUNT(*)
                FROM ca_lam_thuc_te clt
                JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
                WHERE clv.ma_cua_hang = ch.ma_cua_hang
                  AND clt.ngay_lam = :ngay
                  AND clt.trang_thai = 'DA_DONG'
            ) AS caDaDong,

            (
                SELECT COUNT(DISTINCT tk.ma_san_pham)
                FROM kho k
                JOIN ton_kho tk ON tk.ma_kho = k.ma_kho
                JOIN san_pham sp ON sp.ma_san_pham = tk.ma_san_pham
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND k.trang_thai = 'HOAT_DONG'
                  AND sp.trang_thai = 'DANG_KINH_DOANH'
                  AND (
                      SELECT COALESCE(SUM(tk2.so_luong), 0)
                      FROM ton_kho tk2
                      WHERE tk2.ma_kho = k.ma_kho
                        AND tk2.ma_san_pham = sp.ma_san_pham
                  ) <= sp.muc_ton_toi_thieu
            ) AS sanPhamTonThap,

            (
                SELECT COUNT(DISTINCT lh.ma_lo_hang)
                FROM kho k
                JOIN ton_kho tk ON tk.ma_kho = k.ma_kho
                JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND tk.so_luong > 0
                  AND lh.han_su_dung >= :ngay
                  AND lh.han_su_dung <= DATE_ADD(:ngay, INTERVAL 30 DAY)
            ) AS loHangSapHetHan,

            (
                SELECT COUNT(DISTINCT lh.ma_lo_hang)
                FROM kho k
                JOIN ton_kho tk ON tk.ma_kho = k.ma_kho
                JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND tk.so_luong > 0
                  AND lh.han_su_dung < :ngay
            ) AS loHangDaHetHan,

            (
                SELECT COUNT(*)
                FROM phieu_hang_hong phh
                JOIN kho k ON k.ma_kho = phh.ma_kho
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND phh.trang_thai = 'CHO_DUYET'
            ) AS phieuHangHongChoDuyet,

            (
                SELECT COUNT(*)
                FROM phieu_kiem_ke pkk
                JOIN kho k ON k.ma_kho = pkk.ma_kho
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND pkk.trang_thai IN ('NHAP', 'CHO_DUYET')
            ) AS phieuKiemKeChoXuLy,

            (
                SELECT COUNT(*)
                FROM phieu_nhap pn
                JOIN kho k ON k.ma_kho = pn.ma_kho
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND pn.trang_thai = 'DA_XAC_NHAN'
                  AND pn.ngay_nhap >= :tuLuc
                  AND pn.ngay_nhap < :denLuc
            ) AS phieuNhapTrongTuan,

            (
                SELECT COUNT(*)
                FROM phieu_xuat px
                JOIN kho k ON k.ma_kho = px.ma_kho
                WHERE k.ma_cua_hang = ch.ma_cua_hang
                  AND px.trang_thai = 'DA_XAC_NHAN'
                  AND px.ngay_xuat >= :tuLuc
                  AND px.ngay_xuat < :denLuc
            ) AS phieuXuatTrongTuan

        FROM cua_hang ch
        LEFT JOIN khu_vuc kv ON kv.ma_khu_vuc = ch.ma_khu_vuc
        ORDER BY ch.ma_cua_hang_code
        """, nativeQuery = true)
    List<StoreMonitoringProjection> getStoreMonitoring(
            @Param("ngay") LocalDate ngay,
            @Param("tuLuc") LocalDateTime tuLuc,
            @Param("denLuc") LocalDateTime denLuc
    );
}
