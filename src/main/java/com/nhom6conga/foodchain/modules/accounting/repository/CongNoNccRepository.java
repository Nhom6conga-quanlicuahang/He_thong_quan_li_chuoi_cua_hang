package com.nhom6conga.foodchain.modules.accounting.repository;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CongNoNccRepository extends JpaRepository<CongNoNcc, Long> {

    // Kiểm tra phiếu nhập đã được tạo công nợ hay chưa
    boolean existsByMaPhieuNhap(Long maPhieuNhap);

    // Khóa bản ghi công nợ khi xử lý thanh toán
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CongNoNcc c WHERE c.maCongNo = :maCongNo")
    Optional<CongNoNcc> timVaKhoaTheoMa(
            @Param("maCongNo") Long maCongNo);
}