/*
 * ============================================================
 * FILE KIỂM THỬ PHÂN HỆ QUẢN LÝ CHUỖI CỬA HÀNG
 * ============================================================
 *
 * Mục đích:
 * Kiểm tra hoạt động của các chức năng thuộc phân hệ Quản lý
 * chuỗi, đảm bảo dữ liệu được xử lý đúng và các trường hợp
 * không hợp lệ được phát hiện.
 *
 * Chạy test Chain:' mvn test -Dtest=ChainServiceTest '
 * 
 * Các nhóm chức năng được kiểm thử:
 *
 * 1. Quản lý tồn kho:
 *    - Kiểm tra trường hợp không có tên tài khoản.
 *    - Kiểm tra trường hợp tên tài khoản bị bỏ trống.
 *
 * 2. Quản lý chuỗi:
 *    - Kiểm tra trường hợp thiếu tên tài khoản.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *
 * 3. Quản lý đơn hàng:
 *    - Kiểm tra ngày bắt đầu bị bỏ trống.
 *    - Kiểm tra ngày bắt đầu lớn hơn ngày kết thúc.
 *
 * 4. Quản lý giá bán:
 *    - Kiểm tra trường hợp không có tên tài khoản.
 *    - Kiểm tra trường hợp tên tài khoản bị bỏ trống.
 *
 * 5. Quản lý lợi nhuận:
 *    - Kiểm tra trường hợp không có tên tài khoản.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *
 * 6. Quản lý khuyến mãi:
 *    - Kiểm tra trường hợp không có tên tài khoản.
 *
 * 7. Quản lý đề nghị nhập hàng:
 *    - Kiểm tra mã đề nghị không hợp lệ.
 *    - Kiểm tra trạng thái đề nghị không tồn tại.
 *
 * 8. Quản lý doanh thu:
 *    - Kiểm tra ngày bắt đầu bị bỏ trống.
 *    - Kiểm tra khoảng thời gian thống kê không hợp lệ.
 *
 * 9. Điều phối hàng hóa:
 *    - Kiểm tra ngày tìm kiếm bị bỏ trống.
 *    - Kiểm tra khoảng thời gian điều phối không hợp lệ.
 *    - Kiểm tra mã phiếu điều phối không hợp lệ.
 *
 * Công nghệ sử dụng:
 * - JUnit 5: Xây dựng và thực thi các trường hợp kiểm thử.
 * - Mockito: Giả lập Repository, không cần kết nối MySQL.
 * - JUnit Assertions: Kiểm tra kết quả mong đợi.
 *
 * Lưu ý:
 * Các trường hợp kiểm thử được xây dựng độc lập với cơ sở
 * dữ liệu thật. Repository được giả lập bằng Mockito.
 *
 * ============================================================
 */
package com.nhom6conga.foodchain.modules.chain;

