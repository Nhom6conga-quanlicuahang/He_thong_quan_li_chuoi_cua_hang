
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.ProfitByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.ProfitByDateDTO;

import com.nhom6conga.foodchain.modules.director.repository.DirectorProfitRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DirectorProfitService {

    private final DirectorProfitRepository directorProfitRepository;

    public DirectorProfitService(
            DirectorProfitRepository directorProfitRepository) {
        this.directorProfitRepository = directorProfitRepository;
    }

    /**
     * Lấy báo cáo lợi nhuận theo từng cửa hàng
     * trong khoảng thời gian được chọn.
     */
    @Transactional(readOnly = true)
    public List<ProfitByStoreDTO> getProfitByStore(
            LocalDate tuNgay,
            LocalDate denNgay) {

        // Kiểm tra ngày bắt đầu
        if (tuNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được để trống");
        }

        // Kiểm tra ngày kết thúc
        if (denNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày kết thúc không được để trống");
        }

        // Kiểm tra khoảng thời gian
        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        }

        // Chuyển ngày thành khoảng thời gian
        // Ngày kết thúc cộng thêm 1 ngày để lấy trọn ngày được chọn
        return directorProfitRepository.getProfitByStore(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }
    /**
     * Lấy dữ liệu biểu đồ lợi nhuận theo từng ngày.
     */
    @Transactional(readOnly = true)
    public List<ProfitByDateDTO> getProfitByDate(
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu và ngày kết thúc không được để trống");
        }

        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        }

        return directorProfitRepository.getProfitByDate(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }
}
