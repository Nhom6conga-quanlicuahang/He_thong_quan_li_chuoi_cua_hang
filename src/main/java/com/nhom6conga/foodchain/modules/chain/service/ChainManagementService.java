package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainManagementRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
    public List<Map<String, Object>> promotions(String u) { Scope s=resolveScope(u); return repository.getPromotions(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> purchaseRequests(String u) { Scope s=resolveScope(u); return repository.getPurchaseRequests(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> orders(String u) { Scope s=resolveScope(u); return repository.getOrders(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> transfers(String u) { Scope s=resolveScope(u); return repository.getTransfers(s.all,s.areas); }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> operations(String u, LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null || !from.isBefore(to)) throw new IllegalArgumentException("Khoảng thời gian không hợp lệ.");
        Scope s=resolveScope(u); return repository.getOperations(s.all,s.areas,from,to);
    }

    private record Scope(boolean all, List<Long> areas) {}
}
