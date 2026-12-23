package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.LoHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface LoHangRepository extends JpaRepository<LoHang, Long> {

    // Lấy danh sách lô hàng sắp hết hạn trong vòng 14 ngày
    @Query(value = """
        SELECT
            lh.ma_lo_hang,
            lh.ma_lo_code,
            lh.ma_kho,
            lh.ma_san_pham,
            sp.ten_san_pham,
            lh.han_su_dung,
            SUM(tk.so_luong) AS so_luong_ton
        FROM lo_hang lh
        JOIN ton_kho tk
            ON lh.ma_lo_hang = tk.ma_lo_hang
        JOIN san_pham sp
            ON lh.ma_san_pham = sp.ma_san_pham
        WHERE
            lh.han_su_dung BETWEEN CURDATE()
            AND DATE_ADD(CURDATE(), INTERVAL 14 DAY)
            AND lh.trang_thai = 'DANG_SU_DUNG'
        GROUP BY
            lh.ma_lo_hang,
            lh.ma_lo_code,
            lh.ma_kho,
            lh.ma_san_pham,
            sp.ten_san_pham,
            lh.han_su_dung
        HAVING SUM(tk.so_luong) > 0
        ORDER BY lh.han_su_dung ASC
        """, nativeQuery = true)
    List<Object[]> findLoHangSapHetHan();

    Optional<LoHang> findByMaKhoAndMaSanPhamAndMaLoCode(
    Long maKho,
    Long maSanPham,
    String maLoCode
    );

    @Query(value = "SELECT ma_san_pham, ten_san_pham FROM san_pham", nativeQuery = true)
    List<Object[]> findAllSanPhamNames();

    @Query(value = "SELECT ma_kho, ten_kho FROM kho", nativeQuery = true)
    List<Object[]> findAllKhoNames();
}
