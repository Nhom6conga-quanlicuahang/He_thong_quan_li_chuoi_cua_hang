package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.TonKhoResponse;
import com.nhom6conga.foodchain.modules.store.dto.TonKhoResponse.SanPhamTonKhoResponse;
import com.nhom6conga.foodchain.modules.store.repository.TonKhoRepository;
import com.nhom6conga.foodchain.modules.store.repository.TonKhoRepository.KhoScope;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Service
@org.springframework.stereotype.Component("storeTonKhoService")
public class TonKhoService {

    private final TonKhoRepository tonKhoRepository;

    public TonKhoService(TonKhoRepository tonKhoRepository) {
        this.tonKhoRepository = tonKhoRepository;
    }

    public TonKhoResponse layThongTinTonKho(
            String tenDangNhap,
            String tuKhoa,
            boolean chiCanhBao,
            int soNgayCanhBao
    ) {

        if (soNgayCanhBao < 1 || soNgayCanhBao > 365) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Số ngày cảnh báo phải từ 1 đến 365."
            );
        }

        List<KhoScope> danhSachKho =
                tonKhoRepository.layKhoTheoTaiKhoan(tenDangNhap);

        if (danhSachKho.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tài khoản không có quyền truy cập kho cửa hàng."
            );
        }

        if (danhSachKho.size() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tài khoản phải được gán đúng một phạm vi cửa hàng."
            );
        }

        KhoScope kho = danhSachKho.get(0);

        LocalDate ngayHienTai = LocalDate.now();
        LocalDate ngayCanhBao = ngayHienTai.plusDays(soNgayCanhBao);

        String tuKhoaChuanHoa =
                tuKhoa == null || tuKhoa.isBlank()
                        ? null
                        : tuKhoa.trim();

        List<SanPhamTonKhoResponse> danhSach =
                tonKhoRepository.layDanhSachTonKho(
                        kho.maKho(),
                        ngayCanhBao,
                        tuKhoaChuanHoa
                );

        if (chiCanhBao) {
            danhSach = danhSach.stream()
                    .filter(sp ->
                            !"DU_TON".equals(sp.trangThaiTon())
                            || sp.soLoSapHetHan() > 0
                            || sp.soLoDaHetHan() > 0
                    )
                    .toList();
        }

        int tongSoMatHang = danhSach.size();

        int soMatHangTonThap = (int) danhSach.stream()
                .filter(sp -> "TON_THAP".equals(sp.trangThaiTon()))
                .count();

        int soMatHangHetHang = (int) danhSach.stream()
                .filter(sp -> "HET_HANG".equals(sp.trangThaiTon()))
                .count();

        int soMatHangSapHetHan = (int) danhSach.stream()
                .filter(sp -> sp.soLoSapHetHan() > 0)
                .count();

        int soMatHangDaHetHan = (int) danhSach.stream()
                .filter(sp -> sp.soLoDaHetHan() > 0)
                .count();

        return new TonKhoResponse(
                kho.maKho(),
                kho.maKhoCode(),
                kho.tenKho(),

                kho.maCuaHang(),
                kho.maCuaHangCode(),
                kho.tenCuaHang(),

                ngayCanhBao,

                tongSoMatHang,
                soMatHangTonThap,
                soMatHangHetHang,
                soMatHangSapHetHan,
                soMatHangDaHetHan,

                danhSach
        );
    }

    public String taoDeNghiNhap(String tenDangNhap, Long maSanPham, BigDecimal soLuong, String lyDo) {
        if (maSanPham == null || maSanPham <= 0 || soLuong == null || soLuong.signum() <= 0
                || soLuong.scale() > 3 || soLuong.precision() > 18) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sản phẩm hoặc số lượng đề nghị không hợp lệ.");
        }
        String reason = lyDo == null ? "" : lyDo.trim();
        if (reason.isBlank() || reason.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lý do phải có từ 1 đến 500 ký tự.");
        }
        List<KhoScope> scopes = tonKhoRepository.layKhoTheoTaiKhoan(tenDangNhap);
        if (scopes.size() != 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản cần được gán đúng một kho cửa hàng.");
        KhoScope scope = scopes.get(0);
        return tonKhoRepository.taoDeNghiNhap(scope, layMaTaiKhoan(tenDangNhap), maSanPham, soLuong, reason);
    }

    private Long layMaTaiKhoan(String tenDangNhap) {
        return tonKhoRepository.layMaTaiKhoan(tenDangNhap);
    }
}
