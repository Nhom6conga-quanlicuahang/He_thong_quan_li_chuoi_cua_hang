package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.NhanVienRequest;
import com.nhom6conga.foodchain.modules.store.dto.NhanVienResponse;
import com.nhom6conga.foodchain.modules.store.repository.NhanVienStoreRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class NhanVienStoreService {

    private final NhanVienStoreRepository nhanVienRepository;

    public NhanVienStoreService(
            NhanVienStoreRepository nhanVienRepository) {
        this.nhanVienRepository = nhanVienRepository;
    }

    // Xác định cửa hàng mà tài khoản quản lý được phân quyền.
    private Long layMaCuaHangQuanLy(String tenDangNhap) {

        List<Long> danhSachCuaHang =
                nhanVienRepository.layPhamViCuaHang(tenDangNhap);

        if (danhSachCuaHang.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền quản lý cửa hàng."
            );
        }

        if (danhSachCuaHang.size() > 1) {
            throw new AccessDeniedException(
                    "Tài khoản có nhiều phạm vi cửa hàng. "
                    + "Cần xác định cửa hàng đang quản lý trước khi thực hiện."
            );
        }

        return danhSachCuaHang.get(0);
    }

    // 1. Xem danh sách và tìm kiếm nhân viên.
    public List<NhanVienResponse> layDanhSach(
            String tenDangNhap,
            String tuKhoa) {

        Long maCuaHang = layMaCuaHangQuanLy(tenDangNhap);

        return nhanVienRepository.timDanhSach(
                maCuaHang,
                tuKhoa
        );
    }

    // 2. Xem chi tiết nhân viên.
    public NhanVienResponse layChiTiet(
            String tenDangNhap,
            Long maNhanVien) {

        Long maCuaHang = layMaCuaHangQuanLy(tenDangNhap);

        return nhanVienRepository.timTheoMa(
                maNhanVien,
                maCuaHang
        ).orElseThrow(() ->
                new EntityNotFoundException(
                        "Không tìm thấy nhân viên trong cửa hàng của bạn."
                )
        );
    }

    // 3. Thêm nhân viên mới.
    @Transactional
    public NhanVienResponse themNhanVien(
            String tenDangNhap,
            NhanVienRequest request) {

        Long maCuaHang = layMaCuaHangQuanLy(tenDangNhap);

        String maCode = chuanHoa(request.maNhanVienCode());
        String hoTen = chuanHoa(request.hoTen());

        if (nhanVienRepository.tonTaiMaNhanVien(maCode)) {
            throw new IllegalArgumentException(
                    "Mã nhân viên đã tồn tại."
            );
        }

        kiemTraNgayThang(request);

        Long maNhanVien = nhanVienRepository.themNhanVien(
                maCuaHang,
                maCode,
                hoTen,
                request.ngaySinh(),
                request.gioiTinh(),
                chuanHoaChoPhepTrong(request.soDienThoai()),
                chuanHoaChoPhepTrong(request.email()),
                chuanHoaChoPhepTrong(request.diaChi()),
                request.ngayVaoLam()
        );

        return nhanVienRepository.timTheoMa(
                maNhanVien,
                maCuaHang
        ).orElseThrow(() ->
                new IllegalStateException(
                        "Đã thêm nhân viên nhưng không thể lấy lại dữ liệu."
                )
        );
    }

    // 4. Cập nhật thông tin nhân viên.
    @Transactional
    public NhanVienResponse capNhatNhanVien(
            String tenDangNhap,
            Long maNhanVien,
            NhanVienRequest request) {

        Long maCuaHang = layMaCuaHangQuanLy(tenDangNhap);

        kiemTraNhanVienTonTai(maNhanVien, maCuaHang);
        kiemTraNgayThang(request);

        String maCode = chuanHoa(request.maNhanVienCode());

        if (nhanVienRepository.tonTaiMaNhanVienKhac(
                maCode,
                maNhanVien)) {

            throw new IllegalArgumentException(
                    "Mã nhân viên đã được sử dụng bởi nhân viên khác."
            );
        }

        int soDongCapNhat = nhanVienRepository.capNhatNhanVien(
                maNhanVien,
                maCuaHang,
                maCode,
                chuanHoa(request.hoTen()),
                request.ngaySinh(),
                request.gioiTinh(),
                chuanHoaChoPhepTrong(request.soDienThoai()),
                chuanHoaChoPhepTrong(request.email()),
                chuanHoaChoPhepTrong(request.diaChi()),
                request.ngayVaoLam()
        );

        if (soDongCapNhat == 0) {
            throw new EntityNotFoundException(
                    "Không tìm thấy nhân viên cần cập nhật."
            );
        }

        return layChiTiet(tenDangNhap, maNhanVien);
    }

    // 5. Cập nhật trạng thái nhân viên.
    @Transactional
    public NhanVienResponse capNhatTrangThai(
            String tenDangNhap,
            Long maNhanVien,
            String trangThai) {

        Long maCuaHang = layMaCuaHangQuanLy(tenDangNhap);

        kiemTraNhanVienTonTai(maNhanVien, maCuaHang);

        if (!List.of("DANG_LAM", "TAM_NGHI", "DA_NGHI")
                .contains(trangThai)) {

            throw new IllegalArgumentException(
                    "Trạng thái nhân viên không hợp lệ."
            );
        }

        nhanVienRepository.capNhatTrangThai(
                maNhanVien,
                maCuaHang,
                trangThai
        );

        return layChiTiet(tenDangNhap, maNhanVien);
    }

    private void kiemTraNhanVienTonTai(
            Long maNhanVien,
            Long maCuaHang) {

        if (nhanVienRepository.timTheoMa(
                maNhanVien,
                maCuaHang).isEmpty()) {

            throw new EntityNotFoundException(
                    "Không tìm thấy nhân viên trong cửa hàng của bạn."
            );
        }
    }

    private void kiemTraNgayThang(NhanVienRequest request) {

        if (request.ngaySinh() != null
                && request.ngayVaoLam() != null
                && request.ngayVaoLam().isBefore(request.ngaySinh())) {

            throw new IllegalArgumentException(
                    "Ngày vào làm không thể trước ngày sinh."
            );
        }
    }

    private String chuanHoa(String value) {
        return value.trim();
    }

    private String chuanHoaChoPhepTrong(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}