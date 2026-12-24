
package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhieuChiRepository extends JpaRepository<PhieuChi, Long> {

    // Kiểm tra số phiếu chi đã tồn tại, ngoại trừ phiếu đang chỉnh sửa
    boolean existsBySoPhieuChiAndMaPhieuChiNot(
            String soPhieuChi,
            Long maPhieuChi
    );
}
