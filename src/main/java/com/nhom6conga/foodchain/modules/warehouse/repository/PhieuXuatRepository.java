package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuXuat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PhieuXuatRepository extends JpaRepository<PhieuXuat, Long> {

    List<PhieuXuat> findByTrangThai(String trangThai);

    List<PhieuXuat> findBySoChungTuStartingWith(String prefix);
}
