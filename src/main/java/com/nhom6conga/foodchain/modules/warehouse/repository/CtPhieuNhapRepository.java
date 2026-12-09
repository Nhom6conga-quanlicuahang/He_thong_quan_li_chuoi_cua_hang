package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CtPhieuNhapRepository
        extends JpaRepository<CtPhieuNhap, Long> {

    List<CtPhieuNhap> findByMaPhieuNhap(Long maPhieuNhap);
}
