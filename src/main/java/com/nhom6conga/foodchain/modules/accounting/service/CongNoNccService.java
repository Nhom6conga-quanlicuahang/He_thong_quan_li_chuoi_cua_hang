package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import com.nhom6conga.foodchain.modules.accounting.repository.CongNoNccRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.CongNoNccRepository.CongNoHienThi;
import com.nhom6conga.foodchain.modules.accounting.repository.ThanhToanNccRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CongNoNccService {

    private final CongNoNccRepository congNoNccRepository;
    private final ThanhToanNccRepository thanhToanNccRepository;

    public CongNoNccService(
            CongNoNccRepository congNoNccRepository,
            ThanhToanNccRepository thanhToanNccRepository) {

        this.congNoNccRepository = congNoNccRepository;
        this.thanhToanNccRepository = thanhToanNccRepository;
    }

    // Lấy toàn bộ công nợ
    public List<CongNoHienThi> layTatCaCongNo() {
        return congNoNccRepository.findAllForDisplay();
    }

    // Tìm công nợ theo mã
    public Optional<CongNoNcc> timCongNoTheoMa(Long id) {
        return congNoNccRepository.findById(id);
    }

    // Thêm công nợ
    @Transactional
    public CongNoNcc themCongNo(CongNoNcc congNo) {

        if (congNo == null) {
            throw new IllegalArgumentException(
                    "Thông tin công nợ không hợp lệ!");
        }

        if (congNo.getMaNhaCungCap() == null
                || congNo.getMaNhaCungCap() <= 0) {

            throw new IllegalArgumentException(
                    "Mã nhà cung cấp phải lớn hơn 0!");
        }

        if (congNo.getMaPhieuNhap() == null
                || congNo.getMaPhieuNhap() <= 0) {

            throw new IllegalArgumentException(
                    "Mã phiếu nhập phải lớn hơn 0!");
        }

        BigDecimal tongPhaiTra = congNo.getTongPhaiTra();

        if (tongPhaiTra == null
                || tongPhaiTra.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Tổng phải trả phải lớn hơn 0!");
        }

        // Không cho tạo công nợ trùng phiếu nhập
        if (congNoNccRepository.existsByMaPhieuNhap(
                congNo.getMaPhieuNhap())) {

            throw new IllegalArgumentException(
                    "Phiếu nhập này đã được ghi nhận công nợ, không thể tạo trùng!");
        }

        // Tự động tính các giá trị ban đầu
        congNo.setDaThanhToan(BigDecimal.ZERO);
        congNo.setConPhaiTra(tongPhaiTra);
        congNo.setTrangThai("CHUA_THANH_TOAN");

        return congNoNccRepository.save(congNo);
    }

    // Không cho xóa công nợ đã có lịch sử thanh toán
    @Transactional
    public void xoaCongNo(Long id) {

        CongNoNcc congNo = congNoNccRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Công nợ không tồn tại!"));

        if (thanhToanNccRepository.existsByMaCongNo(id)) {
            throw new IllegalStateException(
                    "Không thể xóa công nợ đã có lịch sử thanh toán!");
        }

        congNoNccRepository.delete(congNo);
    }
}
