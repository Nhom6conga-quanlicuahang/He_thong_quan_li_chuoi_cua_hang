package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuXuat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CtPhieuXuatRepository extends JpaRepository<CtPhieuXuat, Long> {

    List<CtPhieuXuat> findByMaPhieuXuat(Long maPhieuXuat);
}
