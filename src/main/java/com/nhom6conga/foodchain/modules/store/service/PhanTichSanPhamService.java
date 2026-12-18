package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.PhanTichSanPhamResponse;
import com.nhom6conga.foodchain.modules.store.dto.SanPhamBanHangResponse;
import com.nhom6conga.foodchain.modules.store.repository.CuaHangRepository;
import com.nhom6conga.foodchain.modules.store.repository.PhanTichSanPhamRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class PhanTichSanPhamService {

    private final PhanTichSanPhamRepository repository;
    private final CuaHangRepository cuaHangRepository;

    public PhanTichSanPhamService(
            PhanTichSanPhamRepository repository,
            CuaHangRepository cuaHangRepository) {
        this.repository = repository;
        this.cuaHangRepository = cuaHangRepository;
    }

    @Transactional(readOnly = true)
    public PhanTichSanPhamResponse phanTich(
            String tenDangNhap,
            LocalDate tuNgay,
            LocalDate denNgay,
            int soLuongHienThi
    ) {

        if (tuNgay == null || denNgay == null || denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException(
                    "Khoảng thời gian thống kê không hợp lệ."
            );
        }

        if (soLuongHienThi < 1 || soLuongHienThi > 50) {
            throw new IllegalArgumentException(
                    "Số lượng sản phẩm hiển thị phải từ 1 đến 50."
            );
        }

        List<Long> phamViCuaHang =
                repository.layPhamViCuaHang(tenDangNhap);

        if (phamViCuaHang.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền cửa hàng."
            );
        }

        if (phamViCuaHang.size() != 1) {
            throw new AccessDeniedException(
                    "Tài khoản cần được xác định một cửa hàng để thống kê."
            );
        }

        Long maCuaHang = phamViCuaHang.get(0);

        var cuaHang = cuaHangRepository.findById(maCuaHang)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Không tìm thấy thông tin cửa hàng."
                        )
                );

        List<SanPhamBanHangResponse> danhSach =
                repository.layThongKeSanPham(
                        maCuaHang,
                        tuNgay.atStartOfDay(),
                        denNgay.plusDays(1).atStartOfDay()
                );

        Comparator<SanPhamBanHangResponse> theoSoLuongBan =
                Comparator.comparing(
                        SanPhamBanHangResponse::soLuongBanThuan
                );

        List<SanPhamBanHangResponse> banChay = danhSach.stream()
                .sorted(theoSoLuongBan.reversed())
                .limit(soLuongHienThi)
                .toList();

        List<SanPhamBanHangResponse> banCham = danhSach.stream()
                .sorted(theoSoLuongBan)
                .limit(soLuongHienThi)
                .toList();

        int soSanPhamCoPhatSinhBan = (int) danhSach.stream()
                .filter(sp -> sp.soLuongBanThuan()
                        .compareTo(BigDecimal.ZERO) > 0)
                .count();

        return new PhanTichSanPhamResponse(
                cuaHang.getMaCuaHang(),
                cuaHang.getMaCuaHangCode(),
                cuaHang.getTenCuaHang(),
                tuNgay,
                denNgay,
                danhSach.size(),
                soSanPhamCoPhatSinhBan,
                banChay,
                banCham
        );
    }
}