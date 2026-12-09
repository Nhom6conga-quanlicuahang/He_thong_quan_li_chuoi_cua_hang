
package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.BienDongTonKho;
import com.nhom6conga.foodchain.modules.warehouse.repository.BienDongTonKhoRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LichSuTonKhoService {

    private final BienDongTonKhoRepository repository;

    public LichSuTonKhoService(BienDongTonKhoRepository repository) {
        this.repository = repository;
    }

    public List<BienDongTonKho> timLichSu(
            Long maKho,
            String loaiBienDong,
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (maKho == null) {
            throw new IllegalArgumentException("Vui lòng chọn kho!");
        }

        if (tuNgay != null && denNgay != null
                && denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException(
                    "Ngày kết thúc không được trước ngày bắt đầu!");
        }

        return repository.findByMaKhoOrderByThoiDiemDesc(maKho)
                .stream()
                .filter(bd -> loaiBienDong == null
                        || loaiBienDong.isBlank()
                        || bd.getLoaiBienDong().equalsIgnoreCase(loaiBienDong))
                .filter(bd -> tuNgay == null
                        || (bd.getThoiDiem() != null
                        && !bd.getThoiDiem().toLocalDate().isBefore(tuNgay)))
                .filter(bd -> denNgay == null
                        || (bd.getThoiDiem() != null
                        && !bd.getThoiDiem().toLocalDate().isAfter(denNgay)))
                .collect(Collectors.toList());
    }
}
