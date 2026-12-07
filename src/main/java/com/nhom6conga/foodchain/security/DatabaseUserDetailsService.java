package com.nhom6conga.foodchain.security;

import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final TaiKhoanRepository taiKhoanRepository;

    public DatabaseUserDetailsService(TaiKhoanRepository taiKhoanRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String tenDangNhap) {
        var taiKhoan = taiKhoanRepository.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Không tìm thấy tài khoản"));

        boolean dangHoatDong = "HOAT_DONG".equals(taiKhoan.getTrangThai());

        var authorities = taiKhoanRepository
                .findAuthoritiesByMaTaiKhoan(taiKhoan.getMaTaiKhoan());

        return User.withUsername(taiKhoan.getTenDangNhap())
                .password(taiKhoan.getMatKhauHash())
                .disabled(!dangHoatDong)
                .authorities(authorities.toArray(String[]::new))
                .build();
    }
}