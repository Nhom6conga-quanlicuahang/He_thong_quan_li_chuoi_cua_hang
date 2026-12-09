package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtKiemKe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CtKiemKeRepository
        extends JpaRepository<CtKiemKe, Long> {

    // Lấy danh sách chi tiết kiểm kê theo mã phiếu
    List<CtKiemKe> findByMaKiemKe(Long maKiemKe);
}
