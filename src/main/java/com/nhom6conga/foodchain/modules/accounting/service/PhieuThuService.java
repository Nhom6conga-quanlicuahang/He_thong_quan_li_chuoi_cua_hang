
package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuThuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PhieuThuService {

    private final PhieuThuRepository phieuThuRepository;

    public PhieuThuService(PhieuThuRepository phieuThuRepository) {
        this.phieuThuRepository = phieuThuRepository;
    }

    // Lấy toàn bộ phiếu thu
    @Transactional(readOnly = true)
    public List<PhieuThu> layTatCaPhieuThu() {
        return phieuThuRepository.findAll();
    }

    // Tìm phiếu thu theo mã
    @Transactional(readOnly = true)
    public Optional<PhieuThu> timPhieuThuTheoMa(Long maPhieuThu) {
        return phieuThuRepository.findById(maPhieuThu);
    }

    // Lấy phiếu thu để sửa
    // Chỉ cho phép sửa phiếu thu không gắn với hóa đơn
    @Transactional(readOnly = true)
    public PhieuThu layPhieuThuDeSua(Long maPhieuThu) {

        PhieuThu phieuThu = phieuThuRepository.findById(maPhieuThu)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy phiếu thu!"));

        if (phieuThu.getMaHoaDon() != null) {
            throw new RuntimeException(
                    "Phiếu thu đã gắn với hóa đơn nên không được sửa trực tiếp!"
            );
        }

        return phieuThu;
    }

    // Thêm phiếu thu
    public PhieuThu themPhieuThu(PhieuThu phieuThu) {

        kiemTraThongTinCoBan(phieuThu);

        String soPhieuThu = phieuThu.getSoPhieuThu().trim();
        phieuThu.setSoPhieuThu(soPhieuThu);

        // Kiểm tra số phiếu thu trùng
        if (phieuThuRepository.existsBySoPhieuThu(soPhieuThu)) {
            throw new RuntimeException("Số phiếu thu đã tồn tại!");
        }

        // Nếu có mã hóa đơn thì kiểm tra hóa đơn và cửa hàng
        if (phieuThu.getMaHoaDon() != null) {

            if (phieuThu.getMaHoaDon() <= 0) {
                throw new RuntimeException("Mã hóa đơn không hợp lệ!");
            }

            long soLuong = phieuThuRepository.demHoaDonTheoCuaHang(
                    phieuThu.getMaHoaDon(),
                    phieuThu.getMaCuaHang()
            );

            if (soLuong == 0) {
                throw new RuntimeException(
                        "Hóa đơn không tồn tại hoặc không thuộc cửa hàng đã chọn!"
                );
            }
        }

        return phieuThuRepository.save(phieuThu);
    }

    // Sửa phiếu thu độc lập
    public PhieuThu capNhatPhieuThu(
            Long maPhieuThu,
            PhieuThu thongTinMoi
    ) {

        PhieuThu phieuThu = phieuThuRepository.findById(maPhieuThu)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy phiếu thu!"));

        // Không cho sửa phiếu thu đã gắn hóa đơn
        if (phieuThu.getMaHoaDon() != null) {
            throw new RuntimeException(
                    "Phiếu thu đã gắn với hóa đơn nên không được sửa trực tiếp!"
            );
        }

        if (thongTinMoi.getSoPhieuThu() == null
                || thongTinMoi.getSoPhieuThu().trim().isEmpty()) {
            throw new RuntimeException("Số phiếu thu không được để trống!");
        }

        if (thongTinMoi.getSoTien() == null
                || thongTinMoi.getSoTien().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền phải lớn hơn 0!");
        }

        String soPhieuThu = thongTinMoi.getSoPhieuThu().trim();

        // Kiểm tra trùng số phiếu với bản ghi khác
        if (phieuThuRepository.existsBySoPhieuThuAndMaPhieuThuNot(
                soPhieuThu, maPhieuThu)) {
            throw new RuntimeException("Số phiếu thu đã tồn tại!");
        }

        // Chỉ cho phép thay đổi 3 thông tin
        phieuThu.setSoPhieuThu(soPhieuThu);
        phieuThu.setSoTien(thongTinMoi.getSoTien());
        phieuThu.setNoiDung(thongTinMoi.getNoiDung());

        return phieuThuRepository.save(phieuThu);
    }

    // Kiểm tra dữ liệu khi thêm phiếu thu
    private void kiemTraThongTinCoBan(PhieuThu phieuThu) {

        if (phieuThu == null) {
            throw new RuntimeException("Thông tin phiếu thu không hợp lệ!");
        }

        if (phieuThu.getSoPhieuThu() == null
                || phieuThu.getSoPhieuThu().trim().isEmpty()) {
            throw new RuntimeException("Số phiếu thu không được để trống!");
        }

        if (phieuThu.getMaCuaHang() == null
                || phieuThu.getMaCuaHang() <= 0) {
            throw new RuntimeException("Mã cửa hàng không hợp lệ!");
        }

        if (phieuThu.getMaNguoiLap() == null
                || phieuThu.getMaNguoiLap() <= 0) {
            throw new RuntimeException("Mã người lập không hợp lệ!");
        }

        if (phieuThu.getSoTien() == null
                || phieuThu.getSoTien().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền phải lớn hơn 0!");
        }
    }
}
