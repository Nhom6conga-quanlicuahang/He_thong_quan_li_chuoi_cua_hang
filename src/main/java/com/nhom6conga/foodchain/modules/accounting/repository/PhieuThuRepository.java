
package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhieuThuRepository extends JpaRepository<PhieuThu, Long> {

    // Kiểm tra số phiếu thu đã tồn tại
    boolean existsBySoPhieuThu(String soPhieuThu);

    // Kiểm tra số phiếu thu trùng với bản ghi khác
    boolean existsBySoPhieuThuAndMaPhieuThuNot(
            String soPhieuThu,
            Long maPhieuThu
    );
}
