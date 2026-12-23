/*
 * ============================================================
 * FILE KIỂM THỬ PHÂN HỆ GIÁM ĐỐC CHUỖI CỬA HÀNG
 * ============================================================
 *
 * Mục đích:
 * Kiểm tra hoạt động của các chức năng thuộc phân hệ Giám đốc,
 * đảm bảo các dịch vụ xử lý đúng dữ liệu và phát hiện các
 * trường hợp đầu vào không hợp lệ.
 *
 * Chạy test Director:' mvn test -Dtest=DirectorServiceTest '
 *
 * Các nhóm chức năng được kiểm thử:
 *
 * 1. Duyệt đề xuất:
 *    - Kiểm tra danh sách đề xuất.
 *    - Kiểm tra trường hợp thiếu tên người duyệt.
 *    - Kiểm tra trường hợp thiếu tên người từ chối.
 *
 * 2. So sánh cửa hàng:
 *    - Kiểm tra ngày bắt đầu bị bỏ trống.
 *    - Kiểm tra ngày kết thúc bị bỏ trống.
 *    - Kiểm tra ngày bắt đầu lớn hơn ngày kết thúc.
 *
 * 3. Quản lý chi phí:
 *    - Kiểm tra ngày tìm kiếm không hợp lệ.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *
 * 4. Giám sát cửa hàng:
 *    - Kiểm tra trường hợp không có dữ liệu giám sát.
 *    - Kiểm tra việc truy vấn dữ liệu từ Repository.
 *
 * 5. Thống kê lợi nhuận:
 *    - Kiểm tra ngày bắt đầu bị bỏ trống.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *
 * 6. Báo cáo:
 *    - Kiểm tra ngày thống kê không hợp lệ.
 *    - Kiểm tra khoảng thời gian báo cáo không hợp lệ.
 *    - Kiểm tra việc gọi Repository khi dữ liệu hợp lệ.
 *
 * 7. Công nợ nhà cung cấp:
 *    - Kiểm tra ngày bắt đầu bị bỏ trống.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *    - Kiểm tra ngày thanh toán bị bỏ trống.
 *
 * Công nghệ sử dụng:
 * - JUnit 5: Xây dựng và thực thi các trường hợp kiểm thử.
 * - Mockito: Giả lập Repository, không cần kết nối MySQL.
 * - AssertJ/JUnit Assertions: Kiểm tra kết quả mong đợi.
 *
 * Lưu ý:
 * Các trường hợp kiểm thử được xây dựng độc lập với cơ sở
 * dữ liệu thật. Repository được giả lập bằng Mockito.
 *
 * ============================================================
 */
