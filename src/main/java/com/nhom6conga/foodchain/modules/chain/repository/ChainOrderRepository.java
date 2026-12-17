package com.nhom6conga.foodchain.modules.chain.repository;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDetailDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderItemDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderPaymentDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderRefundDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderFilterOptionDTO;
import com.nhom6conga.foodchain.modules.director.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChainOrderRepository extends JpaRepository<HoaDon, Long> {

    @Query(value = """
        SELECT kv.ma_khu_vuc AS id, kv.ten_khu_vuc AS name,
               kv.ma_khu_vuc AS areaId, NULL AS storeId
        FROM khu_vuc kv
        WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
        ORDER BY kv.ten_khu_vuc
        """, nativeQuery = true)
    List<ChainOrderFilterOptionDTO> findAreaFilterOptions(
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList);

    @Query(value = """
        SELECT ch.ma_cua_hang AS id, ch.ten_cua_hang AS name,
               ch.ma_khu_vuc AS areaId, ch.ma_cua_hang AS storeId
        FROM cua_hang ch
        WHERE (:xemToanChuoi = TRUE OR ch.ma_khu_vuc IN (:maKhuVucList))
        ORDER BY ch.ten_cua_hang
        """, nativeQuery = true)
    List<ChainOrderFilterOptionDTO> findStoreFilterOptions(
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList);

    @Query(value = """
        SELECT nv.ma_nhan_vien AS id, nv.ho_ten AS name,
               ch.ma_khu_vuc AS areaId, nv.ma_cua_hang AS storeId
        FROM nhan_vien nv
        JOIN cua_hang ch ON nv.ma_cua_hang = ch.ma_cua_hang
        WHERE (:xemToanChuoi = TRUE OR ch.ma_khu_vuc IN (:maKhuVucList))
        ORDER BY nv.ho_ten
        """, nativeQuery = true)
    List<ChainOrderFilterOptionDTO> findEmployeeFilterOptions(
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList);

    @Query(value = """
        SELECT hd.ma_hoa_don AS maHoaDon,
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
               COALESCE(ht.tien_da_hoan, 0) AS tienDaHoan
        FROM hoa_don hd
        JOIN cua_hang ch ON hd.ma_cua_hang = ch.ma_cua_hang
        JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
        JOIN nhan_vien nv ON hd.ma_nhan_vien = nv.ma_nhan_vien
        LEFT JOIN khach_hang kh ON hd.ma_khach_hang = kh.ma_khach_hang
        LEFT JOIN (
            SELECT ma_hoa_don, COUNT(*) AS so_mat_hang, SUM(so_luong) AS tong_so_luong
            FROM ct_hoa_don GROUP BY ma_hoa_don
        ) ct ON hd.ma_hoa_don = ct.ma_hoa_don
        LEFT JOIN (
            SELECT pt.ma_hoa_don, SUM(pht.so_tien) AS tien_da_hoan
            FROM phieu_tra_hang pt
            JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
            WHERE pht.trang_thai = 'DA_HOAN'
            GROUP BY pt.ma_hoa_don
        ) ht ON hd.ma_hoa_don = ht.ma_hoa_don
        WHERE hd.ngay_lap >= :tuNgay
          AND hd.ngay_lap < :denNgay
          AND (:trangThai IS NULL OR hd.trang_thai = :trangThai)
          AND (:tuKhoa IS NULL OR hd.ma_hoa_don_code LIKE CONCAT('%', :tuKhoa, '%'))
          AND (:khuVuc IS NULL OR kv.ma_khu_vuc = :khuVuc)
          AND (:cuaHang IS NULL OR ch.ma_cua_hang = :cuaHang)
          AND (:nhanVien IS NULL OR nv.ma_nhan_vien = :nhanVien)
          AND (:xemToanChuoi = true OR ch.ma_khu_vuc IN (:maKhuVucList))
        ORDER BY hd.ngay_lap DESC, hd.ma_hoa_don DESC
        """, nativeQuery = true)
    List<ChainOrderDTO> getOrders(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay,
            @Param("trangThai") String trangThai,
            @Param("tuKhoa") String tuKhoa,
            @Param("khuVuc") Long khuVuc,
            @Param("cuaHang") Long cuaHang,
            @Param("nhanVien") Long nhanVien,
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList
    );

    @Query(value = """
        SELECT hd.ma_hoa_don AS maHoaDon,
               hd.ma_hoa_don_code AS maHoaDonCode,
               hd.ngay_lap AS ngayLap,
               hd.trang_thai AS trangThai,
               kv.ten_khu_vuc AS tenKhuVuc,
               ch.ten_cua_hang AS tenCuaHang,
               ch.dia_chi AS diaChiCuaHang,
               nv.ho_ten AS tenNhanVien,
               COALESCE(kh.ho_ten, 'Khách lẻ') AS tenKhachHang,
               kh.so_dien_thoai AS soDienThoaiKhachHang,
               hd.tong_tien_hang AS tongTienHang,
               hd.tien_giam AS tienGiam,
               hd.diem_su_dung AS diemSuDung,
               hd.tong_thanh_toan AS tongThanhToan,
               hd.ghi_chu AS ghiChu,
               COALESCE((
                   SELECT SUM(pht.so_tien)
                   FROM phieu_tra_hang pt
                   JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
                   WHERE pt.ma_hoa_don = hd.ma_hoa_don AND pht.trang_thai = 'DA_HOAN'
               ), 0) AS tienDaHoan
        FROM hoa_don hd
        JOIN cua_hang ch ON hd.ma_cua_hang = ch.ma_cua_hang
        JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
        JOIN nhan_vien nv ON hd.ma_nhan_vien = nv.ma_nhan_vien
        LEFT JOIN khach_hang kh ON hd.ma_khach_hang = kh.ma_khach_hang
        WHERE hd.ma_hoa_don = :maHoaDon
          AND (:xemToanChuoi = true OR ch.ma_khu_vuc IN (:maKhuVucList))
        """, nativeQuery = true)
    Optional<ChainOrderDetailDTO> findOrderDetail(
            @Param("maHoaDon") Long maHoaDon,
            @Param("xemToanChuoi") boolean xemToanChuoi,
            @Param("maKhuVucList") List<Long> maKhuVucList
    );

    @Query(value = """
        SELECT ct.ten_san_pham_luc_ban AS tenSanPham,
               ct.don_vi_luc_ban AS donVi,
               ct.so_luong AS soLuong,
               ct.don_gia AS donGia,
               ct.tien_giam AS tienGiam,
               ct.thanh_tien AS thanhTien
        FROM ct_hoa_don ct
        WHERE ct.ma_hoa_don = :maHoaDon
        ORDER BY ct.ma_ct_hoa_don
        """, nativeQuery = true)
    List<ChainOrderItemDTO> findOrderItems(@Param("maHoaDon") Long maHoaDon);

    @Query(value = """
        SELECT phuong_thuc AS phuongThuc,
               so_tien AS soTien,
               trang_thai AS trangThai,
               ma_giao_dich_ngan_hang AS maGiaoDichNganHang,
               xac_nhan_luc AS xacNhanLuc
        FROM thanh_toan
        WHERE ma_hoa_don = :maHoaDon
        ORDER BY ma_thanh_toan
        """, nativeQuery = true)
    List<ChainOrderPaymentDTO> findOrderPayments(@Param("maHoaDon") Long maHoaDon);

    @Query(value = """
        SELECT pt.so_phieu AS soPhieu,
               pt.ngay_tra AS ngayTra,
               pt.ly_do AS lyDo,
               pt.tong_tien_hoan AS tongTienHoan,
               pt.trang_thai AS trangThaiTraHang,
               pht.so_tien AS soTienHoanThucTe,
               pht.trang_thai AS trangThaiHoanTien,
               pht.ngay_hoan AS ngayHoan
        FROM phieu_tra_hang pt
        LEFT JOIN phieu_hoan_tien pht ON pht.ma_tra_hang = pt.ma_tra_hang
        WHERE pt.ma_hoa_don = :maHoaDon
        ORDER BY pt.ngay_tra DESC
        """, nativeQuery = true)
    List<ChainOrderRefundDTO> findOrderRefunds(@Param("maHoaDon") Long maHoaDon);
}
