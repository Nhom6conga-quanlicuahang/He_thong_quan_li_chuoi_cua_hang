package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.TonKho;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.LoHangRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository.TonKhoHienThi;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TonKhoService {

    private final TonKhoRepository tonKhoRepository;
    private final LoHangRepository loHangRepository;

    public TonKhoService(
            TonKhoRepository tonKhoRepository,
            LoHangRepository loHangRepository) {
        this.tonKhoRepository = tonKhoRepository;
        this.loHangRepository = loHangRepository;
    }

    // Lấy toàn bộ danh sách tồn kho
    public List<TonKho> getAllTonKho() {
        return tonKhoRepository.findAll();
    }

    public List<TonKhoHienThi> getTonKhoForDisplay(Long maKho, Long maSanPham) {
        return tonKhoRepository.findAllForDisplay(maKho, maSanPham);
    }

    // Lấy tồn kho theo mã kho
    public List<TonKho> getTonKhoByMaKho(Long maKho) {
        return tonKhoRepository.findByMaKho(maKho);
    }

    // Lấy tồn kho theo mã sản phẩm
    public List<TonKho> getTonKhoByMaSanPham(Long maSanPham) {
        return tonKhoRepository.findByMaSanPham(maSanPham);
    }

    // Lấy chi tiết sản phẩm, lô hàng và số lượng tồn theo kho
    public List<Object[]> getChiTietTonKhoTheoKho(Long maKho) {
        return tonKhoRepository.findChiTietTonKhoTheoKho(maKho);
    }

    // Lấy danh sách sản phẩm có tồn kho dưới mức tối thiểu
    public List<Object[]> getSanPhamDuoiMucTonToiThieu() {
        return tonKhoRepository.findSanPhamDuoiMucTonToiThieu();
    }

    // Lấy danh sách lô hàng sắp hết hạn trong vòng 14 ngày
    public List<Object[]> getLoHangSapHetHan() {
        return loHangRepository.findLoHangSapHetHan();
    }
}
