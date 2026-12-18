package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhieuNhapRepository
        extends JpaRepository<PhieuNhap, Long> {

    List<PhieuNhap> findBySoChungTuStartingWith(String prefix);
}