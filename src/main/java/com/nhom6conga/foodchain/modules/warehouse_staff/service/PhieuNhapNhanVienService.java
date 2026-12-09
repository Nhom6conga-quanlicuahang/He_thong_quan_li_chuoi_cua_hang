package com.nhom6conga.foodchain.modules.warehouse_staff.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuNhap;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuNhap;
import com.nhom6conga.foodchain.modules.warehouse.entity.Kho;
import com.nhom6conga.foodchain.modules.warehouse.entity.SanPham;
import com.nhom6conga.foodchain.modules.warehouse.entity.LoHang;
import com.nhom6conga.foodchain.modules.warehouse.entity.NhaCungCap;
import com.nhom6conga.foodchain.modules.warehouse.entity.NhanVien;
import java.time.Year;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuNhapRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtPhieuNhapRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.SanPhamRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.LoHangRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.NhaCungCapRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.NhanVienRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PhieuNhapNhanVienService {

    private final PhieuNhapRepository phieuNhapRepository;
    private final CtPhieuNhapRepository ctPhieuNhapRepository;
    private final KhoRepository khoRepository;
    private final SanPhamRepository sanPhamRepository;
    private final LoHangRepository loHangRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NhanVienRepository nhanVienRepository;

    public PhieuNhapNhanVienService(
            PhieuNhapRepository phieuNhapRepository,
            CtPhieuNhapRepository ctPhieuNhapRepository,
            KhoRepository khoRepository,
            SanPhamRepository sanPhamRepository,
            LoHangRepository loHangRepository,
            NhaCungCapRepository nhaCungCapRepository,
            NhanVienRepository nhanVienRepository) {

        this.phieuNhapRepository = phieuNhapRepository;
        this.ctPhieuNhapRepository = ctPhieuNhapRepository;
        this.khoRepository = khoRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.loHangRepository = loHangRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.nhanVienRepository = nhanVienRepository;
    }

    // Nhân viên lập phiếu nhập kho
    @Transactional
    public PhieuNhap taoPhieuNhap(
            PhieuNhap phieu,
            List<CtPhieuNhap> danhSachChiTiet) {

        // Kiểm tra dữ liệu phiếu nhập
        if (phieu == null) {
            throw new IllegalArgumentException(
                    "Thông tin phiếu nhập không hợp lệ!");
        }

        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu nhập phải có ít nhất một sản phẩm!");
        }

        // Kiểm tra kho
        Kho kho = khoRepository.findById(phieu.getMaKho())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kho không tồn tại!"));

        // Kiểm tra nhân viên
        NhanVien nhanVien = nhanVienRepository
                .findById(phieu.getMaNhanVien())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Nhân viên không tồn tại!"));

        if (!"DANG_LAM".equals(nhanVien.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Nhân viên hiện không trong trạng thái làm việc!");
        }

        // Kiểm tra nhà cung cấp nếu có
        if (phieu.getMaNhaCungCap() != null) {
            nhaCungCapRepository.findById(phieu.getMaNhaCungCap())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Nhà cung cấp không tồn tại!"));
        }

        // Tính tổng tiền từ chi tiết phiếu nhập
        BigDecimal tongTien = BigDecimal.ZERO;

        for (CtPhieuNhap chiTiet : danhSachChiTiet) {

            if (chiTiet.getSoLuong() == null
                    || chiTiet.getSoLuong()
                            .compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Số lượng nhập phải lớn hơn 0!");
            }

            if (chiTiet.getDonGia() == null
                    || chiTiet.getDonGia()
                            .compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Đơn giá không được nhỏ hơn 0!");
            }

            // Kiểm tra sản phẩm
            SanPham sanPham = sanPhamRepository
                    .findById(chiTiet.getMaSanPham())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Sản phẩm không tồn tại!"));

            // Kiểm tra lô hàng nếu sản phẩm có quản lý lô
            if (Boolean.TRUE.equals(sanPham.getQuanLyLo())
                    && chiTiet.getMaLoHang() == null) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + sanPham.getTenSanPham()
                        + " yêu cầu thông tin lô hàng!");
            }

            if (chiTiet.getMaLoHang() != null) {

                LoHang loHang = loHangRepository
                        .findById(chiTiet.getMaLoHang())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Lô hàng không tồn tại!"));

                if (!loHang.getMaKho().equals(phieu.getMaKho())
                        || !loHang.getMaSanPham()
                                .equals(chiTiet.getMaSanPham())) {
                    throw new IllegalArgumentException(
                            "Lô hàng không thuộc kho hoặc sản phẩm đã chọn!");
                }
            }

            // Tính thành tiền ở phía máy chủ
            BigDecimal thanhTien = chiTiet.getSoLuong()
                    .multiply(chiTiet.getDonGia());

            chiTiet.setThanhTien(thanhTien);

            tongTien = tongTien.add(thanhTien);
        }

        // Thiết lập thông tin phiếu
        phieu.setSoChungTu(taoSoChungTuTuDong());
        phieu.setTongTien(tongTien);
        phieu.setTrangThai("NHAP");

        // Lưu phiếu nhập trước để lấy mã phiếu
        PhieuNhap phieuDaLuu = phieuNhapRepository.save(phieu);

        // Gắn mã phiếu nhập cho từng dòng chi tiết
        for (CtPhieuNhap chiTiet : danhSachChiTiet) {
            chiTiet.setMaPhieuNhap(phieuDaLuu.getMaPhieuNhap());
        }

        // Lưu toàn bộ chi tiết phiếu nhập
        ctPhieuNhapRepository.saveAll(danhSachChiTiet);

        // Chưa cập nhật tồn kho ở bước lập phiếu
        return phieuDaLuu;
    }
    
    // Tự động sinh số chứng từ theo năm hiện tại
    private String taoSoChungTuTuDong() {

        int namHienTai = Year.now().getValue();
        String hauTo = "-" + namHienTai;

        List<PhieuNhap> danhSachPhieu =
                phieuNhapRepository.findBySoChungTuStartingWith("PN");

        int soThuTuLonNhat = danhSachPhieu.stream()
                .map(PhieuNhap::getSoChungTu)
                .filter(so -> so != null && so.endsWith(hauTo))
                .map(so -> {
                    Matcher matcher = Pattern
                            .compile("^PN(\\d+)-" + namHienTai + "$")
                            .matcher(so);

                    return matcher.matches()
                            ? Integer.parseInt(matcher.group(1))
                            : 0;
                })
                .max(Integer::compareTo)
                .orElse(0);

        return String.format("PN%03d-%d",
                soThuTuLonNhat + 1, namHienTai);
    }
}
