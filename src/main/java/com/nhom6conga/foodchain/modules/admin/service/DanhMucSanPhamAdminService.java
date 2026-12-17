package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.DanhMucSanPham;
import com.nhom6conga.foodchain.modules.admin.repository.DanhMucSanPhamRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DanhMucSanPhamAdminService {

    private final DanhMucSanPhamRepository danhMucRepository;

    public DanhMucSanPhamAdminService(
            DanhMucSanPhamRepository danhMucRepository) {
        this.danhMucRepository = danhMucRepository;
    }

    @Transactional(readOnly = true)
    public List<DanhMucSanPham> layDanhSach() {
        return danhMucRepository.findAllByOrderByTenDanhMucAsc();
    }
    @Transactional(readOnly = true)
public DanhMucSanPham layTheoId(Long id) {
    return danhMucRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy danh mục."));
}

@Transactional
public void capNhatDanhMuc(
        Long id,
        String maCode,
        String tenDanhMuc,
        String moTa,
        Long maDanhMucCha) {
    if (maCode == null || maCode.isBlank()) {
        throw new IllegalArgumentException("Mã danh mục không được để trống.");
    }
    if (tenDanhMuc == null || tenDanhMuc.isBlank()) {
        throw new IllegalArgumentException("Tên danh mục không được để trống.");
    }

    DanhMucSanPham danhMuc = danhMucRepository.findById(id)
            .orElseThrow(() ->
                    new EntityNotFoundException("Không tìm thấy danh mục."));

    String maCodeChuanHoa = maCode.trim().toUpperCase();
    String tenChuanHoa = tenDanhMuc.trim();

    var maTrung = danhMucRepository.findByMaDanhMucCode(maCodeChuanHoa);
    if (maTrung.isPresent()
            && !maTrung.get().getMaDanhMuc().equals(id)) {
        throw new IllegalArgumentException("Mã danh mục đã tồn tại.");
    }

    var tenTrung = danhMucRepository.findByTenDanhMucIgnoreCase(tenChuanHoa);
    if (tenTrung.isPresent()
            && !tenTrung.get().getMaDanhMuc().equals(id)) {
        throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
    }

    if (id.equals(maDanhMucCha)) {
        throw new IllegalArgumentException(
                "Danh mục không thể là danh mục cha của chính nó.");
    }
    if (maDanhMucCha != null
            && !danhMucRepository.existsById(maDanhMucCha)) {
        throw new IllegalArgumentException("Danh mục cha không tồn tại.");
    }

    danhMuc.setMaDanhMucCode(maCodeChuanHoa);
    danhMuc.setTenDanhMuc(tenChuanHoa);
    danhMuc.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
    danhMuc.setMaDanhMucCha(maDanhMucCha);

    danhMucRepository.save(danhMuc);
    }

    @Transactional
    public void taoDanhMuc(
            String maCode,
            String tenDanhMuc,
            String moTa,
            Long maDanhMucCha) {
        if (maCode == null || maCode.isBlank()) {
            throw new IllegalArgumentException("Mã danh mục không được để trống.");
        }
        if (tenDanhMuc == null || tenDanhMuc.isBlank()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }

        String maCodeDaChuanHoa = maCode.trim().toUpperCase();
        String tenDaChuanHoa = tenDanhMuc.trim();

        if (danhMucRepository.findByMaDanhMucCode(maCodeDaChuanHoa).isPresent()) {
            throw new IllegalArgumentException("Mã danh mục đã tồn tại.");
        }
        if (danhMucRepository.existsByTenDanhMucIgnoreCase(tenDaChuanHoa)) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại.");
        }

        if (maDanhMucCha != null
                && !danhMucRepository.existsById(maDanhMucCha)) {
            throw new IllegalArgumentException("Danh mục cha không tồn tại.");
        }

        DanhMucSanPham danhMuc = new DanhMucSanPham();
        danhMuc.setMaDanhMucCode(maCodeDaChuanHoa);
        danhMuc.setTenDanhMuc(tenDaChuanHoa);
        danhMuc.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
        danhMuc.setMaDanhMucCha(maDanhMucCha);
        danhMuc.setTrangThai("HOAT_DONG");

        danhMucRepository.save(danhMuc);
    }

    @Transactional
    public void doiTrangThai(Long id) {
        DanhMucSanPham danhMuc = danhMucRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy danh mục."));

        if ("HOAT_DONG".equals(danhMuc.getTrangThai())) {
            danhMuc.setTrangThai("NGUNG");
        } else {
            danhMuc.setTrangThai("HOAT_DONG");
        }
    }
}