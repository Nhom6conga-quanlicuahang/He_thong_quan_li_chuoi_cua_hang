package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainPurchaseRequestRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ChainPurchaseRequestService {

    private static final List<String> ALLOWED_STATUSES = List.of(
            "CHO_DUYET", "DA_DUYET", "TU_CHOI", "DA_TAO_DON", "HUY"
    );

    private final ChainPurchaseRequestRepository repository;
    private final ChainRevenueRepository scopeRepository;

    public ChainPurchaseRequestService(ChainPurchaseRequestRepository repository,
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
                ("CHAIN_MANAGER".equals(s.getMaVaiTroCode())
                        && ("TOAN_CHUOI".equals(s.getPhamViLoai()) || "TOAN_HE_THONG".equals(s.getPhamViLoai())))
                || "DIRECTOR".equals(s.getMaVaiTroCode()));
        List<Long> areas = scopes.stream()
                .filter(s -> "CHAIN_MANAGER".equals(s.getMaVaiTroCode())
                        && "KHU_VUC".equals(s.getPhamViLoai()))
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(Objects::nonNull).distinct().toList();
        if (!all && areas.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân công khu vực hợp lệ.");
        }
        Long accountId = scopes.stream().map(ChainUserScopeDTO::getMaTaiKhoan)
                .filter(Objects::nonNull).findFirst()
                .orElseThrow(() -> new AccessDeniedException("Không xác định được mã tài khoản."));
        return new Scope(all, all ? List.of(-1L) : areas, accountId);
    }

    private record Scope(boolean all, List<Long> areas, Long accountId) {}

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findRequests(String username, String keyword,
            String status, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc.");
        }
        if (status != null && !status.isBlank() && !ALLOWED_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trạng thái đề nghị nhập hàng không hợp lệ.");
        }
        Scope scope = resolveScope(username);
        return repository.findAll(scope.all(), scope.areas(), keyword,
                status == null ? "" : status.trim(),
                from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> findRequestDetail(String username, long requestId) {
        if (requestId <= 0) throw new IllegalArgumentException("Mã đề nghị nhập hàng không hợp lệ.");
        Scope scope = resolveScope(username);
        Map<String, Object> header = repository.findDetailHeader(requestId, scope.all(), scope.areas());
        if (header == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Không tìm thấy đề nghị hoặc bạn không có quyền xem đề nghị này.");
        }
        header.put("chiTietHang", repository.findDetailItems(requestId));
        return header;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findWarehouses(String username) {
        Scope scope = resolveScope(username);
        return repository.findAvailableWarehouses(scope.all(), scope.areas());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> findProducts(String username) {
        resolveScope(username);
        return repository.findAvailableProducts();
    }

    @Transactional
    public String createRequest(String username, Long warehouseId,
            List<Long> productIds, List<BigDecimal> quantities,
            List<String> notes, String reason) {

        Scope scope = resolveScope(username);
        if (warehouseId == null || warehouseId <= 0
                || !repository.warehouseBelongsToScope(warehouseId, scope.all(), scope.areas())) {
            throw new IllegalArgumentException("Vui lòng chọn kho đang hoạt động thuộc phạm vi quản lý của bạn.");
        }
        if (productIds == null || quantities == null || productIds.isEmpty()
                || productIds.size() != quantities.size()) {
            throw new IllegalArgumentException("Phiếu phải có ít nhất một sản phẩm hợp lệ.");
        }
        if (productIds.size() > 100) {
            throw new IllegalArgumentException("Mỗi phiếu chỉ được đề nghị tối đa 100 dòng sản phẩm.");
        }
        Set<Long> uniqueIds = new HashSet<>(productIds);
        if (uniqueIds.contains(null) || uniqueIds.size() != productIds.size()
                || uniqueIds.stream().anyMatch(id -> id <= 0)) {
            throw new IllegalArgumentException("Sản phẩm bị trùng hoặc không hợp lệ. Mỗi sản phẩm chỉ được chọn một lần.");
        }
        for (BigDecimal quantity : quantities) {
            if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0
                    || quantity.scale() > 3 || quantity.precision() > 18) {
                throw new IllegalArgumentException("Số lượng mỗi sản phẩm phải lớn hơn 0 và tối đa 3 chữ số thập phân.");
            }
        }
        List<Long> activeIds = repository.findActiveProductIds(productIds);
        if (activeIds.size() != productIds.size()) {
            throw new IllegalArgumentException("Có sản phẩm không tồn tại hoặc đã ngừng kinh doanh. Vui lòng tải lại danh sách.");
        }
        String cleanReason = reason == null ? "" : reason.trim();
        if (cleanReason.isBlank()) throw new IllegalArgumentException("Vui lòng nhập lý do đề nghị nhập hàng.");
        if (cleanReason.length() > 500) throw new IllegalArgumentException("Lý do không được vượt quá 500 ký tự.");

        List<String> cleanNotes = notes == null ? List.of() : notes.stream()
                .map(note -> note == null ? "" : note.trim())
                .toList();
        if (cleanNotes.stream().anyMatch(note -> note.length() > 255)) {
            throw new IllegalArgumentException("Ghi chú từng sản phẩm không được vượt quá 255 ký tự.");
        }

        String code = "DN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        long requestId = repository.insertRequest(warehouseId, scope.accountId(), code, cleanReason);
        repository.insertRequestItems(requestId, productIds, quantities, cleanNotes);
        return code;
    }
}
