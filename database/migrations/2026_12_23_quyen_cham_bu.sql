-- cho_phep_cham_bu đã có trong database hiện tại; chỉ bổ sung bảng nhật ký.
CREATE TABLE IF NOT EXISTS lich_su_mo_cham_bu (
    ma_lich_su BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_ca_lam BIGINT NOT NULL,
    cho_phep TINYINT(1) NOT NULL,
    ly_do VARCHAR(500) NOT NULL,
    ma_admin BIGINT NOT NULL,
    thuc_hien_luc TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_lich_su_mo_cham_bu_ca (ma_ca_lam),
    CONSTRAINT fk_lich_su_mo_cham_bu_ca FOREIGN KEY (ma_ca_lam) REFERENCES ca_lam_thuc_te(ma_ca_lam),
    CONSTRAINT fk_lich_su_mo_cham_bu_admin FOREIGN KEY (ma_admin) REFERENCES tai_khoan(ma_tai_khoan)
);
