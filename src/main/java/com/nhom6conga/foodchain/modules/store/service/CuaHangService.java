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

    private static final Set<String> TRANG_THAI_HOP_LE = Set.of(
            CuaHang.TRANG_THAI_HOAT_DONG,
            CuaHang.TRANG_THAI_TAM_NGUNG,
            CuaHang.TRANG_THAI_DONG_CUA
    );

    private final CuaHangRepository cuaHangRepository;
    private final KhuVucRepository khuVucRepository;

    public CuaHangService(
            CuaHangRepository cuaHangRepository,
            KhuVucRepository khuVucRepository) {
        this.cuaHangRepository = cuaHangRepository;
        this.khuVucRepository = khuVucRepository;
    }

    // ===================== DANH SÁCH =====================

    @Transactional(readOnly = true)
    public List<CuaHang> layDanhSach() {
        return cuaHangRepository.findAllByOrderByTenCuaHangAsc();
    }

    // ===================== TÌM KIẾM =====================

    @Transactional(readOnly = true)
    public List<CuaHang> timKiem(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return layDanhSach();
        }

        String tuKhoaChuanHoa = tuKhoa.trim();

        return cuaHangRepository
                .findByTenCuaHangContainingIgnoreCaseOrMaCuaHangCodeContainingIgnoreCaseOrderByTenCuaHangAsc(
                        tuKhoaChuanHoa,
                        tuKhoaChuanHoa
                );
    }

    // ===================== LỌC TRẠNG THÁI =====================

    @Transactional(readOnly = true)
    public List<CuaHang> locTheoTrangThai(String trangThai) {
        if (trangThai == null || trangThai.isBlank()) {
            return layDanhSach();
        }

        String trangThaiChuanHoa = trangThai.trim().toUpperCase(Locale.ROOT);

        if (!TRANG_THAI_HOP_LE.contains(trangThaiChuanHoa)) {
            throw new IllegalArgumentException(
                    "Trạng thái cửa hàng không hợp lệ."
            );
        }

        return cuaHangRepository
                .findByTrangThaiOrderByTenCuaHangAsc(trangThaiChuanHoa);
    }

    // ===================== CHI TIẾT =====================

    @Transactional(readOnly = true)
    public CuaHang layTheoId(Long id) {
        return cuaHangRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Không tìm thấy cửa hàng."
                        )
                );
    }

    // ===================== THÊM CỬA HÀNG =====================

    @Transactional
    public CuaHang taoCuaHang(CuaHang cuaHang) {
        kiemTraThongTin(cuaHang, null);
        cuaHang.setMaCuaHang(null);
        cuaHang.setTrangThai(CuaHang.TRANG_THAI_HOAT_DONG);
        return cuaHangRepository.save(cuaHang);
    }

    // ===================== CẬP NHẬT CỬA HÀNG =====================

    @Transactional
    public CuaHang capNhatCuaHang(Long id, CuaHang thongTinMoi) {
        CuaHang cuaHang = layTheoId(id);

        kiemTraThongTin(thongTinMoi, id);

        String trangThaiMoi = chuanHoa(thongTinMoi.getTrangThai());
        if (trangThaiMoi == null) {
            throw new IllegalArgumentException(
                    "Trạng thái cửa hàng không hợp lệ."
            );
        }
        trangThaiMoi = trangThaiMoi.toUpperCase(Locale.ROOT);
        if (!TRANG_THAI_HOP_LE.contains(trangThaiMoi)) {
            throw new IllegalArgumentException(
                    "Trạng thái cửa hàng không hợp lệ."
            );
        }

        cuaHang.setMaKhuVuc(thongTinMoi.getMaKhuVuc());
        cuaHang.setMaCuaHangCha(thongTinMoi.getMaCuaHangCha());
        cuaHang.setMaCuaHangCode(thongTinMoi.getMaCuaHangCode());
        cuaHang.setTenCuaHang(thongTinMoi.getTenCuaHang());
        cuaHang.setDiaChi(thongTinMoi.getDiaChi());
        cuaHang.setSoDienThoai(thongTinMoi.getSoDienThoai());
        cuaHang.setEmail(thongTinMoi.getEmail());
        cuaHang.setNgayKhaiTruong(thongTinMoi.getNgayKhaiTruong());
        cuaHang.setTrangThai(trangThaiMoi);

        return cuaHangRepository.save(cuaHang);
    }

    // ===================== XÓA CỬA HÀNG =====================

    @Transactional
    public void xoaCuaHang(Long id) {
        if (!cuaHangRepository.existsById(id)) {
            throw new EntityNotFoundException("Không tìm thấy cửa hàng.");
        }
        cuaHangRepository.deleteById(id);
    }

    // ===================== KIỂM TRA THÔNG TIN =====================

    private void kiemTraThongTin(CuaHang cuaHang, Long idDangSua) {
        if (cuaHang == null) {
            throw new IllegalArgumentException(
                    "Thông tin cửa hàng không hợp lệ."
            );
        }

        // Kiểm tra mã cửa hàng
        String maCode = cuaHang.getMaCuaHangCode();

        if (maCode == null || maCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng không được để trống."
            );
        }

        maCode = maCode.trim().toUpperCase(Locale.ROOT);

        if (maCode.length() > 30) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng tối đa 30 ký tự."
            );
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
                            idDangSua
                    );
        }

        if (maDaTonTai) {
            throw new IllegalArgumentException(
                    "Mã cửa hàng đã tồn tại."
            );
        }

        // Kiểm tra tên cửa hàng
        String ten = cuaHang.getTenCuaHang();

        if (ten == null || ten.isBlank() || ten.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Tên cửa hàng không được để trống và tối đa 150 ký tự."
            );
        }

        // Kiểm tra địa chỉ
        String diaChi = cuaHang.getDiaChi();

        if (diaChi == null
                || diaChi.isBlank()
                || diaChi.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "Địa chỉ không được để trống và tối đa 255 ký tự."
            );
        }

        // Kiểm tra khu vực
        Long maKhuVuc = cuaHang.getMaKhuVuc();

        if (maKhuVuc == null || !khuVucRepository.existsById(maKhuVuc)) {
            throw new IllegalArgumentException(
                    "Khu vực không tồn tại."
            );
        }

        // Kiểm tra cửa hàng cha
        Long maCuaHangCha = cuaHang.getMaCuaHangCha();

        if (idDangSua != null && idDangSua.equals(maCuaHangCha)) {
            throw new IllegalArgumentException(
                    "Cửa hàng không thể là cửa hàng cha của chính nó."
            );
        }

        if (maCuaHangCha != null
                && !cuaHangRepository.existsById(maCuaHangCha)) {
            throw new IllegalArgumentException(
                    "Cửa hàng cha không tồn tại."
            );
        }

        // Kiểm tra thông tin liên hệ
        String dienThoai = chuanHoa(cuaHang.getSoDienThoai());
        String email = chuanHoa(cuaHang.getEmail());

        if (dienThoai != null && dienThoai.length() > 20) {
            throw new IllegalArgumentException(
                    "Số điện thoại tối đa 20 ký tự."
            );
        }

        if (email != null && email.length() > 120) {
            throw new IllegalArgumentException(
                    "Email tối đa 120 ký tự."
            );
        }

        // Gán lại dữ liệu đã chuẩn hóa
        cuaHang.setMaCuaHangCode(maCode);
        cuaHang.setTenCuaHang(ten.trim());
        cuaHang.setDiaChi(diaChi.trim());
        cuaHang.setSoDienThoai(dienThoai);
        cuaHang.setEmail(email);
    }

    // ===================== CHUẨN HÓA DỮ LIỆU =====================

    private String chuanHoa(String giaTri) {
        return giaTri == null || giaTri.isBlank()
                ? null
                : giaTri.trim();
    }
}
