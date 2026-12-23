package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainInventoryRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ChainInventoryService {

    private final ChainInventoryRepository repository;
    private final ChainRevenueRepository scopeRepository;

    public ChainInventoryService(
            ChainInventoryRepository repository,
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
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!all && areas.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân công khu vực hợp lệ.");
        }
        return new Scope(all, all ? List.of(-1L) : areas);
    }

    private record Scope(boolean all, List<Long> areas) {
    }

    // ==================== QUẢN LÝ TỒN KHO ====================

    @Transactional(readOnly = true)
    public Map<String, List<Map<String, Object>>> inventoryFilterOptions(String username) {
        Scope scope = resolveScope(username);
        return repository.getInventoryFilterOptions(scope.all(), scope.areas());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> inventory(
            String username, String keyword, String status,
            Long areaId, Long storeId, Long warehouseId, Long categoryId,
            Integer expiryDays, String sort) {
        Scope scope = resolveScope(username);
        List<String> allowedStatuses = List.of(
                "TON_THAP", "SAP_HET_HAN", "HET_HAN", "BINH_THUONG");
        if (status != null && !status.isBlank() && !allowedStatuses.contains(status)) {
            throw new IllegalArgumentException("Tình trạng tồn kho không hợp lệ.");
        }
        if (expiryDays == null || !List.of(7, 15, 30, 60, 90).contains(expiryDays)) {
            expiryDays = 30;
        }
        if (sort == null || !List.of("", "TON_TANG", "TON_GIAM", "HAN_TANG").contains(sort)) {
            sort = "";
        }
        return repository.getInventory(scope.all(), scope.areas(), keyword,
                areaId, storeId, warehouseId, categoryId, status, expiryDays, sort);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> inventoryDetail(
            String username, long productId, long warehouseId) {
        Scope scope = resolveScope(username);
        Map<String,Object> detail = repository.getInventoryDetail(
                productId, warehouseId, scope.all(), scope.areas());
        if (detail == null) {
            throw new AccessDeniedException("Không tìm thấy sản phẩm trong kho hoặc bạn không có quyền xem.");
        }
        return detail;
    }

}
