-- ============================================================
-- FOODCHAIN DATABASE SCHEMA
-- Đồng bộ theo ERD.mwb (67 bảng, InnoDB, utf8mb4)
-- ============================================================

CREATE DATABASE IF NOT EXISTS foodchain
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- 1. chuoi_cua_hang
CREATE TABLE IF NOT EXISTS `chuoi_cua_hang` (
  `ma_chuoi` BIGINT NOT NULL AUTO_INCREMENT,
  `ten_chuoi` VARCHAR(150) NOT NULL,
  `ma_so_thue` VARCHAR(30) DEFAULT NULL,
  `dia_chi` VARCHAR(255) DEFAULT NULL,
  `so_dien_thoai` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(120) DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'TAM_NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_chuoi`),
  UNIQUE KEY `ma_so_thue` (`ma_so_thue`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2. danh_muc_san_pham
CREATE TABLE IF NOT EXISTS `danh_muc_san_pham` (
  `ma_danh_muc` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_danh_muc_cha` BIGINT DEFAULT NULL,
  `ma_danh_muc_code` VARCHAR(30) NOT NULL,
  `ten_danh_muc` VARCHAR(120) NOT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_danh_muc`),
  UNIQUE KEY `ma_danh_muc_code` (`ma_danh_muc_code`),
  KEY `ma_danh_muc_cha` (`ma_danh_muc_cha`),
  CONSTRAINT `danh_muc_san_pham_ibfk_1` FOREIGN KEY (`ma_danh_muc_cha`) REFERENCES `danh_muc_san_pham` (`ma_danh_muc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 3. don_vi_tinh
CREATE TABLE IF NOT EXISTS `don_vi_tinh` (
  `ma_don_vi` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_don_vi_code` VARCHAR(30) NOT NULL,
  `ten_don_vi` VARCHAR(80) NOT NULL,
  `mo_ta` VARCHAR(255) DEFAULT NULL,
  `trang_thai` ENUM('SU_DUNG', 'NGUNG_SU_DUNG') NOT NULL DEFAULT 'SU_DUNG',
  PRIMARY KEY (`ma_don_vi`),
  UNIQUE KEY `ma_don_vi_code` (`ma_don_vi_code`),
  UNIQUE KEY `ten_don_vi` (`ten_don_vi`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 4. khach_hang
CREATE TABLE IF NOT EXISTS `khach_hang` (
  `ma_khach_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khach_hang_code` VARCHAR(30) DEFAULT NULL,
  `ho_ten` VARCHAR(150) NOT NULL,
  `so_dien_thoai` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(120) DEFAULT NULL,
  `ngay_sinh` DATE DEFAULT NULL,
  `gioi_tinh` ENUM('NAM', 'NU', 'KHAC') DEFAULT NULL,
  `dia_chi` VARCHAR(255) DEFAULT NULL,
  `ngay_dang_ky` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `trang_thai` ENUM('HOAT_DONG', 'TAM_KHOA', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_khach_hang`),
  UNIQUE KEY `ma_khach_hang_code` (`ma_khach_hang_code`),
  UNIQUE KEY `so_dien_thoai` (`so_dien_thoai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 5. nha_cung_cap
CREATE TABLE IF NOT EXISTS `nha_cung_cap` (
  `ma_nha_cung_cap` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_ncc_code` VARCHAR(30) NOT NULL,
  `ten_nha_cung_cap` VARCHAR(180) NOT NULL,
  `ma_so_thue` VARCHAR(30) DEFAULT NULL,
  `nguoi_lien_he` VARCHAR(120) DEFAULT NULL,
  `so_dien_thoai` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(120) DEFAULT NULL,
  `dia_chi` VARCHAR(255) DEFAULT NULL,
  `so_tai_khoan` VARCHAR(50) DEFAULT NULL,
  `ten_ngan_hang` VARCHAR(120) DEFAULT NULL,
  `trang_thai` ENUM('DANG_HOP_TAC', 'NGUNG_HOP_TAC') NOT NULL DEFAULT 'DANG_HOP_TAC',
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_nha_cung_cap`),
  UNIQUE KEY `ma_ncc_code` (`ma_ncc_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 6. quyen
CREATE TABLE IF NOT EXISTS `quyen` (
  `ma_quyen` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_quyen_code` VARCHAR(80) NOT NULL,
  `ten_quyen` VARCHAR(150) NOT NULL,
  `nhom_quyen` VARCHAR(80) DEFAULT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_quyen`),
  UNIQUE KEY `ma_quyen_code` (`ma_quyen_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 7. vai_tro
CREATE TABLE IF NOT EXISTS `vai_tro` (
  `ma_vai_tro` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_vai_tro_code` VARCHAR(40) NOT NULL,
  `ten_vai_tro` VARCHAR(100) NOT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  `he_thong` TINYINT(1) NOT NULL DEFAULT '0',
  `trang_thai` ENUM('HOAT_DONG', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_vai_tro`),
  UNIQUE KEY `ma_vai_tro_code` (`ma_vai_tro_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 8. voucher
CREATE TABLE IF NOT EXISTS `voucher` (
  `ma_voucher` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_voucher_code` VARCHAR(40) NOT NULL,
  `ten_voucher` VARCHAR(100) NOT NULL,
  `loai_giam` ENUM('PHAN_TRAM', 'SO_TIEN') NOT NULL,
  `gia_tri_giam` DECIMAL(18,2) NOT NULL,
  `gia_tri_don_toi_thieu` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `giam_toi_da` DECIMAL(18,2) DEFAULT NULL,
  `ngay_bat_dau` DATE NOT NULL,
  `ngay_het_han` DATE NOT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_voucher`),
  UNIQUE KEY `ma_voucher_code` (`ma_voucher_code`),
  CONSTRAINT `chk_voucher_gia_tri` CHECK (`gia_tri_giam` >= 0 AND `gia_tri_don_toi_thieu` >= 0 AND (`giam_toi_da` IS NULL OR `giam_toi_da` >= 0)),
  CONSTRAINT `chk_voucher_thoi_han` CHECK (`ngay_het_han` >= `ngay_bat_dau`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 9. khu_vuc
CREATE TABLE IF NOT EXISTS `khu_vuc` (
  `ma_khu_vuc` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_chuoi` BIGINT NOT NULL,
  `ten_khu_vuc` VARCHAR(120) NOT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'TAM_NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_khu_vuc`),
  UNIQUE KEY `uk_khu_vuc_ten` (`ma_chuoi`, `ten_khu_vuc`),
  CONSTRAINT `fk_khu_vuc_chuoi` FOREIGN KEY (`ma_chuoi`) REFERENCES `chuoi_cua_hang` (`ma_chuoi`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 10. san_pham
CREATE TABLE IF NOT EXISTS `san_pham` (
  `ma_san_pham` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_danh_muc` BIGINT NOT NULL,
  `ma_don_vi` BIGINT NOT NULL,
  `ma_san_pham_code` VARCHAR(40) NOT NULL,
  `ma_vach` VARCHAR(80) DEFAULT NULL,
  `ten_san_pham` VARCHAR(180) NOT NULL,
  `mo_ta` TEXT DEFAULT NULL,
  `gia_ban` DECIMAL(18,2) NOT NULL,
  `quan_ly_lo` TINYINT(1) NOT NULL DEFAULT '0',
  `theo_doi_han_su_dung` TINYINT(1) NOT NULL DEFAULT '0',
  `muc_ton_toi_thieu` DECIMAL(18,3) NOT NULL DEFAULT '0.000',
  `trang_thai` ENUM('DANG_KINH_DOANH', 'NGUNG_KINH_DOANH') NOT NULL DEFAULT 'DANG_KINH_DOANH',
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_san_pham`),
  UNIQUE KEY `ma_san_pham_code` (`ma_san_pham_code`),
  UNIQUE KEY `ma_vach` (`ma_vach`),
  KEY `ma_danh_muc` (`ma_danh_muc`),
  KEY `ma_don_vi` (`ma_don_vi`),
  KEY `idx_san_pham_ten` (`ten_san_pham`),
  CONSTRAINT `san_pham_ibfk_1` FOREIGN KEY (`ma_danh_muc`) REFERENCES `danh_muc_san_pham` (`ma_danh_muc`),
  CONSTRAINT `san_pham_ibfk_2` FOREIGN KEY (`ma_don_vi`) REFERENCES `don_vi_tinh` (`ma_don_vi`),
  CONSTRAINT `chk_san_pham_gia_ban` CHECK (`gia_ban` >= 0),
  CONSTRAINT `chk_san_pham_ton_toi_thieu` CHECK (`muc_ton_toi_thieu` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 11. so_du_diem
CREATE TABLE IF NOT EXISTS `so_du_diem` (
  `ma_khach_hang` BIGINT NOT NULL,
  `diem_hien_co` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_khach_hang`),
  CONSTRAINT `so_du_diem_ibfk_1` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 12. vai_tro_quyen
CREATE TABLE IF NOT EXISTS `vai_tro_quyen` (
  `ma_vai_tro` BIGINT NOT NULL,
  `ma_quyen` BIGINT NOT NULL,
  PRIMARY KEY (`ma_vai_tro`, `ma_quyen`),
  KEY `ma_quyen` (`ma_quyen`),
  CONSTRAINT `vai_tro_quyen_ibfk_1` FOREIGN KEY (`ma_vai_tro`) REFERENCES `vai_tro` (`ma_vai_tro`),
  CONSTRAINT `vai_tro_quyen_ibfk_2` FOREIGN KEY (`ma_quyen`) REFERENCES `quyen` (`ma_quyen`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 13. voucher_khach_hang
CREATE TABLE IF NOT EXISTS `voucher_khach_hang` (
  `ma_voucher_kh` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_voucher` BIGINT NOT NULL,
  `ma_khach_hang` BIGINT NOT NULL,
  `ngay_nhan` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `trang_thai` ENUM('CHUA_DUNG', 'DA_DUNG', 'HET_HAN') NOT NULL DEFAULT 'CHUA_DUNG',
  PRIMARY KEY (`ma_voucher_kh`),
  UNIQUE KEY `uk_voucher_kh` (`ma_voucher`, `ma_khach_hang`),
  KEY `ma_khach_hang` (`ma_khach_hang`),
  CONSTRAINT `voucher_khach_hang_ibfk_1` FOREIGN KEY (`ma_voucher`) REFERENCES `voucher` (`ma_voucher`),
  CONSTRAINT `voucher_khach_hang_ibfk_2` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 14. cua_hang
CREATE TABLE IF NOT EXISTS `cua_hang` (
  `ma_cua_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khu_vuc` BIGINT NOT NULL,
  `ma_cua_hang_cha` BIGINT DEFAULT NULL,
  `ma_cua_hang_code` VARCHAR(30) NOT NULL,
  `ten_cua_hang` VARCHAR(150) NOT NULL,
  `dia_chi` VARCHAR(255) NOT NULL,
  `so_dien_thoai` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(120) DEFAULT NULL,
  `ngay_khai_truong` DATE DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'TAM_NGUNG', 'DONG_CUA') NOT NULL DEFAULT 'HOAT_DONG',
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_cua_hang`),
  UNIQUE KEY `ma_cua_hang_code` (`ma_cua_hang_code`),
  KEY `fk_cua_hang_khu_vuc` (`ma_khu_vuc`),
  KEY `fk_cua_hang_cha` (`ma_cua_hang_cha`),
  CONSTRAINT `fk_cua_hang_cha` FOREIGN KEY (`ma_cua_hang_cha`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `fk_cua_hang_khu_vuc` FOREIGN KEY (`ma_khu_vuc`) REFERENCES `khu_vuc` (`ma_khu_vuc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 15. san_pham_nha_cung_cap
CREATE TABLE IF NOT EXISTS `san_pham_nha_cung_cap` (
  `ma_san_pham` BIGINT NOT NULL,
  `ma_nha_cung_cap` BIGINT NOT NULL,
  `ma_san_pham_ncc` VARCHAR(80) DEFAULT NULL,
  `gia_nhap_tham_khao` DECIMAL(18,2) DEFAULT NULL,
  `thoi_gian_giao_du_kien` INT DEFAULT NULL,
  PRIMARY KEY (`ma_san_pham`, `ma_nha_cung_cap`),
  KEY `ma_nha_cung_cap` (`ma_nha_cung_cap`),
  CONSTRAINT `san_pham_nha_cung_cap_ibfk_1` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `san_pham_nha_cung_cap_ibfk_2` FOREIGN KEY (`ma_nha_cung_cap`) REFERENCES `nha_cung_cap` (`ma_nha_cung_cap`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 16. ca_lam_viec
CREATE TABLE IF NOT EXISTS `ca_lam_viec` (
  `ma_ca` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_cua_hang` BIGINT NOT NULL,
  `ten_ca` VARCHAR(80) NOT NULL,
  `gio_bat_dau` TIME NOT NULL,
  `gio_ket_thuc` TIME NOT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_ca`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  CONSTRAINT `ca_lam_viec_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 17. kho
CREATE TABLE IF NOT EXISTS `kho` (
  `ma_kho` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_kho_code` VARCHAR(30) NOT NULL,
  `ten_kho` VARCHAR(150) NOT NULL,
  `dia_chi` VARCHAR(255) DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'TAM_NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  PRIMARY KEY (`ma_kho`),
  UNIQUE KEY `ma_cua_hang` (`ma_cua_hang`),
  UNIQUE KEY `ma_kho_code` (`ma_kho_code`),
  CONSTRAINT `fk_kho_cua_hang` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 18. nhan_vien
CREATE TABLE IF NOT EXISTS `nhan_vien` (
  `ma_nhan_vien` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_cua_hang` BIGINT DEFAULT NULL,
  `ma_nhan_vien_code` VARCHAR(30) NOT NULL,
  `ho_ten` VARCHAR(150) NOT NULL,
  `ngay_sinh` DATE DEFAULT NULL,
  `gioi_tinh` ENUM('NAM', 'NU', 'KHAC') DEFAULT NULL,
  `so_dien_thoai` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(120) DEFAULT NULL,
  `dia_chi` VARCHAR(255) DEFAULT NULL,
  `ngay_vao_lam` DATE DEFAULT NULL,
  `trang_thai` ENUM('DANG_LAM', 'TAM_NGHI', 'DA_NGHI') NOT NULL DEFAULT 'DANG_LAM',
  PRIMARY KEY (`ma_nhan_vien`),
  UNIQUE KEY `ma_nhan_vien_code` (`ma_nhan_vien_code`),
  KEY `idx_nhan_vien_cua_hang` (`ma_cua_hang`),
  CONSTRAINT `nhan_vien_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 19. lo_hang
CREATE TABLE IF NOT EXISTS `lo_hang` (
  `ma_lo_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_kho` BIGINT NOT NULL,
  `ma_lo_code` VARCHAR(80) NOT NULL,
  `ngay_san_xuat` DATE DEFAULT NULL,
  `han_su_dung` DATE DEFAULT NULL,
  `ngay_nhap` DATE NOT NULL,
  `trang_thai` ENUM('DANG_SU_DUNG', 'CHO_XU_LY', 'DA_XU_LY') NOT NULL DEFAULT 'DANG_SU_DUNG',
  PRIMARY KEY (`ma_lo_hang`),
  UNIQUE KEY `uk_lo_kho` (`ma_kho`, `ma_san_pham`, `ma_lo_code`),
  KEY `ma_san_pham` (`ma_san_pham`),
  CONSTRAINT `lo_hang_ibfk_1` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `lo_hang_ibfk_2` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 20. phieu_nhap
CREATE TABLE IF NOT EXISTS `phieu_nhap` (
  `ma_phieu_nhap` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_nha_cung_cap` BIGINT DEFAULT NULL,
  `ma_nhan_vien` BIGINT NOT NULL,
  `loai_nhap` ENUM('MUA_NCC', 'DIEU_CHUYEN', 'KHAC') NOT NULL,
  `so_chung_tu` VARCHAR(50) NOT NULL,
  `ngay_nhap` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `tong_tien` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('NHAP', 'DA_XAC_NHAN', 'HUY') NOT NULL DEFAULT 'NHAP',
  PRIMARY KEY (`ma_phieu_nhap`),
  UNIQUE KEY `so_chung_tu` (`so_chung_tu`),
  KEY `ma_kho` (`ma_kho`),
  KEY `ma_nha_cung_cap` (`ma_nha_cung_cap`),
  KEY `ma_nhan_vien` (`ma_nhan_vien`),
  CONSTRAINT `phieu_nhap_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_nhap_ibfk_2` FOREIGN KEY (`ma_nha_cung_cap`) REFERENCES `nha_cung_cap` (`ma_nha_cung_cap`),
  CONSTRAINT `phieu_nhap_ibfk_3` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhan_vien` (`ma_nhan_vien`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 21. phieu_xuat
CREATE TABLE IF NOT EXISTS `phieu_xuat` (
  `ma_phieu_xuat` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_nhan_vien` BIGINT NOT NULL,
  `loai_xuat` ENUM('BAN_HANG', 'DIEU_CHUYEN', 'HANG_HONG', 'HET_HAN', 'KHAC') NOT NULL,
  `so_chung_tu` VARCHAR(50) NOT NULL,
  `ngay_xuat` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ly_do` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('NHAP', 'DA_XAC_NHAN', 'HUY') NOT NULL DEFAULT 'NHAP',
  PRIMARY KEY (`ma_phieu_xuat`),
  UNIQUE KEY `so_chung_tu` (`so_chung_tu`),
  KEY `ma_kho` (`ma_kho`),
  KEY `ma_nhan_vien` (`ma_nhan_vien`),
  CONSTRAINT `phieu_xuat_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_xuat_ibfk_2` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhan_vien` (`ma_nhan_vien`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 22. tai_khoan
CREATE TABLE IF NOT EXISTS `tai_khoan` (
  `ma_tai_khoan` BIGINT NOT NULL AUTO_INCREMENT,
  `ten_dang_nhap` VARCHAR(80) NOT NULL,
  `mat_khau_hash` VARCHAR(255) NOT NULL,
  `ma_nhan_vien` BIGINT DEFAULT NULL,
  `ma_khach_hang` BIGINT DEFAULT NULL,
  `trang_thai` ENUM('CHO_KICH_HOAT', 'HOAT_DONG', 'BI_KHOA', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  `doi_mat_khau_lan_dau` TINYINT(1) NOT NULL DEFAULT '1',
  `dang_nhap_cuoi` DATETIME DEFAULT NULL,
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_tai_khoan`),
  UNIQUE KEY `ten_dang_nhap` (`ten_dang_nhap`),
  UNIQUE KEY `ma_nhan_vien` (`ma_nhan_vien`),
  UNIQUE KEY `ma_khach_hang` (`ma_khach_hang`),
  CONSTRAINT `tai_khoan_ibfk_1` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhan_vien` (`ma_nhan_vien`),
  CONSTRAINT `tai_khoan_ibfk_2` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`),
  CONSTRAINT `chk_tai_khoan_chu_so_huu` CHECK ((`ma_nhan_vien` IS NULL) <> (`ma_khach_hang` IS NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 23. bien_dong_ton_kho
CREATE TABLE IF NOT EXISTS `bien_dong_ton_kho` (
  `ma_bien_dong` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `loai_bien_dong` ENUM('NHAP', 'XUAT', 'BAN', 'HOAN_TRA', 'HAO_HUT', 'HANG_HONG', 'DIEU_CHINH') NOT NULL,
  `so_luong_thay_doi` DECIMAL(18,3) NOT NULL,
  `ton_sau` DECIMAL(18,3) NOT NULL,
  `loai_chung_tu` VARCHAR(30) NOT NULL,
  `ma_chung_tu` VARCHAR(50) NOT NULL,
  `thoi_diem` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_bien_dong`),
  KEY `idx_bien_dong_sp` (`ma_kho`, `ma_san_pham`, `thoi_diem`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `bien_dong_ton_kho_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `bien_dong_ton_kho_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `bien_dong_ton_kho_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 24. ton_kho
CREATE TABLE IF NOT EXISTS `ton_kho` (
  `ma_ton_kho` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `ma_lo_hang_khoa` BIGINT GENERATED ALWAYS AS (ifnull(`ma_lo_hang`,0)) STORED,
  `so_luong` DECIMAL(18,3) NOT NULL DEFAULT '0.000',
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_ton_kho`),
  UNIQUE KEY `uk_ton_kho_kho_sp_lo` (`ma_kho`, `ma_san_pham`, `ma_lo_hang_khoa`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  KEY `idx_ton_kho_sp` (`ma_san_pham`),
  CONSTRAINT `ton_kho_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `ton_kho_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ton_kho_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`),
  CONSTRAINT `chk_ton_kho_so_luong` CHECK (`so_luong` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 25. cong_no_ncc
CREATE TABLE IF NOT EXISTS `cong_no_ncc` (
  `ma_cong_no` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_nha_cung_cap` BIGINT NOT NULL,
  `ma_phieu_nhap` BIGINT NOT NULL,
  `tong_phai_tra` DECIMAL(18,2) NOT NULL,
  `da_thanh_toan` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `con_phai_tra` DECIMAL(18,2) NOT NULL,
  `trang_thai` ENUM('CHUA_THANH_TOAN', 'THANH_TOAN_MOT_PHAN', 'DA_THANH_TOAN') NOT NULL DEFAULT 'CHUA_THANH_TOAN',
  PRIMARY KEY (`ma_cong_no`),
  UNIQUE KEY `ma_phieu_nhap` (`ma_phieu_nhap`),
  KEY `ma_nha_cung_cap` (`ma_nha_cung_cap`),
  CONSTRAINT `cong_no_ncc_ibfk_1` FOREIGN KEY (`ma_nha_cung_cap`) REFERENCES `nha_cung_cap` (`ma_nha_cung_cap`),
  CONSTRAINT `cong_no_ncc_ibfk_2` FOREIGN KEY (`ma_phieu_nhap`) REFERENCES `phieu_nhap` (`ma_phieu_nhap`),
  CONSTRAINT `chk_cong_no_ncc_so_tien` CHECK (`tong_phai_tra` >= 0 AND `da_thanh_toan` >= 0 AND `da_thanh_toan` <= `tong_phai_tra` AND `con_phai_tra` >= 0 AND `con_phai_tra` = `tong_phai_tra` - `da_thanh_toan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 26. ct_phieu_nhap
CREATE TABLE IF NOT EXISTS `ct_phieu_nhap` (
  `ma_ct_nhap` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_phieu_nhap` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `so_luong` DECIMAL(18,3) NOT NULL,
  `don_gia` DECIMAL(18,2) NOT NULL,
  `thanh_tien` DECIMAL(18,2) NOT NULL,
  PRIMARY KEY (`ma_ct_nhap`),
  KEY `ma_phieu_nhap` (`ma_phieu_nhap`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_phieu_nhap_ibfk_1` FOREIGN KEY (`ma_phieu_nhap`) REFERENCES `phieu_nhap` (`ma_phieu_nhap`),
  CONSTRAINT `ct_phieu_nhap_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_phieu_nhap_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`),
  CONSTRAINT `chk_ct_phieu_nhap_so_luong` CHECK (`so_luong` > 0 AND `don_gia` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 27. ct_phieu_xuat
CREATE TABLE IF NOT EXISTS `ct_phieu_xuat` (
  `ma_ct_xuat` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_phieu_xuat` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `so_luong` DECIMAL(18,3) NOT NULL,
  PRIMARY KEY (`ma_ct_xuat`),
  KEY `ma_phieu_xuat` (`ma_phieu_xuat`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_phieu_xuat_ibfk_1` FOREIGN KEY (`ma_phieu_xuat`) REFERENCES `phieu_xuat` (`ma_phieu_xuat`),
  CONSTRAINT `ct_phieu_xuat_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_phieu_xuat_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`),
  CONSTRAINT `chk_ct_phieu_xuat_so_luong` CHECK (`so_luong` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 28. ca_lam_thuc_te
CREATE TABLE IF NOT EXISTS `ca_lam_thuc_te` (
  `ma_ca_lam` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_ca` BIGINT NOT NULL,
  `ma_nhan_vien` BIGINT NOT NULL,
  `ngay_lam` DATE NOT NULL,
  `tien_dau_ca` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `tien_thuc_te` DECIMAL(18,2) DEFAULT NULL,
  `tien_ky_vong` DECIMAL(18,2) DEFAULT NULL,
  `chenh_lech` DECIMAL(18,2) DEFAULT NULL,
  `ly_do_chenh_lech` VARCHAR(500) DEFAULT NULL,
  `ma_xac_nhan` BIGINT DEFAULT NULL,
  `bat_dau_luc` DATETIME DEFAULT NULL,
  `ket_thuc_luc` DATETIME DEFAULT NULL,
  `cho_phep_cham_bu` TINYINT(1) NOT NULL DEFAULT 0,
  `trang_thai` ENUM('DANG_MO', 'CHO_XAC_NHAN', 'DA_DONG') NOT NULL DEFAULT 'DANG_MO',
  PRIMARY KEY (`ma_ca_lam`),
  KEY `ma_ca` (`ma_ca`),
  KEY `ma_nhan_vien` (`ma_nhan_vien`),
  KEY `ma_xac_nhan` (`ma_xac_nhan`),
  CONSTRAINT `ca_lam_thuc_te_ibfk_1` FOREIGN KEY (`ma_ca`) REFERENCES `ca_lam_viec` (`ma_ca`),
  CONSTRAINT `ca_lam_thuc_te_ibfk_2` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhan_vien` (`ma_nhan_vien`),
  CONSTRAINT `ca_lam_thuc_te_ibfk_3` FOREIGN KEY (`ma_xac_nhan`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `lich_su_chinh_sua_cong` (
  `ma_lich_su` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_ca_lam` BIGINT NOT NULL,
  `truong_duoc_sua` ENUM('BAT_DAU', 'KET_THUC') NOT NULL,
  `gio_cu` DATETIME DEFAULT NULL,
  `gio_moi` DATETIME NOT NULL,
  `ly_do` VARCHAR(500) NOT NULL,
  `ma_nguoi_sua` BIGINT NOT NULL,
  `trang_thai_yeu_cau` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'DA_DUYET',
  `ma_nguoi_duyet` BIGINT DEFAULT NULL,
  `xu_ly_luc` DATETIME DEFAULT NULL,
  `ghi_chu_duyet` VARCHAR(500) DEFAULT NULL,
  `sua_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_lich_su`),
  KEY `idx_lich_su_cong_ca` (`ma_ca_lam`),
  CONSTRAINT `fk_lich_su_cong_ca` FOREIGN KEY (`ma_ca_lam`) REFERENCES `ca_lam_thuc_te` (`ma_ca_lam`),
  CONSTRAINT `fk_lich_su_cong_tai_khoan` FOREIGN KEY (`ma_nguoi_sua`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
  ,CONSTRAINT `fk_lich_su_cong_nguoi_duyet` FOREIGN KEY (`ma_nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `lich_su_mo_cham_bu` (
  `ma_lich_su` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_ca_lam` BIGINT NOT NULL,
  `cho_phep` TINYINT(1) NOT NULL,
  `ly_do` VARCHAR(500) NOT NULL,
  `ma_admin` BIGINT NOT NULL,
  `thuc_hien_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_lich_su`),
  KEY `idx_lich_su_mo_cham_bu_ca` (`ma_ca_lam`),
  CONSTRAINT `fk_lich_su_mo_cham_bu_ca` FOREIGN KEY (`ma_ca_lam`) REFERENCES `ca_lam_thuc_te` (`ma_ca_lam`),
  CONSTRAINT `fk_lich_su_mo_cham_bu_admin` FOREIGN KEY (`ma_admin`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 29. cau_hinh_he_thong
CREATE TABLE IF NOT EXISTS `cau_hinh_he_thong` (
  `ma_cau_hinh` BIGINT NOT NULL AUTO_INCREMENT,
  `khoa_cau_hinh` VARCHAR(100) NOT NULL,
  `gia_tri` TEXT DEFAULT NULL,
  `mo_ta` VARCHAR(500) DEFAULT NULL,
  `cap_nhat_boi` BIGINT DEFAULT NULL,
  `cap_nhat_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_cau_hinh`),
  UNIQUE KEY `khoa_cau_hinh` (`khoa_cau_hinh`),
  KEY `cap_nhat_boi` (`cap_nhat_boi`),
  CONSTRAINT `cau_hinh_he_thong_ibfk_1` FOREIGN KEY (`cap_nhat_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 30. cau_hinh_tich_diem
CREATE TABLE IF NOT EXISTS `cau_hinh_tich_diem` (
  `ma_cau_hinh` BIGINT NOT NULL AUTO_INCREMENT,
  `ty_le_tich_diem` DECIMAL(10,4) NOT NULL,
  `gia_tri_mot_diem` DECIMAL(18,2) NOT NULL DEFAULT '1.00',
  `ngay_het_han_thang` INT NOT NULL,
  `diem_toi_thieu_doi` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `nguoi_tao` BIGINT NOT NULL,
  `nguoi_duyet` BIGINT DEFAULT NULL,
  `hieu_luc_tu` DATETIME NOT NULL,
  `hieu_luc_den` DATETIME DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DANG_AP_DUNG', 'HET_HIEU_LUC', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  PRIMARY KEY (`ma_cau_hinh`),
  KEY `nguoi_tao` (`nguoi_tao`),
  KEY `nguoi_duyet` (`nguoi_duyet`),
  CONSTRAINT `cau_hinh_tich_diem_ibfk_1` FOREIGN KEY (`nguoi_tao`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `cau_hinh_tich_diem_ibfk_2` FOREIGN KEY (`nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 31. chuong_trinh_khuyen_mai
CREATE TABLE IF NOT EXISTS `chuong_trinh_khuyen_mai` (
  `ma_khuyen_mai` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khuyen_mai_code` VARCHAR(40) NOT NULL,
  `ten_khuyen_mai` VARCHAR(180) NOT NULL,
  `mo_ta` TEXT DEFAULT NULL,
  `loai_giam` ENUM('PHAN_TRAM', 'SO_TIEN') NOT NULL,
  `gia_tri_giam` DECIMAL(18,2) NOT NULL,
  `giam_toi_da` DECIMAL(18,2) DEFAULT NULL,
  `ngan_sach` DECIMAL(18,2) DEFAULT NULL,
  `don_toi_thieu` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `bat_dau` DATETIME NOT NULL,
  `ket_thuc` DATETIME NOT NULL,
  `nguoi_tao` BIGINT NOT NULL,
  `nguoi_duyet` BIGINT DEFAULT NULL,
  `trang_thai` ENUM('NHAP', 'CHO_DUYET', 'DA_DUYET', 'DANG_AP_DUNG', 'KET_THUC', 'TU_CHOI', 'HUY') NOT NULL DEFAULT 'NHAP',
  PRIMARY KEY (`ma_khuyen_mai`),
  UNIQUE KEY `ma_khuyen_mai_code` (`ma_khuyen_mai_code`),
  KEY `nguoi_tao` (`nguoi_tao`),
  KEY `nguoi_duyet` (`nguoi_duyet`),
  CONSTRAINT `chuong_trinh_khuyen_mai_ibfk_1` FOREIGN KEY (`nguoi_tao`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `chuong_trinh_khuyen_mai_ibfk_2` FOREIGN KEY (`nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 32. de_nghi_chi_phi
CREATE TABLE IF NOT EXISTS `de_nghi_chi_phi` (
  `ma_de_nghi_chi` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_nguoi_de_nghi` BIGINT NOT NULL,
  `ma_ke_toan_kiem_tra` BIGINT DEFAULT NULL,
  `ma_nguoi_duyet` BIGINT DEFAULT NULL,
  `so_de_nghi` VARCHAR(50) NOT NULL,
  `noi_dung` VARCHAR(500) NOT NULL,
  `so_tien_de_xuat` DECIMAL(18,2) NOT NULL,
  `chung_tu_minh_chung` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('CHO_KIEM_TRA', 'CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_THANH_TOAN') NOT NULL DEFAULT 'CHO_KIEM_TRA',
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_de_nghi_chi`),
  UNIQUE KEY `so_de_nghi` (`so_de_nghi`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_nguoi_de_nghi` (`ma_nguoi_de_nghi`),
  KEY `ma_ke_toan_kiem_tra` (`ma_ke_toan_kiem_tra`),
  KEY `ma_nguoi_duyet` (`ma_nguoi_duyet`),
  CONSTRAINT `de_nghi_chi_phi_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `de_nghi_chi_phi_ibfk_2` FOREIGN KEY (`ma_nguoi_de_nghi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `de_nghi_chi_phi_ibfk_3` FOREIGN KEY (`ma_ke_toan_kiem_tra`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `de_nghi_chi_phi_ibfk_4` FOREIGN KEY (`ma_nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 33. de_nghi_nhap_hang
CREATE TABLE IF NOT EXISTS `de_nghi_nhap_hang` (
  `ma_de_nghi` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_nguoi_de_nghi` BIGINT NOT NULL,
  `ma_nguoi_duyet` BIGINT DEFAULT NULL,
  `so_de_nghi` VARCHAR(50) NOT NULL,
  `ngay_de_nghi` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_TAO_DON', 'HUY') NOT NULL DEFAULT 'CHO_DUYET',
  `ly_do` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_de_nghi`),
  UNIQUE KEY `so_de_nghi` (`so_de_nghi`),
  KEY `ma_kho` (`ma_kho`),
  KEY `ma_nguoi_de_nghi` (`ma_nguoi_de_nghi`),
  KEY `ma_nguoi_duyet` (`ma_nguoi_duyet`),
  CONSTRAINT `de_nghi_nhap_hang_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `de_nghi_nhap_hang_ibfk_2` FOREIGN KEY (`ma_nguoi_de_nghi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `de_nghi_nhap_hang_ibfk_3` FOREIGN KEY (`ma_nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 34. de_xuat_phe_duyet
CREATE TABLE IF NOT EXISTS `de_xuat_phe_duyet` (
  `ma_de_xuat` BIGINT NOT NULL AUTO_INCREMENT,
  `loai_de_xuat` VARCHAR(80) NOT NULL,
  `bang_tham_chieu` VARCHAR(80) NOT NULL,
  `ma_ban_ghi` BIGINT NOT NULL,
  `ma_nguoi_de_xuat` BIGINT NOT NULL,
  `ma_nguoi_phe_duyet` BIGINT DEFAULT NULL,
  `noi_dung` TEXT NOT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'HUY') NOT NULL DEFAULT 'CHO_DUYET',
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `xu_ly_luc` DATETIME DEFAULT NULL,
  PRIMARY KEY (`ma_de_xuat`),
  KEY `ma_nguoi_de_xuat` (`ma_nguoi_de_xuat`),
  KEY `ma_nguoi_phe_duyet` (`ma_nguoi_phe_duyet`),
  CONSTRAINT `de_xuat_phe_duyet_ibfk_1` FOREIGN KEY (`ma_nguoi_de_xuat`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `de_xuat_phe_duyet_ibfk_2` FOREIGN KEY (`ma_nguoi_phe_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `lich_su_tu_choi_de_xuat` (
  `ma_lich_su` BIGINT NOT NULL AUTO_INCREMENT,
  `loai_de_xuat` VARCHAR(40) NOT NULL,
  `ma_ban_ghi` BIGINT NOT NULL,
  `ma_nguoi_tu_choi` BIGINT NOT NULL,
  `ly_do` VARCHAR(1000) NOT NULL,
  `tu_choi_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_lich_su`),
  KEY `idx_tu_choi_de_xuat` (`loai_de_xuat`, `ma_ban_ghi`, `tu_choi_luc`),
  CONSTRAINT `lich_su_tu_choi_de_xuat_ibfk_1` FOREIGN KEY (`ma_nguoi_tu_choi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 35. hang_thanh_vien
CREATE TABLE IF NOT EXISTS `hang_thanh_vien` (
  `ma_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hang_code` VARCHAR(30) NOT NULL,
  `ten_hang` VARCHAR(80) NOT NULL,
  `chi_tieu_toi_thieu` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `quyen_loi` TEXT DEFAULT NULL,
  `trang_thai` ENUM('HOAT_DONG', 'NGUNG') NOT NULL DEFAULT 'HOAT_DONG',
  `nguoi_tao` BIGINT NOT NULL,
  `nguoi_duyet` BIGINT DEFAULT NULL,
  PRIMARY KEY (`ma_hang`),
  UNIQUE KEY `ma_hang_code` (`ma_hang_code`),
  KEY `nguoi_tao` (`nguoi_tao`),
  KEY `nguoi_duyet` (`nguoi_duyet`),
  CONSTRAINT `hang_thanh_vien_ibfk_1` FOREIGN KEY (`nguoi_tao`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `hang_thanh_vien_ibfk_2` FOREIGN KEY (`nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 36. ke_hoach_doanh_thu
CREATE TABLE IF NOT EXISTS `ke_hoach_doanh_thu` (
  `ma_ke_hoach` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khu_vuc` BIGINT DEFAULT NULL,
  `ma_cua_hang` BIGINT DEFAULT NULL,
  `cap_ke_hoach` ENUM('TOAN_CHUOI', 'KHU_VUC', 'CUA_HANG') NOT NULL,
  `chu_ky` ENUM('QUY', 'NAM') NOT NULL,
  `nam` INT NOT NULL,
  `quy` TINYINT DEFAULT NULL,
  `so_tien_muc_tieu` DECIMAL(18,2) NOT NULL,
  `ma_nguoi_lap` BIGINT NOT NULL,
  `ma_nguoi_duyet` BIGINT DEFAULT NULL,
  `ma_ke_hoach_cha` BIGINT DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DIEU_CHINH') NOT NULL DEFAULT 'CHO_DUYET',
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_ke_hoach`),
  KEY `ma_khu_vuc` (`ma_khu_vuc`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_nguoi_lap` (`ma_nguoi_lap`),
  KEY `ma_nguoi_duyet` (`ma_nguoi_duyet`),
  KEY `ma_ke_hoach_cha` (`ma_ke_hoach_cha`),
  CONSTRAINT `ke_hoach_doanh_thu_ibfk_1` FOREIGN KEY (`ma_khu_vuc`) REFERENCES `khu_vuc` (`ma_khu_vuc`),
  CONSTRAINT `ke_hoach_doanh_thu_ibfk_2` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `ke_hoach_doanh_thu_ibfk_3` FOREIGN KEY (`ma_nguoi_lap`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `ke_hoach_doanh_thu_ibfk_4` FOREIGN KEY (`ma_nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `ke_hoach_doanh_thu_ibfk_5` FOREIGN KEY (`ma_ke_hoach_cha`) REFERENCES `ke_hoach_doanh_thu` (`ma_ke_hoach`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 37. lich_sao_luu
CREATE TABLE IF NOT EXISTS `lich_sao_luu` (
  `ma_sao_luu` BIGINT NOT NULL AUTO_INCREMENT,
  `ten_tep_sao_luu` VARCHAR(180) NOT NULL,
  `duong_dan` VARCHAR(500) NOT NULL,
  `loai_sao_luu` ENUM('THU_CONG', 'TU_DONG') NOT NULL,
  `trang_thai` ENUM('DANG_TAO', 'THANH_CONG', 'THAT_BAI') NOT NULL,
  `thuc_hien_boi` BIGINT DEFAULT NULL,
  `thoi_gian` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_sao_luu`),
  KEY `thuc_hien_boi` (`thuc_hien_boi`),
  CONSTRAINT `lich_sao_luu_ibfk_1` FOREIGN KEY (`thuc_hien_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 38. lich_su_gia_ban
CREATE TABLE IF NOT EXISTS `lich_su_gia_ban` (
  `ma_lich_su_gia` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_san_pham` BIGINT NOT NULL,
  `gia_cu` DECIMAL(18,2) NOT NULL,
  `gia_moi` DECIMAL(18,2) NOT NULL,
  `hieu_luc_tu` DATETIME NOT NULL,
  `ly_do` VARCHAR(500) DEFAULT NULL,
  `tao_boi` BIGINT NOT NULL,
  `phe_duyet_boi` BIGINT DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  `tao_luc` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_lich_su_gia`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `tao_boi` (`tao_boi`),
  KEY `phe_duyet_boi` (`phe_duyet_boi`),
  CONSTRAINT `lich_su_gia_ban_ibfk_1` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `lich_su_gia_ban_ibfk_2` FOREIGN KEY (`tao_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `lich_su_gia_ban_ibfk_3` FOREIGN KEY (`phe_duyet_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 39. nhat_ky_dang_nhap
CREATE TABLE IF NOT EXISTS `nhat_ky_dang_nhap` (
  `ma_nhat_ky` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tai_khoan` BIGINT DEFAULT NULL,
  `ten_dang_nhap` VARCHAR(80) NOT NULL,
  `dia_chi_ip` VARCHAR(45) DEFAULT NULL,
  `thiet_bi` VARCHAR(255) DEFAULT NULL,
  `ket_qua` ENUM('THANH_CONG', 'THAT_BAI', 'BI_CHAN') NOT NULL,
  `thoi_gian` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_nhat_ky`),
  KEY `ma_tai_khoan` (`ma_tai_khoan`),
  KEY `idx_login_time` (`thoi_gian`),
  CONSTRAINT `nhat_ky_dang_nhap_ibfk_1` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 40. nhat_ky_hoat_dong
CREATE TABLE IF NOT EXISTS `nhat_ky_hoat_dong` (
  `ma_nhat_ky` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tai_khoan` BIGINT DEFAULT NULL,
  `hanh_dong` VARCHAR(100) NOT NULL,
  `doi_tuong` VARCHAR(100) NOT NULL,
  `ma_doi_tuong` BIGINT DEFAULT NULL,
  `du_lieu_truoc` JSON DEFAULT NULL,
  `du_lieu_sau` JSON DEFAULT NULL,
  `dia_chi_ip` VARCHAR(45) DEFAULT NULL,
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_nhat_ky`),
  KEY `ma_tai_khoan` (`ma_tai_khoan`),
  KEY `idx_audit_time` (`tao_luc`),
  KEY `idx_audit_object` (`doi_tuong`, `ma_doi_tuong`),
  CONSTRAINT `nhat_ky_hoat_dong_ibfk_1` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 41. phien_dang_nhap
CREATE TABLE IF NOT EXISTS `phien_dang_nhap` (
  `ma_phien` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tai_khoan` BIGINT NOT NULL,
  `ma_truy_cap_ma_hoa` VARCHAR(255) NOT NULL,
  `bat_dau_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `het_han_luc` DATETIME NOT NULL,
  `ket_thuc_luc` DATETIME DEFAULT NULL,
  `trang_thai` ENUM('DANG_HOAT_DONG', 'DA_KET_THUC', 'HET_HAN') NOT NULL DEFAULT 'DANG_HOAT_DONG',
  PRIMARY KEY (`ma_phien`),
  UNIQUE KEY `ma_truy_cap_ma_hoa` (`ma_truy_cap_ma_hoa`),
  KEY `idx_phien_tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phien_dang_nhap_ibfk_1` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 42. phieu_chi
CREATE TABLE IF NOT EXISTS `phieu_chi` (
  `ma_phieu_chi` BIGINT NOT NULL AUTO_INCREMENT,
  `so_phieu_chi` VARCHAR(50) NOT NULL,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_nguoi_lap` BIGINT NOT NULL,
  `loai_chi` ENUM('NHA_CUNG_CAP', 'CHI_PHI_HOAT_DONG', 'HOAN_TIEN', 'KHAC') NOT NULL,
  `so_tien` DECIMAL(18,2) NOT NULL,
  `phuong_thuc` ENUM('CHUYEN_KHOAN', 'TIEN_MAT') NOT NULL,
  `ngay_chi` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `noi_dung` VARCHAR(500) DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'DA_CHI', 'HUY') NOT NULL DEFAULT 'CHO_DUYET',
  PRIMARY KEY (`ma_phieu_chi`),
  UNIQUE KEY `so_phieu_chi` (`so_phieu_chi`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_nguoi_lap` (`ma_nguoi_lap`),
  CONSTRAINT `phieu_chi_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `phieu_chi_ibfk_2` FOREIGN KEY (`ma_nguoi_lap`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 43. phieu_dieu_chuyen
CREATE TABLE IF NOT EXISTS `phieu_dieu_chuyen` (
  `ma_dieu_chuyen` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho_xuat` BIGINT NOT NULL,
  `ma_kho_nhan` BIGINT NOT NULL,
  `ma_yeu_cau_boi` BIGINT NOT NULL,
  `ma_duyet_boi` BIGINT DEFAULT NULL,
  `ma_xuat_boi` BIGINT DEFAULT NULL,
  `ma_nhan_boi` BIGINT DEFAULT NULL,
  `so_phieu` VARCHAR(50) NOT NULL,
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `xuat_luc` DATETIME DEFAULT NULL,
  `nhan_luc` DATETIME DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'DANG_VAN_CHUYEN', 'DA_NHAN', 'CHO_XU_LY_CHENH_LECH', 'TU_CHOI', 'HUY') NOT NULL DEFAULT 'CHO_DUYET',
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_dieu_chuyen`),
  UNIQUE KEY `so_phieu` (`so_phieu`),
  KEY `ma_kho_xuat` (`ma_kho_xuat`),
  KEY `ma_kho_nhan` (`ma_kho_nhan`),
  KEY `ma_yeu_cau_boi` (`ma_yeu_cau_boi`),
  KEY `ma_duyet_boi` (`ma_duyet_boi`),
  KEY `ma_xuat_boi` (`ma_xuat_boi`),
  KEY `ma_nhan_boi` (`ma_nhan_boi`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_1` FOREIGN KEY (`ma_kho_xuat`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_2` FOREIGN KEY (`ma_kho_nhan`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_3` FOREIGN KEY (`ma_yeu_cau_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_4` FOREIGN KEY (`ma_duyet_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_5` FOREIGN KEY (`ma_xuat_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_dieu_chuyen_ibfk_6` FOREIGN KEY (`ma_nhan_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 44. phieu_hang_hong
CREATE TABLE IF NOT EXISTS `phieu_hang_hong` (
  `ma_hang_hong` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_tao_boi` BIGINT NOT NULL,
  `ma_duyet_boi` BIGINT DEFAULT NULL,
  `so_phieu` VARCHAR(50) NOT NULL,
  `ngay_lap` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ly_do` VARCHAR(500) NOT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  PRIMARY KEY (`ma_hang_hong`),
  UNIQUE KEY `so_phieu` (`so_phieu`),
  KEY `ma_kho` (`ma_kho`),
  KEY `ma_tao_boi` (`ma_tao_boi`),
  KEY `ma_duyet_boi` (`ma_duyet_boi`),
  CONSTRAINT `phieu_hang_hong_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_hang_hong_ibfk_2` FOREIGN KEY (`ma_tao_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_hang_hong_ibfk_3` FOREIGN KEY (`ma_duyet_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 45. phieu_kiem_ke
CREATE TABLE IF NOT EXISTS `phieu_kiem_ke` (
  `ma_kiem_ke` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kho` BIGINT NOT NULL,
  `ma_tao_boi` BIGINT NOT NULL,
  `ma_duyet_boi` BIGINT DEFAULT NULL,
  `so_phieu` VARCHAR(50) NOT NULL,
  `ngay_kiem_ke` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `trang_thai` ENUM('NHAP', 'CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'NHAP',
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_kiem_ke`),
  UNIQUE KEY `so_phieu` (`so_phieu`),
  KEY `ma_kho` (`ma_kho`),
  KEY `ma_tao_boi` (`ma_tao_boi`),
  KEY `ma_duyet_boi` (`ma_duyet_boi`),
  CONSTRAINT `phieu_kiem_ke_ibfk_1` FOREIGN KEY (`ma_kho`) REFERENCES `kho` (`ma_kho`),
  CONSTRAINT `phieu_kiem_ke_ibfk_2` FOREIGN KEY (`ma_tao_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_kiem_ke_ibfk_3` FOREIGN KEY (`ma_duyet_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 46. tai_khoan_vai_tro
CREATE TABLE IF NOT EXISTS `tai_khoan_vai_tro` (
  `ma_gan_vai_tro` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tai_khoan` BIGINT NOT NULL,
  `ma_vai_tro` BIGINT NOT NULL,
  `pham_vi_loai` ENUM('TOAN_HE_THONG', 'TOAN_CHUOI', 'KHU_VUC', 'CUA_HANG', 'KHO') NOT NULL DEFAULT 'TOAN_HE_THONG',
  `ma_pham_vi` BIGINT NOT NULL DEFAULT '0',
  PRIMARY KEY (`ma_gan_vai_tro`),
  UNIQUE KEY `uk_tai_khoan_vai_tro_pham_vi` (`ma_tai_khoan`, `ma_vai_tro`, `pham_vi_loai`, `ma_pham_vi`),
  KEY `ma_vai_tro` (`ma_vai_tro`),
  CONSTRAINT `tai_khoan_vai_tro_ibfk_1` FOREIGN KEY (`ma_tai_khoan`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `tai_khoan_vai_tro_ibfk_2` FOREIGN KEY (`ma_vai_tro`) REFERENCES `vai_tro` (`ma_vai_tro`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 47. thanh_toan_ncc
CREATE TABLE IF NOT EXISTS `thanh_toan_ncc` (
  `ma_thanh_toan_ncc` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_cong_no` BIGINT NOT NULL,
  `ma_nguoi_thuc_hien` BIGINT NOT NULL,
  `so_phieu_chi` VARCHAR(50) NOT NULL,
  `so_tien` DECIMAL(18,2) NOT NULL,
  `ngay_thanh_toan` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ma_giao_dich_ngan_hang` VARCHAR(100) DEFAULT NULL,
  `trang_thai` ENUM('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'THAT_BAI') NOT NULL DEFAULT 'CHO_XAC_NHAN',
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_thanh_toan_ncc`),
  UNIQUE KEY `so_phieu_chi` (`so_phieu_chi`),
  KEY `ma_cong_no` (`ma_cong_no`),
  KEY `ma_nguoi_thuc_hien` (`ma_nguoi_thuc_hien`),
  CONSTRAINT `thanh_toan_ncc_ibfk_1` FOREIGN KEY (`ma_cong_no`) REFERENCES `cong_no_ncc` (`ma_cong_no`),
  CONSTRAINT `thanh_toan_ncc_ibfk_2` FOREIGN KEY (`ma_nguoi_thuc_hien`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 48. hoa_don
CREATE TABLE IF NOT EXISTS `hoa_don` (
  `ma_hoa_don` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hoa_don_code` VARCHAR(50) NOT NULL,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_ca_lam` BIGINT NOT NULL,
  `ma_nhan_vien` BIGINT NOT NULL,
  `ma_khach_hang` BIGINT DEFAULT NULL,
  `ngay_lap` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `tong_tien_hang` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `tien_giam` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `diem_su_dung` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `tong_thanh_toan` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `trang_thai` ENUM('CHO_THANH_TOAN', 'DA_THANH_TOAN', 'DA_HUY', 'HOAN_MOT_PHAN', 'DA_HOAN') NOT NULL DEFAULT 'CHO_THANH_TOAN',
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_hoa_don`),
  UNIQUE KEY `ma_hoa_don_code` (`ma_hoa_don_code`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_ca_lam` (`ma_ca_lam`),
  KEY `ma_nhan_vien` (`ma_nhan_vien`),
  KEY `ma_khach_hang` (`ma_khach_hang`),
  CONSTRAINT `hoa_don_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `hoa_don_ibfk_2` FOREIGN KEY (`ma_ca_lam`) REFERENCES `ca_lam_thuc_te` (`ma_ca_lam`),
  CONSTRAINT `hoa_don_ibfk_3` FOREIGN KEY (`ma_nhan_vien`) REFERENCES `nhan_vien` (`ma_nhan_vien`),
  CONSTRAINT `hoa_don_ibfk_4` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`),
  CONSTRAINT `chk_hoa_don_tien` CHECK (`tong_tien_hang` >= 0 AND `tien_giam` >= 0 AND `diem_su_dung` >= 0 AND `tong_thanh_toan` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 49. km_san_pham
CREATE TABLE IF NOT EXISTS `km_san_pham` (
  `ma_khuyen_mai` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  PRIMARY KEY (`ma_khuyen_mai`, `ma_san_pham`),
  KEY `ma_san_pham` (`ma_san_pham`),
  CONSTRAINT `km_san_pham_ibfk_1` FOREIGN KEY (`ma_khuyen_mai`) REFERENCES `chuong_trinh_khuyen_mai` (`ma_khuyen_mai`),
  CONSTRAINT `km_san_pham_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 50. ct_de_nghi_nhap
CREATE TABLE IF NOT EXISTS `ct_de_nghi_nhap` (
  `ma_ct_de_nghi` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_de_nghi` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `so_luong_de_nghi` DECIMAL(18,3) NOT NULL,
  `ghi_chu` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`ma_ct_de_nghi`),
  KEY `ma_de_nghi` (`ma_de_nghi`),
  KEY `ma_san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_de_nghi_nhap_ibfk_1` FOREIGN KEY (`ma_de_nghi`) REFERENCES `de_nghi_nhap_hang` (`ma_de_nghi`),
  CONSTRAINT `ct_de_nghi_nhap_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 51. don_dat_hang_ncc
CREATE TABLE IF NOT EXISTS `don_dat_hang_ncc` (
  `ma_don_dat_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_de_nghi` BIGINT NOT NULL,
  `ma_nha_cung_cap` BIGINT NOT NULL,
  `ma_nguoi_tao` BIGINT NOT NULL,
  `so_don` VARCHAR(50) NOT NULL,
  `ngay_dat` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `tong_tien_du_kien` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `trang_thai` ENUM('MOI_TAO', 'DA_GUI', 'GIAO_MOT_PHAN', 'DA_GIAO_DU', 'CHO_HUY', 'DA_HUY') NOT NULL DEFAULT 'MOI_TAO',
  PRIMARY KEY (`ma_don_dat_hang`),
  UNIQUE KEY `so_don` (`so_don`),
  KEY `ma_de_nghi` (`ma_de_nghi`),
  KEY `ma_nha_cung_cap` (`ma_nha_cung_cap`),
  KEY `ma_nguoi_tao` (`ma_nguoi_tao`),
  CONSTRAINT `don_dat_hang_ncc_ibfk_1` FOREIGN KEY (`ma_de_nghi`) REFERENCES `de_nghi_nhap_hang` (`ma_de_nghi`),
  CONSTRAINT `don_dat_hang_ncc_ibfk_2` FOREIGN KEY (`ma_nha_cung_cap`) REFERENCES `nha_cung_cap` (`ma_nha_cung_cap`),
  CONSTRAINT `don_dat_hang_ncc_ibfk_3` FOREIGN KEY (`ma_nguoi_tao`) REFERENCES `nhan_vien` (`ma_nhan_vien`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 52. lich_su_hang_khach
CREATE TABLE IF NOT EXISTS `lich_su_hang_khach` (
  `ma_lich_su` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khach_hang` BIGINT NOT NULL,
  `ma_hang` BIGINT NOT NULL,
  `tu_ngay` DATETIME NOT NULL,
  `den_ngay` DATETIME DEFAULT NULL,
  `ly_do` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`ma_lich_su`),
  KEY `ma_khach_hang` (`ma_khach_hang`),
  KEY `ma_hang` (`ma_hang`),
  CONSTRAINT `lich_su_hang_khach_ibfk_1` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`),
  CONSTRAINT `lich_su_hang_khach_ibfk_2` FOREIGN KEY (`ma_hang`) REFERENCES `hang_thanh_vien` (`ma_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 53. ct_dieu_chuyen
CREATE TABLE IF NOT EXISTS `ct_dieu_chuyen` (
  `ma_ct_dieu_chuyen` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_dieu_chuyen` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `so_luong_xuat` DECIMAL(18,3) NOT NULL,
  `so_luong_nhan` DECIMAL(18,3) DEFAULT NULL,
  `ly_do_chenh_lech` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_ct_dieu_chuyen`),
  KEY `ma_dieu_chuyen` (`ma_dieu_chuyen`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_dieu_chuyen_ibfk_1` FOREIGN KEY (`ma_dieu_chuyen`) REFERENCES `phieu_dieu_chuyen` (`ma_dieu_chuyen`),
  CONSTRAINT `ct_dieu_chuyen_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_dieu_chuyen_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 54. ct_hang_hong
CREATE TABLE IF NOT EXISTS `ct_hang_hong` (
  `ma_ct_hang_hong` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hang_hong` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `so_luong` DECIMAL(18,3) NOT NULL,
  PRIMARY KEY (`ma_ct_hang_hong`),
  KEY `ma_hang_hong` (`ma_hang_hong`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_hang_hong_ibfk_1` FOREIGN KEY (`ma_hang_hong`) REFERENCES `phieu_hang_hong` (`ma_hang_hong`),
  CONSTRAINT `ct_hang_hong_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_hang_hong_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 55. ct_kiem_ke
CREATE TABLE IF NOT EXISTS `ct_kiem_ke` (
  `ma_ct_kiem_ke` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_kiem_ke` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `so_luong_he_thong` DECIMAL(18,3) NOT NULL,
  `so_luong_thuc_te` DECIMAL(18,3) NOT NULL,
  `ly_do_chenh_lech` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_ct_kiem_ke`),
  KEY `ma_kiem_ke` (`ma_kiem_ke`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_kiem_ke_ibfk_1` FOREIGN KEY (`ma_kiem_ke`) REFERENCES `phieu_kiem_ke` (`ma_kiem_ke`),
  CONSTRAINT `ct_kiem_ke_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_kiem_ke_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 56. ap_dung_khuyen_mai
CREATE TABLE IF NOT EXISTS `ap_dung_khuyen_mai` (
  `ma_ap_dung` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hoa_don` BIGINT NOT NULL,
  `ma_khuyen_mai` BIGINT NOT NULL,
  `so_tien_giam` DECIMAL(18,2) NOT NULL,
  PRIMARY KEY (`ma_ap_dung`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  KEY `ma_khuyen_mai` (`ma_khuyen_mai`),
  CONSTRAINT `ap_dung_khuyen_mai_ibfk_1` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `ap_dung_khuyen_mai_ibfk_2` FOREIGN KEY (`ma_khuyen_mai`) REFERENCES `chuong_trinh_khuyen_mai` (`ma_khuyen_mai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 57. ct_hoa_don
CREATE TABLE IF NOT EXISTS `ct_hoa_don` (
  `ma_ct_hoa_don` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hoa_don` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_lo_hang` BIGINT DEFAULT NULL,
  `ten_san_pham_luc_ban` VARCHAR(180) NOT NULL,
  `don_vi_luc_ban` VARCHAR(80) NOT NULL,
  `so_luong` DECIMAL(18,3) NOT NULL,
  `don_gia` DECIMAL(18,2) NOT NULL,
  `tien_giam` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `thanh_tien` DECIMAL(18,2) NOT NULL,
  PRIMARY KEY (`ma_ct_hoa_don`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  KEY `ma_san_pham` (`ma_san_pham`),
  KEY `ma_lo_hang` (`ma_lo_hang`),
  CONSTRAINT `ct_hoa_don_ibfk_1` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `ct_hoa_don_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_hoa_don_ibfk_3` FOREIGN KEY (`ma_lo_hang`) REFERENCES `lo_hang` (`ma_lo_hang`),
  CONSTRAINT `chk_ct_hoa_don_gia_tri` CHECK (`so_luong` > 0 AND `don_gia` >= 0 AND `tien_giam` >= 0 AND `thanh_tien` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 58. danh_gia_san_pham
CREATE TABLE IF NOT EXISTS `danh_gia_san_pham` (
  `ma_danh_gia` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khach_hang` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `ma_hoa_don` BIGINT NOT NULL,
  `so_sao` TINYINT NOT NULL,
  `phan_loai` VARCHAR(50) DEFAULT NULL,
  `nhan_xet` VARCHAR(1000) DEFAULT NULL,
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  `ngay_danh_gia` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_danh_gia`),
  UNIQUE KEY `uk_danh_gia_hd_sp` (`ma_hoa_don`, `ma_san_pham`),
  KEY `ma_khach_hang` (`ma_khach_hang`),
  KEY `ma_san_pham` (`ma_san_pham`),
  CONSTRAINT `danh_gia_san_pham_ibfk_1` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`),
  CONSTRAINT `danh_gia_san_pham_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`),
  CONSTRAINT `danh_gia_san_pham_ibfk_3` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `chk_danh_gia_so_sao` CHECK (`so_sao` BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 59. lich_su_diem
CREATE TABLE IF NOT EXISTS `lich_su_diem` (
  `ma_giao_dich_diem` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_khach_hang` BIGINT NOT NULL,
  `ma_hoa_don` BIGINT DEFAULT NULL,
  `loai_giao_dich` ENUM('TICH_DIEM', 'SU_DUNG', 'DIEU_CHINH_GIAM', 'HET_HAN', 'THU_HOI') NOT NULL,
  `diem_thay_doi` DECIMAL(18,2) NOT NULL,
  `diem_con_lai` DECIMAL(18,2) NOT NULL,
  `het_han_luc` DATETIME DEFAULT NULL,
  `ghi_chu` VARCHAR(500) DEFAULT NULL,
  `tao_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_giao_dich_diem`),
  KEY `ma_khach_hang` (`ma_khach_hang`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  CONSTRAINT `lich_su_diem_ibfk_1` FOREIGN KEY (`ma_khach_hang`) REFERENCES `khach_hang` (`ma_khach_hang`),
  CONSTRAINT `lich_su_diem_ibfk_2` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 60. phieu_thu
CREATE TABLE IF NOT EXISTS `phieu_thu` (
  `ma_phieu_thu` BIGINT NOT NULL AUTO_INCREMENT,
  `so_phieu_thu` VARCHAR(50) NOT NULL,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_hoa_don` BIGINT DEFAULT NULL,
  `ma_nguoi_lap` BIGINT NOT NULL,
  `so_tien` DECIMAL(18,2) NOT NULL,
  `ngay_thu` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `noi_dung` VARCHAR(500) DEFAULT NULL,
  PRIMARY KEY (`ma_phieu_thu`),
  UNIQUE KEY `so_phieu_thu` (`so_phieu_thu`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  KEY `ma_nguoi_lap` (`ma_nguoi_lap`),
  CONSTRAINT `phieu_thu_ibfk_1` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `phieu_thu_ibfk_2` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `phieu_thu_ibfk_3` FOREIGN KEY (`ma_nguoi_lap`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 61. phieu_tra_hang
CREATE TABLE IF NOT EXISTS `phieu_tra_hang` (
  `ma_tra_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hoa_don` BIGINT NOT NULL,
  `ma_cua_hang` BIGINT NOT NULL,
  `ma_nguoi_tao` BIGINT NOT NULL,
  `ma_nguoi_duyet` BIGINT DEFAULT NULL,
  `so_phieu` VARCHAR(50) NOT NULL,
  `ngay_tra` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ly_do` VARCHAR(500) NOT NULL,
  `tong_tien_hoan` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `trang_thai` ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_HOAN_TIEN') NOT NULL DEFAULT 'CHO_DUYET',
  PRIMARY KEY (`ma_tra_hang`),
  UNIQUE KEY `so_phieu` (`so_phieu`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  KEY `ma_cua_hang` (`ma_cua_hang`),
  KEY `ma_nguoi_tao` (`ma_nguoi_tao`),
  KEY `ma_nguoi_duyet` (`ma_nguoi_duyet`),
  CONSTRAINT `phieu_tra_hang_ibfk_1` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `phieu_tra_hang_ibfk_2` FOREIGN KEY (`ma_cua_hang`) REFERENCES `cua_hang` (`ma_cua_hang`),
  CONSTRAINT `phieu_tra_hang_ibfk_3` FOREIGN KEY (`ma_nguoi_tao`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `phieu_tra_hang_ibfk_4` FOREIGN KEY (`ma_nguoi_duyet`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 62. su_dung_voucher
CREATE TABLE IF NOT EXISTS `su_dung_voucher` (
  `ma_su_dung` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_voucher_kh` BIGINT NOT NULL,
  `ma_hoa_don` BIGINT NOT NULL,
  `thoi_diem_su_dung` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `so_tien_giam` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  `so_tien_thanh_toan_cuoi` DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`ma_su_dung`),
  KEY `ma_voucher_kh` (`ma_voucher_kh`),
  KEY `ma_hoa_don` (`ma_hoa_don`),
  CONSTRAINT `su_dung_voucher_ibfk_1` FOREIGN KEY (`ma_voucher_kh`) REFERENCES `voucher_khach_hang` (`ma_voucher_kh`),
  CONSTRAINT `su_dung_voucher_ibfk_2` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 63. thanh_toan
CREATE TABLE IF NOT EXISTS `thanh_toan` (
  `ma_thanh_toan` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_hoa_don` BIGINT NOT NULL,
  `phuong_thuc` ENUM('TIEN_MAT', 'QR_NGAN_HANG') NOT NULL,
  `so_tien` DECIMAL(18,2) NOT NULL,
  `ma_giao_dich_ngan_hang` VARCHAR(100) DEFAULT NULL,
  `anh_minh_chung` VARCHAR(500) DEFAULT NULL,
  `xac_nhan_boi` BIGINT DEFAULT NULL,
  `xac_nhan_luc` DATETIME DEFAULT NULL,
  `trang_thai` ENUM('CHO_THANH_TOAN', 'DA_THANH_TOAN', 'THAT_BAI') NOT NULL DEFAULT 'CHO_THANH_TOAN',
  PRIMARY KEY (`ma_thanh_toan`),
  KEY `idx_thanh_toan_hoa_don` (`ma_hoa_don`),
  KEY `xac_nhan_boi` (`xac_nhan_boi`),
  CONSTRAINT `thanh_toan_ibfk_1` FOREIGN KEY (`ma_hoa_don`) REFERENCES `hoa_don` (`ma_hoa_don`),
  CONSTRAINT `thanh_toan_ibfk_2` FOREIGN KEY (`xac_nhan_boi`) REFERENCES `tai_khoan` (`ma_tai_khoan`),
  CONSTRAINT `chk_thanh_toan_so_tien` CHECK (`so_tien` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 64. ct_don_dat_hang_ncc
CREATE TABLE IF NOT EXISTS `ct_don_dat_hang_ncc` (
  `ma_ct_don` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_don_dat_hang` BIGINT NOT NULL,
  `ma_san_pham` BIGINT NOT NULL,
  `so_luong_dat` DECIMAL(18,3) NOT NULL,
  `don_gia` DECIMAL(18,2) NOT NULL,
  `so_luong_da_nhan` DECIMAL(18,3) NOT NULL DEFAULT '0.000',
  PRIMARY KEY (`ma_ct_don`),
  KEY `ma_don_dat_hang` (`ma_don_dat_hang`),
  KEY `ma_san_pham` (`ma_san_pham`),
  CONSTRAINT `ct_don_dat_hang_ncc_ibfk_1` FOREIGN KEY (`ma_don_dat_hang`) REFERENCES `don_dat_hang_ncc` (`ma_don_dat_hang`),
  CONSTRAINT `ct_don_dat_hang_ncc_ibfk_2` FOREIGN KEY (`ma_san_pham`) REFERENCES `san_pham` (`ma_san_pham`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 65. hinh_anh_danh_gia
CREATE TABLE IF NOT EXISTS `hinh_anh_danh_gia` (
  `ma_hinh` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_danh_gia` BIGINT NOT NULL,
  `duong_dan` VARCHAR(255) NOT NULL,
  `dung_luong` INT NOT NULL,
  `thu_tu` TINYINT NOT NULL DEFAULT '1',
  PRIMARY KEY (`ma_hinh`),
  KEY `ma_danh_gia` (`ma_danh_gia`),
  CONSTRAINT `hinh_anh_danh_gia_ibfk_1` FOREIGN KEY (`ma_danh_gia`) REFERENCES `danh_gia_san_pham` (`ma_danh_gia`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 66. ct_tra_hang
CREATE TABLE IF NOT EXISTS `ct_tra_hang` (
  `ma_ct_tra_hang` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tra_hang` BIGINT NOT NULL,
  `ma_ct_hoa_don` BIGINT NOT NULL,
  `so_luong_tra` DECIMAL(18,3) NOT NULL,
  `tien_hoan` DECIMAL(18,2) NOT NULL,
  PRIMARY KEY (`ma_ct_tra_hang`),
  KEY `ma_tra_hang` (`ma_tra_hang`),
  KEY `ma_ct_hoa_don` (`ma_ct_hoa_don`),
  CONSTRAINT `ct_tra_hang_ibfk_1` FOREIGN KEY (`ma_tra_hang`) REFERENCES `phieu_tra_hang` (`ma_tra_hang`),
  CONSTRAINT `ct_tra_hang_ibfk_2` FOREIGN KEY (`ma_ct_hoa_don`) REFERENCES `ct_hoa_don` (`ma_ct_hoa_don`),
  CONSTRAINT `chk_ct_tra_hang_so_luong` CHECK (`so_luong_tra` > 0 AND `tien_hoan` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 67. phieu_hoan_tien
CREATE TABLE IF NOT EXISTS `phieu_hoan_tien` (
  `ma_hoan_tien` BIGINT NOT NULL AUTO_INCREMENT,
  `ma_tra_hang` BIGINT NOT NULL,
  `ma_thanh_toan_goc` BIGINT NOT NULL,
  `ma_nguoi_thuc_hien` BIGINT NOT NULL,
  `so_tien` DECIMAL(18,2) NOT NULL,
  `phuong_thuc` ENUM('TIEN_MAT', 'QR_NGAN_HANG') NOT NULL,
  `ma_giao_dich_ngan_hang` VARCHAR(100) DEFAULT NULL,
  `ngay_hoan` DATETIME DEFAULT NULL,
  `trang_thai` ENUM('CHO_THUC_HIEN', 'DA_HOAN', 'THAT_BAI') NOT NULL DEFAULT 'CHO_THUC_HIEN',
  `khach_xac_nhan` TINYINT(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`ma_hoan_tien`),
  UNIQUE KEY `ma_tra_hang` (`ma_tra_hang`),
  KEY `ma_thanh_toan_goc` (`ma_thanh_toan_goc`),
  KEY `ma_nguoi_thuc_hien` (`ma_nguoi_thuc_hien`),
  CONSTRAINT `phieu_hoan_tien_ibfk_1` FOREIGN KEY (`ma_tra_hang`) REFERENCES `phieu_tra_hang` (`ma_tra_hang`),
  CONSTRAINT `phieu_hoan_tien_ibfk_2` FOREIGN KEY (`ma_thanh_toan_goc`) REFERENCES `thanh_toan` (`ma_thanh_toan`),
  CONSTRAINT `phieu_hoan_tien_ibfk_3` FOREIGN KEY (`ma_nguoi_thuc_hien`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
