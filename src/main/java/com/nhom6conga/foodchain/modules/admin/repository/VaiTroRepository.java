package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.VaiTro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VaiTroRepository extends JpaRepository<VaiTro, Long> {
    List<VaiTro> findByTrangThaiOrderByTenVaiTroAsc(String trangThai);
}