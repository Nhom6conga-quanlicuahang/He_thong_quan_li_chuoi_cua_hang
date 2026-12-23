package com.nhom6conga.foodchain.modules.cashier.service;

import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoan;
import com.nhom6conga.foodchain.modules.admin.entity.TaiKhoanVaiTro;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanVaiTroRepository;
import com.nhom6conga.foodchain.modules.admin.repository.VaiTroRepository;
import com.nhom6conga.foodchain.modules.cashier.dto.CustomerRegistrationRequest;
import com.nhom6conga.foodchain.modules.customer.entity.KhachHang;
import com.nhom6conga.foodchain.modules.customer.repository.KhachHangRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class CustomerRegistrationService {
    private final KhachHangRepository khachHangRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final VaiTroRepository vaiTroRepository;
    private final TaiKhoanVaiTroRepository taiKhoanVaiTroRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerRegistrationService(KhachHangRepository khachHangRepository,
                                       TaiKhoanRepository taiKhoanRepository,
                                       VaiTroRepository vaiTroRepository,
                                       TaiKhoanVaiTroRepository taiKhoanVaiTroRepository,
                                       PasswordEncoder passwordEncoder) {
        this.khachHangRepository = khachHangRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.taiKhoanVaiTroRepository = taiKhoanVaiTroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Map<String, Object> register(CustomerRegistrationRequest request) {
        if (request == null || request.hoTen() == null || request.hoTen().isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên khách hàng.");
        }
        String phone = request.soDienThoai() == null ? "" : request.soDienThoai().trim();
        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số.");
        }
        String username = request.tenDangNhap() == null ? "" : request.tenDangNhap().trim();
        if (!username.matches("[A-Za-z0-9._-]{4,50}")) {
            throw new IllegalArgumentException("Tên đăng nhập cần 4–50 ký tự gồm chữ, số, dấu chấm, gạch dưới hoặc gạch ngang.");
        }
        if (request.matKhau() == null || request.matKhau().length() < 8) {
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự.");
        }
        if (khachHangRepository.existsBySoDienThoai(phone)) {
            throw new IllegalArgumentException("Số điện thoại này đã được đăng ký thành viên.");
        }
        if (taiKhoanRepository.findByTenDangNhap(username).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
        }

        KhachHang customer = new KhachHang();
        customer.setHoTen(request.hoTen().trim());
        customer.setSoDienThoai(phone);
        customer.setEmail(request.email() == null || request.email().isBlank() ? null : request.email().trim());
        customer.setMaKhachHangCode("KH" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 10).toUpperCase(Locale.ROOT));
        customer = khachHangRepository.save(customer);

        TaiKhoan account = taiKhoanRepository.save(new TaiKhoan(
                username, passwordEncoder.encode(request.matKhau()), "HOAT_DONG", null,
                customer.getMaKhachHang()));
        var customerRole = vaiTroRepository.findByMaVaiTroCodeAndTrangThai("CUSTOMER", "HOAT_DONG")
                .orElseThrow(() -> new IllegalStateException("Chưa cấu hình vai trò Khách hàng trong hệ thống."));
        taiKhoanVaiTroRepository.save(new TaiKhoanVaiTro(
                account.getMaTaiKhoan(), customerRole.getMaVaiTro(), "TOAN_CHUOI", 1L));
        return Map.of("message", "Đã đăng ký khách hàng thành viên và tạo tài khoản đăng nhập.",
                "customerId", customer.getMaKhachHang(), "customerCode", customer.getMaKhachHangCode(),
                "name", customer.getHoTen());
    }
}
