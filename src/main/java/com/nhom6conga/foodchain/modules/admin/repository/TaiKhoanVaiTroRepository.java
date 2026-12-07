package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaiKhoanVaiTroRepository
        extends JpaRepository<TaiKhoanVaiTro, Long> {

    boolean existsByMaTaiKhoanAndMaVaiTroAndPhamViLoaiAndMaPhamVi(
            Long maTaiKhoan,
            Long maVaiTro,
            String phamViLoai,
            Long maPhamVi);
}