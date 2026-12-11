package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.StoreMonitoringDTO;
import com.nhom6conga.foodchain.modules.director.dto.StoreMonitoringDetailDTO;
import com.nhom6conga.foodchain.modules.director.entity.CuaHang;
import com.nhom6conga.foodchain.modules.director.repository.DirectorMonitoringRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DirectorMonitoringService {

    private final DirectorMonitoringRepository repository;

    public DirectorMonitoringService(
            DirectorMonitoringRepository repository) {
        this.repository = repository;
    }

    // Lấy dữ liệu tổng quan theo ngày được chọn
    public List<StoreMonitoringDTO> getMonitoringData(LocalDate ngay) {

        LocalDate ngayChon = (ngay != null) ? ngay : LocalDate.now();

        return repository.getStoreMonitoring(
                ngayChon,
                ngayChon.minusDays(6).atStartOfDay(),
                ngayChon.plusDays(1).atStartOfDay()
        ).stream().map(row -> {

            StoreMonitoringDTO dto = new StoreMonitoringDTO();

            dto.setMaCuaHang(row.getMaCuaHang());
            dto.setMaCuaHangCode(row.getMaCuaHangCode());
            dto.setTenCuaHang(row.getTenCuaHang());
            dto.setTenKhuVuc(row.getTenKhuVuc());
            dto.setTrangThaiCuaHang(row.getTrangThaiCuaHang());

            dto.setSoKhoHoatDong(valueOrZero(row.getSoKhoHoatDong()));

            dto.setNhanVienDangLam(valueOrZero(row.getNhanVienDangLam()));
            dto.setNhanVienTamNghi(valueOrZero(row.getNhanVienTamNghi()));
            dto.setNhanVienDaNghi(valueOrZero(row.getNhanVienDaNghi()));

            dto.setCaDuocPhanCong(valueOrZero(row.getCaDuocPhanCong()));
            dto.setCaChuaBatDau(valueOrZero(row.getCaChuaBatDau()));
            dto.setCaDangMo(valueOrZero(row.getCaDangMo()));
            dto.setCaChoXacNhan(valueOrZero(row.getCaChoXacNhan()));
            dto.setCaDaDong(valueOrZero(row.getCaDaDong()));

            dto.setSanPhamTonThap(valueOrZero(row.getSanPhamTonThap()));
            dto.setLoHangSapHetHan(valueOrZero(row.getLoHangSapHetHan()));
            dto.setLoHangDaHetHan(valueOrZero(row.getLoHangDaHetHan()));

            dto.setPhieuHangHongChoDuyet(
                    valueOrZero(row.getPhieuHangHongChoDuyet()));

            dto.setPhieuKiemKeChoXuLy(
                    valueOrZero(row.getPhieuKiemKeChoXuLy()));

            dto.setPhieuNhapTrongTuan(
                    valueOrZero(row.getPhieuNhapTrongTuan()));

            dto.setPhieuXuatTrongTuan(
                    valueOrZero(row.getPhieuXuatTrongTuan()));

            long canhBaoKho =
                    dto.getSanPhamTonThap()
                    + dto.getLoHangSapHetHan()
                    + dto.getLoHangDaHetHan();

            long phieuChoXuLy =
                    dto.getPhieuHangHongChoDuyet()
                    + dto.getPhieuKiemKeChoXuLy();

            dto.setTongCanhBaoKho(canhBaoKho);
            dto.setTongPhieuChoXuLy(phieuChoXuLy);

            tinhMucDo(dto);

            return dto;

        }).sorted(
                Comparator.comparingInt(StoreMonitoringDTO::getMucDoOrder)
                        .thenComparing(
                                StoreMonitoringDTO::getTongCanhBaoKho,
                                Comparator.reverseOrder()
                        )
                        .thenComparing(
                                StoreMonitoringDTO::getTenCuaHang,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                        )
        ).toList();
    }

    // Giữ lại phương thức cũ để không ảnh hưởng nơi khác đang sử dụng
    public List<StoreMonitoringDTO> getMonitoringData() {
        return getMonitoringData(LocalDate.now());
    }

    // Lấy chi tiết cửa hàng theo ngày được chọn
    public Optional<StoreMonitoringDetailDTO> getStoreDetail(
            Long maCuaHang, LocalDate ngay) {

        Optional<CuaHang> storeOptional = repository.findById(maCuaHang);

        if (storeOptional.isEmpty()) {
            return Optional.empty();
        }

        CuaHang store = storeOptional.get();

        LocalDate ngayChon = (ngay != null) ? ngay : LocalDate.now();

        // Danh sách nhân viên
        List<StoreMonitoringDetailDTO.NhanVienItem> nhanVien =
                repository.getNhanVienDetail(maCuaHang).stream()
                        .map(row -> new StoreMonitoringDetailDTO.NhanVienItem(
                                row.getMaNhanVien(),
                                row.getMaNhanVienCode(),
                                row.getHoTen(),
                                row.getVaiTro(),
                                row.getTrangThai(),
                                row.getNgayVaoLam()))
                        .toList();

        // Ca làm việc theo ngày được chọn
        List<StoreMonitoringDetailDTO.CaLamItem> caLam =
                repository.getCaLamDetail(maCuaHang, ngayChon).stream()
                        .map(row -> new StoreMonitoringDetailDTO.CaLamItem(
                                row.getTenCa(),
                                row.getGioBatDau(),
                                row.getGioKetThuc(),
                                row.getHoTenNhanVien(),
                                row.getNgayLam(),
                                row.getTrangThai(),
                                row.getBatDauLuc(),
                                row.getKetThucLuc()))
                        .toList();

                        // Phiếu kiểm kê: Giám đốc chỉ xem
                        List<StoreMonitoringDetailDTO.KiemKeItem> phieuKiemKe =
                                repository.getKiemKeDetail(maCuaHang).stream()
                                        .map(row -> {

                                        // Lấy danh sách sản phẩm thuộc phiếu kiểm kê
                                        List<StoreMonitoringDetailDTO.KiemKeChiTietItem> chiTiet =
                                                repository.getKiemKeChiTiet(row.getMaKiemKe())
                                                        .stream()
                                                        .map(item ->
                                                                new StoreMonitoringDetailDTO.KiemKeChiTietItem(
                                                                        item.getMaSanPhamCode(),
                                                                        item.getTenSanPham(),
                                                                        item.getTenDonVi(),
                                                                        item.getMaLoCode(),
                                                                        item.getSoLuongHeThong(),
                                                                        item.getSoLuongThucTe(),
                                                                        item.getChenhLech(),
                                                                        item.getLyDoChenhLech()
                                                                ))
                                                        .toList();

                                        return new StoreMonitoringDetailDTO.KiemKeItem(
                                                row.getMaKiemKe(),
                                                row.getSoPhieu(),
                                                row.getNgayKiemKe(),
                                                row.getNguoiLap(),
                                                row.getTrangThai(),
                                                row.getSoMatHang(),
                                                row.getSoMatHangLech(),
                                                chiTiet
                                        );
                                        })
                                        .toList();

        // Cảnh báo kho theo ngày được chọn
        List<StoreMonitoringDetailDTO.CanhBaoKhoItem> canhBaoKho =
                repository.getCanhBaoKhoDetail(maCuaHang, ngayChon).stream()
                        .map(row -> new StoreMonitoringDetailDTO.CanhBaoKhoItem(
                                row.getLoaiCanhBao(),
                                row.getMaSanPhamCode(),
                                row.getTenSanPham(),
                                row.getTenDonVi(),
                                row.getMaLoCode(),
                                row.getSoLuong(),
                                row.getMucTonToiThieu(),
                                row.getHanSuDung()))
                        .toList();

        return Optional.of(new StoreMonitoringDetailDTO(
                store.getMaCuaHang(),
                store.getMaCuaHangCode(),
                store.getTenCuaHang(),
                store.getDiaChi(),
                store.getTrangThai(),
                nhanVien,
                caLam,
                phieuKiemKe,
                canhBaoKho
        ));
    }

    // Giữ lại phương thức cũ nếu có nơi khác đang sử dụng
    public Optional<StoreMonitoringDetailDTO> getStoreDetail(Long maCuaHang) {
        return getStoreDetail(maCuaHang, LocalDate.now());
    }

    private void tinhMucDo(StoreMonitoringDTO dto) {

        String trangThai = dto.getTrangThaiCuaHang();

        // Cửa hàng đã đóng cửa
        if ("DONG_CUA".equals(trangThai)) {
            dto.setMucDo("NGUNG_HOAT_DONG");
            dto.setMucDoLabel("Đóng cửa");
            dto.setMucDoOrder(3);
            return;
        }

        // Có lô hàng đã hết hạn
        if (dto.getLoHangDaHetHan() > 0) {
            dto.setMucDo("NGHIEM_TRONG");
            dto.setMucDoLabel("Nghiêm trọng");
            dto.setMucDoOrder(0);
            return;
        }

        // Có vấn đề cần theo dõi hoặc cửa hàng tạm ngưng
        boolean coCanhBao =
                "TAM_NGUNG".equals(trangThai)
                || dto.getSanPhamTonThap() > 0
                || dto.getLoHangSapHetHan() > 0
                || dto.getCaChoXacNhan() > 0
                || dto.getTongPhieuChoXuLy() > 0;

        if (coCanhBao) {
            dto.setMucDo("CAN_CHU_Y");
            dto.setMucDoLabel("Cần chú ý");
            dto.setMucDoOrder(1);
        } else {
            dto.setMucDo("TOT");
            dto.setMucDoLabel("Tốt");
            dto.setMucDoOrder(2);
        }
    }

    private Long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }
}