package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.Quyen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuyenRepository extends JpaRepository<Quyen, Long> {
    List<Quyen> findAllByOrderByNhomQuyenAscTenQuyenAsc();
}
