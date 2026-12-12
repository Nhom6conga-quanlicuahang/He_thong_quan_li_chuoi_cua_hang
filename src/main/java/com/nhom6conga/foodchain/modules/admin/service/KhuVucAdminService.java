package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.KhuVuc;
import com.nhom6conga.foodchain.modules.admin.repository.ChuoiCuaHangRepository;
import com.nhom6conga.foodchain.modules.admin.repository.KhuVucRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KhuVucAdminService {

    private final KhuVucRepository khuVucRepository;
    private final ChuoiCuaHangRepository chuoiRepository;

    public KhuVucAdminService(
            KhuVucRepository khuVucRepository,
            ChuoiCuaHangRepository chuoiRepository) {
        this.khuVucRepository = khuVucRepository;
        this.chuoiRepository = chuoiRepository;
    }

    @Transactional(readOnly = true)
    public List<KhuVuc> layDanhSach() {
        Long maChuoi = chuoiRepository.findFirstByOrderByMaChuoiAsc()
                .orElseThrow(() ->
                        new EntityNotFoundException("Chưa có thông tin chuỗi."))
                .getMaChuoi();

        return khuVucRepository.findByMaChuoiOrderByTenKhuVucAsc(maChuoi);
    }
    @Transactional(readOnly = true)
public KhuVuc layTheoId(Long id) {
    return khuVucRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy khu vực."));
}

@Transactional
public void capNhatKhuVuc(Long id, String tenKhuVuc, String moTa) {
    if (tenKhuVuc == null || tenKhuVuc.isBlank()) {
        throw new IllegalArgumentException(
                "Tên khu vực không được để trống.");
    }

    KhuVuc khuVuc = khuVucRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy khu vực."));

    String tenChuanHoa = tenKhuVuc.trim();

    var khuVucTrungTen =
            khuVucRepository.findByMaChuoiAndTenKhuVucIgnoreCase(
                    khuVuc.getMaChuoi(), tenChuanHoa);
    if (khuVucTrungTen.isPresent()
            && !khuVucTrungTen.get().getMaKhuVuc().equals(id)) {
        throw new IllegalArgumentException(
                "Tên khu vực đã tồn tại trong chuỗi.");
    }

    khuVuc.setTenKhuVuc(tenChuanHoa);
    khuVuc.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());

    khuVucRepository.save(khuVuc);
    }
    @Transactional
    public void taoKhuVuc(String tenKhuVuc, String moTa) {
        if (tenKhuVuc == null || tenKhuVuc.isBlank()) {
            throw new IllegalArgumentException(
                    "Tên khu vực không được để trống.");
        }

        Long maChuoi = chuoiRepository.findFirstByOrderByMaChuoiAsc()
                .orElseThrow(() ->
                        new EntityNotFoundException("Chưa có thông tin chuỗi."))
                .getMaChuoi();

        String tenChuanHoa = tenKhuVuc.trim();

        if (khuVucRepository
                .findByMaChuoiAndTenKhuVucIgnoreCase(maChuoi, tenChuanHoa)
                .isPresent()) {
            throw new IllegalArgumentException(
                    "Tên khu vực đã tồn tại trong chuỗi.");
        }

        KhuVuc khuVuc = new KhuVuc();
        khuVuc.setMaChuoi(maChuoi);
        khuVuc.setTenKhuVuc(tenChuanHoa);
        khuVuc.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
        khuVuc.setTrangThai("HOAT_DONG");

        khuVucRepository.save(khuVuc);
    }

    @Transactional
    public void doiTrangThai(Long id) {
        KhuVuc khuVuc = khuVucRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy khu vực."));

        if ("HOAT_DONG".equals(khuVuc.getTrangThai())) {
            khuVuc.setTrangThai("TAM_NGUNG");
        } else {
            khuVuc.setTrangThai("HOAT_DONG");
        }
    }
}