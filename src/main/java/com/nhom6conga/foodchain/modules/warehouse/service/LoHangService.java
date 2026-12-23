package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.LoHang;
import com.nhom6conga.foodchain.modules.warehouse.repository.LoHangRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LoHangService {

    private final LoHangRepository loHangRepository;

    public LoHangService(LoHangRepository loHangRepository) {
        this.loHangRepository = loHangRepository;
    }

    // Lấy toàn bộ danh sách lô hàng
    public List<LoHang> getDanhSachLoHang() {
        return loHangRepository.findAll();
    }

    public Map<Long, String> getSanPhamNameMap() {
        return toNameMap(loHangRepository.findAllSanPhamNames());
    }

    public Map<Long, String> getKhoNameMap() {
        return toNameMap(loHangRepository.findAllKhoNames());
    }

    private Map<Long, String> toNameMap(List<Object[]> rows) {
        Map<Long, String> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row[0] != null && row[1] != null) {
                map.put(((Number) row[0]).longValue(), row[1].toString());
            }
        }
        return map;
    }

    // Lấy thông tin một lô hàng theo mã
    public LoHang getLoHangById(Long maLoHang) {
        return loHangRepository.findById(maLoHang)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy lô hàng có mã: " + maLoHang));
    }

    // Cập nhật ngày sản xuất và hạn sử dụng
    @Transactional
    public LoHang capNhatThongTinLoHang(
            Long maLoHang,
            LocalDate ngaySanXuat,
            LocalDate hanSuDung) {

        LoHang loHang = getLoHangById(maLoHang);

        // Kiểm tra ngày sản xuất
        if (ngaySanXuat != null && ngaySanXuat.isAfter(LocalDate.now())) {
            throw new RuntimeException("Ngày sản xuất không được ở tương lai.");
        }

        // Kiểm tra hạn sử dụng
        if (hanSuDung != null && hanSuDung.isBefore(LocalDate.now())) {
            throw new RuntimeException("Hạn sử dụng không được trước ngày hiện tại.");
        }

        // Ngày sản xuất phải trước hạn sử dụng
        if (ngaySanXuat != null && hanSuDung != null
                && ngaySanXuat.isAfter(hanSuDung)) {
            throw new RuntimeException(
                    "Ngày sản xuất phải trước hoặc bằng hạn sử dụng.");
        }

        loHang.setNgaySanXuat(ngaySanXuat);
        loHang.setHanSuDung(hanSuDung);

        return loHangRepository.save(loHang);
    }
}
