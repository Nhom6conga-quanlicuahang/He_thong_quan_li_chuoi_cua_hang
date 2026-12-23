package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import com.nhom6conga.foodchain.modules.accounting.repository.DeNghiChiPhiRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.DeNghiChiPhiRepository.DeNghiChiPhiHienThi;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class DeNghiChiPhiService {

    private final DeNghiChiPhiRepository deNghiChiPhiRepository;

    public DeNghiChiPhiService(DeNghiChiPhiRepository deNghiChiPhiRepository) {
        this.deNghiChiPhiRepository = deNghiChiPhiRepository;
    }

    public List<DeNghiChiPhiHienThi> layTatCaDeNghiChiPhi() {
        return deNghiChiPhiRepository.findAllForDisplay();
    }

    public Optional<DeNghiChiPhi> timDeNghiChiPhiTheoMa(Long maDeNghiChi) {
        return deNghiChiPhiRepository.findById(maDeNghiChi);
    }

    public DeNghiChiPhi themDeNghiChiPhi(DeNghiChiPhi deNghiChiPhi) {
        if (deNghiChiPhi == null) {
            throw new IllegalArgumentException("Thông tin đề nghị chi phí không hợp lệ.");
        }
        if (deNghiChiPhi.getSoDeNghi() == null || deNghiChiPhi.getSoDeNghi().isBlank()) {
            throw new IllegalArgumentException("Số đề nghị không được để trống.");
        }
        if (deNghiChiPhi.getMaCuaHang() == null || deNghiChiPhi.getMaCuaHang() <= 0) {
            throw new IllegalArgumentException("Mã cửa hàng phải lớn hơn 0.");
        }
        if (deNghiChiPhi.getMaNguoiDeNghi() == null || deNghiChiPhi.getMaNguoiDeNghi() <= 0) {
            throw new IllegalArgumentException("Mã người đề nghị phải lớn hơn 0.");
        }
        if (deNghiChiPhi.getMaKeToanKiemTra() != null && deNghiChiPhi.getMaKeToanKiemTra() <= 0) {
            throw new IllegalArgumentException("Mã kế toán kiểm tra phải lớn hơn 0.");
        }
        if (deNghiChiPhi.getMaNguoiDuyet() != null && deNghiChiPhi.getMaNguoiDuyet() <= 0) {
            throw new IllegalArgumentException("Mã người duyệt phải lớn hơn 0.");
        }
        if (deNghiChiPhi.getNoiDung() == null || deNghiChiPhi.getNoiDung().isBlank()) {
            throw new IllegalArgumentException("Nội dung đề nghị không được để trống.");
        }
        if (deNghiChiPhi.getSoTienDeXuat() == null
                || deNghiChiPhi.getSoTienDeXuat().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền đề xuất phải lớn hơn 0.");
        }
        deNghiChiPhi.setSoDeNghi(deNghiChiPhi.getSoDeNghi().trim());
        deNghiChiPhi.setNoiDung(deNghiChiPhi.getNoiDung().trim());
        return deNghiChiPhiRepository.save(deNghiChiPhi);
    }

    public void xoaDeNghiChiPhi(Long maDeNghiChi) {
        deNghiChiPhiRepository.deleteById(maDeNghiChi);
    }
}
