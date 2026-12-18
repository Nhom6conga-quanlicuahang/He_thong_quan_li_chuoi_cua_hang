package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuKiemKe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PhieuKiemKeRepository
        extends JpaRepository<PhieuKiemKe, Long> {

    // Tìm mã tài khoản dựa trên mã nhân viên
    @Query(value = """
        SELECT tk.ma_tai_khoan
        FROM tai_khoan tk
        JOIN nhan_vien nv
            ON tk.ma_nhan_vien = nv.ma_nhan_vien
        WHERE nv.ma_nhan_vien_code = :maNhanVienCode
          AND nv.trang_thai = 'DANG_LAM'
          AND tk.trang_thai = 'HOAT_DONG'
        """, nativeQuery = true)
    Optional<Long> findMaTaiKhoanByMaNhanVienCode(
            @Param("maNhanVienCode") String maNhanVienCode
    );

    List<PhieuKiemKe> findAllByOrderByNgayKiemKeDesc();
}
