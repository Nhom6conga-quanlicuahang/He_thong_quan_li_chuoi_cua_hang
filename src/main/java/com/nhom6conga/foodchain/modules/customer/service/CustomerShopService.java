package com.nhom6conga.foodchain.modules.customer.service;

import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository;
import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository.CategorySummary;
import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository.OrderContext;
import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository.ProductCard;
import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository.StockRow;
import com.nhom6conga.foodchain.modules.customer.repository.CustomerShopRepository.StoreOption;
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

@Service
public class CustomerShopService {

    private final CustomerShopRepository shopRepository;

    public CustomerShopService(CustomerShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    public record CartViewItem(Long productId, String code, String name, String unit,
                               BigDecimal price, BigDecimal quantity, BigDecimal availableStock,
                               BigDecimal lineTotal, boolean outOfStock, boolean exceedsStock) {}

    public record CartSummary(List<CartViewItem> items, BigDecimal subtotal, int totalItemCount, boolean hasStockIssue) {}

    @Transactional(readOnly = true)
    public List<StoreOption> activeStores() {
        return shopRepository.activeStores();
    }

    @Transactional(readOnly = true)
    public Long resolveStoreId(Long requestedStoreId) {
        List<StoreOption> stores = shopRepository.activeStores();
        if (requestedStoreId != null && stores.stream().anyMatch(s -> s.id().equals(requestedStoreId))) {
            return requestedStoreId;
        }
        return stores.isEmpty() ? null : stores.getFirst().id();
    }

    @Transactional(readOnly = true)
    public List<CategorySummary> activeCategories() {
        return shopRepository.activeCategories();
    }

    @Transactional(readOnly = true)
    public List<ProductCard> catalog(Long storeId, Long categoryId, String keyword, String sort) {
        return shopRepository.catalog(storeId, categoryId, keyword, sort);
    }

    @Transactional(readOnly = true)
    public ProductCard productDetail(Long productId, Long storeId) {
        return shopRepository.productDetail(productId, storeId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> storeStockBreakdown(Long productId) {
        return shopRepository.storeStockBreakdown(productId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> productReviews(Long productId) {
        return shopRepository.productReviews(productId);
    }

    @Transactional(readOnly = true)
    public ProductCard validateCartAddition(Long storeId, Long productId, BigDecimal requestedQty) {
        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException("Hiện chưa có cửa hàng hoạt động để đặt hàng.");
        }
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Sản phẩm không hợp lệ.");
        }
        if (requestedQty == null || requestedQty.signum() <= 0 || requestedQty.scale() > 3) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        }
        ProductCard product = shopRepository.productDetail(productId, storeId);
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm không tồn tại hoặc đã ngừng kinh doanh.");
        }
        BigDecimal stock = product.stock() == null ? BigDecimal.ZERO : product.stock();
        if (stock.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Sản phẩm \"" + product.name() + "\" hiện đã hết hàng tại cửa hàng này.");
        }
        if (requestedQty.compareTo(stock) > 0) {
            throw new IllegalArgumentException("Kho chỉ còn " + stock.stripTrailingZeros().toPlainString()
                    + " " + product.unit() + " cho \"" + product.name() + "\".");
        }
        return product;
    }

