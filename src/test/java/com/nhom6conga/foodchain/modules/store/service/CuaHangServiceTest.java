package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.admin.repository.KhuVucRepository;
import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import com.nhom6conga.foodchain.modules.store.repository.CuaHangRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuaHangServiceTest {

    @Mock
    private CuaHangRepository cuaHangRepository;

    @Mock
    private KhuVucRepository khuVucRepository;

    @InjectMocks
    private CuaHangService cuaHangService;

    @Test
    void taoCuaHangChuanHoaDuLieuVaDatTrangThaiHoatDong() {
        when(cuaHangRepository.existsByMaCuaHangCodeIgnoreCase("FC-01"))
                .thenReturn(false);
        when(khuVucRepository.existsById(2L)).thenReturn(true);

        CuaHang cuaHang = new CuaHang();
        cuaHang.setMaCuaHangCode(" fc-01 ");
        cuaHang.setTenCuaHang(" Cửa hàng trung tâm ");
        cuaHang.setMaKhuVuc(2L);
        cuaHang.setDiaChi(" 1 Đường A ");
        cuaHang.setSoDienThoai(" ");
        cuaHang.setEmail(" contact@example.com ");

        cuaHangService.taoCuaHang(cuaHang);

        ArgumentCaptor<CuaHang> captor = ArgumentCaptor.forClass(CuaHang.class);
        verify(cuaHangRepository).save(captor.capture());
        CuaHang daLuu = captor.getValue();
        assertEquals("FC-01", daLuu.getMaCuaHangCode());
        assertEquals("Cửa hàng trung tâm", daLuu.getTenCuaHang());
        assertEquals("1 Đường A", daLuu.getDiaChi());
        assertNull(daLuu.getSoDienThoai());
        assertEquals("contact@example.com", daLuu.getEmail());
        assertEquals("HOAT_DONG", daLuu.getTrangThai());
    }

    @Test
    void taoCuaHangTuChoiMaDaTonTai() {
        when(cuaHangRepository.existsByMaCuaHangCodeIgnoreCase("FC-01"))
                .thenReturn(true);

        CuaHang cuaHang = new CuaHang();
        cuaHang.setMaCuaHangCode(" fc-01 ");

        assertThrows(
                IllegalArgumentException.class,
                () -> cuaHangService.taoCuaHang(cuaHang));
        verify(cuaHangRepository, never()).save(any(CuaHang.class));
    }

    @Test
    void taoCuaHangTuChoiKhuVucKhongTonTai() {
        when(cuaHangRepository.existsByMaCuaHangCodeIgnoreCase("FC-01"))
                .thenReturn(false);
        when(khuVucRepository.existsById(2L)).thenReturn(false);

        CuaHang cuaHang = new CuaHang();
        cuaHang.setMaCuaHangCode("FC-01");
        cuaHang.setTenCuaHang("Cửa hàng trung tâm");
        cuaHang.setMaKhuVuc(2L);
        cuaHang.setDiaChi("1 Đường A");

        assertThrows(
                IllegalArgumentException.class,
                () -> cuaHangService.taoCuaHang(cuaHang));
        verify(cuaHangRepository, never()).save(any(CuaHang.class));
    }

    @Test
    void capNhatCuaHangCapNhatThongTinVaTrangThai() {
        CuaHang hienTai = new CuaHang();
        CuaHang thongTinMoi = new CuaHang();
        thongTinMoi.setMaCuaHangCode(" FC-02 ");
        thongTinMoi.setTenCuaHang(" Cửa hàng mới ");
        thongTinMoi.setMaKhuVuc(3L);
        thongTinMoi.setDiaChi(" 2 Đường B ");
        thongTinMoi.setTrangThai("TAM_NGUNG");

        when(cuaHangRepository.findById(7L)).thenReturn(Optional.of(hienTai));
        when(cuaHangRepository.findByMaCuaHangCodeIgnoreCase("FC-02"))
                .thenReturn(Optional.empty());
        when(khuVucRepository.existsById(3L)).thenReturn(true);

        cuaHangService.capNhatCuaHang(7L, thongTinMoi);

        verify(cuaHangRepository).save(hienTai);
        assertEquals("FC-02", hienTai.getMaCuaHangCode());
        assertEquals("Cửa hàng mới", hienTai.getTenCuaHang());
        assertEquals("2 Đường B", hienTai.getDiaChi());
        assertEquals("TAM_NGUNG", hienTai.getTrangThai());
    }

    @Test
    void capNhatCuaHangTuChoiChoChinhNoLamCuaHangCha() {
        CuaHang hienTai = new CuaHang();
        CuaHang thongTinMoi = new CuaHang();
        thongTinMoi.setMaCuaHangCode("FC-02");
        thongTinMoi.setTenCuaHang("Cửa hàng");
        thongTinMoi.setMaKhuVuc(3L);
        thongTinMoi.setDiaChi("2 Đường B");
        thongTinMoi.setMaCuaHangCha(7L);
        thongTinMoi.setTrangThai("HOAT_DONG");

        when(cuaHangRepository.findById(7L)).thenReturn(Optional.of(hienTai));
        when(cuaHangRepository.findByMaCuaHangCodeIgnoreCase("FC-02"))
                .thenReturn(Optional.empty());
        when(khuVucRepository.existsById(3L)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> cuaHangService.capNhatCuaHang(7L, thongTinMoi));
        verify(cuaHangRepository, never()).save(any(CuaHang.class));
    }

    @Test
    void timKiemCatKhoangTrangVaTraVeKetQuaTheoTenHoacMa() {
        CuaHang cuaHang = new CuaHang();
        when(cuaHangRepository
                .findByTenCuaHangContainingIgnoreCaseOrMaCuaHangCodeContainingIgnoreCaseOrderByTenCuaHangAsc(
                        "FC-01", "FC-01"))
                .thenReturn(List.of(cuaHang));

        List<CuaHang> ketQua = cuaHangService.timKiem("  FC-01  ");

        assertEquals(1, ketQua.size());
    }

    @Test
    void timKiemRongTraVeToanBoDanhSach() {
        CuaHang cuaHang = new CuaHang();
        when(cuaHangRepository.findAllByOrderByTenCuaHangAsc())
                .thenReturn(List.of(cuaHang));

        List<CuaHang> ketQua = cuaHangService.timKiem("   ");

        assertEquals(1, ketQua.size());
        verify(cuaHangRepository).findAllByOrderByTenCuaHangAsc();
    }

    @Test
    void locTheoTrangThaiChuanHoaVaTraVeDanhSachPhuHop() {
        CuaHang cuaHang = new CuaHang();
        when(cuaHangRepository.findByTrangThaiOrderByTenCuaHangAsc("TAM_NGUNG"))
                .thenReturn(List.of(cuaHang));

        List<CuaHang> ketQua = cuaHangService.locTheoTrangThai(" tam_ngung ");

        assertEquals(1, ketQua.size());
    }

    @Test
    void locTheoTrangThaiTuChoiGiaTriKhongHopLe() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cuaHangService.locTheoTrangThai("KHONG_HOP_LE"));
    }

    @Test
    void capNhatCuaHangTuChoiTrangThaiNull() {
        CuaHang hienTai = new CuaHang();
        CuaHang thongTinMoi = new CuaHang();
        thongTinMoi.setMaCuaHangCode("FC-02");
        thongTinMoi.setTenCuaHang("Cửa hàng");
        thongTinMoi.setMaKhuVuc(3L);
        thongTinMoi.setDiaChi("2 Đường B");
        thongTinMoi.setTrangThai(null);

        when(cuaHangRepository.findById(7L)).thenReturn(Optional.of(hienTai));
        when(cuaHangRepository.findByMaCuaHangCodeIgnoreCase("FC-02"))
                .thenReturn(Optional.empty());
        when(khuVucRepository.existsById(3L)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> cuaHangService.capNhatCuaHang(7L, thongTinMoi));
        verify(cuaHangRepository, never()).save(any(CuaHang.class));
    }

    @Test
    void xoaCuaHangKhiTonTai() {
        when(cuaHangRepository.existsById(5L)).thenReturn(true);

        cuaHangService.xoaCuaHang(5L);

        verify(cuaHangRepository).deleteById(5L);
    }

    @Test
    void xoaCuaHangBaoLoiKhiKhongTonTai() {
        when(cuaHangRepository.existsById(5L)).thenReturn(false);

        assertThrows(
                EntityNotFoundException.class,
                () -> cuaHangService.xoaCuaHang(5L));
        verify(cuaHangRepository, never()).deleteById(5L);
    }
}
