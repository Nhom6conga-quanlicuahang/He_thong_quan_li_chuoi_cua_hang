
package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.dto.ChainPromotionForm;
import com.nhom6conga.foodchain.modules.chain.repository.ChainPromotionRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChainPromotionService {

    private final ChainPromotionRepository repository;
    private final ChainRevenueRepository scopeRepository;

    public ChainPromotionService(
            ChainPromotionRepository repository,
            ChainRevenueRepository scopeRepository) {

        this.repository = repository;
        this.scopeRepository = scopeRepository;
    }

    // ==================== PHẠM VI QUẢN LÝ ====================

    /**
     * Kiểm tra quyền quản lý và xác định phạm vi dữ liệu.
     */
    private Scope requireChainAccess(String username) {

        if (username == null || username.isBlank()) {
            throw new AccessDeniedException(
                    "Không xác định được tài khoản đăng nhập."
            );
        }

        List<ChainUserScopeDTO> scopes =
                scopeRepository.getUserScopes(username);

        if (scopes == null || scopes.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa được phân quyền quản lý chuỗi."
            );
        }

        boolean all = scopes.stream().anyMatch(scope ->
                ("CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                        && ("TOAN_CHUOI".equals(scope.getPhamViLoai()) || "TOAN_HE_THONG".equals(scope.getPhamViLoai())))
                || "DIRECTOR".equals(scope.getMaVaiTroCode())
        );

        List<Long> areas = scopes.stream()
                .filter(scope ->
                        "CHAIN_MANAGER".equals(scope.getMaVaiTroCode())
                                && "KHU_VUC".equals(scope.getPhamViLoai())
                )
                .map(ChainUserScopeDTO::getMaPhamVi)
                .filter(id -> id != null)
                .distinct()
                .toList();

        if (!all && areas.isEmpty()) {
            throw new AccessDeniedException(
                    "Tài khoản chưa có phạm vi quản lý hợp lệ."
            );
        }

        return new Scope(
                all,
                all ? List.of(-1L) : areas
        );
    }

    private record Scope(
            boolean all,
            List<Long> areas
    ) {
    }
    // ==================== SẢN PHẨM ÁP DỤNG ====================

    /**
     * Lấy danh sách sản phẩm đang kinh doanh
     * theo phạm vi quản lý của tài khoản.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> activeProducts(String username) {

        Scope scope = requireChainAccess(username);

        return repository.findActiveProducts(
                scope.all(),
                scope.areas()
        );
    }

    // ==================== TẠO KHUYẾN MÃI ====================

    /**
     * Tạo chương trình khuyến mãi.
     */
    @Transactional
    public long create(
            String username,
            ChainPromotionForm form,
            String requestedStatus) {

        // 1. Kiểm tra quyền và phạm vi quản lý
        Scope scope = requireChainAccess(username);

        // 2. Kiểm tra dữ liệu biểu mẫu
        validate(form);

        // 3. Kiểm tra thao tác
        validateAction(requestedStatus);

        // 4. Chuẩn hóa dữ liệu
        String code = form.getMaKhuyenMaiCode()
                .trim()
                .toUpperCase();

        form.setMaKhuyenMaiCode(code);
        form.setTenKhuyenMai(
                form.getTenKhuyenMai().trim()
        );

        if (form.getMoTa() != null) {
            form.setMoTa(form.getMoTa().trim());
        }

        // 5. Lấy danh sách sản phẩm được chọn
        List<Long> productIds =
                form.getMaSanPhamList() == null
                        ? List.of()
                        : form.getMaSanPhamList()
                                .stream()
                                .filter(id -> id != null)
                                .distinct()
                                .toList();

        if (productIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn ít nhất một sản phẩm áp dụng."
            );
        }

        // 6. Kiểm tra sản phẩm tồn tại, đang kinh doanh
        // và thuộc phạm vi quản lý của tài khoản.
        long activeProductCount =
                repository.countActiveProducts(
                        productIds,
                        scope.all(),
                        scope.areas()
                );

        if (activeProductCount != productIds.size()) {
            throw new IllegalArgumentException(
                    "Có sản phẩm không tồn tại, đã ngừng kinh doanh "
                            + "hoặc nằm ngoài phạm vi quản lý của bạn."
            );
        }

        // 7. Kiểm tra mã khuyến mãi trùng
        if (repository.promotionCodeExists(code)) {
            throw new IllegalArgumentException(
                    "Mã khuyến mãi đã tồn tại."
            );
        }

        // 8. Xác định tài khoản tạo
        Long accountId = repository.findAccountId(username);

        if (accountId == null) {
            throw new AccessDeniedException(
                    "Không xác định được tài khoản đang hoạt động."
            );
        }

        // 9. Lưu chương trình khuyến mãi
        long promotionId = repository.insertPromotion(
                form,
                accountId,
                requestedStatus
        );

        // 10. Lưu danh sách sản phẩm áp dụng
        repository.insertPromotionProducts(
                promotionId,
                productIds
        );

        return promotionId;
    }

    // ==================== CHI TIẾT KHUYẾN MÃI ====================

    /**
     * Xem chi tiết chương trình khuyến mãi
     * theo phạm vi quản lý.
     */
    @Transactional
    public Map<String, Object> promotionDetail(
            String username,
            long promotionId) {

        if (promotionId <= 0) {
            throw new IllegalArgumentException(
                    "Mã khuyến mãi không hợp lệ."
            );
        }

        // 1. Kiểm tra quyền quản lý và phạm vi dữ liệu
        Scope scope = requireChainAccess(username);
        refreshPromotionStatuses();

        // 2. Lấy thông tin chương trình
        Map<String, Object> promotion =
                repository.findPromotionDetail(
                        promotionId,
                        scope.all(),
                        scope.areas()
                );

        if (promotion == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Không tìm thấy chương trình khuyến mãi "
                            + "hoặc bạn không có quyền xem chương trình này."
            );
        }

        // 3. Lấy các sản phẩm áp dụng trong phạm vi được phép xem
        List<Map<String, Object>> products =
                repository.findPromotionProducts(
                        promotionId,
                        scope.all(),
                        scope.areas()
                );

        // 4. Tạo kết quả trả về cho giao diện
        Map<String, Object> result =
                new LinkedHashMap<>(promotion);

        result.put("sanPhamList", products);
        result.put("soSanPham", products.size());

        return result;
    }

    // ==================== KIỂM TRA THAO TÁC ====================

    /**
     * Kiểm tra thao tác tạo khuyến mãi.
     */
    private void validateAction(String action) {

        if (action == null
                || (!"NHAP".equals(action)
                && !"CHO_DUYET".equals(action))) {

            throw new IllegalArgumentException(
                    "Thao tác tạo khuyến mãi không hợp lệ."
            );
        }
    }

    // ==================== KIỂM TRA DỮ LIỆU ====================

    /**
     * Kiểm tra dữ liệu biểu mẫu.
     */
    private void validate(ChainPromotionForm form) {

        if (form == null) {
            throw new IllegalArgumentException(
                    "Dữ liệu chương trình không hợp lệ."
            );
        }

        // Kiểm tra mã khuyến mãi
        if (form.getMaKhuyenMaiCode() == null
                || !form.getMaKhuyenMaiCode()
                        .trim()
                        .matches("[A-Za-z0-9_-]{3,40}")) {

            throw new IllegalArgumentException(
                    "Mã khuyến mãi phải gồm 3–40 ký tự chữ, số, "
                            + "dấu gạch ngang hoặc gạch dưới."
            );
        }

        // Kiểm tra tên chương trình
        if (form.getTenKhuyenMai() == null
                || form.getTenKhuyenMai().isBlank()
                || form.getTenKhuyenMai().trim().length() > 180) {

            throw new IllegalArgumentException(
                    "Tên chương trình không được để trống "
                            + "và tối đa 180 ký tự."
            );
        }

        // Kiểm tra loại giảm giá
        if (form.getLoaiGiam() == null
                || !List.of("PHAN_TRAM", "SO_TIEN")
                        .contains(form.getLoaiGiam())) {

            throw new IllegalArgumentException(
                    "Loại giảm giá không hợp lệ."
            );
        }

        // Kiểm tra giá trị giảm
        BigDecimal discount = form.getGiaTriGiam();

        validatePositive(
                discount,
                "Giá trị giảm"
        );

        // Giảm theo phần trăm không được vượt quá 100%
        if ("PHAN_TRAM".equals(form.getLoaiGiam())
                && discount.compareTo(
                        new BigDecimal("100")
                ) > 0) {

            throw new IllegalArgumentException(
                    "Mức giảm phần trăm không được vượt quá 100%."
            );
        }

        // Kiểm tra mức giảm tối đa
        if (form.getGiamToiDa() != null) {
            validatePositive(
                    form.getGiamToiDa(),
                    "Mức giảm tối đa"
            );
        }

        // Kiểm tra ngân sách
        if (form.getNganSach() != null) {
            validatePositive(
                    form.getNganSach(),
                    "Ngân sách"
            );
        }

        // Kiểm tra đơn hàng tối thiểu
        if (form.getDonToiThieu() == null
                || form.getDonToiThieu()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Đơn tối thiểu không được để trống hoặc âm."
            );
        }

        // Kiểm tra thời gian
        LocalDateTime start = form.getBatDau();
        LocalDateTime end = form.getKetThuc();
        LocalDateTime now = LocalDateTime.now();

        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập đầy đủ thời gian bắt đầu và kết thúc."
            );
        }

        if (!start.isBefore(end)) {
            throw new IllegalArgumentException(
                    "Thời gian kết thúc phải sau thời gian bắt đầu."
            );
        }

        if (end.isBefore(now)) {
            throw new IllegalArgumentException(
                    "Thời gian kết thúc không được ở quá khứ."
            );
        }

        // Kiểm tra mô tả
        if (form.getMoTa() != null
                && form.getMoTa().length() > 2000) {

            throw new IllegalArgumentException(
                    "Mô tả chương trình tối đa 2.000 ký tự."
            );
        }
    }

    /**
     * Kiểm tra giá trị phải lớn hơn 0.
     */
    private void validatePositive(
            BigDecimal value,
            String fieldName) {

        if (value == null
                || value.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    fieldName + " phải lớn hơn 0."
            );
        }
    }
