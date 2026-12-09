package com.nhom6conga.foodchain.modules.admin.repository;

/** Projection for the admin role and permission overview. */
public interface VaiTroQuyenTongQuan {
    Long getMaVaiTro();

    String getMaVaiTroCode();

    String getTenVaiTro();

    String getMoTa();

    Boolean getHeThong();

    String getTrangThai();

    String getDanhSachQuyen();
}
