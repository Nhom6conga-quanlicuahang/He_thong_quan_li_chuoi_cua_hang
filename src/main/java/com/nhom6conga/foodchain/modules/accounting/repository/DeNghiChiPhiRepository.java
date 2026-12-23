package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface DeNghiChiPhiRepository extends JpaRepository<DeNghiChiPhi, Long> {
    interface DeNghiChiPhiHienThi {
        String getSoDeNghi(); String getTenCuaHang(); String getTenNguoiDeNghi();
        String getChucVu(); BigDecimal getSoTienDeXuat(); String getTrangThai(); LocalDateTime getTaoLuc();
    }

    @Query(value = """
        SELECT d.so_de_nghi AS soDeNghi, COALESCE(ch.ten_cua_hang, 'Không rõ cửa hàng') AS tenCuaHang,
               COALESCE(nv.ho_ten, tk.ten_dang_nhap, 'Không rõ') AS tenNguoiDeNghi,
               COALESCE((SELECT GROUP_CONCAT(DISTINCT vt.ten_vai_tro ORDER BY vt.ten_vai_tro SEPARATOR ', ')
                         FROM tai_khoan_vai_tro tv JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro
                         WHERE tv.ma_tai_khoan=tk.ma_tai_khoan AND vt.trang_thai='HOAT_DONG'), 'Chưa gán chức vụ') AS chucVu,
               d.so_tien_de_xuat AS soTienDeXuat,
               CASE d.trang_thai WHEN 'CHO_KIEM_TRA' THEN 'Chờ kiểm tra' WHEN 'CHO_DUYET' THEN 'Chờ duyệt'
                    WHEN 'DA_DUYET' THEN 'Đã duyệt' WHEN 'TU_CHOI' THEN 'Từ chối' ELSE 'Đã thanh toán' END AS trangThai,
               d.tao_luc AS taoLuc
        FROM de_nghi_chi_phi d LEFT JOIN cua_hang ch ON ch.ma_cua_hang=d.ma_cua_hang
        LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan=d.ma_nguoi_de_nghi
        LEFT JOIN nhan_vien nv ON nv.ma_nhan_vien=tk.ma_nhan_vien
        ORDER BY d.tao_luc DESC, d.ma_de_nghi_chi DESC
        """, nativeQuery = true)
    List<DeNghiChiPhiHienThi> findAllForDisplay();
}
