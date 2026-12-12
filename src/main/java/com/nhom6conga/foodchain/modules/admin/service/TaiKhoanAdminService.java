package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanVaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.service.NhatKyHoatDongAdminService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaiKhoanAdminService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final PasswordEncoder passwordEncoder;
    private final VaiTroRepository vaiTroRepository;
    private final TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;
    private final NhatKyHoatDongAdminService nhatKyService;

    public TaiKhoanAdminService(
            TaiKhoanRepository taiKhoanRepository,
            PasswordEncoder passwordEncoder,
            VaiTroRepository vaiTroRepository,
            TaiKhoanVaiTroRepository taiKhoanVaiTroRepository,
            NhatKyHoatDongAdminService nhatKyService) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.passwordEncoder = passwordEncoder;
        this.vaiTroRepository = vaiTroRepository;
        this.taiKhoanVaiTroRepository = taiKhoanVaiTroRepository;
        this.nhatKyService = nhatKyService;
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
    public Long taoTaiKhoan(
            String tenDangNhap,
            String matKhau,
            Long maNhanVien,
            Long maKhachHang,
            String tenDangNhapAdmin,
            String diaChiIp) {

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

        if (maNhanVien != null) {
            if (taiKhoanRepository.countNhanVienId(maNhanVien) == 0) {
                throw new IllegalArgumentException(
                        "Không tìm thấy nhân viên có mã " + maNhanVien + ".");
            }
            if (taiKhoanRepository.existsByMaNhanVien(maNhanVien)) {
                throw new IllegalArgumentException(
                        "Nhân viên mã " + maNhanVien + " đã được gắn tài khoản.");
            }
        }

        if (maKhachHang != null) {
            if (taiKhoanRepository.countKhachHangId(maKhachHang) == 0) {
                throw new IllegalArgumentException(
                        "Không tìm thấy khách hàng có mã " + maKhachHang + ".");
            }
            if (taiKhoanRepository.existsByMaKhachHang(maKhachHang)) {
                throw new IllegalArgumentException(
                        "Khách hàng mã " + maKhachHang + " đã được gắn tài khoản.");
            }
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

        TaiKhoan taiKhoanDaLuu = taiKhoanRepository.save(taiKhoan);
        nhatKyService.ghiNhanHanhDong(
                tenDangNhapAdmin,
                "TAO_TAI_KHOAN",
                "TAI_KHOAN",
                taiKhoanDaLuu.getMaTaiKhoan(),
                "{}",
                diaChiIp);
        return taiKhoanDaLuu.getMaTaiKhoan();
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

    @Transactional
    public void capNhatTenDangNhap(Long maTaiKhoan, String tenDangNhapMoi) {
        if (tenDangNhapMoi == null || tenDangNhapMoi.isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }

        String tenDangNhap = tenDangNhapMoi.trim();

        TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản."));

        var taiKhoanTrungTen = taiKhoanRepository.findByTenDangNhap(tenDangNhap);
        if (taiKhoanTrungTen.isPresent()
                && !taiKhoanTrungTen.get().getMaTaiKhoan().equals(maTaiKhoan)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }

        taiKhoan.setTenDangNhap(tenDangNhap);
        taiKhoanRepository.save(taiKhoan);
    }

    // ===== Thêm và gỡ vai trò cho tài khoản đã kích hoạt =====

    public List<TaiKhoanVaiTro> layVaiTroCuaTaiKhoan(Long maTaiKhoan) {
        return taiKhoanVaiTroRepository.findByMaTaiKhoan(maTaiKhoan);
    }

    @Transactional
    public void themVaiTroChoTaiKhoanDangHoatDong(
            Long maTaiKhoan,
            Long maVaiTro,
            String phamViLoai,
            Long maPhamVi) {

        TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy tài khoản"));

        if (!"HOAT_DONG".equals(taiKhoan.getTrangThai())) {
            throw new IllegalStateException(
                    "Chỉ thêm vai trò cho tài khoản đang hoạt động.");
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
    }

    @Transactional
    public void goVaiTro(Long maTaiKhoan, Long maGanVaiTro) {
        TaiKhoanVaiTro tkvt = taiKhoanVaiTroRepository.findById(maGanVaiTro)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy vai trò đã gán"));

        if (!tkvt.getMaTaiKhoan().equals(maTaiKhoan)) {
            throw new IllegalArgumentException(
                    "Vai trò này không thuộc tài khoản đã chọn.");
        }

        int soVaiTro = taiKhoanVaiTroRepository.findByMaTaiKhoan(maTaiKhoan).size();
        if (soVaiTro <= 1) {
            throw new IllegalStateException(
                    "Tài khoản phải còn ít nhất một vai trò. Nếu không cần, hãy khóa tài khoản.");
        }

        taiKhoanVaiTroRepository.delete(tkvt);
    }
}