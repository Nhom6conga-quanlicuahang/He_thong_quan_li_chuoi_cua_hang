package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.NhatKyHoatDong;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NhatKyHoatDongRepository
        extends JpaRepository<NhatKyHoatDong, Long> {

    List<NhatKyHoatDong> findTop200ByOrderByTaoLucDesc();
}