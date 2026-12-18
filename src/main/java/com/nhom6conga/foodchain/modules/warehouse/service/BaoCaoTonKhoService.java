
package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.repository.BienDongTonKhoRepository;
import com.nhom6conga.foodchain.modules.warehouse.repository.TonKhoRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BaoCaoTonKhoService {

    private final BienDongTonKhoRepository bienDongRepository;
    private final TonKhoRepository tonKhoRepository;

    public BaoCaoTonKhoService(
            BienDongTonKhoRepository bienDongRepository,
            TonKhoRepository tonKhoRepository) {

        this.bienDongRepository = bienDongRepository;
        this.tonKhoRepository = tonKhoRepository;
    }

    public List<Map<String, Object>> layBaoCao(
            Long maKho,
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (maKho == null || tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn kho và khoảng thời gian!");
        }

        if (denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException(
                    "Ngày kết thúc không được trước ngày bắt đầu!");
        }

        LocalDateTime batDau = tuNgay.atStartOfDay();
        LocalDateTime ketThuc = denNgay.plusDays(1).atStartOfDay();

        Map<Long, Map<String, Object>> baoCao = new LinkedHashMap<>();

        // Lấy dữ liệu nhập, xuất và điều chỉnh
        List<Object[]> dsBienDong =
                bienDongRepository.thongKeNhapXuatDieuChinh(
                        maKho, batDau, ketThuc);

        for (Object[] row : dsBienDong) {

            Long maSanPham = ((Number) row[0]).longValue();

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("maSanPham", maSanPham);
            item.put("tenSanPham", "");
            item.put("tongNhap", row[1] == null
                    ? BigDecimal.ZERO : new BigDecimal(row[1].toString()));
            item.put("tongXuat", row[2] == null
                    ? BigDecimal.ZERO : new BigDecimal(row[2].toString()));
            item.put("tongDieuChinh", row[3] == null
                    ? BigDecimal.ZERO : new BigDecimal(row[3].toString()));

            baoCao.put(maSanPham, item);
        }

        // Lấy tồn kho hiện tại
        List<Object[]> dsTonKho =
                tonKhoRepository.thongKeTonKhoHienTai(maKho);

        for (Object[] row : dsTonKho) {

            Long maSanPham = ((Number) row[0]).longValue();

            Map<String, Object> item = baoCao.computeIfAbsent(
                    maSanPham, key -> {
                        Map<String, Object> map = new LinkedHashMap<>();
                        map.put("maSanPham", maSanPham);
                        map.put("tongNhap", BigDecimal.ZERO);
                        map.put("tongXuat", BigDecimal.ZERO);
                        map.put("tongDieuChinh", BigDecimal.ZERO);
                        return map;
                    });

            item.put("tenSanPham", row[1]);
            item.put("tonHienTai",
                    row[2] == null
                            ? BigDecimal.ZERO
                            : new BigDecimal(row[2].toString()));
        }

        // Hoàn thiện dữ liệu cho sản phẩm không còn tồn
        for (Map<String, Object> item : baoCao.values()) {

            item.putIfAbsent("tonHienTai", BigDecimal.ZERO);
            item.putIfAbsent("tenSanPham", "");
        }

        return new ArrayList<>(baoCao.values());
    }
}
