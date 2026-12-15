
package com.nhom6conga.foodchain.modules.chain.dto;

public class ChainUserScopeDTO {

    private Long maTaiKhoan;
    private String maVaiTroCode;
    private String phamViLoai;
    private Long maPhamVi;

    public ChainUserScopeDTO(
            Long maTaiKhoan,
            String maVaiTroCode,
            String phamViLoai,
            Long maPhamVi) {
        this.maTaiKhoan = maTaiKhoan;
        this.maVaiTroCode = maVaiTroCode;
        this.phamViLoai = phamViLoai;
        this.maPhamVi = maPhamVi;
    }

    public Long getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public String getMaVaiTroCode() {
        return maVaiTroCode;
    }

    public String getPhamViLoai() {
        return phamViLoai;
    }

    public Long getMaPhamVi() {
        return maPhamVi;
    }
}
