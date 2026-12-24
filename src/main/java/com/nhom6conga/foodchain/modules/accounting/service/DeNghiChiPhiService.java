package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.DeNghiChiPhi;
import com.nhom6conga.foodchain.modules.accounting.repository.DeNghiChiPhiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class DeNghiChiPhiService {

    private final DeNghiChiPhiRepository deNghiChiPhiRepository;

    public DeNghiChiPhiService(
            DeNghiChiPhiRepository deNghiChiPhiRepository) {

        this.deNghiChiPhiRepository = deNghiChiPhiRepository;
    }

    // Lấy toàn bộ đề nghị chi phí
    public List<DeNghiChiPhi> layTatCaDeNghiChiPhi() {
        return deNghiChiPhiRepository.findAll();
    }

    // Tìm đề nghị theo mã
    public Optional<DeNghiChiPhi> timDeNghiChiPhiTheoMa(Long maDeNghiChi) {
        return deNghiChiPhiRepository.findById(maDeNghiChi);
    }

    // Thêm đề nghị chi phí
    @Transactional
    public DeNghiChiPhi themDeNghiChiPhi(
            DeNghiChiPhi deNghiChiPhi,
            Long maNguoiDeNghi) {

        if (deNghiChiPhi == null) {
            throw new IllegalArgumentException(
                    "Thông tin đề nghị không hợp lệ!");
        }

        if (deNghiChiPhi.getMaCuaHang() == null
                || deNghiChiPhi.getMaCuaHang() <= 0) {

            throw new IllegalArgumentException(
                    "Mã cửa hàng không hợp lệ!");
        }

        if (maNguoiDeNghi == null || maNguoiDeNghi <= 0) {
            throw new IllegalArgumentException(
                    "Không xác định được người lập đề nghị!");
        }

        String soDeNghi = deNghiChiPhi.getSoDeNghi();

        if (soDeNghi == null || soDeNghi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Số đề nghị không được để trống!");
        }

        soDeNghi = soDeNghi.trim();

        if (soDeNghi.length() > 50) {
            throw new IllegalArgumentException(
                    "Số đề nghị tối đa 50 ký tự!");
        }

        if (deNghiChiPhiRepository.existsBySoDeNghi(soDeNghi)) {
            throw new IllegalArgumentException(
                    "Số đề nghị đã tồn tại!");
        }

        String noiDung = deNghiChiPhi.getNoiDung();

        if (noiDung == null || noiDung.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nội dung đề nghị không được để trống!");
        }

        noiDung = noiDung.trim();

        if (noiDung.length() > 500) {
            throw new IllegalArgumentException(
                    "Nội dung tối đa 500 ký tự!");
        }

        BigDecimal soTien = deNghiChiPhi.getSoTienDeXuat();

        if (soTien == null
                || soTien.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Số tiền đề xuất phải lớn hơn 0!");
        }

        String chungTu = deNghiChiPhi.getChungTuMinhChung();

        if (chungTu != null) {
            chungTu = chungTu.trim();

            if (chungTu.length() > 500) {
                throw new IllegalArgumentException(
                        "Chứng từ minh chứng tối đa 500 ký tự!");
            }
        }

        deNghiChiPhi.setSoDeNghi(soDeNghi);
        deNghiChiPhi.setNoiDung(noiDung);
        deNghiChiPhi.setChungTuMinhChung(chungTu);

        // Người lập được lấy từ tài khoản đang đăng nhập
        deNghiChiPhi.setMaNguoiDeNghi(maNguoiDeNghi);

        // Không cho người lập tự khai báo người kiểm tra và người duyệt
        deNghiChiPhi.setMaKeToanKiemTra(null);
        deNghiChiPhi.setMaNguoiDuyet(null);

        // Trạng thái ban đầu
        deNghiChiPhi.setTrangThai("CHO_KIEM_TRA");

        return deNghiChiPhiRepository.save(deNghiChiPhi);
    }

    // Kế toán kiểm tra và chuyển quản lý phê duyệt
    @Transactional
    public DeNghiChiPhi chuyenChoDuyet(
            Long maDeNghiChi,
            Long maKeToan) {

        DeNghiChiPhi deNghi = layVaKhoaDeNghi(maDeNghiChi);

        kiemTraTrangThai(deNghi, "CHO_KIEM_TRA");

        kiemTraMaNguoiThucHien(maKeToan);

        deNghi.setMaKeToanKiemTra(maKeToan);
        deNghi.setTrangThai("CHO_DUYET");

        return deNghiChiPhiRepository.save(deNghi);
    }

    // Kế toán từ chối đề nghị
    @Transactional
    public DeNghiChiPhi tuChoiKiemTra(
            Long maDeNghiChi,
            Long maKeToan) {

        DeNghiChiPhi deNghi = layVaKhoaDeNghi(maDeNghiChi);

        kiemTraTrangThai(deNghi, "CHO_KIEM_TRA");

        kiemTraMaNguoiThucHien(maKeToan);

        deNghi.setMaKeToanKiemTra(maKeToan);
        deNghi.setTrangThai("TU_CHOI");

        return deNghiChiPhiRepository.save(deNghi);
    }

    // Quản lý phê duyệt đề nghị
    @Transactional
    public DeNghiChiPhi pheDuyet(
            Long maDeNghiChi,
            Long maNguoiDuyet) {

        DeNghiChiPhi deNghi = layVaKhoaDeNghi(maDeNghiChi);

        kiemTraTrangThai(deNghi, "CHO_DUYET");

        kiemTraMaNguoiThucHien(maNguoiDuyet);

        deNghi.setMaNguoiDuyet(maNguoiDuyet);
        deNghi.setTrangThai("DA_DUYET");

        return deNghiChiPhiRepository.save(deNghi);
    }

    // Quản lý từ chối đề nghị
    @Transactional
    public DeNghiChiPhi tuChoiDuyet(
            Long maDeNghiChi,
            Long maNguoiDuyet) {

        DeNghiChiPhi deNghi = layVaKhoaDeNghi(maDeNghiChi);

        kiemTraTrangThai(deNghi, "CHO_DUYET");

        kiemTraMaNguoiThucHien(maNguoiDuyet);

        deNghi.setMaNguoiDuyet(maNguoiDuyet);
        deNghi.setTrangThai("TU_CHOI");

        return deNghiChiPhiRepository.save(deNghi);
    }

    // Lấy và khóa đề nghị trong transaction
    private DeNghiChiPhi layVaKhoaDeNghi(Long maDeNghiChi) {

        if (maDeNghiChi == null || maDeNghiChi <= 0) {
            throw new IllegalArgumentException(
                    "Mã đề nghị không hợp lệ!");
        }

        return deNghiChiPhiRepository.timVaKhoaTheoMa(maDeNghiChi)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy đề nghị chi phí!"));
    }

    // Kiểm tra trạng thái trước khi chuyển bước
    private void kiemTraTrangThai(
            DeNghiChiPhi deNghi,
            String trangThaiYeuCau) {

        if (!trangThaiYeuCau.equals(deNghi.getTrangThai())) {
            throw new IllegalStateException(
                    "Đề nghị không ở trạng thái phù hợp để thực hiện thao tác này!");
        }
    }

    private void kiemTraMaNguoiThucHien(Long maNguoiThucHien) {

        if (maNguoiThucHien == null || maNguoiThucHien <= 0) {
            throw new IllegalArgumentException(
                    "Mã người thực hiện không hợp lệ!");
        }
    }
}