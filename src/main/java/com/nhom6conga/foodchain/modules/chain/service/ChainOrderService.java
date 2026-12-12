
package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainOrderRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class ChainOrderService {

    private final ChainOrderRepository orderRepository;
    private final ChainRevenueRepository revenueRepository;

    public ChainOrderService(
            ChainOrderRepository orderRepository,
            ChainRevenueRepository revenueRepository) {

        this.orderRepository = orderRepository;
        this.revenueRepository = revenueRepository;
    }

    @Transactional(readOnly = true)
    public List<ChainOrderDTO> getOrders(
            String username,
            LocalDate tuNgay,
            LocalDate denNgay,
            String trangThai) {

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

        // Chỉ chấp nhận trạng thái hóa đơn có trong schema.sql.
        List<String> trangThaiHopLe = List.of(
                "CHO_THANH_TOAN",
                "DA_THANH_TOAN",
                "DA_HUY",
                "HOAN_MOT_PHAN",
                "DA_HOAN"
        );

        if (trangThai != null
                && !trangThai.isBlank()
                && !trangThaiHopLe.contains(trangThai)) {

            throw new IllegalArgumentException(
                    "Trạng thái hóa đơn không hợp lệ."
            );
        }

        if (trangThai != null && trangThai.isBlank()) {
            trangThai = null;
        }

        // Lấy phạm vi quản lý của tài khoản đăng nhập.
        List<ChainUserScopeDTO> scopes =
                revenueRepository.getUserScopes(username);

        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền quản lý chuỗi."
            );
        }

        boolean xemToanChuoi = scopes.stream().anyMatch(scope ->
                "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                && "TOAN_HE_THONG".equals(scope.getPhamViLoai())
        );

        List<Long> maKhuVucList = scopes.stream()
                .filter(scope ->
                        "AREA_MANAGER".equals(scope.getMaVaiTroCode())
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

        // Tránh danh sách IN rỗng khi quản lý chuỗi xem toàn hệ thống.
        if (xemToanChuoi) {
            maKhuVucList = List.of(-1L);
        }

        return orderRepository.getOrders(
                tuNgay.atStartOfDay(),
                denNgay.plusDays(1).atStartOfDay(),
                trangThai,
                xemToanChuoi,
                maKhuVucList
        );
    }
}
