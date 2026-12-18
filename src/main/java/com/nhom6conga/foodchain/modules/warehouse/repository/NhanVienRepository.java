package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, Long> {

    Optional<NhanVien> findByMaNhanVienCode(String maNhanVienCode);
}