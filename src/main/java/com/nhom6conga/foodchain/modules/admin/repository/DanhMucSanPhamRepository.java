package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.DanhMucSanPham;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DanhMucSanPhamRepository
        extends JpaRepository<DanhMucSanPham, Long> {

    List<DanhMucSanPham> findAllByOrderByTenDanhMucAsc();

    Optional<DanhMucSanPham> findByMaDanhMucCode(String maDanhMucCode);

    boolean existsByTenDanhMucIgnoreCase(String tenDanhMuc);
    Optional<DanhMucSanPham> findByTenDanhMucIgnoreCase(String tenDanhMuc);
}