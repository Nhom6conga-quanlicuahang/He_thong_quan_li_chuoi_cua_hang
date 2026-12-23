package com.nhom6conga.foodchain.modules.customer.repository;

import com.nhom6conga.foodchain.modules.customer.entity.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {
    boolean existsBySoDienThoai(String soDienThoai);
}