package com.nhom6conga.foodchain.modules.director;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.director.repository.*;
import com.nhom6conga.foodchain.modules.director.service.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DirectorServiceTest {

    @Mock
    DirectorApprovalRepository approvalRepository;

    @Mock
    TaiKhoanRepository taiKhoanRepository;

    @Mock
    DirectorBranchComparisonRepository branchComparisonRepository;

    @Mock
    DirectorExpenseRepository expenseRepository;

    @Mock
    DirectorMonitoringRepository monitoringRepository;

    @Mock
    DirectorProfitRepository profitRepository;

    @Mock
    DirectorReportRepository reportRepository;

    @Mock
    DirectorSupplierDebtRepository supplierDebtRepository;

    @InjectMocks
    DirectorApprovalService approvalService;

    @InjectMocks
    DirectorBranchComparisonService branchComparisonService;

    @InjectMocks
    DirectorExpenseService expenseService;

    @InjectMocks
    DirectorMonitoringService monitoringService;

    @InjectMocks
    DirectorProfitService profitService;

    @InjectMocks
    DirectorReportService reportService;

    @InjectMocks
    DirectorSupplierDebtService supplierDebtService;

    // =====================================================
    // 1. KIỂM THỬ DUYỆT ĐỀ XUẤT
    // =====================================================

    @Nested
    class ApprovalTests {

        @Test
        void getAllApprovals_ReturnsEmptyList() {
            when(approvalRepository.findAll())
                    .thenReturn(Collections.emptyList());

            assertTrue(approvalService.getAllApprovals().isEmpty());

            verify(approvalRepository).findAll();
        }

        @Test
        void approve_WithoutUsername_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> approvalService.approve("DON_NHAP", 1L, null)
            );
        }

        @Test
        void reject_WithoutUsername_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> approvalService.reject("DON_NHAP", 1L, "", "Thiếu chứng từ")
            );
        }

        @Test
        void reject_WithoutReason_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> approvalService.reject("DON_NHAP", 1L, "director", "  ")
            );
        }

        @Test
        void reject_WithReason_StoresNormalizedReasonAfterStatusUpdate() {
            TaiKhoan account = mock(TaiKhoan.class);
            when(taiKhoanRepository.findByTenDangNhap("director"))
                    .thenReturn(Optional.of(account));
            when(account.getTrangThai()).thenReturn("HOAT_DONG");
            when(account.getMaTaiKhoan()).thenReturn(7L);
            when(approvalRepository.updateDecision("DE_XUAT", 12L, 7L, false))
                    .thenReturn(1);

            approvalService.reject("DE_XUAT", 12L, "director", "  Thiếu chứng từ  ");

            var inOrder = inOrder(approvalRepository);
            inOrder.verify(approvalRepository)
                    .updateDecision("DE_XUAT", 12L, 7L, false);
            inOrder.verify(approvalRepository)
                    .saveRejectionReason("DE_XUAT", 12L, 7L, "Thiếu chứng từ");
        }
    }

    // =====================================================
    // 2. KIỂM THỬ SO SÁNH CỬA HÀNG
    // =====================================================

    @Nested
    class BranchComparisonTests {

        @Test
        void compareBranches_WithNullStartDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> branchComparisonService.compareBranches(
                            null,
                            LocalDate.now()
                    )
            );
        }

        @Test
        void compareBranches_WithNullEndDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> branchComparisonService.compareBranches(
                            LocalDate.now(),
                            null
                    )
            );
        }

        @Test
        void compareBranches_WithStartDateAfterEndDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> branchComparisonService.compareBranches(
                            LocalDate.now(),
                            LocalDate.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 3. KIỂM THỬ CHI PHÍ
    // =====================================================

    @Nested
    class ExpenseTests {

        @Test
        void getExpenseByStore_WithNullDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> expenseService.getExpenseByStore(
                            null,
                            LocalDate.now()
                    )
            );
        }

        @Test
        void getExpenseDetails_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> expenseService.getExpenseDetails(
                            LocalDate.now(),
                            LocalDate.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 4. KIỂM THỬ GIÁM SÁT CỬA HÀNG
    // =====================================================

    @Nested
    class MonitoringTests {

        @Test
        void getMonitoringData_WithEmptyRepository_ReturnsEmptyList() {
            when(monitoringRepository.getStoreMonitoring(
                    any(LocalDate.class),
                    any(),
                    any()
            )).thenReturn(Collections.emptyList());

            assertTrue(
                    monitoringService.getMonitoringData(LocalDate.now()).isEmpty()
            );

            verify(monitoringRepository).getStoreMonitoring(
                    any(LocalDate.class),
                    any(),
                    any()
            );
        }
    }

    // =====================================================
    // 5. KIỂM THỬ LỢI NHUẬN
    // =====================================================

    @Nested
    class ProfitTests {

        @Test
        void getProfitByStore_WithNullStartDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> profitService.getProfitByStore(
                            null,
                            LocalDate.now()
                    )
            );
        }

        @Test
        void getProfitByDate_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> profitService.getProfitByDate(
                            LocalDate.now(),
                            LocalDate.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 6. KIỂM THỬ BÁO CÁO
    // =====================================================

    @Nested
    class ReportTests {

        @Test
        void getRevenueChart_WithNullDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> reportService.getRevenueChart(
                            null,
                            LocalDate.now(),
                            null
                    )
            );
        }

        @Test
        void getRevenueByStore_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> reportService.getRevenueByStore(
                            LocalDate.now(),
                            LocalDate.now().minusDays(1),
                            null
                    )
            );
        }

        @Test
        void getRevenueChart_WithValidDateRange_CallsRepository() {
            when(reportRepository.getRevenueChart(
                    any(),
                    any(),
                    isNull(),
                    anyString()
            )).thenReturn(Collections.emptyList());

            assertTrue(
                    reportService.getRevenueChart(
                            LocalDate.now(),
                            LocalDate.now(),
                            null
                    ).isEmpty()
            );

            verify(reportRepository).getRevenueChart(
                    any(),
                    any(),
                    isNull(),
                    eq("GIO")
            );
        }
    }

    // =====================================================
    // 7. KIỂM THỬ CÔNG NỢ NHÀ CUNG CẤP
    // =====================================================

    @Nested
    class SupplierDebtTests {

        @Test
        void getDebtSummary_WithNullDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> supplierDebtService.getDebtSummary(
                            null,
                            LocalDate.now()
                    )
            );
        }

        @Test
        void getDebtDetails_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> supplierDebtService.getDebtDetails(
                            LocalDate.now(),
                            LocalDate.now().minusDays(1)
                    )
            );
        }

        @Test
        void getPaymentDetails_WithNullDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> supplierDebtService.getPaymentDetails(
                            LocalDate.now(),
                            null
                    )
            );
        }
    }
}