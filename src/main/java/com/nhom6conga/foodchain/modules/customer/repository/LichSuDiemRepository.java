package com.nhom6conga.foodchain.modules.customer.repository;

import com.nhom6conga.foodchain.modules.customer.entity.LichSuDiem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LichSuDiemRepository extends JpaRepository<LichSuDiem, Long> {
    List<LichSuDiem> findTop5ByMaKhachHangOrderByTaoLucDesc(Long maKhachHang);
}
