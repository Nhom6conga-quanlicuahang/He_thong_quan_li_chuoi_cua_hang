package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.KhuVuc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KhuVucRepository extends JpaRepository<KhuVuc, Long> {

    List<KhuVuc> findByMaChuoiOrderByTenKhuVucAsc(Long maChuoi);

    Optional<KhuVuc> findByMaChuoiAndTenKhuVucIgnoreCase(
            Long maChuoi,
            String tenKhuVuc);
}