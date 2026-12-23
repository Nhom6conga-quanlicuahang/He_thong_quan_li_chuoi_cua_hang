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
