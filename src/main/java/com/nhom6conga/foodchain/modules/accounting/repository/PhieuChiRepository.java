package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PhieuChiRepository extends JpaRepository<PhieuChi, Long> {
    interface PhieuChiHienThi {
        Long getMaPhieuChi();
        String getSoPhieuChi();
        String getTenCuaHang();
        String getTenNguoiLap();
        String getChucVu();
        String getLoaiChi();
        BigDecimal getSoTien();
        String getPhuongThuc();
        LocalDateTime getNgayChi();
        String getTrangThai();
    }

    @Query(value = """
        SELECT pc.ma_phieu_chi AS maPhieuChi,
               pc.so_phieu_chi AS soPhieuChi,
               COALESCE(ch.ten_cua_hang, CONCAT('Cửa hàng ', pc.ma_cua_hang)) AS tenCuaHang,
               COALESCE(nv.ho_ten, tk.ten_dang_nhap, 'Không rõ') AS tenNguoiLap,
               COALESCE((SELECT GROUP_CONCAT(DISTINCT vt.ten_vai_tro ORDER BY vt.ten_vai_tro SEPARATOR ', ')
                         FROM tai_khoan_vai_tro tv JOIN vai_tro vt ON vt.ma_vai_tro = tv.ma_vai_tro
                         WHERE tv.ma_tai_khoan = tk.ma_tai_khoan AND vt.trang_thai = 'HOAT_DONG'),
                        'Chưa gán chức vụ') AS chucVu,
               CASE pc.loai_chi WHEN 'NHA_CUNG_CAP' THEN 'Nhà cung cấp'
                    WHEN 'CHI_PHI_HOAT_DONG' THEN 'Chi phí hoạt động'
                    WHEN 'HOAN_TIEN' THEN 'Hoàn tiền' ELSE 'Khác' END AS loaiChi,
               pc.so_tien AS soTien,
               CASE pc.phuong_thuc WHEN 'CHUYEN_KHOAN' THEN 'Chuyển khoản' ELSE 'Tiền mặt' END AS phuongThuc,
               pc.ngay_chi AS ngayChi,
               CASE pc.trang_thai WHEN 'CHO_DUYET' THEN 'Chờ duyệt' WHEN 'DA_DUYET' THEN 'Đã duyệt'
                    WHEN 'DA_CHI' THEN 'Đã chi' ELSE 'Đã hủy' END AS trangThai
        FROM phieu_chi pc
        LEFT JOIN cua_hang ch ON ch.ma_cua_hang = pc.ma_cua_hang
        LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan = pc.ma_nguoi_lap
        LEFT JOIN nhan_vien nv ON nv.ma_nhan_vien = tk.ma_nhan_vien
        ORDER BY pc.ngay_chi DESC, pc.ma_phieu_chi DESC
        """, nativeQuery = true)
    List<PhieuChiHienThi> findAllForDisplay();
}
