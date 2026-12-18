package com.nhom6conga.foodchain.modules.store.service;

import com.nhom6conga.foodchain.modules.store.dto.DeXuatVanHanhRequest;
import com.nhom6conga.foodchain.modules.store.dto.DeXuatVanHanhResponse;
import com.nhom6conga.foodchain.modules.store.repository.DeXuatVanHanhRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeXuatVanHanhService {

    private final DeXuatVanHanhRepository repository;

    public DeXuatVanHanhService(
            DeXuatVanHanhRepository repository) {
        this.repository = repository;
    }

    // Lấy thông tin tài khoản và cửa hàng được phép truy cập.
    private DeXuatVanHanhRepository.CuaHangScope layPhamVi(
            String tenDangNhap) {

        List<DeXuatVanHanhRepository.CuaHangScope> scopes =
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
                    "Tài khoản có nhiều phạm vi cửa hàng. Cần xác định cửa hàng trước."
            );
        }

        return scopes.get(0);
    }

    // Tạo đề xuất.
    public DeXuatVanHanhResponse taoDeXuat(
            String tenDangNhap,
            DeXuatVanHanhRequest request) {

        if (request == null
                || request.noiDung() == null
                || request.noiDung().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nội dung đề xuất không được để trống."
            );
        }

        String noiDung = request.noiDung().trim();

        if (noiDung.length() > 10000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nội dung đề xuất không được vượt quá 10000 ký tự."
            );
        }

        var scope = layPhamVi(tenDangNhap);

        Long maDeXuat = repository.taoDeXuat(
                scope.maCuaHang(),
                scope.maTaiKhoan(),
                noiDung
        );

        return repository.timTheoMa(
                        maDeXuat,
                        scope.maCuaHang()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Đã tạo đề xuất nhưng không thể đọc lại dữ liệu."
                ));
    }

    // Xem danh sách đề xuất.
    public List<DeXuatVanHanhResponse> danhSach(
            String tenDangNhap) {

        var scope = layPhamVi(tenDangNhap);

        return repository.danhSach(scope.maCuaHang());
    }

    // Xem chi tiết đề xuất.
    public DeXuatVanHanhResponse chiTiet(
            String tenDangNhap,
            Long maDeXuat) {

        var scope = layPhamVi(tenDangNhap);

        return repository.timTheoMa(
                        maDeXuat,
                        scope.maCuaHang()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy đề xuất trong cửa hàng."
                ));
    }

    // Hủy đề xuất.
    public DeXuatVanHanhResponse huyDeXuat(
            String tenDangNhap,
            Long maDeXuat) {

        var scope = layPhamVi(tenDangNhap);

        DeXuatVanHanhResponse deXuat =
                repository.timTheoMa(
                        maDeXuat,
                        scope.maCuaHang()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy đề xuất trong cửa hàng."
                ));

        if (!deXuat.maNguoiDeXuat().equals(scope.maTaiKhoan())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn chỉ được hủy đề xuất do chính mình gửi."
            );
        }

        if (!"CHO_DUYET".equals(deXuat.trangThai())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Chỉ có thể hủy đề xuất đang chờ duyệt."
            );
        }

        int updated = repository.huyDeXuat(
                maDeXuat,
                scope.maCuaHang(),
                scope.maTaiKhoan()
        );

        if (updated != 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Đề xuất đã được xử lý hoặc thay đổi trạng thái."
            );
        }

        return repository.timTheoMa(
                        maDeXuat,
                        scope.maCuaHang()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy đề xuất sau khi hủy."
                ));
    }
}