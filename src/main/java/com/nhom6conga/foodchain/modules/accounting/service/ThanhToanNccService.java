package com.nhom6conga.foodchain.modules.accounting.service;

import com.nhom6conga.foodchain.modules.accounting.entity.CongNoNcc;
import com.nhom6conga.foodchain.modules.accounting.entity.ThanhToanNcc;

import com.nhom6conga.foodchain.modules.accounting.repository.CongNoNccRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.ThanhToanNccRepository;
import com.nhom6conga.foodchain.modules.accounting.repository.ThanhToanNccRepository.ThanhToanHienThi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ThanhToanNccService {

    private final ThanhToanNccRepository thanhToanNccRepository;
    private final CongNoNccRepository congNoNccRepository;

    public ThanhToanNccService(
            ThanhToanNccRepository thanhToanNccRepository,
            CongNoNccRepository congNoNccRepository) {

        this.thanhToanNccRepository = thanhToanNccRepository;
        this.congNoNccRepository = congNoNccRepository;
    }

    // Lấy toàn bộ thanh toán
    public List<ThanhToanHienThi> layTatCaThanhToan() {
        return thanhToanNccRepository.findAllForDisplay();
    }

    // Tìm thanh toán theo mã
    public Optional<ThanhToanNcc> timThanhToanTheoMa(Long id) {
        return thanhToanNccRepository.findById(id);
    }

    // Lập thanh toán
    @Transactional
    public ThanhToanNcc themThanhToan(ThanhToanNcc thanhToan) {

        if (thanhToan == null) {
            throw new IllegalArgumentException(
                    "Thông tin thanh toán không hợp lệ!");
        }

        if (thanhToan.getMaCongNo() == null
                || thanhToan.getMaCongNo() <= 0) {

            throw new IllegalArgumentException(
                    "Mã công nợ phải lớn hơn 0!");
        }

        if (thanhToan.getMaNguoiThucHien() == null
                || thanhToan.getMaNguoiThucHien() <= 0) {

            throw new IllegalArgumentException(
                    "Mã người thực hiện phải lớn hơn 0!");
        }

        // Kiểm tra số phiếu chi
        String soPhieuChi = thanhToan.getSoPhieuChi();

        if (soPhieuChi == null || soPhieuChi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Số phiếu chi không được để trống!");
        }

        soPhieuChi = soPhieuChi.trim();

        if (soPhieuChi.length() > 50) {
            throw new IllegalArgumentException(
                    "Số phiếu chi tối đa 50 ký tự!");
        }

        if (thanhToanNccRepository.existsBySoPhieuChi(soPhieuChi)) {
            throw new IllegalArgumentException(
                    "Số phiếu chi đã tồn tại!");
        }

        // Kiểm tra số tiền
        BigDecimal soTien = thanhToan.getSoTien();

        if (soTien == null
                || soTien.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Số tiền thanh toán phải lớn hơn 0!");
        }

        // Kiểm tra công nợ và khóa bản ghi
        CongNoNcc congNo = congNoNccRepository
                .timVaKhoaTheoMa(thanhToan.getMaCongNo())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Công nợ không tồn tại!"));

        BigDecimal conPhaiTra = giaTri(congNo.getConPhaiTra());

        if (conPhaiTra.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Công nợ này đã được thanh toán hết!");
        }

        if (soTien.compareTo(conPhaiTra) > 0) {
            throw new IllegalArgumentException(
                    "Số tiền thanh toán vượt quá số công nợ còn phải trả!");
        }

        thanhToan.setSoPhieuChi(soPhieuChi);

        // Mọi giao dịch mới đều phải chờ xác nhận
        thanhToan.setTrangThai("CHO_XAC_NHAN");

        return thanhToanNccRepository.save(thanhToan);
    }

    // Xác nhận thanh toán
    @Transactional
    public ThanhToanNcc xacNhanThanhToan(Long maThanhToanNcc) {

        // Khóa giao dịch thanh toán
        ThanhToanNcc thanhToan = thanhToanNccRepository
                .timVaKhoaTheoMa(maThanhToanNcc)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Giao dịch thanh toán không tồn tại!"));

        // Chỉ được xác nhận giao dịch đang chờ
        if (!"CHO_XAC_NHAN".equals(thanhToan.getTrangThai())) {
            throw new IllegalStateException(
                    "Chỉ giao dịch đang chờ xác nhận mới được xác nhận!");
        }

        // Khóa công nợ
        CongNoNcc congNo = congNoNccRepository
                .timVaKhoaTheoMa(thanhToan.getMaCongNo())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Công nợ không tồn tại!"));

        BigDecimal tongPhaiTra = giaTri(congNo.getTongPhaiTra());
        BigDecimal daThanhToan = giaTri(congNo.getDaThanhToan());
        BigDecimal soTien = giaTri(thanhToan.getSoTien());

        BigDecimal conPhaiTra = tongPhaiTra.subtract(daThanhToan);

        // Kiểm tra số tiền
        if (soTien.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Số tiền thanh toán không hợp lệ!");
        }

        if (soTien.compareTo(conPhaiTra) > 0) {
            throw new IllegalStateException(
                    "Không thể xác nhận vì số tiền vượt quá công nợ còn lại!");
        }

        // Tính lại số tiền
        BigDecimal daThanhToanMoi = daThanhToan.add(soTien);
        BigDecimal conPhaiTraMoi = tongPhaiTra.subtract(daThanhToanMoi);

        congNo.setDaThanhToan(daThanhToanMoi);
        congNo.setConPhaiTra(conPhaiTraMoi);

        // Cập nhật trạng thái công nợ
        if (conPhaiTraMoi.compareTo(BigDecimal.ZERO) == 0) {
            congNo.setTrangThai("DA_THANH_TOAN");
        } else {
            congNo.setTrangThai("THANH_TOAN_MOT_PHAN");
        }

        // Cập nhật trạng thái giao dịch
        thanhToan.setTrangThai("DA_XAC_NHAN");

        // Lưu cả hai trong cùng transaction
        congNoNccRepository.save(congNo);

        return thanhToanNccRepository.save(thanhToan);
    }

    // Đánh dấu thanh toán thất bại
    @Transactional
    public ThanhToanNcc danhDauThatBai(Long maThanhToanNcc) {

        ThanhToanNcc thanhToan = thanhToanNccRepository
                .timVaKhoaTheoMa(maThanhToanNcc)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Giao dịch thanh toán không tồn tại!"));

        if (!"CHO_XAC_NHAN".equals(thanhToan.getTrangThai())) {
            throw new IllegalStateException(
                    "Chỉ giao dịch đang chờ xác nhận mới được chuyển sang thất bại!");
        }

        // Không cập nhật công nợ
        thanhToan.setTrangThai("THAT_BAI");

        return thanhToanNccRepository.save(thanhToan);
    }

    // Xóa thanh toán
    @Transactional
    public void xoaThanhToan(Long id) {

        ThanhToanNcc thanhToan = thanhToanNccRepository
                .timVaKhoaTheoMa(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Giao dịch thanh toán không tồn tại!"));

        // Không cho xóa giao dịch đã xác nhận
        if ("DA_XAC_NHAN".equals(thanhToan.getTrangThai())) {
            throw new IllegalStateException(
                    "Không thể xóa giao dịch đã xác nhận vì sẽ làm sai lệch công nợ!");
        }

        thanhToanNccRepository.delete(thanhToan);
    }

    // Tránh giá trị null khi tính toán
    private BigDecimal giaTri(BigDecimal giaTri) {
        return giaTri == null ? BigDecimal.ZERO : giaTri;
    }
}
