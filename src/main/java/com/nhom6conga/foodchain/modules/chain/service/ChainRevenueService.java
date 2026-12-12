
package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ChainRevenueService {

    private final ChainRevenueRepository repository;

    public ChainRevenueService(ChainRevenueRepository repository) {
        this.repository = repository;
    }

    // Lấy doanh thu theo vai trò và phạm vi tài khoản
    public List<Map<String, Object>> getRevenue(
            String username,
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        if (fromDate == null || toDate == null
                || !fromDate.isBefore(toDate)) {
            throw new IllegalArgumentException(
                "Khoảng thời gian không hợp lệ."
            );
        }

        // Lấy vai trò và phạm vi của tài khoản
        List<ChainUserScopeDTO> scopes =
                repository.getUserScopes(username);

        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException(
                "Tài khoản không có quyền xem doanh thu."
            );
        }

        // Quản lý chuỗi: xem toàn hệ thống
        boolean isChainManager = scopes.stream().anyMatch(scope ->
            "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
            && "TOAN_HE_THONG".equals(scope.getPhamViLoai())
        );

        if (isChainManager) {
            return repository.getRevenueAllAreas(
                fromDate, toDate
            );
        }

        // Quản lý khu vực: chỉ xem khu vực được phân công
        List<Long> areaIds = scopes.stream()
            .filter(scope ->
                "AREA_MANAGER".equals(scope.getMaVaiTroCode())
                && "KHU_VUC".equals(scope.getPhamViLoai())
            )
            .map(ChainUserScopeDTO::getMaPhamVi)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (areaIds.isEmpty()) {
            throw new AccessDeniedException(
                "Tài khoản chưa được phân công khu vực hợp lệ."
            );
        }

        return repository.getRevenueByAreas(
            fromDate,
            toDate,
            areaIds
        );
    }
}
