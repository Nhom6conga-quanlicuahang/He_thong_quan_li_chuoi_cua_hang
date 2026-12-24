
package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuChiRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.ThanhToanNccRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PhieuChiService {

    private final PhieuChiRepository phieuChiRepository;
    private final ThanhToanNccRepository thanhToanNccRepository;

    public PhieuChiService(
            PhieuChiRepository phieuChiRepository,
            ThanhToanNccRepository thanhToanNccRepository) {
        this.phieuChiRepository = phieuChiRepository;
        this.thanhToanNccRepository = thanhToanNccRepository;
    }

    public List<PhieuChi> layTatCaPhieuChi() {
        return phieuChiRepository.findAll();
    }

    public Optional<PhieuChi> timPhieuChiTheoMa(Long maPhieuChi) {
        return phieuChiRepository.findById(maPhieuChi);
    }

    // Thêm phiếu chi mới
    @Transactional
    public PhieuChi themPhieuChi(PhieuChi phieuChi) {
        kiemTraThongTin(phieuChi);

        if (phieuChiRepository.existsBySoPhieuChiAndMaPhieuChiNot(
                phieuChi.getSoPhieuChi(), -1L)) {
            throw new IllegalArgumentException("Số phiếu chi đã tồn tại!");
        }

        phieuChi.setTrangThai("CHO_DUYET");

        return phieuChiRepository.save(phieuChi);
    }

    // Chỉnh sửa phiếu chi khi còn chờ duyệt
    @Transactional
    public PhieuChi suaPhieuChi(Long maPhieuChi, PhieuChi thongTinMoi) {
        PhieuChi phieuChi = phieuChiRepository.findById(maPhieuChi)
                .orElseThrow(() ->
                        new IllegalArgumentException("Không tìm thấy phiếu chi!"));

        if (!"CHO_DUYET".equals(phieuChi.getTrangThai())) {
            throw new IllegalStateException(
                    "Chỉ được sửa phiếu chi đang chờ duyệt!");
        }

        if (thanhToanNccRepository.existsBySoPhieuChi(
                phieuChi.getSoPhieuChi())) {
            throw new IllegalStateException(
                    "Phiếu chi đã được sử dụng trong thanh toán nhà cung cấp, không thể sửa!");
        }

        kiemTraThongTin(thongTinMoi);

        if (phieuChiRepository.existsBySoPhieuChiAndMaPhieuChiNot(
                thongTinMoi.getSoPhieuChi(), maPhieuChi)) {
            throw new IllegalArgumentException("Số phiếu chi đã tồn tại!");
        }

        phieuChi.setSoPhieuChi(thongTinMoi.getSoPhieuChi());
        phieuChi.setMaCuaHang(thongTinMoi.getMaCuaHang());
        phieuChi.setMaNguoiLap(thongTinMoi.getMaNguoiLap());
        phieuChi.setLoaiChi(thongTinMoi.getLoaiChi());
        phieuChi.setSoTien(thongTinMoi.getSoTien());
        phieuChi.setPhuongThuc(thongTinMoi.getPhuongThuc());
        phieuChi.setNoiDung(thongTinMoi.getNoiDung());

        return phieuChiRepository.save(phieuChi);
    }

    // Hủy phiếu chi, không xóa dữ liệu
    @Transactional
    public void huyPhieuChi(Long maPhieuChi) {
        PhieuChi phieuChi = phieuChiRepository.findById(maPhieuChi)
                .orElseThrow(() ->
                        new IllegalArgumentException("Không tìm thấy phiếu chi!"));

        if (!"CHO_DUYET".equals(phieuChi.getTrangThai())) {
            throw new IllegalStateException(
                    "Chỉ được hủy phiếu chi đang chờ duyệt!");
        }

        if (thanhToanNccRepository.existsBySoPhieuChi(
                phieuChi.getSoPhieuChi())) {
            throw new IllegalStateException(
                    "Phiếu chi đã được sử dụng trong thanh toán nhà cung cấp, không thể hủy!");
        }

        phieuChi.setTrangThai("HUY");
        phieuChiRepository.save(phieuChi);
    }

    // Kiểm tra dữ liệu đầu vào
    private void kiemTraThongTin(PhieuChi phieuChi) {
        if (phieuChi.getSoPhieuChi() == null
                || phieuChi.getSoPhieuChi().isBlank()) {
            throw new IllegalArgumentException("Số phiếu chi không được để trống!");
        }

        if (phieuChi.getMaCuaHang() == null
                || phieuChi.getMaNguoiLap() == null) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng và mã người lập không được để trống!");
        }

        if (phieuChi.getLoaiChi() == null
                || phieuChi.getPhuongThuc() == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn loại chi và phương thức thanh toán!");
        }

        if (phieuChi.getSoTien() == null
                || phieuChi.getSoTien().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0!");
        }
    }
}