// ==================== DANH SÁCH KHUYẾN MÃI ====================

/**
 * Lấy danh sách chương trình khuyến mãi
 * theo phạm vi quản lý của tài khoản.
 */
@Transactional
public List<Map<String, Object>> promotions(String username) {

    // 1. Kiểm tra quyền và phạm vi quản lý
    Scope scope = requireChainAccess(username);

    // 2. Tự động cập nhật trạng thái khuyến mãi
    refreshPromotionStatuses();

    // 3. Lấy danh sách khuyến mãi
    return repository.findPromotions(
            scope.all(),
            scope.areas()
    );
}
// ==================== CẬP NHẬT TRẠNG THÁI ====================

/**
 * Tự động cập nhật trạng thái chương trình khuyến mãi
 * theo thời gian bắt đầu và kết thúc.
 */
private void refreshPromotionStatuses() {
    repository.updatePromotionStatuses();
}

    // ==================== TÌM KIẾM VÀ LỌC ====================
    @Transactional
    public List<Map<String, Object>> searchPromotions(
            String username, String keyword, String status,
            LocalDateTime fromDate, LocalDateTime toDate) {
        List<Map<String, Object>> rows = promotions(username);
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        return rows.stream().filter(row -> {
            if (!q.isEmpty()) {
                String code = String.valueOf(row.getOrDefault("maKhuyenMai", "")).toLowerCase();
                String name = String.valueOf(row.getOrDefault("tenKhuyenMai", "")).toLowerCase();
                if (!code.contains(q) && !name.contains(q)) return false;
            }
            if (status != null && !status.isBlank() && !"ALL".equals(status)
                    && !status.equals(String.valueOf(row.get("trangThai")))) return false;
            LocalDateTime start = parseDisplayDate(row.get("batDau"));
            if (fromDate != null && (start == null || start.isBefore(fromDate))) return false;
            if (toDate != null && (start == null || start.isAfter(toDate))) return false;
            return true;
        }).toList();
    }

    private LocalDateTime parseDisplayDate(Object value) {
        if (value == null) return null;
        try {
            return LocalDateTime.parse(String.valueOf(value),
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception ex) {
            return null;
        }
    }

    // ==================== CHỈNH SỬA / GỬI DUYỆT LẠI ====================
    @Transactional(readOnly = true)
    public ChainPromotionForm promotionFormForEdit(String username, long promotionId) {
        if (promotionId <= 0) throw new IllegalArgumentException("Mã khuyến mãi không hợp lệ.");
        Scope scope = requireChainAccess(username);
        Map<String, Object> row = repository.findPromotionForEdit(promotionId, scope.all(), scope.areas());
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy chương trình hoặc ngoài phạm vi quản lý.");
        String status = String.valueOf(row.get("trangThai"));
        if (!List.of("NHAP", "TU_CHOI").contains(status)) {
            throw new IllegalStateException("Chỉ được chỉnh sửa chương trình ở trạng thái Bản nháp hoặc Từ chối.");
        }
        ChainPromotionForm form = new ChainPromotionForm();
        form.setMaKhuyenMaiCode(String.valueOf(row.get("maKhuyenMaiCode")));
        form.setTenKhuyenMai((String) row.get("tenKhuyenMai"));
        form.setMoTa((String) row.get("moTa"));
        form.setLoaiGiam(String.valueOf(row.get("loaiGiam")));
        form.setGiaTriGiam((BigDecimal) row.get("giaTriGiam"));
        form.setGiamToiDa((BigDecimal) row.get("giamToiDa"));
        form.setNganSach((BigDecimal) row.get("nganSach"));
        form.setDonToiThieu((BigDecimal) row.get("donToiThieu"));
        Object start = row.get("batDauRaw");
        Object end = row.get("ketThucRaw");
        form.setBatDau(start instanceof java.sql.Timestamp ts ? ts.toLocalDateTime() : (LocalDateTime) start);
        form.setKetThuc(end instanceof java.sql.Timestamp ts ? ts.toLocalDateTime() : (LocalDateTime) end);
        form.setMaSanPhamList(repository.findPromotionProductIds(promotionId));
        return form;
    }

    @Transactional
    public void updatePromotion(String username, long promotionId, ChainPromotionForm form, String action) {
        Scope scope = requireChainAccess(username);
        validate(form);
        validateAction(action);
        Map<String, Object> existing = repository.findPromotionForEdit(promotionId, scope.all(), scope.areas());
        if (existing == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy chương trình hoặc ngoài phạm vi quản lý.");
        String status = String.valueOf(existing.get("trangThai"));
        if (!List.of("NHAP", "TU_CHOI").contains(status)) {
            throw new IllegalStateException("Chương trình không còn ở trạng thái được phép chỉnh sửa.");
        }
        List<Long> ids = form.getMaSanPhamList() == null ? List.of()
                : form.getMaSanPhamList().stream().filter(x -> x != null).distinct().toList();
        if (ids.isEmpty()) throw new IllegalArgumentException("Vui lòng chọn ít nhất một sản phẩm.");
        if (repository.countActiveProducts(ids, scope.all(), scope.areas()) != ids.size()) {
            throw new IllegalArgumentException("Có sản phẩm không tồn tại, ngừng kinh doanh hoặc ngoài phạm vi quản lý.");
        }
        repository.updatePromotion(promotionId, form, scope.all(), scope.areas());
        repository.replacePromotionProducts(promotionId, ids);
        if ("CHO_DUYET".equals(action)) {
            if (repository.submitPromotionAgain(promotionId, scope.all(), scope.areas()) == 0) {
                throw new IllegalStateException("Không thể gửi duyệt chương trình.");
            }
        }
    }

    @Transactional
    public void cancelPromotion(String username, long promotionId) {
        Scope scope = requireChainAccess(username);
        if (promotionId <= 0) throw new IllegalArgumentException("Mã khuyến mãi không hợp lệ.");
        if (repository.cancelPromotion(promotionId, scope.all(), scope.areas()) == 0) {
            throw new IllegalStateException("Chỉ được hủy chương trình ở trạng thái Bản nháp, Chờ duyệt hoặc Từ chối; chương trình đã duyệt/đang áp dụng không thể tự hủy.");
        }
    }

}
