package com.nhom6conga.foodchain.modules.cashier.controller;

import com.nhom6conga.foodchain.modules.cashier.dto.CashierCheckoutRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierAddItemsRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierDiscountPreviewRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashPaymentFallbackRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CustomerRegistrationRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.BankTransferConfirmationRequest;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository;
import com.nhom6conga.foodchain.modules.cashier.service.CashierSalesService;
import com.nhom6conga.foodchain.modules.cashier.service.CustomerRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cashier/api")
public class CashierSalesController {
    private final CashierSalesRepository repository;
    private final CashierSalesService service;
    private final CustomerRegistrationService customerRegistrationService;

    public CashierSalesController(CashierSalesRepository repository, CashierSalesService service,
                                  CustomerRegistrationService customerRegistrationService) {
        this.repository = repository;
        this.service = service;
        this.customerRegistrationService = customerRegistrationService;
    }

    @GetMapping("/session")
    public ResponseEntity<?> session(Authentication authentication) {
        try {
            var context = service.context(authentication.getName());
            return ResponseEntity.ok(Map.of("storeName", context.storeName(),
                    "shiftName", context.shiftName() == null ? "Chưa mở ca" : context.shiftName(),
                    "shiftOpen", context.activeShiftId() != null,
                    "vietQrAvailable", service.isVietQrConfigured(),
                    "vietQrDemoMode", service.isVietQrDemoMode()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/products")
    public ResponseEntity<?> scanProduct(Authentication authentication, @RequestParam String barcode) {
        try {
            var context = service.context(authentication.getName());
            var products = repository.searchProducts(context.storeId(), barcode.trim(), 3);
            if (products.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Không tìm thấy mã sản phẩm trong cửa hàng."));
            return ResponseEntity.ok(products.getFirst());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/products/catalog")
    public ResponseEntity<?> catalog(Authentication authentication) {
        try {
            var context = service.context(authentication.getName());
            return ResponseEntity.ok(repository.listStoreProducts(context.storeId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/products/search")
    public ResponseEntity<?> searchProducts(Authentication authentication, @RequestParam String keyword) {
        if (keyword == null || keyword.isBlank()) return ResponseEntity.ok(java.util.List.of());
        try {
            var context = service.context(authentication.getName());
            return ResponseEntity.ok(repository.searchProducts(context.storeId(), keyword.trim(), 12));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/customers/search")
    public ResponseEntity<?> searchCustomers(@RequestParam String keyword) {
        if (keyword == null || keyword.isBlank()) return ResponseEntity.ok(java.util.List.of());
        return ResponseEntity.ok(repository.searchCustomers(keyword.trim()));
    }

    @PostMapping("/customers/register")
    public ResponseEntity<?> registerCustomer(@RequestBody CustomerRegistrationRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(customerRegistrationService.register(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/customers/{customerId}/vouchers")
    public ResponseEntity<?> usableVouchers(@PathVariable Long customerId) {
        try {
            return ResponseEntity.ok(service.usableVouchers(customerId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/discount-preview")
    public ResponseEntity<?> previewDiscounts(
            Authentication authentication, @RequestBody CashierDiscountPreviewRequest request) {
        try {
            return ResponseEntity.ok(service.previewDiscounts(authentication.getName(), request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/invoices/recent")
    public ResponseEntity<?> recentInvoices(Authentication authentication) {
        var context = service.context(authentication.getName());
        return ResponseEntity.ok(repository.recentInvoices(context.storeId(), context.employeeId()));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(Authentication authentication, @RequestBody CashierCheckoutRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.checkout(authentication.getName(), request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/invoices/{invoiceCode}/confirm-bank-transfer")
    public ResponseEntity<?> confirmBankTransfer(
            Authentication authentication,
            @PathVariable String invoiceCode,
            @RequestBody(required = false) BankTransferConfirmationRequest request) {
        try {
            service.confirmBankTransfer(authentication.getName(), invoiceCode, request);
            String message = service.isVietQrDemoMode()
                    ? "Đã mô phỏng thanh toán thành công. Không có tiền thật được chuyển."
                    : "Đã xác nhận nhận tiền chuyển khoản.";
            return ResponseEntity.ok(Map.of("message", message));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/invoices/{invoiceCode}/add-items")
    public ResponseEntity<?> addItemsToPendingInvoice(
            Authentication authentication,
            @PathVariable String invoiceCode,
            @RequestBody CashierAddItemsRequest request) {
        try {
            return ResponseEntity.ok(service.addItemsToPendingInvoice(
                    authentication.getName(), invoiceCode, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/invoices/{invoiceCode}/switch-to-cash")
    public ResponseEntity<?> switchPendingQrToCash(
            Authentication authentication,
            @PathVariable String invoiceCode,
            @RequestBody CashPaymentFallbackRequest request) {
        try {
            return ResponseEntity.ok(service.switchPendingQrToCash(
                    authentication.getName(), invoiceCode, request == null ? null : request.paymentId(),
                    request == null ? null : request.amountReceived()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }
}
