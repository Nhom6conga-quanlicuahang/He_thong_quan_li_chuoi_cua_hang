package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.LichSaoLuu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LichSaoLuuRepository
        extends JpaRepository<LichSaoLuu, Long> {

    List<LichSaoLuu> findTop100ByOrderByThoiGianDesc();
}