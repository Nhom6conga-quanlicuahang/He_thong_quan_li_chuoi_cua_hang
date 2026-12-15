
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.ExpenseByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.ExpenseDetailDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorExpenseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DirectorExpenseService {

    private final DirectorExpenseRepository repository;

    public DirectorExpenseService(
            DirectorExpenseRepository repository) {
        this.repository = repository;
    }

    /**
     * Kiểm tra khoảng ngày hợp lệ.
     */
    private void validateDateRange(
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
    }

    /**
     * Tổng hợp chi phí theo cửa hàng.
     */
    @Transactional(readOnly = true)
    public List<ExpenseByStoreDTO> getExpenseByStore(
            LocalDate tuNgay,
            LocalDate denNgay) {

        validateDateRange(tuNgay, denNgay);

        return repository.getExpenseByStore(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }

    /**
     * Lấy danh sách phiếu chi chi tiết.
     */
    @Transactional(readOnly = true)
    public List<ExpenseDetailDTO> getExpenseDetails(
            LocalDate tuNgay,
            LocalDate denNgay) {

        validateDateRange(tuNgay, denNgay);

        return repository.getExpenseDetails(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }
}
