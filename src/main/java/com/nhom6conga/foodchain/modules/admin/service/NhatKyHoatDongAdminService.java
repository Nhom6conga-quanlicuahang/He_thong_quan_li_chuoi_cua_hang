package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.NhatKyHoatDong;
import com.nhom6conga.foodchain.modules.admin.repository.NhatKyHoatDongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import java.util.List;

@Service
public class NhatKyHoatDongAdminService {

    private final NhatKyHoatDongRepository nhatKyRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public NhatKyHoatDongAdminService(
            NhatKyHoatDongRepository nhatKyRepository,
            TaiKhoanRepository taiKhoanRepository) {
        this.nhatKyRepository = nhatKyRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Transactional(readOnly = true)
    public List<NhatKyHoatDong> layDanhSachMoiNhat() {
        return nhatKyRepository.findTop200ByOrderByTaoLucDesc();
    }
    @Transactional
public void ghiNhanThayDoiTrangThaiTaiKhoan(
        String tenDangNhapAdmin,
        Long maTaiKhoanBiThayDoi,
        String trangThaiCu,
        String trangThaiMoi,
        String diaChiIp) {

    var admin = taiKhoanRepository.findByTenDangNhap(tenDangNhapAdmin)
            .orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy tài khoản admin."));

    String duLieuTruoc = "{\"trang_thai\":\"" + trangThaiCu + "\"}";
    String duLieuSau = "{\"trang_thai\":\"" + trangThaiMoi + "\"}";

    String hanhDong = "BI_KHOA".equals(trangThaiMoi)
            ? "KHOA_TAI_KHOAN"
            : "MO_KHOA_TAI_KHOAN";

    nhatKyRepository.save(new NhatKyHoatDong(
            admin.getMaTaiKhoan(),
            hanhDong,
            "TAI_KHOAN",
            maTaiKhoanBiThayDoi,
            duLieuTruoc,
            duLieuSau,
            diaChiIp
    ));
    }
    @Transactional
public void ghiNhanHanhDong(
        String tenDangNhapAdmin,
        String hanhDong,
        String doiTuong,
        Long maDoiTuong,
        String duLieuSau,
        String diaChiIp) {

    var admin = taiKhoanRepository.findByTenDangNhap(tenDangNhapAdmin)
            .orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy tài khoản admin."));

    nhatKyRepository.save(new NhatKyHoatDong(
            admin.getMaTaiKhoan(),
            hanhDong,
            doiTuong,
            maDoiTuong,
            null,
            duLieuSau,
            diaChiIp
    ));
    }
}
