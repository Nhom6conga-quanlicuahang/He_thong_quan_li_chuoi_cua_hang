package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import com.nhom6conga.foodchain.modules.admin.entity.VaiTro;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanVaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaiKhoanAdminServiceTest {

    @Mock
    private TaiKhoanRepository taiKhoanRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private VaiTroRepository vaiTroRepository;

    @Mock
    private TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;

    @Mock
    private NhatKyHoatDongAdminService nhatKyService;

    @InjectMocks
    private TaiKhoanAdminService taiKhoanAdminService;

    @Test
    void themVaiTroChoTaiKhoanDangHoatDongHoTroPhamViKho() {
        TaiKhoan taiKhoan = new TaiKhoan("quanlykho", "hash", "HOAT_DONG", 14L, null);
        VaiTro vaiTro = new VaiTro("WAREHOUSE_MANAGER", "Quản lý kho", null);
        when(taiKhoanRepository.findById(19L)).thenReturn(Optional.of(taiKhoan));
        when(vaiTroRepository.findById(9L)).thenReturn(Optional.of(vaiTro));
        when(taiKhoanVaiTroRepository
                .existsByMaTaiKhoanAndMaVaiTroAndPhamViLoaiAndMaPhamVi(19L, 9L, "KHO", 1L))
                .thenReturn(false);

        taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(19L, 9L, "KHO", 1L);

        ArgumentCaptor<TaiKhoanVaiTro> captor = ArgumentCaptor.forClass(TaiKhoanVaiTro.class);
        verify(taiKhoanVaiTroRepository).save(captor.capture());
        assertEquals("KHO", captor.getValue().getPhamViLoai());
        assertEquals(1L, captor.getValue().getMaPhamVi());
    }

    @Test
    void themVaiTroChoTaiKhoanDangHoatDongHoTroPhamViToanChuoi() {
        TaiKhoan taiKhoan = new TaiKhoan("quanlychuoi", "hash", "HOAT_DONG", 2L, null);
        VaiTro vaiTro = new VaiTro("CHAIN_MANAGER", "Quản lý chuỗi", null);
        when(taiKhoanRepository.findById(2L)).thenReturn(Optional.of(taiKhoan));
        when(vaiTroRepository.findById(2L)).thenReturn(Optional.of(vaiTro));
        when(taiKhoanVaiTroRepository
                .existsByMaTaiKhoanAndMaVaiTroAndPhamViLoaiAndMaPhamVi(2L, 2L, "TOAN_CHUOI", 1L))
                .thenReturn(false);

        taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(2L, 2L, "TOAN_CHUOI", 1L);

        ArgumentCaptor<TaiKhoanVaiTro> captor = ArgumentCaptor.forClass(TaiKhoanVaiTro.class);
        verify(taiKhoanVaiTroRepository).save(captor.capture());
        assertEquals("TOAN_CHUOI", captor.getValue().getPhamViLoai());
        assertEquals(1L, captor.getValue().getMaPhamVi());
    }

    @Test
    void tuChoiPhamViKhongHopLeHoacMaPhamViSai() {
        TaiKhoan taiKhoan = new TaiKhoan("giamdoc", "hash", "HOAT_DONG", 3L, null);
        VaiTro vaiTro = new VaiTro("DIRECTOR", "Giám đốc", null);
        when(taiKhoanRepository.findById(3L)).thenReturn(Optional.of(taiKhoan));
        when(vaiTroRepository.findById(3L)).thenReturn(Optional.of(vaiTro));

        assertThrows(IllegalArgumentException.class, () ->
                taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(3L, 3L, "INVALID", 0L));
        assertThrows(IllegalArgumentException.class, () ->
                taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(3L, 3L, "TOAN_HE_THONG", 1L));
        assertThrows(IllegalArgumentException.class, () ->
                taiKhoanAdminService.themVaiTroChoTaiKhoanDangHoatDong(3L, 3L, "KHO", 0L));
    }

    @Test
    void goVaiTroKhongChoXoaVaiTroCuoiCung() {
        TaiKhoanVaiTro tkvt = new TaiKhoanVaiTro(3L, 3L, "TOAN_HE_THONG", 0L);
        when(taiKhoanVaiTroRepository.findById(10L)).thenReturn(Optional.of(tkvt));
        when(taiKhoanVaiTroRepository.findByMaTaiKhoan(3L)).thenReturn(List.of(tkvt));

        assertThrows(IllegalStateException.class, () ->
                taiKhoanAdminService.goVaiTro(3L, 10L));
    }
}