import com.nhom6conga.foodchain.modules.chain.repository.*;
import com.nhom6conga.foodchain.modules.chain.service.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChainServiceTest {

    @Mock
    ChainInventoryRepository inventoryRepository;

    @Mock
    ChainManagementRepository managementRepository;

    @Mock
    ChainOrderRepository orderRepository;

    @Mock
    ChainPriceRepository priceRepository;

    @Mock
    ChainProfitRepository profitRepository;

    @Mock
    ChainPromotionRepository promotionRepository;

    @Mock
    ChainPurchaseRequestRepository purchaseRequestRepository;

    @Mock
    ChainRevenueRepository revenueRepository;

    @Mock
    ChainTransfersRepository transfersRepository;

    @InjectMocks
    ChainInventoryService inventoryService;

    @InjectMocks
    ChainManagementService managementService;

    @InjectMocks
    ChainOrderService orderService;

    @InjectMocks
    ChainPriceService priceService;

    @InjectMocks
    ChainProfitService profitService;

    @InjectMocks
    ChainPromotionService promotionService;

    @InjectMocks
    ChainPurchaseRequestService purchaseRequestService;

    @InjectMocks
    ChainRevenueService revenueService;

    @InjectMocks
    ChainTransfersService transfersService;

    // =====================================================
    // 1. KIỂM THỬ QUẢN LÝ TỒN KHO
    // =====================================================

    @Nested
    class InventoryTests {

        @Test
        void inventoryFilterOptions_WithoutUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> inventoryService.inventoryFilterOptions(null)
            );
        }

        @Test
        void inventoryFilterOptions_WithBlankUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> inventoryService.inventoryFilterOptions(" ")
            );
        }
    }

    // =====================================================
    // 2. KIỂM THỬ QUẢN LÝ CHUỖI
    // =====================================================

    @Nested
    class ManagementTests {

        @Test
        void inventory_WithoutUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> managementService.inventory(null, null, null)
            );
        }

        @Test
        void operations_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> managementService.operations(
                            "manager",
                            LocalDateTime.now(),
                            LocalDateTime.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 3. KIỂM THỬ QUẢN LÝ ĐƠN HÀNG
    // =====================================================

    @Nested
    class OrderTests {

        @Test
        void getOrders_WithNullStartDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> orderService.getOrders(
                            "manager",
                            null,
                            LocalDate.now(),
                            null,
                            null,
                            null,
                            null,
                            null
                    )
            );
        }

        @Test
        void getOrders_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> orderService.getOrders(
                            "manager",
                            LocalDate.now(),
                            LocalDate.now().minusDays(1),
                            null,
                            null,
                            null,
                            null,
                            null
                    )
            );
        }
    }

    // =====================================================
    // 4. KIỂM THỬ QUẢN LÝ GIÁ BÁN
    // =====================================================

    @Nested
    class PriceTests {

        @Test
        void products_WithoutUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> priceService.products(null)
            );
        }

        @Test
        void products_WithBlankUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> priceService.products("")
            );
        }
    }

    // =====================================================
    // 5. KIỂM THỬ LỢI NHUẬN CHUỖI
    // =====================================================

    @Nested
    class ProfitTests {

        @Test
        void getProfitByStore_WithoutUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> profitService.getProfitByStore(
                            null,
                            LocalDate.now(),
                            LocalDate.now()
                    )
            );
        }

        @Test
        void getProfitByStore_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> profitService.getProfitByStore(
                            "manager",
                            LocalDate.now(),
                            LocalDate.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 6. KIỂM THỬ QUẢN LÝ KHUYẾN MÃI
    // =====================================================

    @Nested
    class PromotionTests {

        @Test
        void activeProducts_WithoutUsername_ThrowsException() {
            assertThrows(
                    AccessDeniedException.class,
                    () -> promotionService.activeProducts(null)
            );
        }
    }

    // =====================================================
    // 7. KIỂM THỬ ĐỀ NGHỊ NHẬP HÀNG
    // =====================================================

    @Nested
    class PurchaseRequestTests {

        @Test
        void findRequestDetail_WithInvalidId_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> purchaseRequestService.findRequestDetail(
                            "manager",
                            0L
                    )
            );
        }

        @Test
        void findRequests_WithInvalidStatus_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> purchaseRequestService.findRequests(
                            "manager",
                            null,
                            "TRANG_THAI_KHONG_TON_TAI",
                            null,
                            null
                    )
            );
        }
    }

    // =====================================================
    // 8. KIỂM THỬ DOANH THU CHUỖI
    // =====================================================

    @Nested
    class RevenueTests {

        @Test
        void getRevenue_WithNullStartDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> revenueService.getRevenue(
                            "manager",
                            null,
                            LocalDateTime.now()
                    )
            );
        }

        @Test
        void getRevenue_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> revenueService.getRevenue(
                            "manager",
                            LocalDateTime.now(),
                            LocalDateTime.now().minusDays(1)
                    )
            );
        }
    }

    // =====================================================
    // 9. KIỂM THỬ ĐIỀU PHỐI HÀNG HÓA
    // =====================================================

    @Nested
    class TransfersTests {

        @Test
        void transfers_WithNullDate_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> transfersService.transfers(
                            "manager",
                            null,
                            LocalDate.now(),
                            null,
                            null
                    )
            );
        }

        @Test
        void transfers_WithInvalidDateRange_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> transfersService.transfers(
                            "manager",
                            LocalDate.now(),
                            LocalDate.now().minusDays(1),
                            null,
                            null
                    )
            );
        }

        @Test
        void transferDetail_WithInvalidId_ThrowsException() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> transfersService.transferDetail("manager", 0L)
            );
        }
    }
}