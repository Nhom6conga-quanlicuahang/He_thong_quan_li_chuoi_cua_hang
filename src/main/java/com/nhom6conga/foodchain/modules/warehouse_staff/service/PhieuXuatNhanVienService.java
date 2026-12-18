package com.nhom6conga.foodchain.modules.warehouse_staff.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuXuat;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtPhieuXuat;
import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuHangHong;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtHangHong;
import com.nhom6conga.foodchain.modules.warehouse.entity.Kho;
import com.nhom6conga.foodchain.modules.warehouse.entity.SanPham;
import com.nhom6conga.foodchain.modules.warehouse.entity.LoHang;
import com.nhom6conga.foodchain.modules.warehouse.entity.NhanVien;
import com.nhom6conga.foodchain.modules.warehouse.entity.TonKho;

import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuXuatRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtPhieuXuatRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuHangHongRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtHangHongRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.SanPhamRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.LoHangRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.NhanVienRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PhieuXuatNhanVienService {

    private final PhieuXuatRepository phieuXuatRepository;
    private final CtPhieuXuatRepository ctPhieuXuatRepository;
    private final PhieuHangHongRepository phieuHangHongRepository;
    private final CtHangHongRepository ctHangHongRepository;
    private final KhoRepository khoRepository;
    private final SanPhamRepository sanPhamRepository;
    private final LoHangRepository loHangRepository;
    private final NhanVienRepository nhanVienRepository;
    private final TonKhoRepository tonKhoRepository;

    public PhieuXuatNhanVienService(
            PhieuXuatRepository phieuXuatRepository,
            CtPhieuXuatRepository ctPhieuXuatRepository,
            PhieuHangHongRepository phieuHangHongRepository,
            CtHangHongRepository ctHangHongRepository,
            KhoRepository khoRepository,
            SanPhamRepository sanPhamRepository,
            LoHangRepository loHangRepository,
            NhanVienRepository nhanVienRepository,
            TonKhoRepository tonKhoRepository) {

        this.phieuXuatRepository = phieuXuatRepository;
        this.ctPhieuXuatRepository = ctPhieuXuatRepository;
        this.phieuHangHongRepository = phieuHangHongRepository;
        this.ctHangHongRepository = ctHangHongRepository;
        this.khoRepository = khoRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.loHangRepository = loHangRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.tonKhoRepository = tonKhoRepository;
    }

    @Transactional
    public PhieuXuat taoPhieuXuat(
            PhieuXuat phieu,
            List<CtPhieuXuat> danhSachChiTiet) {

        kiemTraThongTinChung(
                phieu.getMaKho(),
                phieu.getMaNhanVien(),
                phieu.getLyDo(),
                danhSachChiTiet.stream()
                        .map(ct -> new ThongTinSanPham(
                                ct.getMaSanPham(),
                                ct.getMaLoHang(),
                                ct.getSoLuong()))
                        .toList()
        );

        // Hàng hỏng được lưu vào bảng riêng.
        if ("HANG_HONG".equals(phieu.getLoaiXuat())) {
            taoPhieuHangHong(phieu, danhSachChiTiet);
            return phieu;
        }

        // Các loại xuất còn lại lưu theo nghiệp vụ phiếu xuất.
        phieu.setSoChungTu(taoSoChungTuTuDong());
        phieu.setTrangThai("NHAP");

        PhieuXuat phieuDaLuu = phieuXuatRepository.save(phieu);

        for (CtPhieuXuat chiTiet : danhSachChiTiet) {
            chiTiet.setMaPhieuXuat(phieuDaLuu.getMaPhieuXuat());
        }

        ctPhieuXuatRepository.saveAll(danhSachChiTiet);

        return phieuDaLuu;
    }

    private void taoPhieuHangHong(
            PhieuXuat phieu,
            List<CtPhieuXuat> danhSachChiTiet) {

        if (phieu.getLyDo() == null || phieu.getLyDo().isBlank()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập lý do ghi nhận hàng hỏng!");
        }

        PhieuHangHong phieuHong = new PhieuHangHong();

        phieuHong.setMaKho(phieu.getMaKho());
        phieuHong.setMaTaoBoi(phieu.getMaNhanVien());
        phieuHong.setSoPhieu(
                "HH-" + Year.now().getValue() + "-"
                        + UUID.randomUUID().toString()
                                .substring(0, 8).toUpperCase()
        );
        phieuHong.setNgayLap(java.time.LocalDateTime.now());
        phieuHong.setLyDo(phieu.getLyDo());
        phieuHong.setTrangThai("CHO_DUYET");

        PhieuHangHong phieuDaLuu =
                phieuHangHongRepository.save(phieuHong);

        List<CtHangHong> chiTietHangHong = danhSachChiTiet.stream()
                .map(ct -> {
                    CtHangHong dong = new CtHangHong();
                    dong.setMaHangHong(phieuDaLuu.getMaHangHong());
                    dong.setMaSanPham(ct.getMaSanPham());
                    dong.setMaLoHang(ct.getMaLoHang());
                    dong.setSoLuong(ct.getSoLuong());
                    return dong;
                })
                .toList();

        ctHangHongRepository.saveAll(chiTietHangHong);
    }

    private void kiemTraThongTinChung(
            Long maKho,
            Long maNhanVien,
            String lyDo,
            List<ThongTinSanPham> danhSachChiTiet) {

        if (maKho == null || maNhanVien == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn kho và nhân viên!");
        }

        if (danhSachChiTiet == null || danhSachChiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu xuất phải có ít nhất một sản phẩm!");
        }

        if (lyDo != null && lyDo.length() > 500) {
            throw new IllegalArgumentException(
                    "Lý do xuất không được vượt quá 500 ký tự!");
        }

        khoRepository.findById(maKho)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kho không tồn tại!"));

        NhanVien nhanVien = nhanVienRepository.findById(maNhanVien)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Nhân viên không tồn tại!"));

        if (!"DANG_LAM".equals(nhanVien.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Nhân viên hiện không trong trạng thái làm việc!");
        }

        for (int i = 0; i < danhSachChiTiet.size(); i++) {

            ThongTinSanPham ct = danhSachChiTiet.get(i);

            if (ct.maSanPham() == null) {
                throw new IllegalArgumentException(
                        "Vui lòng chọn sản phẩm ở dòng " + (i + 1) + "!");
            }

            if (ct.soLuong() == null
                    || ct.soLuong().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Số lượng ở dòng " + (i + 1)
                                + " phải lớn hơn 0!");
            }

            SanPham sanPham = sanPhamRepository.findById(ct.maSanPham())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Sản phẩm không tồn tại!"));

            if (Boolean.TRUE.equals(sanPham.getQuanLyLo())
                    && ct.maLoHang() == null) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + sanPham.getTenSanPham()
                                + " yêu cầu thông tin lô hàng!");
            }

            if (ct.maLoHang() != null) {
                LoHang loHang = loHangRepository.findById(ct.maLoHang())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Lô hàng không tồn tại!"));

                if (!loHang.getMaKho().equals(maKho)
                        || !loHang.getMaSanPham().equals(ct.maSanPham())) {
                    throw new IllegalArgumentException(
                            "Lô hàng không thuộc kho hoặc sản phẩm đã chọn!");
                }
            }

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            maKho, ct.maSanPham(), ct.maLoHang())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Sản phẩm " + sanPham.getTenSanPham()
                                    + " không có tồn kho tại kho đã chọn!"));

            BigDecimal tongSoLuong = ct.soLuong();

            for (int j = 0; j < i; j++) {
                ThongTinSanPham dongTruoc = danhSachChiTiet.get(j);

                if (dongTruoc.maSanPham().equals(ct.maSanPham())
                        && Objects.equals(
                                dongTruoc.maLoHang(), ct.maLoHang())) {
                    tongSoLuong = tongSoLuong.add(dongTruoc.soLuong());
                }
            }

            if (tongSoLuong.compareTo(tonKho.getSoLuong()) > 0) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + sanPham.getTenSanPham()
                                + " không đủ tồn kho! Số lượng tồn: "
                                + tonKho.getSoLuong()
                                + ", tổng số lượng yêu cầu: "
                                + tongSoLuong);
            }
        }
    }

    private String taoSoChungTuTuDong() {

        int namHienTai = Year.now().getValue();
        String hauTo = "-" + namHienTai;

        List<PhieuXuat> danhSachPhieu =
                phieuXuatRepository.findBySoChungTuStartingWith("PX");

        int soThuTuLonNhat = danhSachPhieu.stream()
                .map(PhieuXuat::getSoChungTu)
                .filter(so -> so != null && so.endsWith(hauTo))
                .map(so -> {
                    Matcher matcher = Pattern
                            .compile("^PX(\\d+)-" + namHienTai + "$")
                            .matcher(so);

                    return matcher.matches()
                            ? Integer.parseInt(matcher.group(1))
                            : 0;
                })
                .max(Integer::compareTo)
                .orElse(0);

        return String.format(
                "PX%03d-%d",
                soThuTuLonNhat + 1,
                namHienTai
        );
    }

    private record ThongTinSanPham(
            Long maSanPham,
            Long maLoHang,
            BigDecimal soLuong) {
    }
}
