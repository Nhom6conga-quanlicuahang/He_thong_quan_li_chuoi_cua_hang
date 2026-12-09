package com.nhom6conga.foodchain.modules.warehouse.repository;

import org.springframework.data.repository.query.Param;
import com.nhom6conga.foodchain.modules.warehouse.entity.TonKho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

@Repository
public interface TonKhoRepository extends JpaRepository<TonKho, Long> {

    List<TonKho> findByMaKho(Long maKho);

    List<TonKho> findByMaSanPham(Long maSanPham);

    @Query(value = """
    SELECT 
        tk.ma_kho,
        tk.ma_san_pham,
        sp.ten_san_pham,
        SUM(tk.so_luong) AS so_luong_ton,
        sp.muc_ton_toi_thieu
    FROM ton_kho tk
    JOIN san_pham sp
        ON tk.ma_san_pham = sp.ma_san_pham
    GROUP BY 
        tk.ma_kho,
        tk.ma_san_pham,
        sp.ten_san_pham,
        sp.muc_ton_toi_thieu
    HAVING SUM(tk.so_luong) < sp.muc_ton_toi_thieu
    """, nativeQuery = true)

    List<Object[]> findSanPhamDuoiMucTonToiThieu();

    Optional<TonKho> findByMaKhoAndMaSanPhamAndMaLoHang(
        Long maKho,
        Long maSanPham,
        Long maLoHang
    );

    // Lấy danh sách sản phẩm, lô hàng và số lượng tồn theo kho
    @Query(value = """
        SELECT
            tk.ma_kho,
            tk.ma_san_pham,
            sp.ten_san_pham,
            tk.ma_lo_hang,
            lh.ma_lo_code,
            SUM(tk.so_luong) AS so_luong_ton
        FROM ton_kho tk
        JOIN san_pham sp
            ON tk.ma_san_pham = sp.ma_san_pham
        LEFT JOIN lo_hang lh
            ON tk.ma_lo_hang = lh.ma_lo_hang
        WHERE tk.ma_kho = :maKho
        GROUP BY
            tk.ma_kho,
            tk.ma_san_pham,
            sp.ten_san_pham,
            tk.ma_lo_hang,
            lh.ma_lo_code
        HAVING SUM(tk.so_luong) > 0
        ORDER BY sp.ten_san_pham ASC
        """, nativeQuery = true)
    List<Object[]> findChiTietTonKhoTheoKho(
        @Param("maKho") Long maKho
    );



    // Lấy tổng tồn kho hiện tại theo từng sản phẩm trong một kho
    @Query(value = """
        SELECT
            tk.ma_san_pham,
            sp.ten_san_pham,
            SUM(tk.so_luong) AS so_luong_ton
        FROM ton_kho tk
        JOIN san_pham sp
            ON tk.ma_san_pham = sp.ma_san_pham
        WHERE tk.ma_kho = :maKho
        GROUP BY
            tk.ma_san_pham,
            sp.ten_san_pham
        ORDER BY sp.ten_san_pham ASC
        """, nativeQuery = true)
    List<Object[]> thongKeTonKhoHienTai(
        @Param("maKho") Long maKho
    );

}
