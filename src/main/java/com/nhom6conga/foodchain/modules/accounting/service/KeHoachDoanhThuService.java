package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.KeHoachDoanhThu;
import com.nhom6conga.foodchain.modules.accounting.repository.KeHoachDoanhThuRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class KeHoachDoanhThuService {

    private final KeHoachDoanhThuRepository keHoachDoanhThuRepository;

    public KeHoachDoanhThuService(KeHoachDoanhThuRepository keHoachDoanhThuRepository) {
        this.keHoachDoanhThuRepository = keHoachDoanhThuRepository;
    }

    public List<KeHoachDoanhThu> layTatCaKeHoach() {
        return keHoachDoanhThuRepository.findAll();
    }

    public Optional<KeHoachDoanhThu> timKeHoachTheoMa(Long maKeHoach) {
        return keHoachDoanhThuRepository.findById(maKeHoach);
    }

    public KeHoachDoanhThu themKeHoach(KeHoachDoanhThu keHoach) {
        if (keHoach == null) {
            throw new IllegalArgumentException("Thông tin kế hoạch doanh thu không hợp lệ.");
        }
        if (keHoach.getCapKeHoach() == null
                || !List.of("TOAN_CHUOI", "KHU_VUC", "CUA_HANG").contains(keHoach.getCapKeHoach())) {
            throw new IllegalArgumentException("Cấp kế hoạch không hợp lệ.");
        }
        if (keHoach.getChuKy() == null || !List.of("QUY", "NAM").contains(keHoach.getChuKy())) {
            throw new IllegalArgumentException("Chu kỳ kế hoạch không hợp lệ.");
        }
        if (keHoach.getNam() == null || keHoach.getNam() < 2000 || keHoach.getNam() > 2100) {
            throw new IllegalArgumentException("Năm kế hoạch phải từ 2000 đến 2100.");
        }
        if ("QUY".equals(keHoach.getChuKy())
                && (keHoach.getQuy() == null || keHoach.getQuy() < 1 || keHoach.getQuy() > 4)) {
            throw new IllegalArgumentException("Quý kế hoạch phải từ 1 đến 4.");
        }
        if ("NAM".equals(keHoach.getChuKy())) {
            keHoach.setQuy(null);
        }
        if (keHoach.getMaKhuVuc() != null && keHoach.getMaKhuVuc() <= 0) {
            throw new IllegalArgumentException("Mã khu vực phải lớn hơn 0.");
        }
        if (keHoach.getMaCuaHang() != null && keHoach.getMaCuaHang() <= 0) {
            throw new IllegalArgumentException("Mã cửa hàng phải lớn hơn 0.");
        }
        if (keHoach.getSoTienMucTieu() == null
                || keHoach.getSoTienMucTieu().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền mục tiêu phải lớn hơn 0.");
        }
        if (keHoach.getMaNguoiLap() == null || keHoach.getMaNguoiLap() <= 0) {
            throw new IllegalArgumentException("Mã người lập phải lớn hơn 0.");
        }
        if (keHoach.getMaNguoiDuyet() != null && keHoach.getMaNguoiDuyet() <= 0) {
            throw new IllegalArgumentException("Mã người duyệt phải lớn hơn 0.");
        }
        if (keHoach.getMaKeHoachCha() != null && keHoach.getMaKeHoachCha() <= 0) {
            throw new IllegalArgumentException("Mã kế hoạch cha phải lớn hơn 0.");
        }
        keHoach.setTrangThai("CHO_DUYET");
        return keHoachDoanhThuRepository.save(keHoach);
    }

    public void xoaKeHoach(Long maKeHoach) {
        keHoachDoanhThuRepository.deleteById(maKeHoach);
    }
}