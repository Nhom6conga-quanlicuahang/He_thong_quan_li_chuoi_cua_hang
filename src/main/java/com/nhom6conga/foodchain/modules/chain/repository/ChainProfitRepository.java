package com.nhom6conga.foodchain.modules.chain.repository;

import com.nhom6conga.foodchain.modules.chain.dto.ChainProfitDTO;
import com.nhom6conga.foodchain.modules.director.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChainProfitRepository extends JpaRepository<HoaDon, Long> {

    /** Lợi nhuận toàn chuỗi/theo khu vực, đã điều chỉnh các khoản hoàn thành công. */
    @Query(value = """
        WITH gia_nhap AS (
            SELECT ctn.ma_san_pham,
                   SUM(ctn.thanh_tien) / NULLIF(SUM(ctn.so_luong), 0)
                       AS gia_nhap_binh_quan
            FROM phieu_nhap pn
            JOIN ct_phieu_nhap ctn ON pn.ma_phieu_nhap = ctn.ma_phieu_nhap
            WHERE pn.trang_thai = 'DA_XAC_NHAN'
              AND pn.loai_nhap = 'MUA_NCC'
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
        gia_von AS (
            SELECT hd.ma_cua_hang,
                   SUM(CASE WHEN gn.gia_nhap_binh_quan IS NOT NULL
                            THEN GREATEST(cthd.so_luong - COALESCE(st.so_luong_tra, 0), 0)
                                 * gn.gia_nhap_binh_quan
                            ELSE 0 END) AS gia_von,
                   SUM(CASE WHEN gn.gia_nhap_binh_quan IS NULL
                                  AND GREATEST(cthd.so_luong - COALESCE(st.so_luong_tra, 0), 0) > 0
                            THEN 1 ELSE 0 END) AS so_dong_thieu_gia_von
            FROM hoa_don hd
            JOIN ct_hoa_don cthd ON hd.ma_hoa_don = cthd.ma_hoa_don
            LEFT JOIN gia_nhap gn ON gn.ma_san_pham = cthd.ma_san_pham
            LEFT JOIN so_luong_tra st ON st.ma_ct_hoa_don = cthd.ma_ct_hoa_don
            WHERE hd.trang_thai IN ('DA_THANH_TOAN', 'HOAN_MOT_PHAN', 'DA_HOAN')
              AND hd.ngay_lap >= :tuNgay AND hd.ngay_lap < :denNgay
            GROUP BY hd.ma_cua_hang
        ),
        chi_phi AS (
            SELECT pc.ma_cua_hang,
                   SUM(CASE WHEN LOWER(pc.noi_dung) LIKE '%thuê mặt bằng%'
                            THEN pc.so_tien ELSE 0 END) AS chi_phi_thue_mat_bang,
                   SUM(CASE WHEN LOWER(pc.noi_dung) LIKE '%điện nước%'
                            THEN pc.so_tien ELSE 0 END) AS chi_phi_dien_nuoc,
                   SUM(CASE WHEN LOWER(pc.noi_dung) NOT LIKE '%thuê mặt bằng%'
                                  AND LOWER(pc.noi_dung) NOT LIKE '%điện nước%'
                            THEN pc.so_tien ELSE 0 END) AS chi_phi_khac,
                   SUM(pc.so_tien) AS chi_phi_hoat_dong
            FROM phieu_chi pc
            WHERE pc.trang_thai = 'DA_CHI'
              AND pc.loai_chi = 'CHI_PHI_HOAT_DONG'
              AND pc.ngay_chi >= :tuNgay AND pc.ngay_chi < :denNgay
            GROUP BY pc.ma_cua_hang
        )
        SELECT ch.ma_cua_hang AS maCuaHang,
               kv.ten_khu_vuc AS tenKhuVuc,
               ch.ten_cua_hang AS tenCuaHang,
               COALESCE(dt.doanh_thu, 0) AS doanhThu,
               COALESCE(gv.gia_von, 0) AS giaVon,
               COALESCE(cp.chi_phi_thue_mat_bang, 0) AS chiPhiThueMatBang,
               COALESCE(cp.chi_phi_dien_nuoc, 0) AS chiPhiDienNuoc,
               COALESCE(cp.chi_phi_khac, 0) AS chiPhiKhac,
               COALESCE(cp.chi_phi_hoat_dong, 0) AS chiPhiHoatDong,
               CASE WHEN COALESCE(gv.so_dong_thieu_gia_von, 0) = 0
                    THEN COALESCE(dt.doanh_thu, 0) - COALESCE(gv.gia_von, 0)
                    ELSE NULL END AS loiNhuanGop,
               CASE WHEN COALESCE(gv.so_dong_thieu_gia_von, 0) = 0
                    THEN COALESCE(dt.doanh_thu, 0) - COALESCE(gv.gia_von, 0)
                         - COALESCE(cp.chi_phi_hoat_dong, 0)
                    ELSE NULL END AS loiNhuanTamTinh,
               COALESCE(gv.so_dong_thieu_gia_von, 0) AS soDongThieuGiaVon
        FROM cua_hang ch
        JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
        LEFT JOIN doanh_thu dt ON ch.ma_cua_hang = dt.ma_cua_hang
        LEFT JOIN gia_von gv ON ch.ma_cua_hang = gv.ma_cua_hang
        LEFT JOIN chi_phi cp ON ch.ma_cua_hang = cp.ma_cua_hang
        WHERE (:xemToanChuoi = true OR ch.ma_khu_vuc IN (:maKhuVucList))
        ORDER BY kv.ten_khu_vuc, ch.ten_cua_hang
        """, nativeQuery = true)
    List<ChainProfitDTO> getProfitByStore(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList
    );
}
