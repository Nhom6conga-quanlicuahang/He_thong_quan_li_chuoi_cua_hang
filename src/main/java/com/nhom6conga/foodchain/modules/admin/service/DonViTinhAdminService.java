package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.DonViTinh;
import com.nhom6conga.foodchain.modules.admin.repository.DonViTinhRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonViTinhAdminService {

    private final DonViTinhRepository donViTinhRepository;

    public DonViTinhAdminService(DonViTinhRepository donViTinhRepository) {
        this.donViTinhRepository = donViTinhRepository;
    }

    @Transactional(readOnly = true)
    public List<DonViTinh> layDanhSach() {
        return donViTinhRepository.findAll();
    }
    @Transactional(readOnly = true)
public DonViTinh layTheoId(Long id) {
    return donViTinhRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy đơn vị tính."));
 }
    @Transactional
    public void taoDonViTinh(String maCode, String tenDonVi, String moTa) {
        if (maCode == null || maCode.isBlank()) {
            throw new IllegalArgumentException("Mã đơn vị không được để trống.");
        }
        if (tenDonVi == null || tenDonVi.isBlank()) {
            throw new IllegalArgumentException("Tên đơn vị không được để trống.");
        }

        String maCodeDaChuanHoa = maCode.trim().toUpperCase();
        String tenDaChuanHoa = tenDonVi.trim();

        if (donViTinhRepository.findByMaDonViCode(maCodeDaChuanHoa).isPresent()) {
            throw new IllegalArgumentException("Mã đơn vị đã tồn tại.");
        }
        if (donViTinhRepository.existsByTenDonViIgnoreCase(tenDaChuanHoa)) {
            throw new IllegalArgumentException("Tên đơn vị đã tồn tại.");
        }

        DonViTinh donViTinh = new DonViTinh();
        donViTinh.setMaDonViCode(maCodeDaChuanHoa);
        donViTinh.setTenDonVi(tenDaChuanHoa);
        donViTinh.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
        donViTinh.setTrangThai("SU_DUNG");

        donViTinhRepository.save(donViTinh);
    }
    @Transactional
public void capNhatDonViTinh(
        Long id,
        String maCode,
        String tenDonVi,
        String moTa) {
    if (maCode == null || maCode.isBlank()) {
        throw new IllegalArgumentException("Mã đơn vị không được để trống.");
    }
    if (tenDonVi == null || tenDonVi.isBlank()) {
        throw new IllegalArgumentException("Tên đơn vị không được để trống.");
    }

    String maCodeDaChuanHoa = maCode.trim().toUpperCase();
    String tenDaChuanHoa = tenDonVi.trim();

    DonViTinh donViTinh = donViTinhRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy đơn vị tính."));

    var maCodeTrung = donViTinhRepository.findByMaDonViCode(maCodeDaChuanHoa);
    if (maCodeTrung.isPresent()
            && !maCodeTrung.get().getMaDonVi().equals(id)) {
        throw new IllegalArgumentException("Mã đơn vị đã tồn tại.");
    }

    var tenTrung = donViTinhRepository.findByTenDonViIgnoreCase(tenDaChuanHoa);
    if (tenTrung.isPresent()
            && !tenTrung.get().getMaDonVi().equals(id)) {
        throw new IllegalArgumentException("Tên đơn vị đã tồn tại.");
    }

    donViTinh.setMaDonViCode(maCodeDaChuanHoa);
    donViTinh.setTenDonVi(tenDaChuanHoa);
    donViTinh.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());

    donViTinhRepository.save(donViTinh);
 }
    @Transactional
    public void doiTrangThai(Long id) {
        DonViTinh donViTinh = donViTinhRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy đơn vị tính."));

        if ("SU_DUNG".equals(donViTinh.getTrangThai())) {
            donViTinh.setTrangThai("NGUNG_SU_DUNG");
        } else {
            donViTinh.setTrangThai("SU_DUNG");
        }
    }
}