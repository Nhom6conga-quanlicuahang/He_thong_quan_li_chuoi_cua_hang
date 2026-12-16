package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;
import com.nhom6conga.foodchain.modules.accounting.repository.ThanhToanNccRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ThanhToanNccService {

    private final ThanhToanNccRepository thanhToanNccRepository;

    public ThanhToanNccService(ThanhToanNccRepository thanhToanNccRepository) {
        this.thanhToanNccRepository = thanhToanNccRepository;
    }

    public List<ThanhToanNcc> layTatCaThanhToan() {
        return thanhToanNccRepository.findAll();
    }

    public Optional<ThanhToanNcc> timThanhToanTheoMa(Long maThanhToanNcc) {
        return thanhToanNccRepository.findById(maThanhToanNcc);
    }

    public ThanhToanNcc themThanhToan(ThanhToanNcc thanhToan) {
        return thanhToanNccRepository.save(thanhToan);
    }

    public void xoaThanhToan(Long maThanhToanNcc) {
        thanhToanNccRepository.deleteById(maThanhToanNcc);
    }
}