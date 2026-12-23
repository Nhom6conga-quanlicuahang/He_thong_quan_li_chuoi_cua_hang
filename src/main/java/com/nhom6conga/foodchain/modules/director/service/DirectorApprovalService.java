
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.ApprovalDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorApprovalRepository;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class DirectorApprovalService {

    private final DirectorApprovalRepository repository;
    private final TaiKhoanRepository taiKhoanRepository;

    public DirectorApprovalService(
            DirectorApprovalRepository repository,
            TaiKhoanRepository taiKhoanRepository
    ) {
        this.repository = repository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    public List<ApprovalDTO> getAllApprovals() {
        return repository.findAll();
    }

    public List<ApprovalDTO> getApprovalsByStatus(String status) {
        List<ApprovalDTO> all = repository.findAll();

        if (status == null || status.isBlank() || "ALL".equals(status)) {
            return all;
        }

        return all.stream()
                .filter(item -> status.equals(item.trangThai()))
                .toList();
    }

    @Transactional
    public void approve(String type, Long id, String username) {
        process(type, id, resolveAccountId(username), true, null);
    }

    @Transactional
    public void reject(String type, Long id, String username, String rejectionReason) {
        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối.");
        }

        String normalizedReason = rejectionReason.trim();
        if (normalizedReason.length() > 1000) {
            throw new IllegalArgumentException("Lý do từ chối không được vượt quá 1000 ký tự.");
        }

        process(type, id, resolveAccountId(username), false, normalizedReason);
    }

    private Long resolveAccountId(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Không xác định được tài khoản đang đăng nhập."
            );
        }

        return taiKhoanRepository.findByTenDangNhap(username)
                .filter(taiKhoan -> "HOAT_DONG".equals(taiKhoan.getTrangThai()))
                .map(taiKhoan -> taiKhoan.getMaTaiKhoan())
                .orElseThrow(() -> new IllegalStateException(
                        "Không tìm thấy tài khoản đang hoạt động trong hệ thống."
                ));
    }

    private void process(
            String type,
            Long id,
            Long maTaiKhoan,
            boolean approved,
            String rejectionReason
    ) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Mã đề xuất không hợp lệ.");
        }

        if (maTaiKhoan == null || maTaiKhoan <= 0) {
            throw new IllegalArgumentException("Không xác định được tài khoản phê duyệt.");
        }

        int updated = repository.updateDecision(
                type,
                id,
                maTaiKhoan,
                approved
        );

        if (updated == 0) {
            throw new IllegalStateException(
                    "Đề xuất không tồn tại hoặc đã được xử lý trước đó."
            );
        }
        if (!approved) {
            repository.saveRejectionReason(type, id, maTaiKhoan, rejectionReason);
        }
    }

    public List<ApprovalDTO> filterApprovals(
            List<ApprovalDTO> all,
            String status,
            String store,
            String type,
            java.time.LocalDate fromDate,
            java.time.LocalDate toDate
    ) {
        return all.stream()
                .filter(item ->
                        status == null || status.isBlank()
                        || "ALL".equals(status)
                        || status.equals(item.trangThai())
                )
                .filter(item ->
                        type == null || type.isBlank()
                        || "ALL".equals(type)
                        || type.equals(item.loaiDeXuat())
                )
                .filter(item -> {
                    if (store == null || store.isBlank()
                            || "ALL".equals(store)) {
                        return true;
                    }

                    if ("TOAN_CHUOI".equals(store)) {
                        return item.cuaHang() == null
                                || item.cuaHang().isBlank();
                    }

                    return store.equals(item.cuaHang());
                })
                .filter(item -> {
                    if (item.taoLuc() == null) {
                        return fromDate == null && toDate == null;
                    }

                    if (fromDate != null
                            && item.taoLuc().isBefore(fromDate.atStartOfDay())) {
                        return false;
                    }

                    return toDate == null
                            || item.taoLuc().isBefore(toDate.plusDays(1).atStartOfDay());
                })
                .sorted((a, b) -> {
                if ("CHO_DUYET".equals(status)) {
                    if (a.taoLuc() == null) return 1;
                    if (b.taoLuc() == null) return -1;
                    return a.taoLuc().compareTo(b.taoLuc());
                }

                if (a.taoLuc() == null) return 1;
                if (b.taoLuc() == null) return -1;

                return b.taoLuc().compareTo(a.taoLuc());
            })
            .toList();
    }

    public List<String> getStoreOptions(List<ApprovalDTO> all) {
        List<String> stores = new java.util.ArrayList<>();

        stores.add("TOAN_CHUOI");

        all.stream()
                .map(ApprovalDTO::cuaHang)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .sorted()
                .forEach(stores::add);

        return stores;
    }
    public java.util.Map<String, Object> getApprovalDetail(
            String type,
            Long id
    ) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Thiếu loại đề xuất.");
        }

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Mã đề xuất không hợp lệ.");
        }

        Map<String, Object> detail = new java.util.LinkedHashMap<>(
                repository.findDetail(type, id));
        if ("TU_CHOI".equals(detail.get("Trạng thái"))) {
            String rejectionReason = repository.findLatestRejectionReason(type, id);
            if (rejectionReason != null) {
                detail.put("Lý do từ chối", rejectionReason);
            }
        }
        return detail;
    }
}
