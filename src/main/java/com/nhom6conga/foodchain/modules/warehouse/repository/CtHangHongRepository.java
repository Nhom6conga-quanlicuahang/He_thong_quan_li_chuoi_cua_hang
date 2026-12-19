package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.CtHangHong;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CtHangHongRepository
        extends JpaRepository<CtHangHong, Long> {

    List<CtHangHong> findByMaHangHong(Long maHangHong);
}
