
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.SupplierDebtSummaryDTO;
import com.nhom6conga.foodchain.modules.director.dto.SupplierDebtDetailDTO;
import com.nhom6conga.foodchain.modules.director.dto.SupplierPaymentDetailDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorSupplierDebtRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DirectorSupplierDebtService {

    private final DirectorSupplierDebtRepository repository;

    public DirectorSupplierDebtService(
            DirectorSupplierDebtRepository repository) {
        this.repository = repository;
    }

    private void validateDateRange(
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (tuNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được để trống");
        }

        if (denNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày kết thúc không được để trống");
        }

        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        }
    }

    @Transactional(readOnly = true)
    public List<SupplierDebtSummaryDTO> getDebtSummary(
            LocalDate tuNgay,
            LocalDate denNgay) {

        validateDateRange(tuNgay, denNgay);

        return repository.getDebtSummary(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }

    @Transactional(readOnly = true)
    public List<SupplierDebtDetailDTO> getDebtDetails(
            LocalDate tuNgay,
            LocalDate denNgay) {

        validateDateRange(tuNgay, denNgay);

        return repository.getDebtDetails(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }

    @Transactional(readOnly = true)
    public List<SupplierPaymentDetailDTO> getPaymentDetails(
            LocalDate tuNgay,
            LocalDate denNgay) {

        validateDateRange(tuNgay, denNgay);

        return repository.getPaymentDetails(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay()
        );
    }
}
