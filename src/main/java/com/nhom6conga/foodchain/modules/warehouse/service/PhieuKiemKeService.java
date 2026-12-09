package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.PhieuKiemKe;
import com.nhom6conga.foodchain.modules.warehouse.entity.CtKiemKe;
import com.nhom6conga.foodchain.modules.warehouse.repository.KhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.PhieuKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.CtKiemKeRepository;
import com.nhom6conga.foodchain.modules.warehouse.entity.TonKho;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.entity.BienDongTonKho;
import com.nhom6conga.foodchain.modules.warehouse.repository.BienDongTonKhoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PhieuKiemKeService {

    private final PhieuKiemKeRepository phieuKiemKeRepository;
    private final KhoRepository khoRepository;
    private final CtKiemKeRepository ctKiemKeRepository;
    private final TonKhoService tonKhoService;
    private final TonKhoRepository tonKhoRepository;
    private final BienDongTonKhoRepository bienDongTonKhoRepository;

    public PhieuKiemKeService(
        PhieuKiemKeRepository phieuKiemKeRepository,
        KhoRepository khoRepository,
        CtKiemKeRepository ctKiemKeRepository,
        TonKhoService tonKhoService,
        TonKhoRepository tonKhoRepository,
        BienDongTonKhoRepository bienDongTonKhoRepository) {

    this.phieuKiemKeRepository = phieuKiemKeRepository;
    this.khoRepository = khoRepository;
    this.ctKiemKeRepository = ctKiemKeRepository;
    this.tonKhoService = tonKhoService;
    this.tonKhoRepository = tonKhoRepository;
    this.bienDongTonKhoRepository = bienDongTonKhoRepository;
    }

    // Tạo mã phiếu kiểm kê tự động tăng
    private String taoSoPhieuMoi() {

        int namHienTai = Year.now().getValue();
        String hauToNam = "-" + namHienTai;
        String tienTo = "KK";

        int soThuTuLonNhat = 0;

        List<PhieuKiemKe> dsPhieu = phieuKiemKeRepository.findAll();

        for (PhieuKiemKe phieu : dsPhieu) {

            String maPhieu = phieu.getSoPhieu();

            if (maPhieu != null
                    && maPhieu.startsWith(tienTo)
                    && maPhieu.endsWith(hauToNam)) {

                try {
                    int soThuTu = Integer.parseInt(
                            maPhieu.substring(2, maPhieu.length() - hauToNam.length()));

                    if (soThuTu > soThuTuLonNhat) {
                        soThuTuLonNhat = soThuTu;
                    }

                } catch (NumberFormatException e) {
                    // Bỏ qua mã phiếu không đúng định dạng
                }
            }
        }

        return String.format("KK%03d-%d", soThuTuLonNhat + 1, namHienTai);
    }

    // Lập kế hoạch kiểm kê
    @Transactional
    public PhieuKiemKe lapKeHoach(
            Long maKho,
            String maNhanVienCode,
            String ghiChu) {

        if (maKho == null || !khoRepository.existsById(maKho)) {
            throw new IllegalArgumentException(
                    "Kho không tồn tại trong hệ thống!");
        }

        if (maNhanVienCode == null || maNhanVienCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mã nhân viên!");
        }

        Long maTaiKhoan = phieuKiemKeRepository
                .findMaTaiKhoanByMaNhanVienCode(maNhanVienCode.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Mã nhân viên không hợp lệ, nhân viên đã nghỉ "
                        + "hoặc tài khoản không hoạt động!"));

        String soPhieu = taoSoPhieuMoi();

        PhieuKiemKe phieu = new PhieuKiemKe();
        phieu.setMaKho(maKho);
        phieu.setMaTaoBoi(maTaiKhoan);
        phieu.setSoPhieu(soPhieu);
        phieu.setTrangThai("NHAP");
        phieu.setGhiChu(ghiChu);

        return phieuKiemKeRepository.save(phieu);
    }

    // Lưu kết quả kiểm kê
    @Transactional
    public void luuKetQua(
            Long maKiemKe,
            List<Long> dsMaSanPham,
            List<String> dsMaLoHang,
            List<BigDecimal> dsSoLuongThucTe,
            List<String> dsLyDoChenhLech) {

        PhieuKiemKe phieu = phieuKiemKeRepository.findById(maKiemKe)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu kiểm kê không tồn tại!"));

        if (!"NHAP".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Phiếu kiểm kê không ở trạng thái cho phép nhập kết quả!");
        }

        if (dsMaSanPham == null || dsMaLoHang == null
        || dsSoLuongThucTe == null
        || dsLyDoChenhLech == null
        || dsMaSanPham.isEmpty()
        || dsMaSanPham.size() != dsMaLoHang.size()
        || dsMaSanPham.size() != dsSoLuongThucTe.size()
        || dsMaSanPham.size() != dsLyDoChenhLech.size()) {

            throw new IllegalArgumentException(
                    "Dữ liệu kiểm kê không hợp lệ!");
        }   
        
        // Lấy số lượng tồn kho hiện tại từ cơ sở dữ liệu
        List<Object[]> dsTonKho =
                tonKhoService.getChiTietTonKhoTheoKho(phieu.getMaKho());

        Set<String> dongDaKiemKe = new HashSet<>();

        for (int i = 0; i < dsMaSanPham.size(); i++) {

            Long maSanPham = dsMaSanPham.get(i);

            Long maLoHang = (dsMaLoHang.get(i) == null
                    || dsMaLoHang.get(i).isBlank())
                    ? null
                    : Long.parseLong(dsMaLoHang.get(i));

            BigDecimal soLuongThucTe = dsSoLuongThucTe.get(i);

            if (maSanPham == null || soLuongThucTe == null
                    || soLuongThucTe.compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Số lượng thực tế không được để trống hoặc âm!");
            }

            String khoaDong = maSanPham + "-" + maLoHang;

            if (!dongDaKiemKe.add(khoaDong)) {
                throw new IllegalArgumentException(
                        "Sản phẩm có lô hàng bị nhập trùng!");
            }

            // Tìm số lượng hệ thống tương ứng trong kho
            BigDecimal soLuongHeThong = null;

            for (Object[] dong : dsTonKho) {

                Long maSanPhamTrongKho =
                        ((Number) dong[1]).longValue();

                Long maLoTrongKho = dong[3] == null
                        ? null
                        : ((Number) dong[3]).longValue();

                if (maSanPham.equals(maSanPhamTrongKho)
                        && java.util.Objects.equals(
                                maLoHang, maLoTrongKho)) {

                    soLuongHeThong = new BigDecimal(
                            dong[5].toString());

                    break;
                }
            }

            if (soLuongHeThong == null) {
                throw new IllegalArgumentException(
                        "Sản phẩm hoặc lô hàng không thuộc kho kiểm kê!");
            }

            // Bắt buộc nhập lý do nếu số lượng thực tế khác hệ thống
            if (soLuongThucTe.compareTo(soLuongHeThong) != 0
                    && (dsLyDoChenhLech.get(i) == null
                    || dsLyDoChenhLech.get(i).isBlank())) {

                throw new IllegalArgumentException(
                        "Vui lòng nhập lý do chênh lệch cho sản phẩm "
                        + maSanPham + "!");
}

            CtKiemKe chiTiet = new CtKiemKe();

            chiTiet.setMaKiemKe(maKiemKe);
            chiTiet.setMaSanPham(maSanPham);
            chiTiet.setMaLoHang(maLoHang);
            chiTiet.setSoLuongHeThong(soLuongHeThong);
            chiTiet.setSoLuongThucTe(soLuongThucTe);

            if (dsLyDoChenhLech != null
                    && i < dsLyDoChenhLech.size()) {
                chiTiet.setLyDoChenhLech(dsLyDoChenhLech.get(i));
            }

            ctKiemKeRepository.save(chiTiet);
        }

        // Chuyển phiếu sang trạng thái chờ duyệt
        phieu.setTrangThai("CHO_DUYET");
        phieuKiemKeRepository.save(phieu);
    }

    
    // Duyệt phiếu kiểm kê, cập nhật tồn kho và ghi lịch sử biến động
    @Transactional
    public void duyetPhieu(Long maKiemKe, String maNhanVienCode) {

        PhieuKiemKe phieu = phieuKiemKeRepository.findById(maKiemKe)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu kiểm kê không tồn tại!"));

        if (!"CHO_DUYET".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được duyệt phiếu đang chờ duyệt!");
        }

        if (maNhanVienCode == null || maNhanVienCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mã nhân viên duyệt!");
        }

        Long maTaiKhoan = phieuKiemKeRepository
                .findMaTaiKhoanByMaNhanVienCode(maNhanVienCode.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Mã nhân viên không hợp lệ hoặc tài khoản không hoạt động!"));

        // Lấy toàn bộ chi tiết kiểm kê
        List<CtKiemKe> dsChiTiet =
                ctKiemKeRepository.findByMaKiemKe(maKiemKe);

        if (dsChiTiet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Phiếu kiểm kê chưa có kết quả!");
        }

        // Cập nhật tồn kho và ghi nhận lịch sử điều chỉnh
        for (CtKiemKe chiTiet : dsChiTiet) {

            TonKho tonKho = tonKhoRepository
                    .findByMaKhoAndMaSanPhamAndMaLoHang(
                            phieu.getMaKho(),
                            chiTiet.getMaSanPham(),
                            chiTiet.getMaLoHang()
                    )
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Không tìm thấy bản ghi tồn kho của sản phẩm "
                            + chiTiet.getMaSanPham()
                            + " trong phiếu kiểm kê!"));

            // Tính chênh lệch so với số lượng hệ thống lúc kiểm kê
            BigDecimal chenhLech = chiTiet.getSoLuongThucTe()
                    .subtract(chiTiet.getSoLuongHeThong());

            // Cộng chênh lệch vào tồn kho hiện tại
            BigDecimal tonMoi = tonKho.getSoLuong().add(chenhLech);

            if (tonMoi.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Không thể duyệt vì số lượng tồn kho sau điều chỉnh "
                        + "bị âm ở sản phẩm " + chiTiet.getMaSanPham() + "!");
            }

            tonKho.setSoLuong(tonMoi);
            tonKhoRepository.save(tonKho);

            // Chỉ ghi lịch sử khi có phát sinh chênh lệch
            if (chenhLech.compareTo(BigDecimal.ZERO) != 0) {

                BienDongTonKho bienDong = new BienDongTonKho();

                bienDong.setMaKho(phieu.getMaKho());
                bienDong.setMaSanPham(chiTiet.getMaSanPham());
                bienDong.setMaLoHang(chiTiet.getMaLoHang());
                bienDong.setLoaiBienDong("DIEU_CHINH");
                bienDong.setSoLuongThayDoi(chenhLech);
                bienDong.setTonSau(tonMoi);
                bienDong.setLoaiChungTu("KIEM_KE");
                bienDong.setMaChungTu(phieu.getSoPhieu());

                bienDongTonKhoRepository.save(bienDong);
            }
        }

        // Cập nhật người duyệt và trạng thái phiếu
        phieu.setMaDuyetBoi(maTaiKhoan);
        phieu.setTrangThai("DA_DUYET");

        phieuKiemKeRepository.save(phieu);
    }

    // Từ chối phiếu kiểm kê
    @Transactional
    public void tuChoiPhieu(Long maKiemKe, String maNhanVienCode) {

        PhieuKiemKe phieu = phieuKiemKeRepository.findById(maKiemKe)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Phiếu kiểm kê không tồn tại!"));

        if (!"CHO_DUYET".equals(phieu.getTrangThai())) {
            throw new IllegalArgumentException(
                    "Chỉ được từ chối phiếu đang chờ duyệt!");
        }

        if (maNhanVienCode == null || maNhanVienCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mã nhân viên từ chối!");
        }

        Long maTaiKhoan = phieuKiemKeRepository
                .findMaTaiKhoanByMaNhanVienCode(maNhanVienCode.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Mã nhân viên không hợp lệ hoặc tài khoản không hoạt động!"));

        phieu.setMaDuyetBoi(maTaiKhoan);
        phieu.setTrangThai("TU_CHOI");

        phieuKiemKeRepository.save(phieu);
    }

}
