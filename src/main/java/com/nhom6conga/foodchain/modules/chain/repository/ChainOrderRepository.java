
package com.nhom6conga.foodchain.modules.chain.repository;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.director.entity.HoaDon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChainOrderRepository
        extends JpaRepository<HoaDon, Long> {

    @Query(value = """
        SELECT
            hd.ma_hoa_don AS maHoaDon,
            hd.ma_hoa_don_code AS maHoaDonCode,

            kv.ten_khu_vuc AS tenKhuVuc,
            ch.ten_cua_hang AS tenCuaHang,

            nv.ho_ten AS tenNhanVien,
            COALESCE(kh.ho_ten, 'Khách lẻ') AS tenKhachHang,

            hd.ngay_lap AS ngayLap,
            hd.tong_thanh_toan AS tongThanhToan,
            hd.trang_thai AS trangThai,

            COALESCE(ct.so_mat_hang, 0) AS soMatHang,
            COALESCE(ct.tong_so_luong, 0) AS tongSoLuong,

            COALESCE(th.tien_da_hoan, 0) AS tienDaHoan

        FROM hoa_don hd

        JOIN cua_hang ch
            ON hd.ma_cua_hang = ch.ma_cua_hang

        JOIN khu_vuc kv
            ON ch.ma_khu_vuc = kv.ma_khu_vuc

        JOIN nhan_vien nv
            ON hd.ma_nhan_vien = nv.ma_nhan_vien

        LEFT JOIN khach_hang kh
            ON hd.ma_khach_hang = kh.ma_khach_hang

        LEFT JOIN (
            SELECT
                ma_hoa_don,
                COUNT(*) AS so_mat_hang,
                SUM(so_luong) AS tong_so_luong
            FROM ct_hoa_don
            GROUP BY ma_hoa_don
        ) ct
            ON hd.ma_hoa_don = ct.ma_hoa_don

        LEFT JOIN (
            SELECT
                ma_hoa_don,
                SUM(tong_tien_hoan) AS tien_da_hoan
            FROM phieu_tra_hang
            WHERE trang_thai = 'DA_HOAN_TIEN'
            GROUP BY ma_hoa_don
        ) th
            ON hd.ma_hoa_don = th.ma_hoa_don

        WHERE hd.ngay_lap >= :tuNgay
          AND hd.ngay_lap < :denNgay

          AND (
              :trangThai IS NULL
              OR hd.trang_thai = :trangThai
          )

          AND (
              :xemToanChuoi = true
              OR ch.ma_khu_vuc IN (:maKhuVucList)
          )

        ORDER BY hd.ngay_lap DESC

        """, nativeQuery = true)

    List<ChainOrderDTO> getOrders(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("trangThai") String trangThai,
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList
    );
}