    @Transactional(readOnly = true)
    public CartSummary buildCartSummary(Long storeId, Map<Long, BigDecimal> cart) {
        if (cart == null || cart.isEmpty()) {
            return new CartSummary(List.of(), BigDecimal.ZERO, 0, false);
        }
        List<CartViewItem> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        boolean hasIssue = false;

        for (var entry : cart.entrySet()) {
            Long productId = entry.getKey();
            BigDecimal qty = entry.getValue();
            if (qty == null || qty.signum() <= 0) continue;

            ProductCard product = shopRepository.productDetail(productId, storeId);
            if (product == null) continue;

            BigDecimal stock = product.stock() == null ? BigDecimal.ZERO : product.stock();
            boolean outOfStock = stock.compareTo(BigDecimal.ZERO) <= 0;
            boolean exceedsStock = !outOfStock && qty.compareTo(stock) > 0;
            if (outOfStock || exceedsStock) {
                hasIssue = true;
            }
            BigDecimal lineTotal = product.price().multiply(qty).setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(lineTotal);
            items.add(new CartViewItem(product.id(), product.code(), product.name(), product.unit(),
                    product.price(), qty, stock, lineTotal, outOfStock, exceedsStock));
        }

        return new CartSummary(items, subtotal.setScale(2, RoundingMode.HALF_UP), items.size(), hasIssue);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> usableVouchers(Long customerId) {
        return shopRepository.usableVouchers(customerId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> customerOrders(Long customerId) {
        return shopRepository.customerOrders(customerId);
    }

    @Transactional
    public String placeOrder(Long customerId, Long storeId, Map<Long, BigDecimal> cart,
                             Long voucherKhId, String paymentMethod, String shippingAddress, String note) {
        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn cửa hàng giao hàng hợp lệ.");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng của bạn đang trống.");
        }
        if (!"TIEN_MAT".equals(paymentMethod) && !"QR_NGAN_HANG".equals(paymentMethod)) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
        }

        Map<Long, ProductCard> products = new LinkedHashMap<>();
        Map<Long, List<StockRow>> stocks = new LinkedHashMap<>();
        Map<Long, BigDecimal> lineTotals = new LinkedHashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (var entry : cart.entrySet()) {
            Long productId = entry.getKey();
            BigDecimal qty = entry.getValue();
            if (qty == null || qty.signum() <= 0 || qty.scale() > 3) {
                throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0.");
            }
            ProductCard product = shopRepository.productDetail(productId, storeId);
            if (product == null) {
                throw new IllegalArgumentException("Một sản phẩm trong giỏ hàng đã ngừng kinh doanh.");
            }
            List<StockRow> stockRows = shopRepository.lockStock(storeId, productId);
            BigDecimal available = stockRows.stream().map(StockRow::quantity).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Sản phẩm \"" + product.name() + "\" đã hết hàng.");
            }
            if (available.compareTo(qty) < 0) {
                throw new IllegalArgumentException("Sản phẩm \"" + product.name() + "\" chỉ còn "
                        + available.stripTrailingZeros().toPlainString() + " " + product.unit() + ".");
            }
            products.put(productId, product);
            stocks.put(productId, stockRows);
            BigDecimal amount = product.price().multiply(qty).setScale(2, RoundingMode.HALF_UP);
            lineTotals.put(productId, amount);
            subtotal = subtotal.add(amount);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = BigDecimal.ZERO;
        Long appliedVoucherKhId = null;
        if (voucherKhId != null && customerId != null) {
            Map<String, Object> voucher = shopRepository.findUsableVoucher(voucherKhId, customerId);
            if (voucher == null) {
                throw new IllegalArgumentException("Voucher không hợp lệ hoặc đã hết hạn.");
            }
            BigDecimal minOrder = (BigDecimal) voucher.get("minOrder");
            if (minOrder != null && subtotal.compareTo(minOrder) < 0) {
                throw new IllegalArgumentException("Đơn hàng chưa đạt mức tối thiểu để áp dụng voucher.");
            }
            BigDecimal discountValue = (BigDecimal) voucher.get("discountValue");
            if ("PHAN_TRAM".equals(voucher.get("discountType"))) {
                discount = subtotal.multiply(discountValue)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal maxDiscount = (BigDecimal) voucher.get("maxDiscount");
                if (maxDiscount != null && discount.compareTo(maxDiscount) > 0) {
                    discount = maxDiscount;
                }
            } else {
                discount = discountValue;
            }
            if (discount.compareTo(subtotal) > 0) {
                discount = subtotal;
            }
            appliedVoucherKhId = voucherKhId;
        }

        BigDecimal total = subtotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        if (total.signum() <= 0) {
            total = BigDecimal.valueOf(1);
        }

        OrderContext ctx = shopRepository.resolveOrderContext(storeId);
        String invoiceCode = "ONL-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String fullNote = "Đơn đặt hàng trực tuyến"
                + (shippingAddress != null && !shippingAddress.isBlank() ? " | Giao đến: " + shippingAddress.trim() : "")
                + (note != null && !note.isBlank() ? " | Ghi chú: " + note.trim() : "");
        if (fullNote.length() > 500) {
            fullNote = fullNote.substring(0, 500);
        }

        String invoiceStatus = "CHO_THANH_TOAN";
        long invoiceId = shopRepository.createOrder(
                storeId, ctx, customerId, invoiceCode, subtotal, discount, total, invoiceStatus, fullNote);

        for (var entry : cart.entrySet()) {
            Long productId = entry.getKey();
            BigDecimal remaining = entry.getValue();
            ProductCard product = products.get(productId);
            List<StockRow> stockRows = stocks.get(productId);
            BigDecimal allocated = BigDecimal.ZERO;
            for (StockRow stock : stockRows) {
                if (remaining.signum() <= 0) break;
                BigDecimal take = remaining.min(stock.quantity());
                BigDecimal amount = take.compareTo(remaining) == 0
                        ? lineTotals.get(productId).subtract(allocated)
                        : product.price().multiply(take).setScale(2, RoundingMode.HALF_UP);
                shopRepository.addOrderLine(invoiceId, product, stock, take, amount);
                shopRepository.deductStock(storeId, productId, stock, take, invoiceCode);
                allocated = allocated.add(amount);
                remaining = remaining.subtract(take);
            }
        }

        shopRepository.recordPayment(invoiceId, total, paymentMethod, "CHO_THANH_TOAN");
        if (appliedVoucherKhId != null) {
            shopRepository.consumeVoucher(appliedVoucherKhId, invoiceId);
        }
        return invoiceCode;
    }
}
