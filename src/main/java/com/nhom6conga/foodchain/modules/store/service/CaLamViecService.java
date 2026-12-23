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

    public List<NhanVienPhanCaOption> danhSachNhanVienPhanCa(String username) {
        return repository.danhSachNhanVienPhanCa(layCuaHang(username));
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

    public List<CaLamThucTeResponse> danhSachCaCuaNhanVien(String username, LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null || tuNgay.isAfter(denNgay)) throw new IllegalArgumentException("Khoảng ngày không hợp lệ.");
        return repository.danhSachCaCuaNhanVien(repository.nhanVienCuaTaiKhoan(username), tuNgay, denNgay);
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
    public void batDauCaCuaNhanVien(String username, Long maCaLam) {
        Long maNhanVien = repository.nhanVienCuaTaiKhoan(username);
        if (!repository.caThuocNhanVien(maCaLam, maNhanVien)) throw new org.springframework.security.access.AccessDeniedException("Bạn chỉ được chấm công cho ca của mình.");
        var ca = repository.timCaCuaNhanVien(maCaLam, maNhanVien).orElseThrow();
        if (ca.ngayLam().isAfter(LocalDate.now())) throw new IllegalArgumentException("Chỉ được chấm công trong ngày làm.");
        if (ca.ngayLam().isBefore(LocalDate.now()) && !ca.choPhepChamBu()) throw new IllegalArgumentException("Ca ngày cũ đã khóa. Liên hệ admin để mở chấm bù.");
        if (repository.batDauCa(maCaLam) == 0) throw new IllegalArgumentException("Ca đã bắt đầu hoặc không còn mở.");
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
    public void ketThucCaCuaNhanVien(String username, Long maCaLam) {
        Long maNhanVien = repository.nhanVienCuaTaiKhoan(username);
        if (!repository.caThuocNhanVien(maCaLam, maNhanVien)) throw new org.springframework.security.access.AccessDeniedException("Bạn chỉ được chấm công cho ca của mình.");
        var ca = repository.timCaCuaNhanVien(maCaLam, maNhanVien).orElseThrow();
        if (ca.ngayLam().isAfter(LocalDate.now())) throw new IllegalArgumentException("Chỉ được chấm công trong ngày làm.");
        if (ca.ngayLam().isBefore(LocalDate.now()) && !ca.choPhepChamBu()) throw new IllegalArgumentException("Ca ngày cũ đã khóa. Liên hệ admin để mở chấm bù.");
        if (repository.ketThucCa(maCaLam) == 0) throw new IllegalArgumentException("Không thể kết thúc ca. Hãy kiểm tra giờ bắt đầu.");
    }

    @Transactional
    public void suaGioVao(String username, Long maCaLam, CapNhatGioCongRequest request) {
        suaGioCong(username, maCaLam, request, "BAT_DAU");
    }

    @Transactional
    public void suaGioRa(String username, Long maCaLam, CapNhatGioCongRequest request) {
        suaGioCong(username, maCaLam, request, "KET_THUC");
    }

    private void suaGioCong(String username, Long maCaLam, CapNhatGioCongRequest request, String truong) {
        Long maCuaHang = layCuaHang(username);
        if (request == null || request.gioMoi() == null || request.lyDo() == null || request.lyDo().isBlank() || request.lyDo().length() > 500) throw new IllegalArgumentException("Chọn giờ mới và nhập lý do (tối đa 500 ký tự).");
        var ca = repository.timCaThucTe(maCaLam, maCuaHang).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca trong cửa hàng."));
        if (truong.equals("BAT_DAU") && ca.ketThucLuc() != null && request.gioMoi().isAfter(ca.ketThucLuc())) throw new IllegalArgumentException("Giờ vào phải trước giờ ra.");
        if (truong.equals("KET_THUC") && (ca.batDauLuc() == null || request.gioMoi().isBefore(ca.batDauLuc()))) throw new IllegalArgumentException("Giờ ra phải sau giờ vào.");
        // Quyền khóa chấm bù của admin chỉ áp dụng cho nhân viên tự chấm.
        // Quản lý cửa hàng vẫn được sửa giờ công có lý do và được ghi audit log.
        repository.suaGioCong(maCaLam, repository.layMaTaiKhoan(username), truong, request.gioMoi(), request.lyDo().trim());
    }

    @Transactional
    public void yeuCauChinhCong(String username, Long maCaLam, YeuCauChinhCongRequest request) {
        Long employee = repository.nhanVienCuaTaiKhoan(username);
        if (!repository.caThuocNhanVien(maCaLam, employee)) throw new org.springframework.security.access.AccessDeniedException("Bạn chỉ được gửi yêu cầu cho ca của mình.");
        if (request == null || request.gioMoi() == null || request.lyDo() == null || request.lyDo().isBlank() || request.lyDo().length() > 500 || !List.of("BAT_DAU","KET_THUC").contains(request.truongDuocSua())) throw new IllegalArgumentException("Chọn mốc giờ và nhập lý do (tối đa 500 ký tự).");
        Long account = repository.layMaTaiKhoan(username);
        var ca = repository.timCaCuaNhanVien(maCaLam, employee).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca."));
        if ("BAT_DAU".equals(request.truongDuocSua()) && ca.ketThucLuc()!=null && request.gioMoi().isAfter(ca.ketThucLuc())) throw new IllegalArgumentException("Giờ vào phải trước giờ ra.");
        if ("KET_THUC".equals(request.truongDuocSua()) && (ca.batDauLuc()==null || request.gioMoi().isBefore(ca.batDauLuc()))) throw new IllegalArgumentException("Giờ ra phải sau giờ vào.");
        repository.taoYeuCauChinhCong(maCaLam, account, request.truongDuocSua(), request.gioMoi(), request.lyDo().trim());
    }

    public List<java.util.Map<String,Object>> yeuCauChoDuyet(String username) { return repository.yeuCauChoDuyet(layCuaHang(username)); }

    @Transactional
    public void xuLyYeuCau(String username, Long id, boolean approve, String note) {
        if (repository.xuLyYeuCau(id, repository.layMaTaiKhoan(username), approve, note) == 0) throw new IllegalArgumentException("Yêu cầu không tồn tại hoặc đã được xử lý.");
    }

    @Transactional
    public void suaDeXuatCong(String username, Long id, YeuCauChinhCongRequest request) {
        if (request == null || request.gioMoi() == null || request.lyDo() == null || request.lyDo().isBlank() || !List.of("BAT_DAU","KET_THUC").contains(request.truongDuocSua())) throw new IllegalArgumentException("Chọn mốc giờ và nhập lý do.");
        if (repository.suaDeXuatCong(id,request.truongDuocSua(),request.gioMoi(),request.lyDo().trim(),layCuaHang(username))==0) throw new IllegalArgumentException("Yêu cầu không tồn tại hoặc đã xử lý.");
    }

}
