package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.*;
import com.nhom6conga.foodchain.modules.store.repository.CaLamViecRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CaLamViecService {

    private final CaLamViecRepository repository;

    public CaLamViecService(CaLamViecRepository repository) {
        this.repository = repository;
    }

    private Long layCuaHang(String username) {
        List<Long> stores = repository.layPhamViCuaHang(username);

        if (stores.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tài khoản chưa được phân quyền cửa hàng."
            );
        }

        if (stores.stream().distinct().count() != 1) {
            throw new IllegalArgumentException(
                    "Tài khoản phải được phân quyền đúng một cửa hàng."
            );
        }

        return stores.get(0);
    }

    private void kiemTraCa(CaLamViecRequest request) {
        if (request == null
                || request.tenCa() == null
                || request.tenCa().isBlank()) {
            throw new IllegalArgumentException(
                    "Tên ca không được để trống."
            );
        }

        if (request.tenCa().trim().length() > 80) {
            throw new IllegalArgumentException(
                    "Tên ca không được vượt quá 80 ký tự."
            );
        }

        if (request.gioBatDau() == null
                || request.gioKetThuc() == null) {
            throw new IllegalArgumentException(
                    "Phải nhập giờ bắt đầu và giờ kết thúc."
            );
        }

        if (request.gioBatDau().equals(request.gioKetThuc())) {
            throw new IllegalArgumentException(
                    "Giờ bắt đầu và kết thúc không được trùng nhau."
            );
        }
    }

    public List<CaLamViecResponse> danhSachCa(String username) {
        return repository.danhSachCa(layCuaHang(username));
    }

    @Transactional
    public void themCa(String username, CaLamViecRequest request) {
        Long maCuaHang = layCuaHang(username);
        kiemTraCa(request);
        repository.themCa(maCuaHang, request);
    }

    @Transactional
    public void capNhatCa(
            String username, Long maCa,
            CaLamViecRequest request) {

        Long maCuaHang = layCuaHang(username);
        kiemTraCa(request);

        repository.timCa(maCa, maCuaHang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy ca làm việc."
                ));

        repository.capNhatCa(maCa, maCuaHang, request);
    }

    @Transactional
    public void capNhatTrangThaiCa(
            String username, Long maCa, String trangThai) {

        Long maCuaHang = layCuaHang(username);

        if (!List.of("HOAT_DONG", "NGUNG").contains(trangThai)) {
            throw new IllegalArgumentException(
                    "Trạng thái ca không hợp lệ."
            );
        }

        if (repository.timCa(maCa, maCuaHang).isEmpty()) {
            throw new IllegalArgumentException(
                    "Không tìm thấy ca làm việc."
            );
        }

        repository.capNhatTrangThaiCa(
                maCa, maCuaHang, trangThai
        );
    }

    @Transactional
    public void phanCa(String username, PhanCaRequest request) {
        Long maCuaHang = layCuaHang(username);

        if (request == null || request.maCa() == null
                || request.maNhanVien() == null
                || request.ngayLam() == null) {
            throw new IllegalArgumentException(
                    "Thông tin phân ca không đầy đủ."
            );
        }

        if (request.ngayLam().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Không thể phân ca cho ngày đã qua."
            );
        }

        if (request.tienDauCa() != null
                && request.tienDauCa().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Tiền đầu ca không được âm."
            );
        }

        var ca = repository.timCa(request.maCa(), maCuaHang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ca không thuộc cửa hàng."
                ));

        if (!"HOAT_DONG".equals(ca.trangThai())) {
            throw new IllegalArgumentException(
                    "Không thể phân ca đã ngừng hoạt động."
            );
        }

        if (!repository.nhanVienThuocCuaHang(
                request.maNhanVien(), maCuaHang)) {
            throw new IllegalArgumentException(
                    "Nhân viên không thuộc cửa hàng hoặc đã nghỉ."
            );
        }

        if (repository.daPhanCa(
                request.maCa(),
                request.maNhanVien(),
                request.ngayLam())) {
            throw new IllegalArgumentException(
                    "Nhân viên đã được phân vào ca này trong ngày."
            );
        }

        repository.phanCa(request);
    }

    public List<CaLamThucTeResponse> danhSachPhanCa(
            String username, LocalDate tuNgay, LocalDate denNgay) {

        if (tuNgay == null || denNgay == null
                || tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Khoảng ngày không hợp lệ."
            );
        }

        return repository.danhSachPhanCa(
                layCuaHang(username), tuNgay, denNgay
        );
    }

    @Transactional
    public void batDauCa(String username, Long maCaLam) {
        Long maCuaHang = layCuaHang(username);

        repository.timCaThucTe(maCaLam, maCuaHang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy lịch làm việc."
                ));

        if (repository.batDauCa(maCaLam) == 0) {
            throw new IllegalArgumentException(
                    "Ca đã bắt đầu hoặc không còn ở trạng thái mở."
            );
        }
    }

    @Transactional
    public void ketThucCa(String username, Long maCaLam) {
        Long maCuaHang = layCuaHang(username);

        repository.timCaThucTe(maCaLam, maCuaHang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy lịch làm việc."
                ));

        if (repository.ketThucCa(maCaLam) == 0) {
            throw new IllegalArgumentException(
                    "Không thể kết thúc ca. Hãy kiểm tra giờ bắt đầu."
            );
        }
    }

    @Transactional
    public void dongCa(String username, Long maCaLam) {
        Long maCuaHang = layCuaHang(username);

        repository.timCaThucTe(maCaLam, maCuaHang)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy lịch làm việc."
                ));

        Long maTaiKhoan = repository.layMaTaiKhoan(username);

        if (repository.dongCa(maCaLam, maTaiKhoan) == 0) {
            throw new IllegalArgumentException(
                    "Ca chưa kết thúc hoặc đã được xác nhận."
            );
        }
    }
}