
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

        Long getCaDuocPhanCong();
        Long getCaChuaBatDau();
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

    interface NhanVienDetailProjection {
        Long getMaNhanVien();
        String getMaNhanVienCode();
        String getHoTen();
        String getVaiTro();
        String getTrangThai();
        java.time.LocalDate getNgayVaoLam();
    }

    interface CaLamDetailProjection {
        String getTenCa();
        java.time.LocalTime getGioBatDau();
        java.time.LocalTime getGioKetThuc();
        String getHoTenNhanVien();
        java.time.LocalDate getNgayLam();
        String getTrangThai();
        java.time.LocalDateTime getBatDauLuc();
        java.time.LocalDateTime getKetThucLuc();
    }

    interface KiemKeDetailProjection {
        Long getMaKiemKe();
        String getSoPhieu();
        java.time.LocalDateTime getNgayKiemKe();
        String getNguoiLap();
        String getTrangThai();
        Long getSoMatHang();
        Long getSoMatHangLech();
    }

    interface KiemKeChiTietProjection {
        String getMaSanPhamCode();
        String getTenSanPham();
        String getTenDonVi();
        String getMaLoCode();
        java.math.BigDecimal getSoLuongHeThong();
        java.math.BigDecimal getSoLuongThucTe();
        java.math.BigDecimal getChenhLech();
        String getLyDoChenhLech();
    }
    interface CanhBaoKhoProjection {
        String getLoaiCanhBao();
        String getMaSanPhamCode();
        String getTenSanPham();
        String getTenDonVi();
        String getMaLoCode();
        java.math.BigDecimal getSoLuong();
        java.math.BigDecimal getMucTonToiThieu();
        java.time.LocalDate getHanSuDung();
    }

    @Query(value = """
        SELECT
            nv.ma_nhan_vien AS maNhanVien,
            nv.ma_nhan_vien_code AS maNhanVienCode,
            nv.ho_ten AS hoTen,
            COALESCE((
                SELECT GROUP_CONCAT(DISTINCT vt.ten_vai_tro
                                    ORDER BY vt.ten_vai_tro SEPARATOR ', ')
                FROM tai_khoan tk
                JOIN tai_khoan_vai_tro tvt ON tvt.ma_tai_khoan = tk.ma_tai_khoan
                JOIN vai_tro vt ON vt.ma_vai_tro = tvt.ma_vai_tro
                WHERE tk.ma_nhan_vien = nv.ma_nhan_vien
                  AND vt.trang_thai = 'HOAT_DONG'
            ), 'Chưa phân vai trò') AS vaiTro,
            nv.trang_thai AS trangThai,
            nv.ngay_vao_lam AS ngayVaoLam
        FROM nhan_vien nv
        WHERE nv.ma_cua_hang = :maCuaHang
        ORDER BY FIELD(nv.trang_thai, 'DANG_LAM', 'TAM_NGHI', 'DA_NGHI'), nv.ho_ten
        """, nativeQuery = true)
    List<NhanVienDetailProjection> getNhanVienDetail(
            @Param("maCuaHang") Long maCuaHang);

    @Query(value = """
        SELECT
            clv.ten_ca AS tenCa,
            clv.gio_bat_dau AS gioBatDau,
            clv.gio_ket_thuc AS gioKetThuc,
            nv.ho_ten AS hoTenNhanVien,
            clt.ngay_lam AS ngayLam,
            CASE
                WHEN clt.trang_thai = 'DANG_MO' AND clt.bat_dau_luc IS NULL THEN 'CHUA_BAT_DAU'
                ELSE clt.trang_thai
            END AS trangThai,
            clt.bat_dau_luc AS batDauLuc,
            clt.ket_thuc_luc AS ketThucLuc
        FROM ca_lam_thuc_te clt
        JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
        JOIN nhan_vien nv ON nv.ma_nhan_vien = clt.ma_nhan_vien
        WHERE clv.ma_cua_hang = :maCuaHang
          AND clt.ngay_lam = :ngay
        ORDER BY clv.gio_bat_dau, nv.ho_ten
        """, nativeQuery = true)
    List<CaLamDetailProjection> getCaLamDetail(
            @Param("maCuaHang") Long maCuaHang,
            @Param("ngay") LocalDate ngay);

    @Query(value = """
        SELECT
            pkk.ma_kiem_ke AS maKiemKe,
            pkk.so_phieu AS soPhieu,
            pkk.ngay_kiem_ke AS ngayKiemKe,
            COALESCE(nv.ho_ten, tk.ten_dang_nhap, 'Không xác định') AS nguoiLap,
            pkk.trang_thai AS trangThai,
            COUNT(ct.ma_ct_kiem_ke) AS soMatHang,
            COUNT(CASE WHEN ct.so_luong_thuc_te <> ct.so_luong_he_thong THEN 1 END) AS soMatHangLech
        FROM phieu_kiem_ke pkk
        JOIN kho k ON k.ma_kho = pkk.ma_kho
        JOIN tai_khoan tk ON tk.ma_tai_khoan = pkk.ma_tao_boi
        LEFT JOIN nhan_vien nv ON nv.ma_nhan_vien = tk.ma_nhan_vien
        LEFT JOIN ct_kiem_ke ct ON ct.ma_kiem_ke = pkk.ma_kiem_ke
        WHERE k.ma_cua_hang = :maCuaHang
        GROUP BY pkk.ma_kiem_ke, pkk.so_phieu, pkk.ngay_kiem_ke,
                 nv.ho_ten, tk.ten_dang_nhap, pkk.trang_thai
        ORDER BY pkk.ngay_kiem_ke DESC
        LIMIT 30
        """, nativeQuery = true)
    List<KiemKeDetailProjection> getKiemKeDetail(
            @Param("maCuaHang") Long maCuaHang);
    @Query(value = """
        SELECT
            sp.ma_san_pham_code AS maSanPhamCode,
            sp.ten_san_pham AS tenSanPham,
            dvt.ten_don_vi AS tenDonVi,
            lh.ma_lo_code AS maLoCode,
            ct.so_luong_he_thong AS soLuongHeThong,
            ct.so_luong_thuc_te AS soLuongThucTe,
            (ct.so_luong_thuc_te - ct.so_luong_he_thong) AS chenhLech,
            ct.ly_do_chenh_lech AS lyDoChenhLech
        FROM ct_kiem_ke ct
        JOIN san_pham sp ON sp.ma_san_pham = ct.ma_san_pham
        JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
        LEFT JOIN lo_hang lh ON lh.ma_lo_hang = ct.ma_lo_hang
        WHERE ct.ma_kiem_ke = :maKiemKe
        ORDER BY sp.ten_san_pham
        """, nativeQuery = true)
    List<KiemKeChiTietProjection> getKiemKeChiTiet(
            @Param("maKiemKe") Long maKiemKe);
    @Query(value = """
        SELECT
            'TON_THAP' AS loaiCanhBao,
            sp.ma_san_pham_code AS maSanPhamCode,
            sp.ten_san_pham AS tenSanPham,
            dvt.ten_don_vi AS tenDonVi,
            NULL AS maLoCode,
            SUM(tk.so_luong) AS soLuong,
            sp.muc_ton_toi_thieu AS mucTonToiThieu,
            NULL AS hanSuDung
        FROM kho k
        JOIN ton_kho tk ON tk.ma_kho = k.ma_kho
        JOIN san_pham sp ON sp.ma_san_pham = tk.ma_san_pham
        JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
        WHERE k.ma_cua_hang = :maCuaHang
          AND k.trang_thai = 'HOAT_DONG'
          AND sp.trang_thai = 'DANG_KINH_DOANH'
        GROUP BY sp.ma_san_pham, sp.ma_san_pham_code,
                 sp.ten_san_pham, dvt.ten_don_vi, sp.muc_ton_toi_thieu
        HAVING SUM(tk.so_luong) <= sp.muc_ton_toi_thieu

        UNION ALL

        SELECT
            CASE WHEN lh.han_su_dung < :ngay THEN 'DA_HET_HAN'
                 ELSE 'SAP_HET_HAN' END AS loaiCanhBao,
            sp.ma_san_pham_code AS maSanPhamCode,
            sp.ten_san_pham AS tenSanPham,
            dvt.ten_don_vi AS tenDonVi,
            lh.ma_lo_code AS maLoCode,
            tk.so_luong AS soLuong,
            NULL AS mucTonToiThieu,
            lh.han_su_dung AS hanSuDung
        FROM kho k
        JOIN ton_kho tk ON tk.ma_kho = k.ma_kho
        JOIN lo_hang lh ON lh.ma_lo_hang = tk.ma_lo_hang
        JOIN san_pham sp ON sp.ma_san_pham = tk.ma_san_pham
        JOIN don_vi_tinh dvt ON dvt.ma_don_vi = sp.ma_don_vi
        WHERE k.ma_cua_hang = :maCuaHang
          AND k.trang_thai = 'HOAT_DONG'
          AND tk.so_luong > 0
          AND lh.han_su_dung IS NOT NULL
          AND (lh.han_su_dung < :ngay
               OR lh.han_su_dung <= DATE_ADD(:ngay, INTERVAL 30 DAY))
        ORDER BY loaiCanhBao, hanSuDung, tenSanPham
        """, nativeQuery = true)
    List<CanhBaoKhoProjection> getCanhBaoKhoDetail(
            @Param("maCuaHang") Long maCuaHang,
            @Param("ngay") LocalDate ngay);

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
            ) AS caDuocPhanCong,

            (
                SELECT COUNT(*)
                FROM ca_lam_thuc_te clt
                JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
                WHERE clv.ma_cua_hang = ch.ma_cua_hang
                  AND clt.ngay_lam = :ngay
                  AND clt.trang_thai = 'DANG_MO'
                  AND clt.bat_dau_luc IS NULL
            ) AS caChuaBatDau,

            (
                SELECT COUNT(*)
                FROM ca_lam_thuc_te clt
                JOIN ca_lam_viec clv ON clv.ma_ca = clt.ma_ca
                WHERE clv.ma_cua_hang = ch.ma_cua_hang
                  AND clt.ngay_lam = :ngay
                  AND clt.trang_thai = 'DANG_MO'
                  AND clt.bat_dau_luc IS NOT NULL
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
