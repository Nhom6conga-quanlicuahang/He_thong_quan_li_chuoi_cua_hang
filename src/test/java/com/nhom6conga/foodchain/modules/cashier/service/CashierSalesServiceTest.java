package com.nhom6conga.foodchain.modules.cashier.service;

import com.nhom6conga.foodchain.modules.cashier.dto.BankTransferConfirmationRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierAddItemsRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierCheckoutRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierDiscountPreviewRequest;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CashierSalesServiceTest {

    @Test
    void confirmsTransferUsingCurrentCashierAndNormalizedBankReference() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = new CashierSalesRepository.CashierContext(
                15L, 12L, 4L, "Liên Chiểu", 82L, "Ca sáng", "DANG_MO");
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.confirmBankTransfer("HD-123", 80L, cashier, "BANK-REF-9", false)).thenReturn(true);
        CashierSalesService service = new CashierSalesService(repository, bankTransferService());

        service.confirmBankTransfer("nhanvien_lc", "HD-123",
                new BankTransferConfirmationRequest(80L, " BANK-REF-9 "));

        verify(repository).confirmBankTransfer("HD-123", 80L, cashier, "BANK-REF-9", false);
    }

    @Test
    void refusesToConfirmWhenThereIsNoPendingTransferForTheCashier() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = new CashierSalesRepository.CashierContext(
                15L, 12L, 4L, "Liên Chiểu", 82L, "Ca sáng", "DANG_MO");
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.confirmBankTransfer("HD-123", 80L, cashier, null, false)).thenReturn(false);
        CashierSalesService service = new CashierSalesService(repository, bankTransferService());

        assertThrows(IllegalArgumentException.class,
                () -> service.confirmBankTransfer(
                        "nhanvien_lc", "HD-123", new BankTransferConfirmationRequest(80L, null)));
    }

    @Test
    void marksSimulatedConfirmationAsDemoInsteadOfBankReference() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = new CashierSalesRepository.CashierContext(
                15L, 12L, 4L, "Liên Chiểu", 82L, "Ca sáng", "DANG_MO");
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.confirmBankTransfer("HD-123", 80L, cashier, "DEMO:HD-123", true)).thenReturn(true);
        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));

        service.confirmBankTransfer("nhanvien_lc", "HD-123",
                new BankTransferConfirmationRequest(80L, "SHOULD-BE-IGNORED"));

        verify(repository).confirmBankTransfer("HD-123", 80L, cashier, "DEMO:HD-123", true);
    }

    @Test
    void addsItemToPendingInvoiceAndReplacesTheOldDemoQr() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = cashierContext();
        var invoice = new CashierSalesRepository.PendingQrInvoice(
                40L, 80L, "HD-123", new BigDecimal("12000.00"));
        var product = new CashierSalesRepository.Product(
                7L, "SP-7", "BAR-7", "Nước", "Lon",
                new BigDecimal("5000.00"), new BigDecimal("10.000"), BigDecimal.ZERO);
        var stock = new CashierSalesRepository.StockRow(3L, new BigDecimal("10.000"), null);
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.lockPendingQrInvoice("HD-123", 80L, cashier, true)).thenReturn(Optional.of(invoice));
        when(repository.productForSale(4L, 7L)).thenReturn(product);
        when(repository.lockStock(4L, 7L)).thenReturn(List.of(stock));
        when(repository.invoiceItemAmounts(40L)).thenReturn(List.of(
                new CashierSalesRepository.InvoiceItemAmount(6L, new BigDecimal("12000.00"))));
        when(repository.markPendingQrPaymentFailed(invoice, true, "DEMO:REPLACED:HD-123")).thenReturn(true);
        when(repository.updatePendingInvoiceAmounts(invoice, cashier,
                new BigDecimal("17000.00"), new BigDecimal("0.00"),
                new BigDecimal("17000.00"))).thenReturn(true);

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));
        Map<String, Object> result = service.addItemsToPendingInvoice(
                "nhanvien_lc", "HD-123",
                new CashierAddItemsRequest(80L, List.of(
                        new CashierCheckoutRequest.Line(7L, BigDecimal.ONE))));

        assertEquals(new BigDecimal("17000.00"), result.get("total"));
        assertTrue((Boolean) result.get("demoMode"));
        verify(repository).addInvoiceLine(40L, product, stock, BigDecimal.ONE,
                new BigDecimal("5000.00"), BigDecimal.ZERO);
        verify(repository).deductStock(4L, 7L, stock, BigDecimal.ONE, "HD-123");
        verify(repository).recordPayment(40L, cashier, new BigDecimal("17000.00"),
                "QR_NGAN_HANG", "DEMO:PENDING:HD-123");
    }

    @Test
    void switchesPendingQrToCashWithoutDeductingStockAgain() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = cashierContext();
        var invoice = new CashierSalesRepository.PendingQrInvoice(
                40L, 80L, "HD-123", new BigDecimal("12000.00"));
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.lockPendingQrInvoice("HD-123", 80L, cashier, true)).thenReturn(Optional.of(invoice));
        when(repository.markPendingQrPaymentFailed(
                invoice, true, "DEMO:FAILED:CASH:HD-123")).thenReturn(true);

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));
        Map<String, Object> result = service.switchPendingQrToCash(
                "nhanvien_lc", "HD-123", 80L, new BigDecimal("15000.00"));

        assertEquals(new BigDecimal("3000.00"), result.get("change"));
        verify(repository).recordPayment(40L, cashier, new BigDecimal("12000.00"), "TIEN_MAT", null);
        verify(repository).recordCashReceipt(40L, cashier, new BigDecimal("12000.00"),
                "HD-123", "Mô phỏng tiền mặt sau khi QR thất bại");
        verify(repository, never()).lockStock(4L, 7L);
    }

    @Test
    void keepsPendingQrWhenCashReceivedIsLessThanInvoiceTotal() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = cashierContext();
        var invoice = new CashierSalesRepository.PendingQrInvoice(
                40L, 80L, "HD-123", new BigDecimal("12000.00"));
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.lockPendingQrInvoice("HD-123", 80L, cashier, true)).thenReturn(Optional.of(invoice));

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));

        assertThrows(IllegalArgumentException.class, () -> service.switchPendingQrToCash(
                "nhanvien_lc", "HD-123", 80L, new BigDecimal("11000.00")));
        verify(repository, never()).markPendingQrPaymentFailed(invoice, true, "DEMO:FAILED:CASH:HD-123");
    }

    @Test
    void previewsBestPromotionThenStacksOneCustomerVoucher() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = cashierContext();
        var product = new CashierSalesRepository.Product(
                7L, "SP-7", "BAR-7", "Nước", "Lon",
                new BigDecimal("100000.00"), new BigDecimal("10.000"), BigDecimal.ZERO);
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.customerExists(10L)).thenReturn(true);
        when(repository.productForSale(4L, 7L)).thenReturn(product);
        when(repository.activePromotions(4L, List.of(7L), false)).thenReturn(List.of(
                new CashierSalesRepository.Promotion(1L, "KM-01", "Giảm 10%", "PHAN_TRAM",
                        new BigDecimal("10.00"), new BigDecimal("5000.00"), BigDecimal.ZERO,
                        new BigDecimal("8000.00"), 7L)));
        when(repository.usableVoucher(500L, 10L, false)).thenReturn(
                new CashierSalesRepository.Voucher(500L, "VC-01", "Voucher thành viên",
                        "PHAN_TRAM", new BigDecimal("10.00"), new BigDecimal("90000.00"),
                        new BigDecimal("7000.00")));

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));
        Map<String, Object> result = service.previewDiscounts("nhanvien_lc",
                new CashierDiscountPreviewRequest(10L, 500L,
                        List.of(new CashierCheckoutRequest.Line(7L, BigDecimal.ONE))));

        assertEquals(new BigDecimal("100000.00"), result.get("subtotal"));
        assertEquals(new BigDecimal("5000.00"), result.get("promotionDiscount"));
        assertEquals(new BigDecimal("7000.00"), result.get("voucherDiscount"));
        assertEquals(new BigDecimal("88000.00"), result.get("total"));
    }

    @Test
    void persistsPromotionAndVoucherDiscountsOnCashCheckout() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var cashier = cashierContext();
        var product = new CashierSalesRepository.Product(
                7L, "SP-7", "BAR-7", "Nước", "Lon",
                new BigDecimal("100000.00"), new BigDecimal("10.000"), BigDecimal.ZERO);
        var stock = new CashierSalesRepository.StockRow(3L, new BigDecimal("10.000"), null);
        when(repository.context("nhanvien_lc")).thenReturn(cashier);
        when(repository.customerExists(10L)).thenReturn(true);
        when(repository.productForSale(4L, 7L)).thenReturn(product);
        when(repository.lockStock(4L, 7L)).thenReturn(List.of(stock));
        when(repository.activePromotions(4L, List.of(7L), true)).thenReturn(List.of(
                new CashierSalesRepository.Promotion(1L, "KM-01", "Giảm 10%", "PHAN_TRAM",
                        new BigDecimal("10.00"), new BigDecimal("5000.00"), BigDecimal.ZERO,
                        new BigDecimal("8000.00"), 7L)));
        when(repository.usableVoucher(500L, 10L, true)).thenReturn(
                new CashierSalesRepository.Voucher(500L, "VC-01", "Voucher thành viên",
                        "PHAN_TRAM", new BigDecimal("10.00"), new BigDecimal("90000.00"),
                        new BigDecimal("7000.00")));
        when(repository.createInvoice(eq(cashier), eq(10L), eq(new BigDecimal("100000.00")),
                eq(new BigDecimal("12000.00")), eq(new BigDecimal("88000.00")), anyString())).thenReturn(41L);
        when(repository.invoiceLines(41L)).thenReturn(List.of(
                new CashierSalesRepository.InvoiceLine(100L, 7L, new BigDecimal("100000.00"))));

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));
        CashierCheckoutRequest request = new CashierCheckoutRequest(10L, 500L, "TIEN_MAT",
                new BigDecimal("88000.00"), null,
                List.of(new CashierCheckoutRequest.Line(7L, BigDecimal.ONE)));

        Map<String, Object> result = service.checkout("nhanvien_lc", request);

        assertEquals(new BigDecimal("88000.00"), result.get("total"));
        verify(repository).createInvoice(eq(cashier), eq(10L), eq(new BigDecimal("100000.00")),
                eq(new BigDecimal("12000.00")), eq(new BigDecimal("88000.00")), anyString());
        verify(repository).recordPromotionApplications(41L, List.of(
                new CashierSalesRepository.PromotionApplication(1L, new BigDecimal("5000.00"))));
        verify(repository).consumeVoucher(500L, 41L,
                new BigDecimal("7000.00"), new BigDecimal("88000.00"));
        verify(repository).recordPayment(41L, cashier, new BigDecimal("88000.00"), "TIEN_MAT", null);
        verify(repository).updateInvoiceLineDiscounts(41L, List.of(
                new CashierSalesRepository.InvoiceLineDiscount(100L, new BigDecimal("5000.00"))));
    }

    @Test
    void validatesVoucherMinimumAgainstSubtotalAfterPromotion() {
        CashierSalesRepository repository = mock(CashierSalesRepository.class);
        var product = new CashierSalesRepository.Product(
                7L, "SP-7", "BAR-7", "Nước", "Lon",
                new BigDecimal("100000.00"), new BigDecimal("10.000"), BigDecimal.ZERO);
        when(repository.context("nhanvien_lc")).thenReturn(cashierContext());
        when(repository.customerExists(10L)).thenReturn(true);
        when(repository.productForSale(4L, 7L)).thenReturn(product);
        when(repository.activePromotions(4L, List.of(7L), false)).thenReturn(List.of(
                new CashierSalesRepository.Promotion(1L, "KM-01", "Giảm 10%", "PHAN_TRAM",
                        new BigDecimal("10.00"), new BigDecimal("5000.00"), BigDecimal.ZERO,
                        new BigDecimal("8000.00"), 7L)));
        when(repository.usableVoucher(500L, 10L, false)).thenReturn(
                new CashierSalesRepository.Voucher(500L, "VC-01", "Voucher thành viên",
                        "SO_TIEN", new BigDecimal("5000.00"), new BigDecimal("95001.00"), null));

        CashierSalesService service = new CashierSalesService(
                repository, new VietQrPaymentService(new VietQrPaymentProperties()));

        assertThrows(IllegalArgumentException.class, () -> service.previewDiscounts("nhanvien_lc",
                new CashierDiscountPreviewRequest(10L, 500L,
                        List.of(new CashierCheckoutRequest.Line(7L, BigDecimal.ONE)))));
    }

    private CashierSalesRepository.CashierContext cashierContext() {
        return new CashierSalesRepository.CashierContext(
                15L, 12L, 4L, "Liên Chiểu", 82L, "Ca sáng", "DANG_MO");
    }

    private VietQrPaymentService bankTransferService() {
        VietQrPaymentProperties properties = new VietQrPaymentProperties();
        properties.setMode(VietQrPaymentProperties.Mode.BANK_TRANSFER);
        return new VietQrPaymentService(properties);
    }
}
