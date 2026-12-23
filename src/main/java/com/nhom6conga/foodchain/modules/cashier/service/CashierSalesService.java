package com.nhom6conga.foodchain.modules.cashier.service;

import com.nhom6conga.foodchain.modules.cashier.dto.CashierCheckoutRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierAddItemsRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.CashierDiscountPreviewRequest;
import com.nhom6conga.foodchain.modules.cashier.dto.BankTransferConfirmationRequest;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.CashierContext;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.InvoiceLine;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.InvoiceLineDiscount;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.PendingQrInvoice;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.Promotion;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.PromotionApplication;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.Product;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.StockRow;
import com.nhom6conga.foodchain.modules.cashier.repository.CashierSalesRepository.Voucher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CashierSalesService {
    private final CashierSalesRepository repository;
    private final VietQrPaymentService vietQrPaymentService;

    public CashierSalesService(CashierSalesRepository repository, VietQrPaymentService vietQrPaymentService) {
        this.repository = repository;
        this.vietQrPaymentService = vietQrPaymentService;
    }

    public CashierContext context(String username) {
        return repository.context(username);
    }

    public boolean isVietQrConfigured() {
        return vietQrPaymentService.isConfigured();
    }

    public boolean isVietQrDemoMode() {
        return vietQrPaymentService.isDemoMode();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> usableVouchers(Long customerId) {
        validateCustomer(customerId);
        return repository.usableVouchers(customerId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> previewDiscounts(String username, CashierDiscountPreviewRequest request) {
        CashierContext cashier = repository.context(username);
        if (request == null) {
            throw new IllegalArgumentException("Không có thông tin giỏ hàng để tính ưu đãi.");
        }
        validateCustomer(request.customerId());
        PreparedSale sale = prepareSale(cashier.storeId(), request.items(), false);
        DiscountQuote quote = calculateDiscounts(cashier.storeId(), sale.lineTotals(),
                request.customerId(), request.voucherKhId(), false, null);
        return discountResponse(quote);
    }

    @Transactional
    public Map<String, Object> checkout(String username, CashierCheckoutRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Không có thông tin thanh toán.");
        }
        CashierContext cashier = repository.context(username);
        if (cashier.activeShiftId() == null) {
            throw new IllegalArgumentException("Bạn chưa bắt đầu ca làm hôm nay. Vui lòng nhờ quản lý phân ca và mở ca trước khi bán hàng.");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn chưa có sản phẩm.");
        }
        if (!"TIEN_MAT".equals(request.paymentMethod()) && !"QR_NGAN_HANG".equals(request.paymentMethod())) {
            throw new IllegalArgumentException("Vui lòng chọn tiền mặt hoặc QR ngân hàng.");
        }
        if ("QR_NGAN_HANG".equals(request.paymentMethod()) && !vietQrPaymentService.isConfigured()) {
            throw new IllegalStateException(
                    "Chế độ chuyển khoản thật chưa được cấu hình tài khoản nhận tiền trong file .env.");
        }
        validateCustomer(request.customerId());

        PreparedSale sale = prepareSale(cashier.storeId(), request.items(), true);
        DiscountQuote quote = calculateDiscounts(cashier.storeId(), sale.lineTotals(),
                request.customerId(), request.voucherKhId(), true, null);
        BigDecimal total = quote.total();
        if (total.signum() <= 0) throw new IllegalArgumentException("Tổng hóa đơn phải lớn hơn 0.");

        BigDecimal received = request.amountReceived() == null ? total : request.amountReceived();
        if (received.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tiền khách đưa không được âm.");
        }
        if ("TIEN_MAT".equals(request.paymentMethod()) && received.compareTo(total) < 0) {
            throw new IllegalArgumentException("Tiền khách đưa chưa đủ thanh toán.");
        }
        String invoiceCode = "HD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        long invoiceId = repository.createInvoice(cashier, request.customerId(), sale.total(),
                quote.discountTotal(), total, invoiceCode);
        addPreparedItems(invoiceId, cashier.storeId(), invoiceCode, sale);
        applyInvoiceLineDiscounts(invoiceId, quote.productDiscounts());
        repository.recordPromotionApplications(invoiceId, quote.applications());
        if (quote.voucherId() != null) {
            repository.consumeVoucher(quote.voucherId(), invoiceId, quote.voucherDiscount(), total);
        }
        String paymentReference = "QR_NGAN_HANG".equals(request.paymentMethod())
                ? (vietQrPaymentService.isDemoMode() ? "DEMO:PENDING:" + invoiceCode : null)
                : request.bankReference();
        long paymentId = repository.recordPayment(
                invoiceId, cashier, total, request.paymentMethod(), paymentReference);
        if ("TIEN_MAT".equals(request.paymentMethod())) {
            repository.recordCashReceipt(invoiceId, cashier, total, invoiceCode);
        }
        BigDecimal change = "TIEN_MAT".equals(request.paymentMethod())
                ? received.subtract(total).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("invoiceId", invoiceId);
        result.put("invoiceCode", invoiceCode);
        result.putAll(discountResponse(quote));
        result.put("change", change);
        result.put("status", "TIEN_MAT".equals(request.paymentMethod()) ? "DA_THANH_TOAN" : "CHO_THANH_TOAN");
        if ("QR_NGAN_HANG".equals(request.paymentMethod())) {
            VietQrPaymentService.PaymentQr paymentQr = vietQrPaymentService.createPayment(invoiceCode, total);
            result.put("paymentId", paymentId);
            result.put("qrCodeUrl", paymentQr.imageUrl());
            result.put("bankId", paymentQr.bankId());
            result.put("accountNumber", paymentQr.accountNumber());
            result.put("accountName", paymentQr.accountName());
            result.put("demoMode", paymentQr.demoMode());
        }
        return result;
    }

    @Transactional
    public Map<String, Object> addItemsToPendingInvoice(
            String username, String invoiceCode, CashierAddItemsRequest request) {
        CashierContext cashier = repository.context(username);
        requireActiveShift(cashier);
        if (request == null) {
            throw new IllegalArgumentException("Chưa chọn sản phẩm cần thêm.");
        }
        if (request.paymentId() == null) {
            throw new IllegalArgumentException("Thiếu mã QR đang chờ cập nhật.");
        }

        PendingQrInvoice pendingInvoice = repository.lockPendingQrInvoice(
                invoiceCode, request.paymentId(), cashier, vietQrPaymentService.isDemoMode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy hóa đơn QR đang chờ thanh toán của bạn."));
        PreparedSale sale = prepareSale(cashier.storeId(), request.items(), true);
        Map<Long, BigDecimal> combinedLineTotals = new LinkedHashMap<>();
        repository.invoiceItemAmounts(pendingInvoice.invoiceId())
                .forEach(item -> combinedLineTotals.put(item.productId(), item.amount()));
        sale.lineTotals().forEach((productId, amount) ->
                combinedLineTotals.merge(productId, amount, BigDecimal::add));
        Voucher existingVoucher = pendingInvoice.voucherKhId() == null
                ? null : repository.voucherUsedByInvoice(pendingInvoice.invoiceId());
        if (pendingInvoice.voucherKhId() != null && existingVoucher == null) {
            throw new IllegalArgumentException("Không thể tải voucher đã áp dụng cho hóa đơn này.");
        }
        DiscountQuote quote = calculateDiscounts(cashier.storeId(), combinedLineTotals,
                pendingInvoice.customerId(), null, true, existingVoucher);
        BigDecimal newTotal = quote.total();
        String oldQrReference = (vietQrPaymentService.isDemoMode() ? "DEMO:REPLACED:" : "QR:REPLACED:")
                + invoiceCode;
        if (!repository.markPendingQrPaymentFailed(
                pendingInvoice, vietQrPaymentService.isDemoMode(), oldQrReference)) {
            throw new IllegalArgumentException("Mã QR cũ đã được xử lý. Hãy tải lại hóa đơn.");
        }
        if (!repository.updatePendingInvoiceAmounts(pendingInvoice, cashier, quote.subtotal(),
                quote.discountTotal(), quote.total())) {
            throw new IllegalArgumentException("Hóa đơn không còn chờ thanh toán; không thể thêm sản phẩm.");
        }
        addPreparedItems(pendingInvoice.invoiceId(), cashier.storeId(), invoiceCode, sale);
        applyInvoiceLineDiscounts(pendingInvoice.invoiceId(), quote.productDiscounts());
        repository.replacePromotionApplications(pendingInvoice.invoiceId(), quote.applications());
        if (existingVoucher != null) {
            repository.updateVoucherUsage(pendingInvoice.invoiceId(), quote.voucherDiscount(), quote.total());
        }
        String newQrReference = vietQrPaymentService.isDemoMode() ? "DEMO:PENDING:" + invoiceCode : null;
        long paymentId = repository.recordPayment(pendingInvoice.invoiceId(), cashier, newTotal,
                "QR_NGAN_HANG", newQrReference);

        VietQrPaymentService.PaymentQr paymentQr =
                vietQrPaymentService.createPayment(invoiceCode, newTotal);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("invoiceId", pendingInvoice.invoiceId());
        result.put("invoiceCode", invoiceCode);
        result.put("paymentId", paymentId);
        result.putAll(discountResponse(quote));
        result.put("change", BigDecimal.ZERO);
        result.put("status", "CHO_THANH_TOAN");
        result.put("qrCodeUrl", paymentQr.imageUrl());
        result.put("bankId", paymentQr.bankId());
        result.put("accountNumber", paymentQr.accountNumber());
        result.put("accountName", paymentQr.accountName());
        result.put("demoMode", paymentQr.demoMode());
        return result;
    }

    @Transactional
    public Map<String, Object> switchPendingQrToCash(
            String username, String invoiceCode, Long paymentId, BigDecimal amountReceived) {
        CashierContext cashier = repository.context(username);
        requireActiveShift(cashier);
        if (paymentId == null) {
            throw new IllegalArgumentException("Thiếu mã QR đang chờ chuyển sang tiền mặt.");
        }
        PendingQrInvoice pendingInvoice = repository.lockPendingQrInvoice(
                invoiceCode, paymentId, cashier, vietQrPaymentService.isDemoMode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy hóa đơn QR đang chờ thanh toán của bạn."));
        if (amountReceived == null || amountReceived.compareTo(pendingInvoice.total()) < 0) {
            throw new IllegalArgumentException("Tiền mặt khách đưa chưa đủ thanh toán hóa đơn.");
        }

        String failureReference = (vietQrPaymentService.isDemoMode() ? "DEMO:FAILED:CASH:" : "QR:FAILED:CASH:")
                + invoiceCode;
        if (!repository.markPendingQrPaymentFailed(
                pendingInvoice, vietQrPaymentService.isDemoMode(), failureReference)) {
            throw new IllegalArgumentException("Giao dịch QR đã được xử lý. Hãy tải lại hóa đơn.");
        }
        repository.recordPayment(pendingInvoice.invoiceId(), cashier, pendingInvoice.total(),
                "TIEN_MAT", null);
        String receiptDescription = vietQrPaymentService.isDemoMode()
                ? "Mô phỏng tiền mặt sau khi QR thất bại"
                : "Thanh toán tiền mặt sau khi QR thất bại";
        repository.recordCashReceipt(pendingInvoice.invoiceId(), cashier,
                pendingInvoice.total(), invoiceCode, receiptDescription);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("invoiceCode", invoiceCode);
        result.put("total", pendingInvoice.total());
        result.put("change", amountReceived.subtract(pendingInvoice.total()).setScale(2, RoundingMode.HALF_UP));
        result.put("status", "DA_THANH_TOAN");
        result.put("message", vietQrPaymentService.isDemoMode()
                ? "Đã mô phỏng thanh toán tiền mặt; không có tiền thật được giao dịch."
                : "Đã ghi nhận thanh toán tiền mặt; QR cũ đã được đánh dấu thất bại.");
        return result;
    }

    @Transactional
    public void confirmBankTransfer(String username, String invoiceCode,
                                    BankTransferConfirmationRequest request) {
        CashierContext cashier = repository.context(username);
        if (request == null || request.paymentId() == null) {
            throw new IllegalArgumentException("Thiếu mã giao dịch QR cần xác nhận.");
        }
        String bankReference = request.bankReference() == null ? null : request.bankReference().trim();
        if (vietQrPaymentService.isDemoMode()) {
            bankReference = "DEMO:" + invoiceCode;
        } else {
            if (bankReference != null && bankReference.isBlank()) {
                bankReference = null;
            }
            if (bankReference != null && bankReference.length() > 100) {
                throw new IllegalArgumentException("Mã giao dịch ngân hàng không được vượt quá 100 ký tự.");
            }
        }
        boolean confirmed = repository.confirmBankTransfer(
                invoiceCode, request.paymentId(), cashier,
                bankReference, vietQrPaymentService.isDemoMode());
        if (!confirmed) {
            throw new IllegalArgumentException(
                    "Không tìm thấy giao dịch QR đang chờ xác nhận của hóa đơn này.");
        }
    }

    private PreparedSale prepareSale(
            Long storeId, List<CashierCheckoutRequest.Line> items, boolean lockInventory) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn chưa có sản phẩm.");
        }
        Map<Long, BigDecimal> quantities = new LinkedHashMap<>();
        for (CashierCheckoutRequest.Line line : items) {
            if (line.productId() == null || line.quantity() == null
                    || line.quantity().signum() <= 0 || line.quantity().scale() > 3) {
                throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0 và tối đa 3 chữ số thập phân.");
            }
            quantities.merge(line.productId(), line.quantity(), BigDecimal::add);
        }

        Map<Long, Product> products = new LinkedHashMap<>();
        Map<Long, BigDecimal> lineTotals = new LinkedHashMap<>();
        Map<Long, List<StockRow>> stockByProduct = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : quantities.entrySet()) {
            Product product = repository.productForSale(storeId, entry.getKey());
            List<StockRow> stockRows = lockInventory
                    ? repository.lockStock(storeId, product.id()) : List.of();
            BigDecimal available = lockInventory
                    ? stockRows.stream().map(StockRow::quantity).reduce(BigDecimal.ZERO, BigDecimal::add)
                    : product.stock();
            if (available == null) available = BigDecimal.ZERO;
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Kho đã hết hàng: \"" + product.name() + "\" (Tồn: 0 " + product.unit() + ").");
            }
            if (available.compareTo(entry.getValue()) < 0) {
                throw new IllegalArgumentException("Tồn kho \"" + product.name() + "\" không đủ. Hiện còn "
                        + available.stripTrailingZeros().toPlainString() + " " + product.unit() + ".");
            }
            products.put(product.id(), product);
            stockByProduct.put(product.id(), stockRows);
            BigDecimal amount = product.price().multiply(entry.getValue()).setScale(2, RoundingMode.HALF_UP);
            lineTotals.put(product.id(), amount);
            total = total.add(amount);
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        if (total.signum() <= 0) {
            throw new IllegalArgumentException("Tổng hóa đơn phải lớn hơn 0.");
        }
        return new PreparedSale(quantities, products, lineTotals, stockByProduct, total);
    }

    private DiscountQuote calculateDiscounts(
            Long storeId, Map<Long, BigDecimal> lineTotals, Long customerId, Long voucherKhId,
            boolean lockRows, Voucher existingVoucher) {
        BigDecimal subtotal = lineTotals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        Map<Long, List<Promotion>> promotionsById = repository
                .activePromotions(storeId, List.copyOf(lineTotals.keySet()), lockRows)
                .stream()
                .collect(Collectors.groupingBy(Promotion::id, LinkedHashMap::new, Collectors.toList()));

        Map<Long, BigDecimal> candidateRates = new LinkedHashMap<>();
        Map<Long, Promotion> selectedPromotionByProduct = new LinkedHashMap<>();
        Map<Long, BigDecimal> maxDiscountByPromotion = new LinkedHashMap<>();
        Map<Long, Promotion> promotionById = new LinkedHashMap<>();

        for (List<Promotion> group : promotionsById.values()) {
            Promotion promotion = group.getFirst();
            promotionById.put(promotion.id(), promotion);
            BigDecimal minimumOrder = zeroIfNull(promotion.minOrder());
            if (subtotal.compareTo(minimumOrder) < 0) continue;

            List<Long> eligibleProducts = group.stream().map(Promotion::productId).distinct()
                    .filter(lineTotals::containsKey).toList();
            BigDecimal eligibleSubtotal = eligibleProducts.stream().map(lineTotals::get)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (eligibleSubtotal.signum() <= 0) continue;

            BigDecimal candidateDiscount = calculateRawDiscount(
                    promotion.discountType(), promotion.discountValue(), eligibleSubtotal, promotion.maxDiscount());
            if (promotion.budgetRemaining() != null) {
                candidateDiscount = candidateDiscount.min(promotion.budgetRemaining());
            }
            candidateDiscount = candidateDiscount.min(eligibleSubtotal).setScale(2, RoundingMode.HALF_UP);
            if (candidateDiscount.signum() <= 0) continue;

            BigDecimal rate = candidateDiscount.divide(eligibleSubtotal, 12, RoundingMode.HALF_UP);
            maxDiscountByPromotion.put(promotion.id(), candidateDiscount);
            for (Long productId : eligibleProducts) {
                BigDecimal currentRate = candidateRates.get(productId);
                if (currentRate == null || rate.compareTo(currentRate) > 0) {
                    candidateRates.put(productId, rate);
                    selectedPromotionByProduct.put(productId, promotion);
                }
            }
        }

        Map<Long, BigDecimal> productDiscounts = new LinkedHashMap<>();
        for (var entry : selectedPromotionByProduct.entrySet()) {
            BigDecimal lineAmount = lineTotals.get(entry.getKey());
            BigDecimal discount = lineAmount.multiply(candidateRates.get(entry.getKey()))
                    .setScale(2, RoundingMode.HALF_UP).min(lineAmount);
            productDiscounts.put(entry.getKey(), discount);
        }
        capPromotionAmounts(productDiscounts, selectedPromotionByProduct, maxDiscountByPromotion);

        BigDecimal minimumPayable = subtotal.min(BigDecimal.ONE).setScale(2, RoundingMode.HALF_UP);
        trimDiscounts(productDiscounts, subtotal.subtract(minimumPayable));
        Map<Long, BigDecimal> appliedByPromotion = new LinkedHashMap<>();
        productDiscounts.forEach((productId, amount) -> {
            Promotion promotion = selectedPromotionByProduct.get(productId);
            if (promotion != null && amount.signum() > 0) {
                appliedByPromotion.merge(promotion.id(), amount, BigDecimal::add);
            }
        });

        List<PromotionApplication> applications = new ArrayList<>();
        List<Map<String, Object>> promotionDetails = new ArrayList<>();
        appliedByPromotion.forEach((promotionId, amount) -> {
            Promotion promotion = promotionById.get(promotionId);
            applications.add(new PromotionApplication(promotionId, amount));
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("code", promotion.code());
            detail.put("name", promotion.name());
            detail.put("amount", amount);
            promotionDetails.add(detail);
        });
        BigDecimal promotionDiscount = appliedByPromotion.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal afterPromotions = subtotal.subtract(promotionDiscount).setScale(2, RoundingMode.HALF_UP);

        Voucher voucher = existingVoucher;
        if (voucherKhId != null) {
            if (customerId == null) {
                throw new IllegalArgumentException("Hãy chọn khách hàng trước khi áp dụng voucher.");
            }
            voucher = repository.usableVoucher(voucherKhId, customerId, lockRows);
            if (voucher == null) {
                throw new IllegalArgumentException("Voucher không thuộc khách hàng, đã dùng hoặc hết hạn.");
            }
        }

        BigDecimal voucherDiscount = BigDecimal.ZERO;
        if (voucher != null) {
            if (afterPromotions.compareTo(zeroIfNull(voucher.minOrder())) < 0) {
                throw new IllegalArgumentException(
                        "Tổng tiền sau khuyến mãi chưa đạt mức tối thiểu của voucher.");
            }
            voucherDiscount = calculateRawDiscount(voucher.discountType(), voucher.discountValue(),
                    afterPromotions, voucher.maxDiscount());
            voucherDiscount = voucherDiscount.min(afterPromotions.subtract(minimumPayable))
                    .max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal discountTotal = promotionDiscount.add(voucherDiscount).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.subtract(discountTotal).setScale(2, RoundingMode.HALF_UP);
        return new DiscountQuote(subtotal, promotionDiscount, voucherDiscount, discountTotal, total,
                voucher == null ? null : voucher.id(), voucher == null ? null : voucher.name(),
                productDiscounts, applications, promotionDetails);
    }

    private BigDecimal calculateRawDiscount(
            String discountType, BigDecimal discountValue, BigDecimal base, BigDecimal maxDiscount) {
        BigDecimal discount = "PHAN_TRAM".equals(discountType)
                ? base.multiply(discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : discountValue;
        if (maxDiscount != null) discount = discount.min(maxDiscount);
        return discount.max(BigDecimal.ZERO).min(base).setScale(2, RoundingMode.HALF_UP);
    }

    private void capPromotionAmounts(
            Map<Long, BigDecimal> productDiscounts,
            Map<Long, Promotion> selectedPromotionByProduct,
            Map<Long, BigDecimal> maxDiscountByPromotion) {
        Map<Long, BigDecimal> totals = new LinkedHashMap<>();
        productDiscounts.forEach((productId, amount) -> totals.merge(
                selectedPromotionByProduct.get(productId).id(), amount, BigDecimal::add));
        for (var entry : totals.entrySet()) {
            BigDecimal excess = entry.getValue().subtract(maxDiscountByPromotion.get(entry.getKey()));
            if (excess.signum() <= 0) continue;
            List<Long> selectedProducts = new ArrayList<>(productDiscounts.keySet());
            for (int i = selectedProducts.size() - 1; i >= 0 && excess.signum() > 0; i--) {
                Long productId = selectedProducts.get(i);
                if (!entry.getKey().equals(selectedPromotionByProduct.get(productId).id())) continue;
                BigDecimal reduction = productDiscounts.get(productId).min(excess);
                productDiscounts.put(productId, productDiscounts.get(productId).subtract(reduction));
                excess = excess.subtract(reduction);
            }
        }
    }

    private void trimDiscounts(Map<Long, BigDecimal> productDiscounts, BigDecimal maximumTotal) {
        BigDecimal total = productDiscounts.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal excess = total.subtract(maximumTotal.max(BigDecimal.ZERO));
        if (excess.signum() <= 0) return;
        List<Long> productIds = new ArrayList<>(productDiscounts.keySet());
        for (int i = productIds.size() - 1; i >= 0 && excess.signum() > 0; i--) {
            Long productId = productIds.get(i);
            BigDecimal reduction = productDiscounts.get(productId).min(excess);
            productDiscounts.put(productId, productDiscounts.get(productId).subtract(reduction));
            excess = excess.subtract(reduction);
        }
    }

    private Map<String, Object> discountResponse(DiscountQuote quote) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("subtotal", quote.subtotal());
        result.put("promotionDiscount", quote.promotionDiscount());
        result.put("voucherDiscount", quote.voucherDiscount());
        result.put("discountTotal", quote.discountTotal());
        result.put("total", quote.total());
        result.put("voucherName", quote.voucherName());
        result.put("promotions", quote.promotionDetails());
        return result;
    }

    private void applyInvoiceLineDiscounts(long invoiceId, Map<Long, BigDecimal> productDiscounts) {
        Map<Long, List<InvoiceLine>> linesByProduct = repository.invoiceLines(invoiceId).stream()
                .collect(Collectors.groupingBy(InvoiceLine::productId, LinkedHashMap::new, Collectors.toList()));
        List<InvoiceLineDiscount> discounts = new ArrayList<>();
        for (var entry : linesByProduct.entrySet()) {
            BigDecimal discountTotal = productDiscounts.getOrDefault(entry.getKey(), BigDecimal.ZERO);
            BigDecimal lineTotal = entry.getValue().stream().map(InvoiceLine::amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < entry.getValue().size(); i++) {
                InvoiceLine line = entry.getValue().get(i);
                BigDecimal discount = i == entry.getValue().size() - 1
                        ? discountTotal.subtract(allocated)
                        : lineTotal.signum() == 0 ? BigDecimal.ZERO
                        : discountTotal.multiply(line.amount()).divide(lineTotal, 2, RoundingMode.HALF_UP);
                discount = discount.max(BigDecimal.ZERO).min(line.amount());
                discounts.add(new InvoiceLineDiscount(line.lineId(), discount));
                allocated = allocated.add(discount);
            }
        }
        repository.updateInvoiceLineDiscounts(invoiceId, discounts);
    }

    private void validateCustomer(Long customerId) {
        if (customerId != null && !repository.customerExists(customerId)) {
            throw new IllegalArgumentException("Khách hàng không tồn tại hoặc đã ngừng hoạt động.");
        }
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private void addPreparedItems(long invoiceId, Long storeId, String invoiceCode, PreparedSale sale) {
        for (var entry : sale.quantities().entrySet()) {
            Long productId = entry.getKey();
            BigDecimal remaining = entry.getValue();
            Product product = sale.products().get(productId);
            BigDecimal allocated = BigDecimal.ZERO;
            List<StockRow> stockRows = sale.stockByProduct().get(productId);
            for (StockRow stock : stockRows) {
                if (remaining.signum() <= 0) {
                    break;
                }
                BigDecimal take = remaining.min(stock.quantity());
                BigDecimal amount = take.compareTo(remaining) == 0
                        ? sale.lineTotals().get(productId).subtract(allocated)
                        : product.price().multiply(take).setScale(2, RoundingMode.HALF_UP);
                repository.addInvoiceLine(invoiceId, product, stock, take, amount, BigDecimal.ZERO);
                repository.deductStock(storeId, productId, stock, take, invoiceCode);
                allocated = allocated.add(amount);
                remaining = remaining.subtract(take);
            }
        }
    }

    private void requireActiveShift(CashierContext cashier) {
        if (cashier.activeShiftId() == null) {
            throw new IllegalArgumentException(
                    "Bạn chưa bắt đầu ca làm hôm nay. Vui lòng nhờ quản lý phân ca và mở ca trước khi thanh toán.");
        }
    }

    private record PreparedSale(
            Map<Long, BigDecimal> quantities,
            Map<Long, Product> products,
            Map<Long, BigDecimal> lineTotals,
            Map<Long, List<StockRow>> stockByProduct,
            BigDecimal total) {}

    private record DiscountQuote(
            BigDecimal subtotal,
            BigDecimal promotionDiscount,
            BigDecimal voucherDiscount,
            BigDecimal discountTotal,
            BigDecimal total,
            Long voucherId,
            String voucherName,
            Map<Long, BigDecimal> productDiscounts,
            List<PromotionApplication> applications,
            List<Map<String, Object>> promotionDetails) {}
}
