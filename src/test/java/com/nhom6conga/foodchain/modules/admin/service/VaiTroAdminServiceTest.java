package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.VaiTro;
import com.nhom6conga.foodchain.modules.admin.repository.QuyenRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroQuyenJdbcRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VaiTroAdminServiceTest {

    @Mock
    private VaiTroRepository vaiTroRepository;

    @Mock
    private QuyenRepository quyenRepository;

    @Mock
    private VaiTroQuyenJdbcRepository vaiTroQuyenRepository;

    @InjectMocks
    private VaiTroAdminService vaiTroAdminService;

    @Test
    void taoVaiTroChuanHoaMaVaTaoVaiTroHoatDongKhongPhaiHeThong() {
        when(vaiTroRepository.existsByMaVaiTroCode("CUSTOM_ROLE"))
                .thenReturn(false);

        vaiTroAdminService.taoVaiTro(" custom_role ", " Nhân viên ", " Mô tả ");

        ArgumentCaptor<VaiTro> vaiTroCaptor =
                ArgumentCaptor.forClass(VaiTro.class);
        verify(vaiTroRepository).save(vaiTroCaptor.capture());
        VaiTro vaiTro = vaiTroCaptor.getValue();
        assertEquals("CUSTOM_ROLE", vaiTro.getMaVaiTroCode());
        assertEquals("Nhân viên", vaiTro.getTenVaiTro());
        assertEquals("Mô tả", vaiTro.getMoTa());
        assertEquals("HOAT_DONG", vaiTro.getTrangThai());
        assertFalse(vaiTro.isHeThong());
    }

    @Test
    void taoVaiTroTuChoiMaKhongHopLeTruocKhiTruyCapRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> vaiTroAdminService.taoVaiTro("1BAD", "Nhân viên", null));

        verifyNoInteractions(
                vaiTroRepository, quyenRepository, vaiTroQuyenRepository);
    }

    @Test
    void taoVaiTroTuChoiMaDaTonTai() {
        when(vaiTroRepository.existsByMaVaiTroCode("CUSTOM_ROLE"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> vaiTroAdminService.taoVaiTro(
                        "custom_role", "Nhân viên", null));
    }

    @Test
    void doiTrangThaiNgungVaiTroDangHoatDong() {
        VaiTro vaiTro = new VaiTro("CUSTOM_ROLE", "Nhân viên", null);
        when(vaiTroRepository.findById(9L)).thenReturn(Optional.of(vaiTro));

        vaiTroAdminService.doiTrangThai(9L);

        assertEquals("NGUNG", vaiTro.getTrangThai());
    }

    @Test
    void doiTrangThaiBaoLoiKhiKhongTimThayVaiTro() {
        when(vaiTroRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> vaiTroAdminService.doiTrangThai(9L));
    }
}
