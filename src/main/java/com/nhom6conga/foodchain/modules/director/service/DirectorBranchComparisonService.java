
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.BranchFinancialComparisonDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorBranchComparisonRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class DirectorBranchComparisonService {

    private final DirectorBranchComparisonRepository repository;

    public DirectorBranchComparisonService(
            DirectorBranchComparisonRepository repository) {
        this.repository = repository;
    }

    public List<BranchFinancialComparisonDTO> compareBranches(
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException("Vui lòng chọn đầy đủ ngày.");
        }

        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được lớn hơn ngày kết thúc.");
        }

        return repository.compareBranches(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        ).stream().map(row -> {

            BranchFinancialComparisonDTO dto =
                    new BranchFinancialComparisonDTO();

            BigDecimal doanhThu = zeroIfNull(row.getDoanhThu());
            BigDecimal giaVon = zeroIfNull(row.getGiaVon());
            BigDecimal chiPhi = zeroIfNull(row.getChiPhi());

            Long soDongThieuGiaVon = row.getSoDongThieuGiaVon() == null
                    ? 0L : row.getSoDongThieuGiaVon();

            dto.setMaCuaHang(row.getMaCuaHang());
            dto.setMaCuaHangCode(row.getMaCuaHangCode());
            dto.setTenCuaHang(row.getTenCuaHang());

            dto.setDoanhThu(doanhThu);
            dto.setGiaVon(giaVon);
            dto.setChiPhi(chiPhi);
            dto.setSoDongThieuGiaVon(soDongThieuGiaVon);

            if (soDongThieuGiaVon == 0) {
                BigDecimal loiNhuanGop = doanhThu.subtract(giaVon);
                BigDecimal loiNhuanTamTinh =
                        loiNhuanGop.subtract(chiPhi);

                dto.setLoiNhuanGop(loiNhuanGop);
                dto.setLoiNhuanTamTinh(loiNhuanTamTinh);
            } else {
                dto.setLoiNhuanGop(null);
                dto.setLoiNhuanTamTinh(null);
            }

            return dto;

        }).toList();
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
