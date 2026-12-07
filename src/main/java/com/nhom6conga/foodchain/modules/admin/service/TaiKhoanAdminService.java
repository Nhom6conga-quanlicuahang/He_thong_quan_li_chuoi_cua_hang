package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanVaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;

@Service
public class TaiKhoanAdminService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final PasswordEncoder passwordEncoder;
    private final VaiTroRepository vaiTroRepository;
    private final TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;

    public TaiKhoanAdminService(
            TaiKhoanRepository taiKhoanRepository,
        PasswordEncoder passwordEncoder,
        VaiTroRepository vaiTroRepository,
        TaiKhoanVaiTroRepository taiKhoanVaiTroRepository) {
    this.taiKhoanRepository = taiKhoanRepository;
    this.passwordEncoder = passwordEncoder;
    this.vaiTroRepository = vaiTroRepository;
    this.taiKhoanVaiTroRepository = taiKhoanVaiTroRepository;
    }

    @Transactional
    public String toggleTrangThai(Long maTaiKhoan) {
        TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản"));

        if ("HOAT_DONG".equals(taiKhoan.getTrangThai())) {
            taiKhoan.setTrangThai("BI_KHOA");
        } else if ("BI_KHOA".equals(taiKhoan.getTrangThai())) {
            taiKhoan.setTrangThai("HOAT_DONG");
        } else {
            throw new IllegalStateException(
                    "Chỉ có thể khóa hoặc mở khóa tài khoản đang hoạt động/bị khóa");
        }

        taiKhoanRepository.save(taiKhoan);
        return taiKhoan.getTrangThai();
    }

    @Transactional
    public void resetMatKhau(Long maTaiKhoan, String matKhauMoi) {
        if (matKhauMoi == null || matKhauMoi.length() < 8) {
            throw new IllegalArgumentException(
                    "Mật khẩu mới phải có ít nhất 8 ký tự");
        }

        TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản"));

        taiKhoan.setMatKhauHash(passwordEncoder.encode(matKhauMoi));
        taiKhoanRepository.save(taiKhoan);
    }

    @Transactional
    public void taoTaiKhoan(
            String tenDangNhap,
            String matKhau,
            Long maNhanVien,
            Long maKhachHang) {

        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập không được để trống.");
        }
        tenDangNhap = tenDangNhap.trim();

        if (matKhau == null || matKhau.length() < 8) {
            throw new IllegalArgumentException(
                    "Mật khẩu phải có ít nhất 8 ký tự.");
        }

        if ((maNhanVien != null && maNhanVien <= 0)
                || (maKhachHang != null && maKhachHang <= 0)) {
            throw new IllegalArgumentException(
                    "Mã nhân viên/khách hàng phải lớn hơn 0.");
        }

        // Phải gắn đúng một đối tượng: nhân viên hoặc khách hàng.
        if ((maNhanVien == null) == (maKhachHang == null)) {
            throw new IllegalArgumentException(
                    "Chọn đúng một mã nhân viên hoặc mã khách hàng.");
        }

        if (taiKhoanRepository.findByTenDangNhap(tenDangNhap).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        TaiKhoan taiKhoan = new TaiKhoan(
                tenDangNhap,
                passwordEncoder.encode(matKhau),
                "CHO_KICH_HOAT",
                maNhanVien,
                maKhachHang
        );

        taiKhoanRepository.save(taiKhoan);
    }
    @Transactional
public void ganVaiTroVaKichHoat(
        Long maTaiKhoan,
        Long maVaiTro,
        String phamViLoai,
        Long maPhamVi) {

    TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy tài khoản"));

    if (!"CHO_KICH_HOAT".equals(taiKhoan.getTrangThai())) {
        throw new IllegalStateException(
                "Chỉ tài khoản đang chờ kích hoạt mới dùng được chức năng này.");
    }

    var vaiTro = vaiTroRepository.findById(maVaiTro)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy vai trò"));

    if (!"HOAT_DONG".equals(vaiTro.getTrangThai())) {
        throw new IllegalArgumentException("Vai trò này đang ngừng hoạt động.");
    }

    if (phamViLoai == null || maPhamVi == null
            || !("TOAN_HE_THONG".equals(phamViLoai)
                 || "KHU_VUC".equals(phamViLoai)
                 || "CUA_HANG".equals(phamViLoai))) {
        throw new IllegalArgumentException("Phạm vi vai trò không hợp lệ.");
    }

    if (("TOAN_HE_THONG".equals(phamViLoai) && maPhamVi != 0)
            || (!"TOAN_HE_THONG".equals(phamViLoai) && maPhamVi <= 0)) {
        throw new IllegalArgumentException("Mã phạm vi không hợp lệ.");
    }

    boolean daGan = taiKhoanVaiTroRepository
            .existsByMaTaiKhoanAndMaVaiTroAndPhamViLoaiAndMaPhamVi(
                    maTaiKhoan, maVaiTro, phamViLoai, maPhamVi);

    if (daGan) {
        throw new IllegalArgumentException("Vai trò này đã được gán.");
    }

    taiKhoanVaiTroRepository.save(
            new TaiKhoanVaiTro(maTaiKhoan, maVaiTro, phamViLoai, maPhamVi));

    taiKhoan.setTrangThai("HOAT_DONG");
    taiKhoanRepository.save(taiKhoan);
    }
}