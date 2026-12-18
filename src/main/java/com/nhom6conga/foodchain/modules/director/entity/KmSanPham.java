package com.nhom6conga.foodchain.modules.director.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "km_san_pham")
public class KmSanPham {

    @EmbeddedId
    private KmSanPhamId id;

    protected KmSanPham() {}

    public KmSanPham(KmSanPhamId id) {
        this.id = id;
    }

    public KmSanPhamId getId() { return id; }
    public void setId(KmSanPhamId id) { this.id = id; }
}
