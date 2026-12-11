package com.nhom6conga.foodchain.modules.admin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quyen")
public class Quyen {

    @Id
    @Column(name = "ma_quyen")
    private Long maQuyen;

    @Column(name = "ma_quyen_code", nullable = false)
    private String maQuyenCode;

    @Column(name = "ten_quyen", nullable = false)
    private String tenQuyen;

    @Column(name = "nhom_quyen")
    private String nhomQuyen;

    @Column(name = "mo_ta")
    private String moTa;

    protected Quyen() {
    }

    public Long getMaQuyen() {
        return maQuyen;
    }

    public String getMaQuyenCode() {
        return maQuyenCode;
    }

    public String getTenQuyen() {
        return tenQuyen;
    }

    public String getNhomQuyen() {
        return nhomQuyen;
    }

    public String getMoTa() {
        return moTa;
    }
}
