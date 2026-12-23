package com.nhom6conga.foodchain.modules.customer.repository;

import com.nhom6conga.foodchain.modules.customer.entity.VoucherKhachHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoucherKhachHangRepository extends JpaRepository<VoucherKhachHang, Long> {
    List<VoucherKhachHang> findByMaKhachHangOrderByNgayNhanDesc(Long maKhachHang);
    long countByMaKhachHangAndTrangThai(Long maKhachHang, VoucherKhachHang.TrangThai trangThai);
}
