
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.RevenueByStoreDTO;
import com.nhom6conga.foodchain.modules.director.dto.KhuVucOptionDTO;

import com.nhom6conga.foodchain.modules.director.dto.RevenueChartDTO;
import com.nhom6conga.foodchain.modules.director.dto.PaymentMethodSummaryDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorReportRepository.ExpiryLotDetailProjection;

import java.time.temporal.ChronoUnit;


import com.nhom6conga.foodchain.modules.director.repository.DirectorReportRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DirectorReportService {

    private final DirectorReportRepository reportRepository;

    public DirectorReportService(
            DirectorReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }


        public List<RevenueChartDTO> getRevenueChart(
                LocalDate tuNgay,
                LocalDate denNgay,
                Long maKhuVuc) {

        if (tuNgay == null || denNgay == null) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu và ngày kết thúc không được để trống");
        }

        if (tuNgay.isAfter(denNgay)) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }

        long soNgay = ChronoUnit.DAYS.between(tuNgay, denNgay) + 1;

        String nhomTheo;

        if (soNgay == 1) {
                nhomTheo = "GIO";
        } else if (soNgay <= 31) {
                nhomTheo = "NGAY";
        } else {
                nhomTheo = "THANG";
        }

        return reportRepository.getRevenueChart(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay(),
                maKhuVuc,
                nhomTheo
        );
        }
        public List<KhuVucOptionDTO> getAllKhuVuc() {
        return reportRepository.getAllKhuVuc();
        }
    public List<PaymentMethodSummaryDTO> getPaymentMethodSummary(
            LocalDate tuNgay, LocalDate denNgay, Long maKhuVuc) {
        if (tuNgay == null || denNgay == null || tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException("Khoảng ngày báo cáo thanh toán không hợp lệ.");
        }
        return reportRepository.getPaymentMethodSummary(
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay(), maKhuVuc);
    }
        public List<RevenueByStoreDTO> getRevenueByStore(
                LocalDate tuNgay,
                LocalDate denNgay,
                Long maKhuVuc) {

        if (tuNgay == null || denNgay == null) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu và ngày kết thúc không được để trống");
        }

        if (tuNgay.isAfter(denNgay)) {
                throw new IllegalArgumentException(
                        "Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }

        LocalDateTime start = tuNgay.atStartOfDay();
        LocalDateTime end = denNgay.plusDays(1).atStartOfDay();

        return reportRepository.getRevenueByStore(
                start,
                end,
                maKhuVuc
        );
        }
        /**
         * Lấy số lượng cửa hàng đang hoạt động.
         * Có thể lọc theo khu vực.
         */
        public Long countCuaHangHoatDong(Long maKhuVuc) {
        return reportRepository.countCuaHangHoatDong(maKhuVuc);
        }
        /**
         * Đếm số lô hàng còn tồn kho và sắp hết hạn
         * trong vòng 15 ngày tới.
         */
        public Long countLoHangSapHetHan(Long maKhuVuc) {
        return reportRepository.countLoHangSapHetHan(maKhuVuc);
        }
        /**
         * Lấy danh sách chi tiết các lô hàng sắp hết hạn.
         */
        public List<ExpiryLotDetailProjection> getLoHangSapHetHan(
                Long maKhuVuc) {

        return reportRepository.getLoHangSapHetHan(maKhuVuc);
        }
}
