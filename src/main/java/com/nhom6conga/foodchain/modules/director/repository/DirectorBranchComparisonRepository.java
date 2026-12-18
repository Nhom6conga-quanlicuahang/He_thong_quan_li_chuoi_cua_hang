package com.nhom6conga.foodchain.modules.director.repository;

import com.nhom6conga.foodchain.modules.director.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DirectorBranchComparisonRepository extends JpaRepository<HoaDon, Long> {

    interface BranchComparisonProjection {
        Long getMaCuaHang();
        String getMaCuaHangCode();
        String getTenCuaHang();
        BigDecimal getDoanhThu();
        BigDecimal getGiaVon();
        BigDecimal getChiPhi();
        Long getSoDongThieuGiaVon();
    }

    @Query(value = """
        WITH gia_von_trung_binh AS (
            SELECT ctn.ma_san_pham,
                   SUM(ctn.thanh_tien) / NULLIF(SUM(ctn.so_luong), 0) AS don_gia_von
            FROM ct_phieu_nhap ctn
            JOIN phieu_nhap pn ON pn.ma_phieu_nhap = ctn.ma_phieu_nhap
            WHERE pn.loai_nhap = 'MUA_NCC'
              AND pn.trang_thai = 'DA_XAC_NHAN'
              AND pn.ngay_nhap < :denNgay
            GROUP BY ctn.ma_san_pham
        ),
        hoan_tien AS (
            SELECT pt.ma_hoa_don, SUM(pht.so_tien) AS tong_hoan
            FROM phieu_tra_hang pt
            JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
            WHERE pht.trang_thai = 'DA_HOAN'
            GROUP BY pt.ma_hoa_don
        ),
        so_luong_tra AS (
            SELECT ctr.ma_ct_hoa_don, SUM(ctr.so_luong_tra) AS so_luong_tra
            FROM ct_tra_hang ctr
            JOIN phieu_tra_hang pt ON pt.ma_tra_hang = ctr.ma_tra_hang
            JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
            WHERE pht.trang_thai = 'DA_HOAN'
            GROUP BY ctr.ma_ct_hoa_don
        ),
        doanh_thu AS (
            SELECT hd.ma_cua_hang,
                   SUM(hd.tong_thanh_toan - COALESCE(ht.tong_hoan, 0)) AS doanh_thu
            FROM hoa_don hd
            LEFT JOIN hoan_tien ht ON ht.ma_hoa_don = hd.ma_hoa_don
            WHERE hd.trang_thai IN ('DA_THANH_TOAN', 'HOAN_MOT_PHAN', 'DA_HOAN')
              AND hd.ngay_lap >= :tuNgay AND hd.ngay_lap < :denNgay
            GROUP BY hd.ma_cua_hang
        ),
        gia_von_ban AS (
            SELECT hd.ma_cua_hang,
                   SUM(GREATEST(cthd.so_luong - COALESCE(st.so_luong_tra, 0), 0)
                       * COALESCE(gv.don_gia_von, 0)) AS gia_von,
                   SUM(CASE WHEN gv.don_gia_von IS NULL
                                  AND GREATEST(cthd.so_luong - COALESCE(st.so_luong_tra, 0), 0) > 0
                            THEN 1 ELSE 0 END) AS so_dong_thieu_gia_von
            FROM hoa_don hd
            JOIN ct_hoa_don cthd ON cthd.ma_hoa_don = hd.ma_hoa_don
            LEFT JOIN gia_von_trung_binh gv ON gv.ma_san_pham = cthd.ma_san_pham
            LEFT JOIN so_luong_tra st ON st.ma_ct_hoa_don = cthd.ma_ct_hoa_don
            WHERE hd.trang_thai IN ('DA_THANH_TOAN', 'HOAN_MOT_PHAN', 'DA_HOAN')
              AND hd.ngay_lap >= :tuNgay AND hd.ngay_lap < :denNgay
            GROUP BY hd.ma_cua_hang
        ),
        chi_phi AS (
            SELECT pc.ma_cua_hang, SUM(pc.so_tien) AS chi_phi
            FROM phieu_chi pc
            WHERE pc.loai_chi = 'CHI_PHI_HOAT_DONG'
              AND pc.trang_thai = 'DA_CHI'
              AND pc.ngay_chi >= :tuNgay AND pc.ngay_chi < :denNgay
            GROUP BY pc.ma_cua_hang
        )
        SELECT ch.ma_cua_hang AS maCuaHang,
               ch.ma_cua_hang_code AS maCuaHangCode,
               ch.ten_cua_hang AS tenCuaHang,
               COALESCE(dt.doanh_thu, 0) AS doanhThu,
               COALESCE(gv.gia_von, 0) AS giaVon,
               COALESCE(cp.chi_phi, 0) AS chiPhi,
               COALESCE(gv.so_dong_thieu_gia_von, 0) AS soDongThieuGiaVon
        FROM cua_hang ch
        LEFT JOIN doanh_thu dt ON dt.ma_cua_hang = ch.ma_cua_hang
        LEFT JOIN gia_von_ban gv ON gv.ma_cua_hang = ch.ma_cua_hang
        LEFT JOIN chi_phi cp ON cp.ma_cua_hang = ch.ma_cua_hang
        ORDER BY ch.ma_cua_hang_code
        """, nativeQuery = true)
    List<BranchComparisonProjection> compareBranches(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay
    );
}
