package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuChiRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuChiRepository.PhieuChiHienThi;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PhieuChiService {

    private final PhieuChiRepository phieuChiRepository;

    public PhieuChiService(PhieuChiRepository phieuChiRepository) {
        this.phieuChiRepository = phieuChiRepository;
    }

    public List<PhieuChiHienThi> layTatCaPhieuChi() {
        return phieuChiRepository.findAllForDisplay();
    }

    public Optional<PhieuChi> timPhieuChiTheoMa(Long maPhieuChi) {
        return phieuChiRepository.findById(maPhieuChi);
    }

    public PhieuChi themPhieuChi(PhieuChi phieuChi) {
        if (phieuChi == null) {
            throw new IllegalArgumentException("Thông tin phiếu chi không hợp lệ.");
        }
        if (phieuChi.getSoPhieuChi() == null || phieuChi.getSoPhieuChi().isBlank()) {
            throw new IllegalArgumentException("Số phiếu chi không được để trống.");
        }
        if (phieuChi.getMaCuaHang() == null || phieuChi.getMaCuaHang() <= 0) {
            throw new IllegalArgumentException("Mã cửa hàng phải lớn hơn 0.");
        }
        if (phieuChi.getMaNguoiLap() == null || phieuChi.getMaNguoiLap() <= 0) {
            throw new IllegalArgumentException("Mã người lập phải lớn hơn 0.");
        }
        if (phieuChi.getSoTien() == null || phieuChi.getSoTien().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền phiếu chi phải lớn hơn 0.");
        }
        phieuChi.setSoPhieuChi(phieuChi.getSoPhieuChi().trim());
        return phieuChiRepository.save(phieuChi);
    }

    public void xoaPhieuChi(Long maPhieuChi) {
        phieuChiRepository.deleteById(maPhieuChi);
    }
}
