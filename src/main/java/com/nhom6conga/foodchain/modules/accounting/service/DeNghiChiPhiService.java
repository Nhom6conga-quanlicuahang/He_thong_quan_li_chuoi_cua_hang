package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import com.nhom6conga.foodchain.modules.accounting.repository.DeNghiChiPhiRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeNghiChiPhiService {

    private final DeNghiChiPhiRepository deNghiChiPhiRepository;

    public DeNghiChiPhiService(DeNghiChiPhiRepository deNghiChiPhiRepository) {
        this.deNghiChiPhiRepository = deNghiChiPhiRepository;
    }

    public List<DeNghiChiPhi> layTatCaDeNghiChiPhi() {
        return deNghiChiPhiRepository.findAll();
    }

    public Optional<DeNghiChiPhi> timDeNghiChiPhiTheoMa(Long maDeNghiChi) {
        return deNghiChiPhiRepository.findById(maDeNghiChi);
    }

    public DeNghiChiPhi themDeNghiChiPhi(DeNghiChiPhi deNghiChiPhi) {
        return deNghiChiPhiRepository.save(deNghiChiPhi);
    }

    public void xoaDeNghiChiPhi(Long maDeNghiChi) {
        deNghiChiPhiRepository.deleteById(maDeNghiChi);
    }
}