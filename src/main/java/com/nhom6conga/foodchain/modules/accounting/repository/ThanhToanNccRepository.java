package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ThanhToanNccRepository
        extends JpaRepository<ThanhToanNcc, Long> {

    interface ThanhToanHienThi {
        Long getMaThanhToanNcc(); String getTenNhaCungCap(); String getSoPhieuNhap();
        String getTenNguoiThucHien(); String getChucVu(); String getSoPhieuChi();
        BigDecimal getSoTien(); LocalDateTime getNgayThanhToan(); String getTrangThai();
    }

    @Query(value = """
        SELECT t.ma_thanh_toan_ncc AS maThanhToanNcc,
               COALESCE(ncc.ten_nha_cung_cap, 'Không rõ nhà cung cấp') AS tenNhaCungCap,
               COALESCE(pn.so_chung_tu, 'Không rõ phiếu nhập') AS soPhieuNhap,
               COALESCE(nv.ho_ten, tk.ten_dang_nhap, 'Không rõ') AS tenNguoiThucHien,
               COALESCE((SELECT GROUP_CONCAT(DISTINCT vt.ten_vai_tro ORDER BY vt.ten_vai_tro SEPARATOR ', ')
                         FROM tai_khoan_vai_tro tv JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro
                         WHERE tv.ma_tai_khoan=tk.ma_tai_khoan AND vt.trang_thai='HOAT_DONG'), 'Chưa gán chức vụ') AS chucVu,
               t.so_phieu_chi AS soPhieuChi, t.so_tien AS soTien, t.ngay_thanh_toan AS ngayThanhToan,
               t.trang_thai AS trangThai
        FROM thanh_toan_ncc t JOIN cong_no_ncc cn ON cn.ma_cong_no=t.ma_cong_no
        JOIN nha_cung_cap ncc ON ncc.ma_nha_cung_cap=cn.ma_nha_cung_cap
        JOIN phieu_nhap pn ON pn.ma_phieu_nhap=cn.ma_phieu_nhap
        LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan=t.ma_nguoi_thuc_hien
        LEFT JOIN nhan_vien nv ON nv.ma_nhan_vien=tk.ma_nhan_vien
        ORDER BY t.ngay_thanh_toan DESC, t.ma_thanh_toan_ncc DESC
        """, nativeQuery = true)
    List<ThanhToanHienThi> findAllForDisplay();

    // Kiểm tra số phiếu chi đã tồn tại
    boolean existsBySoPhieuChi(String soPhieuChi);

    // Kiểm tra công nợ đã có lịch sử thanh toán hay chưa
    boolean existsByMaCongNo(Long maCongNo);

    // Khóa giao dịch khi xác nhận để tránh xác nhận hai lần
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ThanhToanNcc t WHERE t.maThanhToanNcc = :maThanhToanNcc")
    Optional<ThanhToanNcc> timVaKhoaTheoMa(
            @Param("maThanhToanNcc") Long maThanhToanNcc);
}
