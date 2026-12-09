
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.StoreMonitoringDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorMonitoringRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DirectorMonitoringService {

    private final DirectorMonitoringRepository repository;

    public DirectorMonitoringService(
            DirectorMonitoringRepository repository) {
        this.repository = repository;
    }

    public List<StoreMonitoringDTO> getMonitoringData() {

        LocalDate today = LocalDate.now();

        return repository.getStoreMonitoring(
                today,
                today.minusDays(6).atStartOfDay(),
                today.plusDays(1).atStartOfDay()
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
