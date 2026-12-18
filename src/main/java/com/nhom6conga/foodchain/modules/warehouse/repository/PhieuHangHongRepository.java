package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuHangHong;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PhieuHangHongRepository
        extends JpaRepository<PhieuHangHong, Long> {

    List<PhieuHangHong> findByTrangThai(String trangThai);

    List<PhieuHangHong> findByMaKho(Long maKho);
}
