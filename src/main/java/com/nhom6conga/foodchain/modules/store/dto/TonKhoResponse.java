package com.nhom6conga.foodchain.modules.store.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TonKhoResponse(
        Long maKho,
        String maKhoCode,
        String tenKho,

        Long maCuaHang,
        String maCuaHangCode,
        String tenCuaHang,

        LocalDate ngayCanhBao,

        int tongSoMatHang,
        int soMatHangTonThap,
        int soMatHangHetHang,
        int soMatHangSapHetHan,
        int soMatHangDaHetHan,

        List<SanPhamTonKhoResponse> danhSachSanPham
) {

    public record SanPhamTonKhoResponse(
            Long maSanPham,
            String maSanPhamCode,
            String tenSanPham,
            String tenDonVi,

            BigDecimal soLuongTon,
            BigDecimal mucTonToiThieu,

            String trangThaiTon,

            int soLoHang,
            int soLoSapHetHan,
            int soLoDaHetHan,

            LocalDate hanSuDungGanNhat,
            LocalDateTime capNhatLuc
    ) {
    }
}