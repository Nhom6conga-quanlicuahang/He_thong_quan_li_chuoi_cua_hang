
package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.BaoHongThietBiRequest;
import com.nhom6conga.foodchain.modules.store.dto.BaoHongThietBiResponse;
import com.nhom6conga.foodchain.modules.store.repository.BaoHongThietBiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class BaoHongThietBiService {

    private static final Set<String> MUC_DO_HOP_LE =
            Set.of("THAP", "TRUNG_BINH", "CAO");

    private final BaoHongThietBiRepository repository;

    public BaoHongThietBiService(
            BaoHongThietBiRepository repository) {
        this.repository = repository;
    }

    private BaoHongThietBiRepository.CuaHangScope layPhamVi(
            String tenDangNhap) {

        List<BaoHongThietBiRepository.CuaHangScope> scopes =
                repository.layPhamViCuaHang(tenDangNhap);

        if (scopes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tài khoản không có quyền quản lý cửa hàng."
            );
        }

        if (scopes.size() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tài khoản có nhiều phạm vi cửa hàng."
            );
        }

        return scopes.get(0);
    }

    public BaoHongThietBiResponse taoBaoHong(
            String tenDangNhap,
            BaoHongThietBiRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dữ liệu báo hỏng không hợp lệ."
            );
        }

        String tenThietBi = lamSach(request.tenThietBi());
        String viTri = lamSach(request.viTri());
        String mucDo = lamSach(request.mucDo());
        String moTa = lamSach(request.moTa());
        String ghiChu = lamSach(request.ghiChu());

        kiemTraBatBuoc(tenThietBi, "Tên thiết bị");
        kiemTraBatBuoc(viTri, "Vị trí thiết bị");
        kiemTraBatBuoc(mucDo, "Mức độ hư hỏng");
        kiemTraBatBuoc(moTa, "Mô tả hư hỏng");

        if (!MUC_DO_HOP_LE.contains(mucDo)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mức độ phải là THAP, TRUNG_BINH hoặc CAO."
            );
        }

        kiemTraDoDai(tenThietBi, 150, "Tên thiết bị");
        kiemTraDoDai(viTri, 255, "Vị trí thiết bị");
        kiemTraDoDai(moTa, 5000, "Mô tả hư hỏng");
        kiemTraDoDai(ghiChu, 2000, "Ghi chú");

        String noiDung = """
                Tên thiết bị: %s
                Vị trí: %s
                Mức độ: %s
                Mô tả: %s
                Ghi chú: %s
                """.formatted(
                tenThietBi,
                viTri,
                mucDo,
                moTa,
                ghiChu
        ).trim();

        var scope = layPhamVi(tenDangNhap);

        Long maBaoHong = repository.taoBaoHong(
                scope.maCuaHang(),
                scope.maTaiKhoan(),
                noiDung
        );

        return repository.timTheoMa(maBaoHong, scope.maCuaHang())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Đã tạo báo hỏng nhưng không thể đọc lại dữ liệu."
                ));
    }

    public List<BaoHongThietBiResponse> danhSach(
            String tenDangNhap) {

        var scope = layPhamVi(tenDangNhap);
        return repository.danhSach(scope.maCuaHang());
    }

    public BaoHongThietBiResponse chiTiet(
            String tenDangNhap,
            Long maBaoHong) {

        var scope = layPhamVi(tenDangNhap);

        return repository.timTheoMa(maBaoHong, scope.maCuaHang())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy báo cáo hỏng trong cửa hàng."
                ));
    }

    public BaoHongThietBiResponse huyBaoHong(
            String tenDangNhap,
            Long maBaoHong) {

        var scope = layPhamVi(tenDangNhap);

        BaoHongThietBiResponse baoHong =
                repository.timTheoMa(maBaoHong, scope.maCuaHang())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Không tìm thấy báo cáo hỏng trong cửa hàng."
                        ));

        if (!baoHong.maNguoiBaoHong().equals(scope.maTaiKhoan())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn chỉ được hủy báo cáo do chính mình tạo."
            );
        }

        if (!"CHO_DUYET".equals(baoHong.trangThai())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Chỉ có thể hủy báo cáo đang chờ duyệt."
            );
        }

        int updated = repository.huyBaoHong(
                maBaoHong,
                scope.maCuaHang(),
                scope.maTaiKhoan()
        );

        if (updated != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Báo cáo đã được xử lý hoặc thay đổi trạng thái."
            );
        }

        return repository.timTheoMa(maBaoHong, scope.maCuaHang())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy báo cáo sau khi hủy."
                ));
    }

    private String lamSach(String giaTri) {
        if (giaTri == null) {
            return "";
        }

        return giaTri.trim()
                .replace("\r", " ")
                .replace("\n", " ");
    }

    private void kiemTraBatBuoc(
            String giaTri,
            String tenTruong) {

        if (giaTri.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    tenTruong + " không được để trống."
            );
        }
    }

    private void kiemTraDoDai(
            String giaTri,
            int gioiHan,
            String tenTruong) {

        if (giaTri.length() > gioiHan) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    tenTruong + " không được vượt quá "
                            + gioiHan + " ký tự."
            );
        }
    }
}
