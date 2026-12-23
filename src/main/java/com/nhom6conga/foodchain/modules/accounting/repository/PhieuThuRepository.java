package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PhieuThuRepository extends JpaRepository<PhieuThu, Long> {
    boolean existsBySoPhieuThu(String soPhieuThu);
    boolean existsBySoPhieuThuAndMaPhieuThuNot(String soPhieuThu, Long maPhieuThu);

    interface PhieuThuHienThi {
        Long getMaPhieuThu(); String getSoPhieuThu(); String getTenCuaHang();
        String getMaHoaDonCode(); String getTenNguoiLap(); String getChucVu();
        BigDecimal getSoTien(); LocalDateTime getNgayThu(); String getNoiDung();
    }

    @Query(value = """
        SELECT pt.ma_phieu_thu AS maPhieuThu, pt.so_phieu_thu AS soPhieuThu,
               COALESCE(ch.ten_cua_hang, 'Không rõ cửa hàng') AS tenCuaHang,
               COALESCE(hd.ma_hoa_don_code, 'Không gắn hóa đơn') AS maHoaDonCode,
               COALESCE(nv.ho_ten, tk.ten_dang_nhap, 'Không rõ') AS tenNguoiLap,
               COALESCE((SELECT GROUP_CONCAT(DISTINCT vt.ten_vai_tro ORDER BY vt.ten_vai_tro SEPARATOR ', ')
                         FROM tai_khoan_vai_tro tv JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro
                         WHERE tv.ma_tai_khoan=tk.ma_tai_khoan AND vt.trang_thai='HOAT_DONG'), 'Chưa gán chức vụ') AS chucVu,
               pt.so_tien AS soTien, pt.ngay_thu AS ngayThu, pt.noi_dung AS noiDung
        FROM phieu_thu pt LEFT JOIN cua_hang ch ON ch.ma_cua_hang=pt.ma_cua_hang
        LEFT JOIN hoa_don hd ON hd.ma_hoa_don=pt.ma_hoa_don
        LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan=pt.ma_nguoi_lap
        LEFT JOIN nhan_vien nv ON nv.ma_nhan_vien=tk.ma_nhan_vien
        ORDER BY pt.ngay_thu DESC, pt.ma_phieu_thu DESC
        """, nativeQuery = true)
    List<PhieuThuHienThi> findAllForDisplay();

    interface BankTransferHistory {
        String getInvoiceCode();
        String getStoreName();
        BigDecimal getAmount();
        String getBankReference();
        String getPaymentStatus();
        LocalDateTime getConfirmedAt();
        String getConfirmedBy();
    }

    @Query(value = """
            SELECT hd.ma_hoa_don_code AS invoiceCode,
                   ch.ten_cua_hang AS storeName,
                   tt.so_tien AS amount,
                   tt.ma_giao_dich_ngan_hang AS bankReference,
                   tt.trang_thai AS paymentStatus,
                   tt.xac_nhan_luc AS confirmedAt,
                   tk.ten_dang_nhap AS confirmedBy
            FROM thanh_toan tt
            JOIN hoa_don hd ON hd.ma_hoa_don = tt.ma_hoa_don
            JOIN cua_hang ch ON ch.ma_cua_hang = hd.ma_cua_hang
            LEFT JOIN tai_khoan tk ON tk.ma_tai_khoan = tt.xac_nhan_boi
            WHERE tt.phuong_thuc = 'QR_NGAN_HANG'
            ORDER BY tt.ma_thanh_toan DESC
            LIMIT 500
            """, nativeQuery = true)
    List<BankTransferHistory> findBankTransferHistory();
}
