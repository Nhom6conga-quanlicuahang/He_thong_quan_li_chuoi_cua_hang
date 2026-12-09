
package com.nhom6conga.foodchain.modules.director.service;

import com.nhom6conga.foodchain.modules.director.dto.ApprovalDTO;
import com.nhom6conga.foodchain.modules.director.repository.DirectorApprovalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DirectorApprovalService {

    private final DirectorApprovalRepository repository;

    public DirectorApprovalService(DirectorApprovalRepository repository) {
        this.repository = repository;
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
    public void approve(String type, Long id, Long maTaiKhoan) {
        process(type, id, maTaiKhoan, true);
    }

    @Transactional
    public void reject(String type, Long id, Long maTaiKhoan) {
        process(type, id, maTaiKhoan, false);
    }

    private void process(
            String type,
            Long id,
            Long maTaiKhoan,
            boolean approved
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
    }
}
