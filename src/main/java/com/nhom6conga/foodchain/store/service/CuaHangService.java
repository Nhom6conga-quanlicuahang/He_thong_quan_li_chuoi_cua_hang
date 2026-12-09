package com.nhom6conga.foodchain.store.service;

import com.nhom6conga.foodchain.store.entity.CuaHang;
import com.nhom6conga.foodchain.store.repository.CuaHangRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CuaHangService {

    private final CuaHangRepository cuaHangRepository;

    // Constructor injection: Spring tự truyền CuaHangRepository vào
    public CuaHangService(CuaHangRepository cuaHangRepository) {
        this.cuaHangRepository = cuaHangRepository;
    }

    // ===================== Truy vấn =====================

    /** Lấy toàn bộ danh sách cửa hàng. */
    @Transactional(readOnly = true)
    public List<CuaHang> layDanhSach() {
        return cuaHangRepository.findAll();
    }

    /** Tìm cửa hàng theo ID; ném EntityNotFoundException nếu không tồn tại. */
    @Transactional(readOnly = true)
    public CuaHang timTheoId(Long id) {
        return cuaHangRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Không tìm thấy cửa hàng với mã: " + id));
    }

    /** Tìm theo tên hoặc mã cửa hàng (không phân biệt hoa/thường). Từ khóa rỗng thì trả về tất cả. */
    @Transactional(readOnly = true)
    public List<CuaHang> timKiem(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return cuaHangRepository.findAll();
        }
        String kw = tuKhoa.trim();
        return cuaHangRepository
                .findByTenCuaHangContainingIgnoreCaseOrMaCuaHangCodeContainingIgnoreCase(kw, kw);
    }

    /** Lọc cửa hàng theo trạng thái. */
    @Transactional(readOnly = true)
    public List<CuaHang> locTheoTrangThai(CuaHang.TrangThai trangThai) {
        if (trangThai == null) {
            throw new IllegalArgumentException("Trạng thái không được để trống");
        }
        return cuaHangRepository.findByTrangThai(trangThai);
    }

    // ===================== Thêm / sửa / xóa =====================

    /** Thêm cửa hàng mới. */
    @Transactional
    public CuaHang them(CuaHang cuaHang) {
        kiemTraBatBuoc(cuaHang);
        chuanHoa(cuaHang);
        kiemTraTrungMa(cuaHang.getMaCuaHangCode(), null);

        cuaHang.setMaCuaHang(null); // bảo đảm luôn là INSERT, không ghi đè bản ghi có sẵn
        if (cuaHang.getTrangThai() == null) {
            cuaHang.setTrangThai(CuaHang.TrangThai.HOAT_DONG);
        }
        return cuaHangRepository.save(cuaHang);
    }

    /** Cập nhật cửa hàng theo ID. */
    @Transactional
    public CuaHang capNhat(Long id, CuaHang duLieuMoi) {
        CuaHang hienTai = timTheoId(id);

        kiemTraBatBuoc(duLieuMoi);
        chuanHoa(duLieuMoi);
        // Loại trừ chính bản ghi đang sửa; chỉ báo trùng nếu mã thuộc bản ghi khác
        kiemTraTrungMa(duLieuMoi.getMaCuaHangCode(), id);

        hienTai.setMaKhuVuc(duLieuMoi.getMaKhuVuc());
        hienTai.setMaCuaHangCha(duLieuMoi.getMaCuaHangCha());
        hienTai.setMaCuaHangCode(duLieuMoi.getMaCuaHangCode());
        hienTai.setTenCuaHang(duLieuMoi.getTenCuaHang());
        hienTai.setDiaChi(duLieuMoi.getDiaChi());
        hienTai.setSoDienThoai(duLieuMoi.getSoDienThoai());
        hienTai.setEmail(duLieuMoi.getEmail());
        hienTai.setNgayKhaiTruong(duLieuMoi.getNgayKhaiTruong());
        if (duLieuMoi.getTrangThai() != null) { // không gửi trạng thái thì giữ nguyên
            hienTai.setTrangThai(duLieuMoi.getTrangThai());
        }
        // Không đụng tới maCuaHang và taoLuc

        return cuaHangRepository.save(hienTai);
    }

    /** Xóa cửa hàng theo ID; ném EntityNotFoundException nếu không tồn tại. */
    @Transactional
    public void xoa(Long id) {
        if (!cuaHangRepository.existsById(id)) {
            throw new EntityNotFoundException("Không tìm thấy cửa hàng với mã: " + id);
        }
        cuaHangRepository.deleteById(id);
    }

    // ===================== Hàm hỗ trợ =====================

    /** Kiểm tra 4 trường bắt buộc: mã khu vực, mã cửa hàng, tên cửa hàng, địa chỉ. */
    private void kiemTraBatBuoc(CuaHang cuaHang) {
        if (cuaHang == null) {
            throw new IllegalArgumentException("Dữ liệu cửa hàng không được để trống");
        }
        if (cuaHang.getMaKhuVuc() == null) {
            throw new IllegalArgumentException("Mã khu vực không được để trống");
        }
        if (laRong(cuaHang.getMaCuaHangCode())) {
            throw new IllegalArgumentException("Mã cửa hàng không được để trống");
        }
        if (laRong(cuaHang.getTenCuaHang())) {
            throw new IllegalArgumentException("Tên cửa hàng không được để trống");
        }
        if (laRong(cuaHang.getDiaChi())) {
            throw new IllegalArgumentException("Địa chỉ không được để trống");
        }
    }

    /** Cắt khoảng trắng thừa; chuỗi tùy chọn rỗng thì đổi thành null. */
    private void chuanHoa(CuaHang cuaHang) {
        cuaHang.setMaCuaHangCode(cuaHang.getMaCuaHangCode().trim());
        cuaHang.setTenCuaHang(cuaHang.getTenCuaHang().trim());
        cuaHang.setDiaChi(cuaHang.getDiaChi().trim());
        cuaHang.setSoDienThoai(trimHoacNull(cuaHang.getSoDienThoai()));
        cuaHang.setEmail(trimHoacNull(cuaHang.getEmail()));
    }

    /**
     * Kiểm tra trùng mã cửa hàng.
     * idHienTai = null khi thêm mới; khi cập nhật thì loại trừ chính bản ghi đó.
     */
    private void kiemTraTrungMa(String maCuaHangCode, Long idHienTai) {
        boolean biTrung = (idHienTai == null)
                ? cuaHangRepository.existsByMaCuaHangCode(maCuaHangCode)
                : cuaHangRepository.existsByMaCuaHangCodeAndMaCuaHangNot(maCuaHangCode, idHienTai);
        if (biTrung) {
            throw new IllegalArgumentException("Mã cửa hàng đã tồn tại: " + maCuaHangCode);
        }
    }

    private boolean laRong(String s) {
        return s == null || s.isBlank();
    }

    private String trimHoacNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
