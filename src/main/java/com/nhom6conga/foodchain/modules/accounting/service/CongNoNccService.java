package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import com.nhom6conga.foodchain.modules.accounting.repository.CongNoNccRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CongNoNccService {

    private final CongNoNccRepository congNoNccRepository;

    public CongNoNccService(CongNoNccRepository congNoNccRepository) {
        this.congNoNccRepository = congNoNccRepository;
    }

    public List<CongNoNcc> layTatCaCongNo() {
        return congNoNccRepository.findAll();
    }

    public Optional<CongNoNcc> timCongNoTheoMa(Long maCongNo) {
        return congNoNccRepository.findById(maCongNo);
    }

    public CongNoNcc themCongNo(CongNoNcc congNo) {
        return congNoNccRepository.save(congNo);
    }

    public void xoaCongNo(Long maCongNo) {
        congNoNccRepository.deleteById(maCongNo);
    }
}