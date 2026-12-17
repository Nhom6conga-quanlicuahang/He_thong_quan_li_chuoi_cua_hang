package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaiKhoanVaiTroRepository
        extends JpaRepository<TaiKhoanVaiTro, Long> {

    boolean existsByMaTaiKhoanAndMaVaiTroAndPhamViLoaiAndMaPhamVi(
            Long maTaiKhoan,
            Long maVaiTro,
            String phamViLoai,
            Long maPhamVi);

    List<TaiKhoanVaiTro> findByMaTaiKhoan(Long maTaiKhoan);
}
