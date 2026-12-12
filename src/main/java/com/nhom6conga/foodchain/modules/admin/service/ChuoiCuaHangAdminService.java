package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.ChuoiCuaHang;
import com.nhom6conga.foodchain.modules.admin.repository.ChuoiCuaHangRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChuoiCuaHangAdminService {

    private final ChuoiCuaHangRepository chuoiRepository;

    public ChuoiCuaHangAdminService(
            ChuoiCuaHangRepository chuoiRepository) {
        this.chuoiRepository = chuoiRepository;
    }

    @Transactional(readOnly = true)
    public ChuoiCuaHang layThongTin() {
        return chuoiRepository.findFirstByOrderByMaChuoiAsc()
                .orElseThrow(() ->
                        new EntityNotFoundException("Chưa có thông tin chuỗi."));
    }

    @Transactional
    public void capNhatThongTin(
            Long id,
            String tenChuoi,
            String maSoThue,
            String diaChi,
            String soDienThoai,
            String email) {
        if (tenChuoi == null || tenChuoi.isBlank()) {
            throw new IllegalArgumentException("Tên chuỗi không được để trống.");
        }

        ChuoiCuaHang chuoi = chuoiRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy chuỗi."));

        String maSoThueChuanHoa =
                maSoThue == null || maSoThue.isBlank()
                        ? null : maSoThue.trim();

        if (maSoThueChuanHoa != null) {
            var chuoiTrungMaSoThue =
                    chuoiRepository.findByMaSoThue(maSoThueChuanHoa);
            if (chuoiTrungMaSoThue.isPresent()
                    && !chuoiTrungMaSoThue.get().getMaChuoi().equals(id)) {
                throw new IllegalArgumentException("Mã số thuế đã tồn tại.");
            }
        }

        chuoi.setTenChuoi(tenChuoi.trim());
        chuoi.setMaSoThue(maSoThueChuanHoa);
        chuoi.setDiaChi(chuanHoa(diaChi));
        chuoi.setSoDienThoai(chuanHoa(soDienThoai));
        chuoi.setEmail(chuanHoa(email));

        chuoiRepository.save(chuoi);
    }

    private String chuanHoa(String giaTri) {
        return giaTri == null || giaTri.isBlank() ? null : giaTri.trim();
    }
}