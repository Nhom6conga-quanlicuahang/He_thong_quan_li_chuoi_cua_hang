package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainPriceRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ChainPriceService {

    private static final List<String> VALID_STATUSES = List.of("CHO_DUYET", "DA_DUYET", "TU_CHOI");

    private final ChainPriceRepository priceRepository;
    private final ChainRevenueRepository scopeRepository;

    public ChainPriceService(
            ChainPriceRepository priceRepository,
            ChainRevenueRepository scopeRepository) {
        this.priceRepository = priceRepository;
        this.scopeRepository = scopeRepository;
    }

    /**
     * Quy đổi phân quyền thành phạm vi truy vấn.
     * CHAIN_MANAGER + TOAN_CHUOI: toàn chuỗi.
     * CHAIN_MANAGER + KHU_VUC: các khu vực được giao.
     */
    private PriceScope resolveScope(String username) {
        if (username == null || username.isBlank()) {
            throw new AccessDeniedException("Không xác định được tài khoản đăng nhập.");
        }

        List<ChainUserScopeDTO> scopes = scopeRepository.getUserScopes(username);
        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân quyền quản lý giá bán.");
        }

        boolean fullChain = scopes.stream().anyMatch(scope ->
                ("CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && ("TOAN_CHUOI".equals(scope.getPhamViLoai()) || "TOAN_HE_THONG".equals(scope.getPhamViLoai())))
                );

        List<Long> areaIds = scopes.stream()
                .filter(scope -> "CHAIN_MANAGER".equals(scope.getMaVaiTroCode()))
                .filter(scope -> "KHU_VUC".equals(scope.getPhamViLoai()))
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!fullChain && areaIds.isEmpty()) {
            throw new AccessDeniedException("Tài khoản không có phạm vi chuỗi hoặc khu vực hợp lệ.");
        }

        return new PriceScope(fullChain, fullChain ? List.of(-1L) : areaIds);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> prices(
            String username,
            String keyword,
            String status,
            Long categoryId,
            String creator,
            LocalDateTime from,
            LocalDateTime to) {

        String normalizedStatus = safe(status);
        if (!normalizedStatus.isEmpty() && !VALID_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException("Trạng thái lọc không hợp lệ.");
        }
        if (from != null && to != null && !from.isBefore(to)) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước ngày kết thúc.");
        }

        PriceScope scope = resolveScope(username);
        return priceRepository.findPrices(
                scope.fullChain(), scope.areaIds(), keyword, normalizedStatus,
                categoryId, creator, from, to);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> products(String username) {
        PriceScope scope = resolveScope(username);
        return priceRepository.products(scope.fullChain(), scope.areaIds());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> categories(String username) {
        resolveScope(username);
        return priceRepository.categories();
    }

    /** Tạo đề xuất; chưa cập nhật giá hiện tại ở bước này. */
    @Transactional
    public void create(
            String username,
            long productId,
            BigDecimal newPrice,
            LocalDateTime effectiveAt,
            String reason) {

        if (productId <= 0) {
            throw new IllegalArgumentException("Sản phẩm không hợp lệ.");
        }
        if (newPrice == null
                || newPrice.compareTo(BigDecimal.ZERO) <= 0
                || newPrice.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Giá bán phải là số nguyên VNĐ lớn hơn 0.");
        }
        if (effectiveAt == null || !effectiveAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Thời điểm hiệu lực phải ở tương lai.");
        }

        String normalizedReason = safe(reason);
        if (normalizedReason.isEmpty() || normalizedReason.length() > 500) {
            throw new IllegalArgumentException("Lý do không được để trống và tối đa 500 ký tự.");
        }

        PriceScope scope = resolveScope(username);

        // Khóa dòng sản phẩm trước khi kiểm tra đề xuất để tránh tạo hai đề xuất cùng lúc.
        Map<String, Object> product = priceRepository.lockProduct(
                productId, scope.fullChain(), scope.areaIds());
        if (product == null) {
            throw new AccessDeniedException("Không tìm thấy sản phẩm hoặc sản phẩm ngoài phạm vi quản lý.");
        }

        BigDecimal oldPrice = (BigDecimal) product.get("giaHienTai");
        if (newPrice.compareTo(oldPrice) == 0) {
            throw new IllegalArgumentException("Giá mới không được trùng với giá hiện tại.");
        }
        if (priceRepository.hasOpenProposal(productId)) {
            throw new IllegalArgumentException("Sản phẩm đang có đề xuất giá chưa hoàn tất hoặc giá đã duyệt chưa đến lúc áp dụng.");
        }

        Long creatorId = priceRepository.accountId(username);
        if (creatorId == null) {
            throw new AccessDeniedException("Không tìm thấy tài khoản đang đăng nhập hoặc tài khoản đã ngừng hoạt động.");
        }

        int inserted = priceRepository.insertProposal(
                productId, oldPrice, newPrice, effectiveAt, normalizedReason, creatorId);
        if (inserted != 1) {
            throw new IllegalStateException("Không thể lưu đề xuất thay đổi giá.");
        }
    }

    @Transactional
    public void approve(String username, long proposalId) {
        PriceScope scope = resolveScope(username);
        Map<String, Object> proposal = priceRepository.proposalForAction(
                proposalId, scope.fullChain(), scope.areaIds());

        if (proposal == null) {
            throw new AccessDeniedException("Không tìm thấy đề xuất hoặc đề xuất nằm ngoài phạm vi quản lý.");
        }
        if (!"CHO_DUYET".equals(String.valueOf(proposal.get("trangThai")))) {
            throw new IllegalArgumentException("Đề xuất này đã được xử lý.");
        }

        Long approverId = priceRepository.accountId(username);
        if (approverId == null) {
            throw new AccessDeniedException("Không tìm thấy tài khoản người phê duyệt.");
        }

        long creatorId = ((Number) proposal.get("nguoiTaoId")).longValue();
        if (approverId == creatorId) {
            throw new IllegalArgumentException("Người tạo không được tự phê duyệt đề xuất của mình.");
        }

        long productId = ((Number) proposal.get("maSanPham")).longValue();
        Map<String, Object> product = priceRepository.lockProduct(
                productId, scope.fullChain(), scope.areaIds());
        if (product == null) {
            throw new AccessDeniedException("Sản phẩm không còn thuộc phạm vi quản lý của bạn.");
        }

        BigDecimal currentPrice = (BigDecimal) product.get("giaHienTai");
        BigDecimal oldPrice = (BigDecimal) proposal.get("giaCu");
        if (currentPrice.compareTo(oldPrice) != 0) {
            throw new IllegalArgumentException("Giá hiện tại đã thay đổi. Không thể phê duyệt đề xuất cũ.");
        }

        if (priceRepository.updateStatus(proposalId, approverId, "DA_DUYET") != 1) {
            throw new IllegalArgumentException("Đề xuất vừa được xử lý bởi tài khoản khác. Vui lòng tải lại trang.");
        }

        // Nếu đã đến thời điểm hiệu lực thì cập nhật ngay; nếu chưa thì bộ lập lịch sẽ cập nhật sau.
        priceRepository.applyDueApprovedPrices();
    }

    @Transactional
    public void reject(String username, long proposalId) {
        PriceScope scope = resolveScope(username);
        Map<String, Object> proposal = priceRepository.proposalForAction(
                proposalId, scope.fullChain(), scope.areaIds());

        if (proposal == null) {
            throw new AccessDeniedException("Không tìm thấy đề xuất hoặc đề xuất nằm ngoài phạm vi quản lý.");
        }
        if (!"CHO_DUYET".equals(String.valueOf(proposal.get("trangThai")))) {
            throw new IllegalArgumentException("Đề xuất này đã được xử lý.");
        }

        Long approverId = priceRepository.accountId(username);
        if (approverId == null) {
            throw new AccessDeniedException("Không tìm thấy tài khoản người xử lý.");
        }

        long creatorId = ((Number) proposal.get("nguoiTaoId")).longValue();
        if (approverId == creatorId) {
            throw new IllegalArgumentException("Người tạo không được tự từ chối đề xuất của mình.");
        }

        if (priceRepository.updateStatus(proposalId, approverId, "TU_CHOI") != 1) {
            throw new IllegalArgumentException("Đề xuất vừa được xử lý bởi tài khoản khác. Vui lòng tải lại trang.");
        }
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void applyDuePrices() {
        priceRepository.applyDueApprovedPrices();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private record PriceScope(boolean fullChain, List<Long> areaIds) {
    }
}
