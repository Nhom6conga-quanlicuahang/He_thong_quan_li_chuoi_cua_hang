package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuThuRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuThuRepository.PhieuThuHienThi;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PhieuThuService {

    private final PhieuThuRepository phieuThuRepository;

    public PhieuThuService(PhieuThuRepository phieuThuRepository) {
        this.phieuThuRepository = phieuThuRepository;
    }

    public List<PhieuThuHienThi> layTatCaPhieuThu() {
        return phieuThuRepository.findAllForDisplay();
    }

    public List<PhieuThuRepository.BankTransferHistory> layLichSuChuyenKhoan() {
        return phieuThuRepository.findBankTransferHistory();
    }

    public Optional<PhieuThu> timPhieuThuTheoMa(Long maPhieuThu) {
        return phieuThuRepository.findById(maPhieuThu);
    }

    public PhieuThu themPhieuThu(PhieuThu phieuThu) {
        validate(phieuThu);
        phieuThu.setSoPhieuThu(phieuThu.getSoPhieuThu().trim());
        if (phieuThuRepository.existsBySoPhieuThu(phieuThu.getSoPhieuThu())) {
            throw new IllegalArgumentException("Số phiếu thu đã tồn tại.");
        }
        return phieuThuRepository.save(phieuThu);
    }

    public PhieuThu capNhatPhieuThu(Long maPhieuThu, PhieuThu thongTinMoi) {
        validate(thongTinMoi);
        PhieuThu hienTai = phieuThuRepository.findById(maPhieuThu)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiếu thu cần sửa."));
        String soPhieuMoi = thongTinMoi.getSoPhieuThu().trim();
        if (phieuThuRepository.existsBySoPhieuThuAndMaPhieuThuNot(soPhieuMoi, maPhieuThu)) {
            throw new IllegalArgumentException("Số phiếu thu đã được sử dụng cho chứng từ khác.");
        }
        hienTai.setSoPhieuThu(soPhieuMoi);
        hienTai.setMaCuaHang(thongTinMoi.getMaCuaHang());
        hienTai.setMaHoaDon(thongTinMoi.getMaHoaDon());
        hienTai.setSoTien(thongTinMoi.getSoTien());
        hienTai.setNoiDung(thongTinMoi.getNoiDung());
        // Giữ nguyên người lập và ngày thu ban đầu để không thay đổi dấu vết chứng từ.
        return phieuThuRepository.save(hienTai);
    }

    private void validate(PhieuThu phieuThu) {
        if (phieuThu == null) throw new IllegalArgumentException("Thông tin phiếu thu không hợp lệ.");
        if (phieuThu.getSoPhieuThu() == null || phieuThu.getSoPhieuThu().isBlank()) {
            throw new IllegalArgumentException("Số phiếu thu không được để trống.");
        }
        if (phieuThu.getMaCuaHang() == null || phieuThu.getMaCuaHang() <= 0) {
            throw new IllegalArgumentException("Mã cửa hàng phải lớn hơn 0.");
        }
        if (phieuThu.getMaHoaDon() != null && phieuThu.getMaHoaDon() <= 0) {
            throw new IllegalArgumentException("Mã hóa đơn phải lớn hơn 0.");
        }
        if (phieuThu.getMaNguoiLap() == null || phieuThu.getMaNguoiLap() <= 0) {
            throw new IllegalArgumentException("Mã người lập phải lớn hơn 0.");
        }
        if (phieuThu.getSoTien() == null || phieuThu.getSoTien().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền phiếu thu phải lớn hơn 0.");
        }
    }

    public void xoaPhieuThu(Long maPhieuThu) {
        phieuThuRepository.deleteById(maPhieuThu);
    }
}
