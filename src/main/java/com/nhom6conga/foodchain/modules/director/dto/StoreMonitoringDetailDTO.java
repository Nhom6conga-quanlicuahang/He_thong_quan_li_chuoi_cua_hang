package com.nhom6conga.foodchain.modules.director.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Du lieu chi tiet cua mot cua hang tren trang giam sat cua Giam doc. */
public record StoreMonitoringDetailDTO(
        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,
        String diaChi,
        String trangThaiCuaHang,
        List<NhanVienItem> nhanVien,
        List<CaLamItem> caLam,
        List<KiemKeItem> phieuKiemKe,
        List<CanhBaoKhoItem> canhBaoKho
) {
    public record NhanVienItem(
            Long maNhanVien,
            String maNhanVienCode,
            String hoTen,
            String vaiTro,
            String trangThai,
            LocalDate ngayVaoLam
    ) {}

    public record CaLamItem(
            String tenCa,
            LocalTime gioBatDau,
            LocalTime gioKetThuc,
            String hoTenNhanVien,
            LocalDate ngayLam,
            String trangThai,
            LocalDateTime batDauLuc,
            LocalDateTime ketThucLuc
    ) {}

        public record KiemKeItem(
                Long maKiemKe,
                String soPhieu,
                LocalDateTime ngayKiemKe,
                String nguoiLap,
                String trangThai,
                Long soMatHang,
                Long soMatHangLech,
                List<KiemKeChiTietItem> chiTiet
        ) {}

        public record KiemKeChiTietItem(
                String maSanPhamCode,
                String tenSanPham,
                String tenDonVi,
                String maLoCode,
                BigDecimal soLuongHeThong,
                BigDecimal soLuongThucTe,
                BigDecimal chenhLech,
                String lyDoChenhLech
        ) {}

    public record CanhBaoKhoItem(
            String loaiCanhBao,
            String maSanPhamCode,
            String tenSanPham,
            String tenDonVi,
            String maLoCode,
            BigDecimal soLuong,
            BigDecimal mucTonToiThieu,
            LocalDate hanSuDung
    ) {}
}
