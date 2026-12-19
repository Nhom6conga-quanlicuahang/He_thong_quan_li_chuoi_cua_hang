package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ThanhToanNccRepository
        extends JpaRepository<ThanhToanNcc, Long> {

    // Kiểm tra số phiếu chi đã tồn tại
    boolean existsBySoPhieuChi(String soPhieuChi);

    // Kiểm tra công nợ đã có lịch sử thanh toán hay chưa
    boolean existsByMaCongNo(Long maCongNo);

    // Khóa giao dịch khi xác nhận để tránh xác nhận hai lần
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ThanhToanNcc t WHERE t.maThanhToanNcc = :maThanhToanNcc")
    Optional<ThanhToanNcc> timVaKhoaTheoMa(
            @Param("maThanhToanNcc") Long maThanhToanNcc);
}