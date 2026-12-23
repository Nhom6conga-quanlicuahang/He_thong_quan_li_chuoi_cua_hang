package com.nhom6conga.foodchain.modules.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record NhanVienRequest(

        @NotBlank(message = "Mã nhân viên không được để trống")
        @Size(max = 30, message = "Mã nhân viên tối đa 30 ký tự")
        String maNhanVienCode,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
        String hoTen,

        @Past(message = "Ngày sinh phải nằm trong quá khứ")
        LocalDate ngaySinh,

        @Pattern(
                regexp = "NAM|NU|KHAC",
                message = "Giới tính không hợp lệ"
        )
        String gioiTinh,

        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Số điện thoại phải gồm đúng 10 chữ số")
        String soDienThoai,

        @Email(message = "Email không hợp lệ")
        @Size(max = 120, message = "Email tối đa 120 ký tự")
        String email,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String diaChi,

        @PastOrPresent(message = "Ngày vào làm không được ở tương lai")
        LocalDate ngayVaoLam

) {
}
