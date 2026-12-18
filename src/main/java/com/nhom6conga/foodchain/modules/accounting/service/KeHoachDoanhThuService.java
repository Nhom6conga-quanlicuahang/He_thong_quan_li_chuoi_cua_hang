package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.KeHoachDoanhThu;
import com.nhom6conga.foodchain.modules.accounting.repository.KeHoachDoanhThuRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class KeHoachDoanhThuService {

    private final KeHoachDoanhThuRepository keHoachDoanhThuRepository;

    public KeHoachDoanhThuService(KeHoachDoanhThuRepository keHoachDoanhThuRepository) {
        this.keHoachDoanhThuRepository = keHoachDoanhThuRepository;
    }

    public List<KeHoachDoanhThu> layTatCaKeHoach() {
        return keHoachDoanhThuRepository.findAll();
    }

    public Optional<KeHoachDoanhThu> timKeHoachTheoMa(Long maKeHoach) {
        return keHoachDoanhThuRepository.findById(maKeHoach);
    }

    public KeHoachDoanhThu themKeHoach(KeHoachDoanhThu keHoach) {
        return keHoachDoanhThuRepository.save(keHoach);
    }

    public void xoaKeHoach(Long maKeHoach) {
        keHoachDoanhThuRepository.deleteById(maKeHoach);
    }
}