package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainManagementRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ChainManagementService {
    private final ChainManagementRepository repository;
    private final ChainRevenueRepository scopeRepository;

    public ChainManagementService(ChainManagementRepository repository,
                                  ChainRevenueRepository scopeRepository) {
        this.repository = repository;
        this.scopeRepository = scopeRepository;
    }

    private Scope resolveScope(String username) {
        if (username == null || username.isBlank()) {
            throw new AccessDeniedException("Không xác định được tài khoản đăng nhập.");
        }
        List<ChainUserScopeDTO> scopes = scopeRepository.getUserScopes(username);
        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân quyền quản lý chuỗi.");
        }
        boolean all = scopes.stream().anyMatch(s ->
                "CHAIN_MANAGER".equals(s.getMaVaiTroCode())
                && "TOAN_HE_THONG".equals(s.getPhamViLoai()));
        List<Long> areas = scopes.stream()
                .filter(s -> "AREA_MANAGER".equals(s.getMaVaiTroCode())
                        && "KHU_VUC".equals(s.getPhamViLoai()))
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(Objects::nonNull).distinct().toList();
        if (!all && areas.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân công khu vực hợp lệ.");
        }
        return new Scope(all, all ? List.of(-1L) : areas);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> inventory(String username, String keyword, String tinhTrang) {
        Scope scope = resolveScope(username);
        List<String> allowedStatuses = List.of("TON_THAP", "SAP_HET_HAN", "HET_HAN", "BINH_THUONG");
        if (tinhTrang != null && !tinhTrang.isBlank() && !allowedStatuses.contains(tinhTrang)) {
            throw new IllegalArgumentException("Tình trạng tồn kho không hợp lệ.");
        }
        List<Map<String, Object>> rows = repository.getInventory(scope.all, scope.areas, keyword);
        if (tinhTrang == null || tinhTrang.isBlank()) {
            return rows;
        }
        return rows.stream()
                .filter(row -> tinhTrang.equals(String.valueOf(row.get("tinhTrang"))))
                .toList();
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> transfers(String username, LocalDateTime from,
                                               LocalDateTime to, String status, String keyword) {
        if (from == null || to == null || !from.isBefore(to)) {
            throw new IllegalArgumentException("Khoảng thời gian điều chuyển không hợp lệ.");
        }
        List<String> allowedStatuses = List.of("CHO_DUYET", "DA_DUYET", "DANG_VAN_CHUYEN",
                "DA_NHAN", "CHO_XU_LY_CHENH_LECH", "TU_CHOI", "HUY");
        if (status != null && !status.isBlank() && !allowedStatuses.contains(status)) {
            throw new IllegalArgumentException("Trạng thái phiếu điều chuyển không hợp lệ.");
        }
        Scope scope = resolveScope(username);
        return repository.getTransfers(scope.all, scope.areas, from, to,
                status == null ? "" : status, keyword);
    }
    @Transactional(readOnly = true)
    public Map<String, Object> transferDetail(String username, long transferId) {
        if (transferId <= 0) throw new IllegalArgumentException("Mã phiếu điều chuyển không hợp lệ.");
        Scope scope = resolveScope(username);
        Map<String, Object> header = repository.getTransferDetailHeader(transferId, scope.all, scope.areas);
        if (header == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Không tìm thấy phiếu điều chuyển hoặc bạn không có quyền xem phiếu này.");
        }
        header.put("chiTietHang", repository.getTransferDetailItems(transferId));
        return header;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> prices(String u) { Scope s=resolveScope(u); return repository.getPrices(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> promotions(String u) { Scope s=resolveScope(u); return repository.getPromotions(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> purchaseRequests(String u) { Scope s=resolveScope(u); return repository.getPurchaseRequests(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> operations(String u, LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !from.isBefore(to)) throw new IllegalArgumentException("Khoảng thời gian không hợp lệ.");
        Scope s=resolveScope(u); return repository.getOperations(s.all,s.areas,from,to);
    }

    private record Scope(boolean all, List<Long> areas) {}
// Lấy danh sách sản phẩm được phép đề xuất thay đổi giá
@Transactional(readOnly = true)
public List<Map<String, Object>> priceProducts(String username) {
    Scope s = resolveScope(username);
    return repository.getProductsForPrice(s.all(), s.areas());
}

// Tạo đề xuất thay đổi giá
@Transactional
public void createPriceProposal(
        String username,
        long productId,
        BigDecimal newPrice,
        LocalDateTime effectiveAt,
        String reason) {
    
    if (productId <= 0) {
        throw new IllegalArgumentException("Sản phẩm không hợp lệ.");
    }
    if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
    throw new IllegalArgumentException("Giá bán phải lớn hơn 0.");
    }

    if (newPrice.stripTrailingZeros().scale() > 0) {
        throw new IllegalArgumentException("Giá bán phải là số nguyên VNĐ.");
    }

    if (effectiveAt == null || !effectiveAt.isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException("Thời điểm hiệu lực phải ở tương lai.");
    }

    if (reason == null || reason.isBlank() || reason.length() > 500) {
        throw new IllegalArgumentException("Lý do không được để trống và tối đa 500 ký tự.");
    }
    if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Giá mới phải lớn hơn 0.");
    }

    if (effectiveAt == null || !effectiveAt.isAfter(LocalDateTime.now())) {
        throw new IllegalArgumentException("Thời điểm hiệu lực phải ở tương lai.");
    }

    reason = reason == null ? "" : reason.trim();

    if (reason.isEmpty() || reason.length() > 500) {
        throw new IllegalArgumentException("Lý do không được để trống và tối đa 500 ký tự.");
    }

    Scope s = resolveScope(username);

    Map<String, Object> product =
            repository.getProductForPrice(productId, s.all(), s.areas());

    if (product == null) {
        throw new AccessDeniedException("Không tìm thấy sản phẩm hoặc bạn không có quyền quản lý sản phẩm này.");
    }

    BigDecimal oldPrice = toBigDecimal(product.get("giaHienTai"));

    if (newPrice.compareTo(oldPrice) == 0) {
        throw new IllegalArgumentException("Giá mới không được trùng với giá hiện tại.");
    }

    if (repository.hasOpenPriceProposal(productId)) {
        throw new IllegalArgumentException("Sản phẩm đang có đề xuất thay đổi giá chưa hoàn tất.");
    }

    Long accountId = repository.getAccountId(username);

    if (accountId == null) {
        throw new IllegalArgumentException("Không tìm thấy tài khoản người tạo.");
    }

    repository.insertPriceProposal(
            productId,
            oldPrice,
            newPrice,
            effectiveAt,
            reason,
            accountId
    );
}

// Duyệt đề xuất thay đổi giá
@Transactional
public void approvePriceProposal(String username, long proposalId) {
    if (proposalId <= 0) {
        throw new IllegalArgumentException("Đề xuất không hợp lệ.");
    }

    Scope s = resolveScope(username);

    Map<String, Object> proposal =
            repository.getPriceProposalForAction(proposalId, s.all(), s.areas());

    if (proposal == null) {
        throw new AccessDeniedException("Không tìm thấy đề xuất hoặc bạn không có quyền xử lý.");
    }

    if (!"CHO_DUYET".equals(String.valueOf(proposal.get("trangThai")))) {
        throw new IllegalArgumentException("Đề xuất này đã được xử lý.");
    }

    Long approverId = repository.getAccountId(username);

    if (approverId == null) {
        throw new IllegalArgumentException("Không tìm thấy tài khoản người duyệt.");
    }

    Long creatorId = ((Number) proposal.get("nguoiTaoId")).longValue();

    if (creatorId.equals(approverId)) {
        throw new IllegalArgumentException("Bạn không thể tự duyệt đề xuất do mình tạo.");
    }

    long productId = ((Number) proposal.get("maSanPham")).longValue();

    Map<String, Object> product =
            repository.getProductForPrice(productId, s.all(), s.areas());

    if (product == null) {
        throw new AccessDeniedException("Bạn không có quyền quản lý sản phẩm này.");
    }

    BigDecimal currentPrice = toBigDecimal(product.get("giaHienTai"));
    BigDecimal proposedOldPrice = toBigDecimal(proposal.get("giaCu"));

    if (currentPrice.compareTo(proposedOldPrice) != 0) {
        throw new IllegalArgumentException("Giá sản phẩm đã thay đổi. Không thể duyệt đề xuất này.");
    }

    repository.updatePriceProposalStatus(proposalId, approverId, "DA_DUYET");

    // Nếu đề xuất đã đến thời điểm hiệu lực thì cập nhật ngay.
    repository.applyDueApprovedPrices();
}

// Từ chối đề xuất thay đổi giá
@Transactional
public void rejectPriceProposal(String username, long proposalId) {
    if (proposalId <= 0) {
        throw new IllegalArgumentException("Đề xuất không hợp lệ.");
    }

    Scope s = resolveScope(username);

    Map<String, Object> proposal =
            repository.getPriceProposalForAction(proposalId, s.all(), s.areas());

    if (proposal == null) {
        throw new AccessDeniedException("Không tìm thấy đề xuất hoặc bạn không có quyền xử lý.");
    }

    if (!"CHO_DUYET".equals(String.valueOf(proposal.get("trangThai")))) {
        throw new IllegalArgumentException("Đề xuất này đã được xử lý.");
    }

    Long approverId = repository.getAccountId(username);

    if (approverId == null) {
        throw new IllegalArgumentException("Không tìm thấy tài khoản người xử lý.");
    }

    repository.updatePriceProposalStatus(proposalId, approverId, "TU_CHOI");
}

// Tự động cập nhật giá đã được duyệt khi đến ngày hiệu lực
@Scheduled(fixedDelay = 60000)
@Transactional
public void applyDuePrices() {
    repository.applyDueApprovedPrices();
}

private BigDecimal toBigDecimal(Object value) {
    if (value == null) {
        throw new IllegalArgumentException("Không đọc được giá sản phẩm.");
    }

    if (value instanceof BigDecimal) {
        return (BigDecimal) value;
    }

    return new BigDecimal(value.toString());
}
}
