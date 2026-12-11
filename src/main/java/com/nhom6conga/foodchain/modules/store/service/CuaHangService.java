package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.admin.repository.KhuVucRepository;
import com.nhom6conga.foodchain.modules.store.entity.CuaHang;
import com.nhom6conga.foodchain.modules.store.repository.CuaHangRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
public class CuaHangService {

    private static final Set<String> TRANG_THAI_HOP_LE =
            Set.of("HOAT_DONG", "TAM_NGUNG", "DONG_CUA");

    private final CuaHangRepository cuaHangRepository;
    private final KhuVucRepository khuVucRepository;

    public CuaHangService(
            CuaHangRepository cuaHangRepository,
            KhuVucRepository khuVucRepository) {
        this.cuaHangRepository = cuaHangRepository;
        this.khuVucRepository = khuVucRepository;
    }

    @Transactional(readOnly = true)
    public List<CuaHang> layDanhSach() {
        return cuaHangRepository.findAllByOrderByTenCuaHangAsc();
    }

    @Transactional(readOnly = true)
    public CuaHang layTheoId(Long id) {
        return cuaHangRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Không tìm thấy cửa hàng."));
    }

    @Transactional
    public void taoCuaHang(CuaHang cuaHang) {
        kiemTraThongTin(cuaHang, null);
        cuaHang.setTrangThai("HOAT_DONG");
        cuaHangRepository.save(cuaHang);
    }

    @Transactional
    public void capNhatCuaHang(Long id, CuaHang thongTinMoi) {
        CuaHang cuaHang = layTheoId(id);
        kiemTraThongTin(thongTinMoi, id);

        if (!TRANG_THAI_HOP_LE.contains(thongTinMoi.getTrangThai())) {
            throw new IllegalArgumentException("Trạng thái cửa hàng không hợp lệ.");
        }

        cuaHang.setMaKhuVuc(thongTinMoi.getMaKhuVuc());
        cuaHang.setMaCuaHangCha(thongTinMoi.getMaCuaHangCha());
        cuaHang.setMaCuaHangCode(thongTinMoi.getMaCuaHangCode());
        cuaHang.setTenCuaHang(thongTinMoi.getTenCuaHang());
        cuaHang.setDiaChi(thongTinMoi.getDiaChi());
        cuaHang.setSoDienThoai(thongTinMoi.getSoDienThoai());
        cuaHang.setEmail(thongTinMoi.getEmail());
        cuaHang.setNgayKhaiTruong(thongTinMoi.getNgayKhaiTruong());
        cuaHang.setTrangThai(thongTinMoi.getTrangThai());
        cuaHangRepository.save(cuaHang);
    }

    private void kiemTraThongTin(CuaHang cuaHang, Long idDangSua) {
        if (cuaHang == null) {
            throw new IllegalArgumentException(
                    "Thông tin cửa hàng không hợp lệ.");
        }

        String maCode = cuaHang.getMaCuaHangCode();
        if (maCode == null || maCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng không được để trống.");
        }
        maCode = maCode.trim().toUpperCase(Locale.ROOT);
        if (maCode.length() > 30) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng tối đa 30 ký tự.");
        }

        boolean maDaTonTai;
        if (idDangSua == null) {
            maDaTonTai =
                    cuaHangRepository.existsByMaCuaHangCodeIgnoreCase(maCode);
        } else {
            var cuaHangTrungMa = cuaHangRepository
                    .findByMaCuaHangCodeIgnoreCase(maCode);
            maDaTonTai = cuaHangTrungMa.isPresent()
                    && !Objects.equals(
                            cuaHangTrungMa.get().getMaCuaHang(),
                            idDangSua);
        }
        if (maDaTonTai) {
            throw new IllegalArgumentException("Mã cửa hàng đã tồn tại.");
        }

        String ten = cuaHang.getTenCuaHang();
        if (ten == null || ten.isBlank() || ten.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Tên cửa hàng không được để trống và tối đa 150 ký tự.");
        }

        String diaChi = cuaHang.getDiaChi();
        if (diaChi == null
                || diaChi.isBlank()
                || diaChi.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Địa chỉ không được để trống và tối đa 255 ký tự.");
        }

        Long maKhuVuc = cuaHang.getMaKhuVuc();
        if (maKhuVuc == null || !khuVucRepository.existsById(maKhuVuc)) {
            throw new IllegalArgumentException("Khu vực không tồn tại.");
        }

        Long maCuaHangCha = cuaHang.getMaCuaHangCha();
        if (idDangSua != null && idDangSua.equals(maCuaHangCha)) {
            throw new IllegalArgumentException(
                    "Cửa hàng không thể là cửa hàng cha của chính nó.");
        }
        if (maCuaHangCha != null
                && !cuaHangRepository.existsById(maCuaHangCha)) {
            throw new IllegalArgumentException("Cửa hàng cha không tồn tại.");
        }

        String dienThoai = chuanHoa(cuaHang.getSoDienThoai());
        String email = chuanHoa(cuaHang.getEmail());
        if (dienThoai != null && dienThoai.length() > 20) {
            throw new IllegalArgumentException(
                    "Số điện thoại tối đa 20 ký tự.");
        }
        if (email != null && email.length() > 120) {
            throw new IllegalArgumentException("Email tối đa 120 ký tự.");
        }

        cuaHang.setMaCuaHangCode(maCode);
        cuaHang.setTenCuaHang(ten.trim());
        cuaHang.setDiaChi(diaChi.trim());
        cuaHang.setSoDienThoai(dienThoai);
        cuaHang.setEmail(email);
    }

    private String chuanHoa(String giaTri) {
        return giaTri == null || giaTri.isBlank() ? null : giaTri.trim();
    }
}