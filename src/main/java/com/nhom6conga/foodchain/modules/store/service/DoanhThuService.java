
package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.DoanhThuResponse;
import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import com.nhom6conga.foodchain.modules.store.repository.CuaHangRepository;
import com.nhom6conga.foodchain.modules.store.repository.DoanhThuRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoanhThuService {

    private final DoanhThuRepository doanhThuRepository;
    private final CuaHangRepository cuaHangRepository;

    public DoanhThuService(
            DoanhThuRepository doanhThuRepository,
            CuaHangRepository cuaHangRepository) {

        this.doanhThuRepository = doanhThuRepository;
        this.cuaHangRepository = cuaHangRepository;
    }

    @Transactional(readOnly = true)
    public DoanhThuResponse thongKeDoanhThu(
            String tenDangNhap,
            LocalDate tuNgay,
            LocalDate denNgay) {

        // Kiểm tra khoảng thời gian
        if (tuNgay == null || denNgay == null
                || tuNgay.isAfter(denNgay)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Khoảng thời gian không hợp lệ."
            );
        }

        // Xác định cửa hàng được phân quyền
        List<Long> danhSachCuaHang =
                doanhThuRepository.layPhamViCuaHang(tenDangNhap);

        if (danhSachCuaHang.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền cửa hàng."
            );
        }

        if (danhSachCuaHang.size() != 1) {
            throw new AccessDeniedException(
                    "Tài khoản phải được gán đúng một cửa hàng."
            );
        }

        Long maCuaHang = danhSachCuaHang.get(0);

        // Lấy thông tin cửa hàng
        CuaHang cuaHang = cuaHangRepository.findById(maCuaHang)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Không tìm thấy cửa hàng."
                        )
                );

        // Chuyển ngày kết thúc thành mốc đầu ngày tiếp theo
        // để bao gồm toàn bộ ngày kết thúc.
        LocalDateTime mocBatDau = tuNgay.atStartOfDay();
        LocalDateTime mocKetThuc = denNgay
                .plusDays(1)
                .atStartOfDay();

        // Truy vấn số liệu
        long soHoaDon = doanhThuRepository.tinhSoHoaDon(
                maCuaHang, mocBatDau, mocKetThuc);

        BigDecimal tongTienHangSauGiam =
                doanhThuRepository.tinhTongTienHangSauGiam(
                        maCuaHang, mocBatDau, mocKetThuc);

        BigDecimal tongTienHangTra =
                doanhThuRepository.tinhTongTienHangTraDaDuyet(
                        maCuaHang, mocBatDau, mocKetThuc);

        BigDecimal tongTienDaThu =
                doanhThuRepository.tinhTongTienDaThu(
                        maCuaHang, mocBatDau, mocKetThuc);

        BigDecimal tongTienDaHoan =
                doanhThuRepository.tinhTongTienDaHoan(
                        maCuaHang, mocBatDau, mocKetThuc);

        // Tính doanh thu bán hàng thuần
        BigDecimal doanhThuBanHangThuan =
                tongTienHangSauGiam.subtract(tongTienHangTra);

        // Tính tiền thực thu thuần
        BigDecimal tienThucThuThuan =
                tongTienDaThu.subtract(tongTienDaHoan);

        return new DoanhThuResponse(
                cuaHang.getMaCuaHang(),
                cuaHang.getMaCuaHangCode(),
                cuaHang.getTenCuaHang(),
                tuNgay,
                denNgay,
                soHoaDon,
                tongTienHangSauGiam,
                tongTienHangTra,
                doanhThuBanHangThuan,
                tongTienDaThu,
                tongTienDaHoan,
                tienThucThuThuan
        );
    }
}
