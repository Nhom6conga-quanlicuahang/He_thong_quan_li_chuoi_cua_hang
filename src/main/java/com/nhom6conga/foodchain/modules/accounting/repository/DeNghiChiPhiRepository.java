package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DeNghiChiPhiRepository
        extends JpaRepository<DeNghiChiPhi, Long> {

    // Kiểm tra số đề nghị đã tồn tại
    boolean existsBySoDeNghi(String soDeNghi);

    // Khóa bản ghi khi kiểm tra hoặc phê duyệt
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d FROM DeNghiChiPhi d
        WHERE d.maDeNghiChi = :maDeNghiChi
    """)
    Optional<DeNghiChiPhi> timVaKhoaTheoMa(
            @Param("maDeNghiChi") Long maDeNghiChi);
}