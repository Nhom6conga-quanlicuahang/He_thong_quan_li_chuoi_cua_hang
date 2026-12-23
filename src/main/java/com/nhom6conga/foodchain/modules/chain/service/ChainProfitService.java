
package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainProfitDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainProfitRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class ChainProfitService {

    private final ChainProfitRepository profitRepository;
    private final ChainRevenueRepository revenueRepository;

    public ChainProfitService(
            ChainProfitRepository profitRepository,
            ChainRevenueRepository revenueRepository) {

        this.profitRepository = profitRepository;
        this.revenueRepository = revenueRepository;
    }

    @Transactional(readOnly = true)
    public List<ChainProfitDTO> getProfitByStore(
            String username,
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (username == null || username.isBlank()) {
            throw new AccessDeniedException(
                    "Không xác định được tài khoản đăng nhập."
            );
        }

        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu và ngày kết thúc không được để trống."
            );
        }

        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc."
            );
        }

        // Lấy phạm vi được gán cho tài khoản đang đăng nhập.
        List<ChainUserScopeDTO> scopes =
                revenueRepository.getUserScopes(username);

        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền quản lý chuỗi."
            );
        }

        // Quản lý chuỗi được xem phạm vi chuỗi/khu vực được phân công.
        boolean xemToanChuoi = scopes.stream().anyMatch(scope ->
                ("CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && ("TOAN_CHUOI".equals(scope.getPhamViLoai()) || "TOAN_HE_THONG".equals(scope.getPhamViLoai())))
        );

        // Phạm vi theo khu vực được phân công (nếu có).
        List<Long> maKhuVucList = scopes.stream()
                .filter(scope ->
                        "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && "KHU_VUC".equals(scope.getPhamViLoai())
                )
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!xemToanChuoi && maKhuVucList.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân công khu vực hợp lệ."
            );
        }

        // Khi xem toàn chuỗi, truyền danh sách giả không khớp ID
        // để tránh danh sách IN bị rỗng.
        if (xemToanChuoi) {
            maKhuVucList = List.of(-1L);
        }

        return profitRepository.getProfitByStore(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay(),
                xemToanChuoi,
                maKhuVucList
        );
    }
}
