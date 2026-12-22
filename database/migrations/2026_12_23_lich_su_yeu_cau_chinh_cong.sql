CREATE TABLE IF NOT EXISTS lich_su_chinh_sua_cong (
    ma_lich_su BIGINT NOT NULL AUTO_INCREMENT,
    ma_ca_lam BIGINT NOT NULL,
    truong_duoc_sua ENUM('BAT_DAU', 'KET_THUC') NOT NULL,
    gio_cu DATETIME DEFAULT NULL,
    gio_moi DATETIME NOT NULL,
    ly_do VARCHAR(500) NOT NULL,
    ma_nguoi_sua BIGINT NOT NULL,
    trang_thai_yeu_cau ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'DA_DUYET',
    ma_nguoi_duyet BIGINT DEFAULT NULL,
    xu_ly_luc DATETIME DEFAULT NULL,
    ghi_chu_duyet VARCHAR(500) DEFAULT NULL,
    sua_luc TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (ma_lich_su),
    KEY idx_lich_su_cong_ca (ma_ca_lam),
    CONSTRAINT fk_lich_su_cong_ca FOREIGN KEY (ma_ca_lam) REFERENCES ca_lam_thuc_te(ma_ca_lam),
    CONSTRAINT fk_lich_su_cong_tai_khoan FOREIGN KEY (ma_nguoi_sua) REFERENCES tai_khoan(ma_tai_khoan),
    CONSTRAINT fk_lich_su_cong_nguoi_duyet FOREIGN KEY (ma_nguoi_duyet) REFERENCES tai_khoan(ma_tai_khoan)
);
