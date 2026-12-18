package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.PhieuChi;
import com.nhom6conga.foodchain.modules.accounting.repository.PhieuChiRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PhieuChiService {

    private final PhieuChiRepository phieuChiRepository;

    public PhieuChiService(PhieuChiRepository phieuChiRepository) {
        this.phieuChiRepository = phieuChiRepository;
    }

    public List<PhieuChi> layTatCaPhieuChi() {
        return phieuChiRepository.findAll();
    }

    public Optional<PhieuChi> timPhieuChiTheoMa(Long maPhieuChi) {
        return phieuChiRepository.findById(maPhieuChi);
    }

    public PhieuChi themPhieuChi(PhieuChi phieuChi) {
        return phieuChiRepository.save(phieuChi);
    }

    public void xoaPhieuChi(Long maPhieuChi) {
        phieuChiRepository.deleteById(maPhieuChi);
    }
}