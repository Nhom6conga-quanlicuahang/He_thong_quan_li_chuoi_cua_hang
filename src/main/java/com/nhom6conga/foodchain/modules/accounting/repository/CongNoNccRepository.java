package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import java.math.BigDecimal;

public interface CongNoNccRepository extends JpaRepository<CongNoNcc, Long> {

    interface CongNoHienThi {
        Long getMaCongNo(); String getTenNhaCungCap(); String getSoPhieuNhap();
        BigDecimal getTongPhaiTra(); BigDecimal getDaThanhToan(); BigDecimal getConPhaiTra();
        String getTrangThai();
    }

    @Query(value = """
        SELECT cn.ma_cong_no AS maCongNo, ncc.ten_nha_cung_cap AS tenNhaCungCap,
               pn.so_chung_tu AS soPhieuNhap, cn.tong_phai_tra AS tongPhaiTra,
               cn.da_thanh_toan AS daThanhToan, cn.con_phai_tra AS conPhaiTra,
               cn.trang_thai AS trangThai
        FROM cong_no_ncc cn JOIN nha_cung_cap ncc ON ncc.ma_nha_cung_cap=cn.ma_nha_cung_cap
        JOIN phieu_nhap pn ON pn.ma_phieu_nhap=cn.ma_phieu_nhap
        ORDER BY cn.ma_cong_no DESC
        """, nativeQuery = true)
    List<CongNoHienThi> findAllForDisplay();

    // Kiểm tra phiếu nhập đã được tạo công nợ hay chưa
    boolean existsByMaPhieuNhap(Long maPhieuNhap);

    // Khóa bản ghi công nợ khi xử lý thanh toán
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CongNoNcc c WHERE c.maCongNo = :maCongNo")
    Optional<CongNoNcc> timVaKhoaTheoMa(
            @Param("maCongNo") Long maCongNo);
}
