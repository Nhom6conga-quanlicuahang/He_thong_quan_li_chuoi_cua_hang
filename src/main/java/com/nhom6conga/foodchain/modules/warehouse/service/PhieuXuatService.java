package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.*;
import com.nhom6conga.foodchain.modules.warehouse.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PhieuXuatService {

    private final PhieuXuatRepository phieuXuatRepository;
    private final CtPhieuXuatRepository ctPhieuXuatRepository;
    private final TonKhoRepository tonKhoRepository;
    private final BienDongTonKhoRepository bienDongTonKhoRepository;

    private final KhoRepository khoRepository;
    private final NhanVienRepository nhanVienRepository;
    private final SanPhamRepository sanPhamRepository;
    private final LoHangRepository loHangRepository;

    public PhieuXuatService(
            PhieuXuatRepository phieuXuatRepository,
            CtPhieuXuatRepository ctPhieuXuatRepository,
            TonKhoRepository tonKhoRepository,
            BienDongTonKhoRepository bienDongTonKhoRepository,
            KhoRepository khoRepository,
            NhanVienRepository nhanVienRepository,
            SanPhamRepository sanPhamRepository,
            LoHangRepository loHangRepository) {

        this.phieuXuatRepository = phieuXuatRepository;
        this.ctPhieuXuatRepository = ctPhieuXuatRepository;
        this.tonKhoRepository = tonKhoRepository;
        this.bienDongTonKhoRepository = bienDongTonKhoRepository;

        this.khoRepository = khoRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.loHangRepository = loHangRepository;
    }

    // Lấy danh sách phiếu xuất đang chờ duyệt
    public List<Map<String, Object>> getPhieuXuatChoDuyet() {

        List<Map<String, Object>> ketQua = new ArrayList<>();

        List<PhieuXuat> dsPhieuXuat = phieuXuatRepository.findAll()
                .stream()
                .filter(phieu -> "NHAP".equals(phieu.getTrangThai()))
                .toList();

        for (PhieuXuat phieu : dsPhieuXuat) {

            Map<String, Object> item = new HashMap<>();

            item.put("maPhieuXuat", phieu.getMaPhieuXuat());
            item.put("soChungTu", phieu.getSoChungTu());
            item.put("maKho", phieu.getMaKho());
            item.put("maNhanVien", phieu.getMaNhanVien());
            item.put("ngayXuat", phieu.getNgayXuat());
            item.put("loaiXuat", phieu.getLoaiXuat());
            item.put("lyDo", phieu.getLyDo());
            item.put("trangThai", phieu.getTrangThai());

            // Lấy tên kho
            String tenKho = khoRepository.findById(phieu.getMaKho())
                    .map(Kho::getTenKho)
                    .orElse("Không xác định");

            item.put("tenKho", tenKho);

            // Lấy thông tin nhân viên lập phiếu
            String tenNhanVien = nhanVienRepository
                    .findById(phieu.getMaNhanVien())
                    .map(nv -> nv.getMaNhanVienCode() + " - " + nv.getHoTen())
                    .orElse("Không xác định");

            item.put("tenNhanVien", tenNhanVien);

            ketQua.add(item);
        }

        return ketQua;
    }

    // Lấy thông tin chung của phiếu xuất
public Map<String, Object> getThongTinPhieuXuat(Long maPhieuXuat) {

    PhieuXuat phieu = phieuXuatRepository.findById(maPhieuXuat)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Phiếu xuất không tồn tại!"));

    Map<String, Object> thongTin = new HashMap<>();

    thongTin.put("maPhieuXuat", phieu.getMaPhieuXuat());
    thongTin.put("soChungTu", phieu.getSoChungTu());
    thongTin.put("ngayXuat", phieu.getNgayXuat());
    thongTin.put("loaiXuat", phieu.getLoaiXuat());
    thongTin.put("lyDo", phieu.getLyDo());
    thongTin.put("trangThai", phieu.getTrangThai());

    // Lấy tên kho
    String tenKho = khoRepository.findById(phieu.getMaKho())
            .map(Kho::getTenKho)
            .orElse("Không xác định");

    thongTin.put("tenKho", tenKho);

    // Lấy tên nhân viên
    String tenNhanVien = nhanVienRepository
            .findById(phieu.getMaNhanVien())
            .map(nv -> nv.getMaNhanVienCode() + " - " + nv.getHoTen())
            .orElse("Không xác định");

    thongTin.put("tenNhanVien", tenNhanVien);

    return thongTin;
}

    // Lấy chi tiết phiếu xuất kèm tên sản phẩm và mã lô
    public List<Map<String, Object>> getChiTietPhieuXuat(Long maPhieuXuat) {

        if (maPhieuXuat == null) {
            throw new IllegalArgumentException(
                    "Mã phiếu xuất không hợp lệ!");
        }

        phieuXuatRepository.findById(maPhieuXuat)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu xuất không tồn tại!"));

        List<CtPhieuXuat> dsChiTiet =
                ctPhieuXuatRepository.findByMaPhieuXuat(maPhieuXuat);

        List<Map<String, Object>> ketQua = new ArrayList<>();

        for (CtPhieuXuat ct : dsChiTiet) {

            Map<String, Object> item = new HashMap<>();

            item.put("maCtXuat", ct.getMaCtXuat());
            item.put("maSanPham", ct.getMaSanPham());
            item.put("maLoHang", ct.getMaLoHang());
            item.put("soLuong", ct.getSoLuong());

            // Lấy tên sản phẩm
            String tenSanPham = sanPhamRepository
                    .findById(ct.getMaSanPham())
                    .map(SanPham::getTenSanPham)
                    .orElse("Không xác định");

            item.put("tenSanPham", tenSanPham);

            // Lấy mã lô hàng
            String maLoCode = "Không có";

            if (ct.getMaLoHang() != null) {
                maLoCode = loHangRepository
                        .findById(ct.getMaLoHang())
                        .map(LoHang::getMaLoCode)
                        .orElse("Không xác định");
            }

            item.put("maLoCode", maLoCode);

            ketQua.add(item);
        }

        return ketQua;
    }

    
    // Duyệt phiếu xuất, trừ tồn kho và ghi lịch sử biến động
    @Transactional
    public void duyetPhieuXuat(Long maPhieuXuat) {

        PhieuXuat phieu = phieuXuatRepository.findById(maPhieuXuat)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu xuất không tồn tại!"));

        if (!"NHAP".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được duyệt phiếu đang chờ duyệt!");
        }

        List<CtPhieuXuat> dsChiTiet =
                ctPhieuXuatRepository.findByMaPhieuXuat(maPhieuXuat);

        if (dsChiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu xuất chưa có sản phẩm!");
        }

        // Phân biệt loại chứng từ hàng hỏng và phiếu xuất thông thường
        String loaiChungTu = "HANG_HONG".equals(phieu.getLoaiXuat())
                ? "PHIEU_HANG_HONG"
                : "PHIEU_XUAT";

        // Kiểm tra và cộng gộp số lượng theo sản phẩm và lô hàng
        Map<String, BigDecimal> tongSoLuong = new HashMap<>();

        for (CtPhieuXuat chiTiet : dsChiTiet) {

            if (chiTiet.getSoLuong() == null
                    || chiTiet.getSoLuong()
                            .compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Số lượng xuất phải lớn hơn 0!");
            }

            String key = chiTiet.getMaSanPham()
                    + "-"
                    + chiTiet.getMaLoHang();

            tongSoLuong.merge(
                    key,
                    chiTiet.getSoLuong(),
                    BigDecimal::add
            );
        }

        // Kiểm tra tồn kho trước khi cập nhật
        for (Map.Entry<String, BigDecimal> entry
                : tongSoLuong.entrySet()) {

            String[] parts = entry.getKey().split("-");

            Long maSanPham = Long.valueOf(parts[0]);

            Long maLoHang = parts[1].equals("null")
                    ? null
                    : Long.valueOf(parts[1]);

            BigDecimal soLuongXuat = entry.getValue();

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(),
                            maSanPham,
                            maLoHang
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Không tìm thấy tồn kho của sản phẩm ID: "
                                    + maSanPham));

            if (tonKho.getSoLuong().compareTo(soLuongXuat) < 0) {
                throw new IllegalArgumentException(
                        "Sản phẩm ID " + maSanPham
                                + " không đủ số lượng tồn kho!");
            }
        }

        // Sau khi kiểm tra toàn bộ, tiến hành trừ tồn kho
        for (Map.Entry<String, BigDecimal> entry
                : tongSoLuong.entrySet()) {

            String[] parts = entry.getKey().split("-");

            Long maSanPham = Long.valueOf(parts[0]);

            Long maLoHang = parts[1].equals("null")
                    ? null
                    : Long.valueOf(parts[1]);

            BigDecimal soLuongXuat = entry.getValue();

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(),
                            maSanPham,
                            maLoHang
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Không tìm thấy tồn kho!"));

            BigDecimal tonMoi = tonKho.getSoLuong()
                    .subtract(soLuongXuat);

            tonKho.setSoLuong(tonMoi);
            tonKhoRepository.save(tonKho);

            // Ghi lịch sử biến động kho
            BienDongTonKho bienDong = new BienDongTonKho();

            bienDong.setMaKho(phieu.getMaKho());
            bienDong.setMaSanPham(maSanPham);
            bienDong.setMaLoHang(maLoHang);
            bienDong.setLoaiBienDong("XUAT");
            bienDong.setSoLuongThayDoi(soLuongXuat.negate());
            bienDong.setTonSau(tonMoi);
            bienDong.setLoaiChungTu(loaiChungTu);
            bienDong.setMaChungTu(String.valueOf(maPhieuXuat));

            bienDongTonKhoRepository.save(bienDong);
        }

        // Cập nhật trạng thái phiếu
        phieu.setTrangThai("DA_XAC_NHAN");
        phieuXuatRepository.save(phieu);
    }


    // Từ chối phiếu xuất
    @Transactional
    public void tuChoiPhieuXuat(Long maPhieuXuat) {

        PhieuXuat phieu = phieuXuatRepository.findById(maPhieuXuat)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu xuất không tồn tại!"));

        if (!"NHAP".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được từ chối phiếu đang chờ duyệt!");
        }

        // Không cập nhật tồn kho khi từ chối
        phieu.setTrangThai("HUY");

        phieuXuatRepository.save(phieu);
    }
}
