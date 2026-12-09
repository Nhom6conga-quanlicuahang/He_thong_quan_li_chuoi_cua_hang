
package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.repository.QuyenRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroQuyenJdbcRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class VaiTroAdminService {

    private final VaiTroRepository vaiTroRepository;
    private final QuyenRepository quyenRepository;
    private final VaiTroQuyenJdbcRepository vaiTroQuyenRepository;

    public VaiTroAdminService(
            VaiTroRepository vaiTroRepository,
            QuyenRepository quyenRepository,
            VaiTroQuyenJdbcRepository vaiTroQuyenRepository) {
        this.vaiTroRepository = vaiTroRepository;
        this.quyenRepository = quyenRepository;
        this.vaiTroQuyenRepository = vaiTroQuyenRepository;
    }

    public List<Long> findPermissionIds(Long maVaiTro) {
        if (!vaiTroRepository.existsById(maVaiTro)) {
            throw new EntityNotFoundException("Không tìm thấy vai trò.");
        }
        return vaiTroQuyenRepository.findPermissionIdsByRoleId(maVaiTro);
    }

    @Transactional
    public void capNhatQuyen(Long maVaiTro, List<Long> maQuyenMoi) {
        var vaiTro = vaiTroRepository.findById(maVaiTro)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy vai trò."));

        if ("SUPER_ADMIN".equals(vaiTro.getMaVaiTroCode())) {
            throw new IllegalArgumentException(
                    "Không thể thay đổi quyền của Quản trị hệ thống.");
        }

        if (maQuyenMoi != null
                && maQuyenMoi.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Danh sách quyền không hợp lệ.");
        }

        Set<Long> quyenDuocChon =
                maQuyenMoi == null ? Set.of() : Set.copyOf(maQuyenMoi);

        if (!quyenRepository.findAllById(quyenDuocChon).stream()
                .map(quyen -> quyen.getMaQuyen())
                .collect(java.util.stream.Collectors.toSet())
                .equals(quyenDuocChon)) {
            throw new IllegalArgumentException("Có quyền được chọn không tồn tại.");
        }

        vaiTroQuyenRepository.deleteByRoleId(maVaiTro);
        quyenDuocChon.forEach(maQuyen ->
                vaiTroQuyenRepository.addPermission(maVaiTro, maQuyen));
    }
}
