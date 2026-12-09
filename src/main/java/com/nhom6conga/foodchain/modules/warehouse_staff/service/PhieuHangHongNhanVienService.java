package com.nhom6conga.foodchain.modules.warehouse_staff.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.*;
import com.nhom6conga.foodchain.modules.warehouse.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

@Service
public class PhieuHangHongNhanVienService {

    private final PhieuHangHongRepository phieuHangHongRepository;
    private final CtHangHongRepository ctHangHongRepository;
    private final TonKhoRepository tonKhoRepository;
    private final KhoRepository khoRepository;
    private final NhanVienRepository nhanVienRepository;

    public PhieuHangHongNhanVienService(
            PhieuHangHongRepository phieuHangHongRepository,
            CtHangHongRepository ctHangHongRepository,
            TonKhoRepository tonKhoRepository,
            KhoRepository khoRepository,
            NhanVienRepository nhanVienRepository) {

        this.phieuHangHongRepository = phieuHangHongRepository;
        this.ctHangHongRepository = ctHangHongRepository;
        this.tonKhoRepository = tonKhoRepository;
        this.khoRepository = khoRepository;
        this.nhanVienRepository = nhanVienRepository;
    }

    @Transactional
    public void taoPhieuHangHong(
            PhieuHangHong phieu,
            List<CtHangHong> dsChiTiet) {

        if (phieu == null) {
            throw new RuntimeException("Thông tin phiếu không hợp lệ.");
        }

        if (dsChiTiet == null || dsChiTiet.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất một sản phẩm.");
        }

        if (phieu.getMaKho() == null
                || !khoRepository.existsById(phieu.getMaKho())) {
            throw new RuntimeException("Kho không tồn tại.");
        }

        if (phieu.getMaTaoBoi() == null
                || !nhanVienRepository.existsById(phieu.getMaTaoBoi())) {
            throw new RuntimeException("Nhân viên không tồn tại.");
        }

        if (phieu.getLyDo() == null || phieu.getLyDo().isBlank()) {
            throw new RuntimeException("Vui lòng nhập lý do hàng hỏng.");
        }

        if (phieu.getLyDo().length() > 500) {
            throw new RuntimeException("Lý do không được vượt quá 500 ký tự.");
        }

        // Kiểm tra số lượng tồn theo từng sản phẩm và lô hàng.
        Map<String, BigDecimal> tongSoLuong = new HashMap<>();

        for (CtHangHong ct : dsChiTiet) {

            if (ct.getMaSanPham() == null) {
                throw new RuntimeException("Vui lòng chọn sản phẩm.");
            }

            if (ct.getSoLuong() == null
                    || ct.getSoLuong().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Số lượng hàng hỏng phải lớn hơn 0.");
            }

            String key = ct.getMaSanPham() + "-"
                    + (ct.getMaLoHang() == null ? "null" : ct.getMaLoHang());

            tongSoLuong.merge(key, ct.getSoLuong(), BigDecimal::add);

            Optional<TonKho> tonKho =
                    tonKhoRepository.findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(),
                            ct.getMaSanPham(),
                            ct.getMaLoHang()
                    );

            if (tonKho.isEmpty()) {
                throw new RuntimeException(
                        "Sản phẩm hoặc lô hàng không tồn tại trong kho đã chọn."
                );
            }
        }

        for (Map.Entry<String, BigDecimal> entry : tongSoLuong.entrySet()) {
            String[] parts = entry.getKey().split("-");
            Long maSanPham = Long.valueOf(parts[0]);
            Long maLoHang = parts[1].equals("null")
                    ? null : Long.valueOf(parts[1]);

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(), maSanPham, maLoHang)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy tồn kho."));

            if (entry.getValue().compareTo(tonKho.getSoLuong()) > 0) {
                throw new RuntimeException(
                        "Số lượng hàng hỏng vượt quá số lượng tồn kho."
                );
            }
        }

        // Tạo mã phiếu và lưu phiếu.
        phieu.setSoPhieu(
                "HH-" + Year.now().getValue() + "-"
                        + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase()
        );

        phieu.setNgayLap(LocalDateTime.now());
        phieu.setTrangThai("CHO_DUYET");

        PhieuHangHong saved =
                phieuHangHongRepository.save(phieu);

        // Lưu chi tiết, chưa trừ tồn kho.
        for (CtHangHong ct : dsChiTiet) {
            ct.setMaHangHong(saved.getMaHangHong());
        }

        ctHangHongRepository.saveAll(dsChiTiet);
    }
}
