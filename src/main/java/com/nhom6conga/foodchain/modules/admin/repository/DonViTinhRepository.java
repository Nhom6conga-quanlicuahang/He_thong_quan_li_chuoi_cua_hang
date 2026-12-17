package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.DonViTinh;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DonViTinhRepository extends JpaRepository<DonViTinh, Long> {

    Optional<DonViTinh> findByMaDonViCode(String maDonViCode);

    boolean existsByTenDonViIgnoreCase(String tenDonVi);
    Optional<DonViTinh> findByTenDonViIgnoreCase(String tenDonVi);
}