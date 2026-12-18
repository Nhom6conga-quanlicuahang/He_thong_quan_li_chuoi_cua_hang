package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuThu;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuThuRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PhieuThuService {

    private final PhieuThuRepository phieuThuRepository;

    public PhieuThuService(PhieuThuRepository phieuThuRepository) {
        this.phieuThuRepository = phieuThuRepository;
    }

    public List<PhieuThu> layTatCaPhieuThu() {
        return phieuThuRepository.findAll();
    }

    public Optional<PhieuThu> timPhieuThuTheoMa(Long maPhieuThu) {
        return phieuThuRepository.findById(maPhieuThu);
    }

    public PhieuThu themPhieuThu(PhieuThu phieuThu) {
        return phieuThuRepository.save(phieuThu);
    }

    public void xoaPhieuThu(Long maPhieuThu) {
        phieuThuRepository.deleteById(maPhieuThu);
    }
}