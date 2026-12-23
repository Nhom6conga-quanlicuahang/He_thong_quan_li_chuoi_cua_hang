package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderDetailDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainOrderFilterOptionDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainOrderRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ChainOrderService {

    private final ChainOrderRepository orderRepository;
    private final ChainRevenueRepository revenueRepository;

    public ChainOrderService(ChainOrderRepository orderRepository,
                             ChainRevenueRepository revenueRepository) {
        this.orderRepository = orderRepository;
        this.revenueRepository = revenueRepository;
    }

    @Transactional(readOnly = true)
    public List<ChainOrderDTO> getOrders(String username,
                                        LocalDate tuNgay,
                                        LocalDate denNgay,
                                        String trangThai,
                                        String tuKhoa,
                                        Long khuVuc,
                                        Long cuaHang,
                                        Long nhanVien) {
        validateDates(tuNgay, denNgay);
        validateStatus(trangThai);
        UserScope scope = getUserScope(username);

        return orderRepository.getOrders(
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay(),
                clean(trangThai), clean(tuKhoa), khuVuc, cuaHang, nhanVien,
                scope.xemToanChuoi(), scope.maKhuVucList()
        );
    }

    @Transactional(readOnly = true)
    public Map<String, List<ChainOrderFilterOptionDTO>> getFilterOptions(String username) {
        UserScope scope = getUserScope(username);
        Map<String, List<ChainOrderFilterOptionDTO>> options = new LinkedHashMap<>();
        options.put("khuVucList", orderRepository.findAreaFilterOptions(
                scope.xemToanChuoi(), scope.maKhuVucList()));
        options.put("cuaHangList", orderRepository.findStoreFilterOptions(
                scope.xemToanChuoi(), scope.maKhuVucList()));
        options.put("nhanVienList", orderRepository.findEmployeeFilterOptions(
                scope.xemToanChuoi(), scope.maKhuVucList()));
        return options;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOrderDetail(String username, Long maHoaDon) {
        UserScope scope = getUserScope(username);
        ChainOrderDetailDTO detail = orderRepository.findOrderDetail(
                maHoaDon, scope.xemToanChuoi(), scope.maKhuVucList()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Không tìm thấy hóa đơn hoặc bạn không có quyền xem hóa đơn này."
        ));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("hoaDon", detail);
        result.put("sanPham", orderRepository.findOrderItems(maHoaDon));
        result.put("thanhToan", orderRepository.findOrderPayments(maHoaDon));
        result.put("traHangHoanTien", orderRepository.findOrderRefunds(maHoaDon));
        if (scopesAllowMoney(username)) {
            return result;
        }
        result.put("hoaDon", java.util.Optional.of(detail).map(order -> {
            Map<String, Object> safe = new LinkedHashMap<>();
            safe.put("maHoaDon", order.getMaHoaDon()); safe.put("maHoaDonCode", order.getMaHoaDonCode());
            safe.put("ngayLap", order.getNgayLap()); safe.put("trangThai", order.getTrangThai());
            safe.put("tenKhuVuc", order.getTenKhuVuc()); safe.put("tenCuaHang", order.getTenCuaHang());
            safe.put("diaChiCuaHang", order.getDiaChiCuaHang()); safe.put("tenNhanVien", order.getTenNhanVien());
            safe.put("tenKhachHang", order.getTenKhachHang()); safe.put("soDienThoaiKhachHang", order.getSoDienThoaiKhachHang());
            safe.put("ghiChu", order.getGhiChu());
            return safe;
        }).orElse(Map.of()));
        result.put("sanPham", orderRepository.findOrderItems(maHoaDon).stream().map(item -> Map.of(
                "tenSanPham", item.getTenSanPham(), "donVi", item.getDonVi(), "soLuong", item.getSoLuong()
        )).toList());
        result.remove("thanhToan"); result.remove("traHangHoanTien");
        return result;
    }

    private boolean scopesAllowMoney(String username) {
        return revenueRepository.getUserScopes(username).stream().anyMatch(scope ->
                "DIRECTOR".equals(scope.getMaVaiTroCode()) || "ACCOUNTANT".equals(scope.getMaVaiTroCode()));
    }

    private UserScope getUserScope(String username) {
        if (username == null || username.isBlank()) {
            throw new AccessDeniedException("Không xác định được tài khoản đăng nhập.");
        }

        List<ChainUserScopeDTO> scopes = revenueRepository.getUserScopes(username);
        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException("Tài khoản chưa được phân quyền quản lý chuỗi.");
        }

        boolean xemToanChuoi = scopes.stream().anyMatch(scope ->
                "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && ("TOAN_CHUOI".equals(scope.getPhamViLoai()) || "TOAN_HE_THONG".equals(scope.getPhamViLoai()))
        );

        List<Long> maKhuVucList = scopes.stream()
                .filter(scope -> "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && "KHU_VUC".equals(scope.getPhamViLoai()))
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!xemToanChuoi && maKhuVucList.isEmpty()
                && scopes.stream().noneMatch(scope -> "DIRECTOR".equals(scope.getMaVaiTroCode())
                        || "ACCOUNTANT".equals(scope.getMaVaiTroCode()))) {
            throw new AccessDeniedException("Tài khoản chưa được phân công khu vực hợp lệ.");
        }

        if (!xemToanChuoi && maKhuVucList.isEmpty()) {
            xemToanChuoi = true;
        }

        // Danh sách IN luôn có phần tử; điều kiện xemToanChuoi sẽ bỏ qua phạm vi này.
        if (xemToanChuoi) {
            maKhuVucList = List.of(-1L);
        }
        return new UserScope(xemToanChuoi, maKhuVucList);
    }

    private void validateDates(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không được để trống.");
        }
        if (tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException("Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc.");
        }
    }

    private void validateStatus(String trangThai) {
        List<String> valid = List.of("CHO_THANH_TOAN", "DA_THANH_TOAN", "DA_HUY", "HOAN_MOT_PHAN", "DA_HOAN");
        if (trangThai != null && !trangThai.isBlank() && !valid.contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái hóa đơn không hợp lệ.");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record UserScope(boolean xemToanChuoi, List<Long> maKhuVucList) { }
}
