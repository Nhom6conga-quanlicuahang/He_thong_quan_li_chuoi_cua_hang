
USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =====================================================
-- 1. LO_HANG - 20 LO HANG BAN DAU
-- Moi kho nhap san pham tu mot nha cung cap
-- =====================================================

INSERT INTO LO_HANG (
    ma_lo_hang, ma_san_pham, ma_kho, ma_lo_code,
    ngay_san_xuat, han_su_dung, ngay_nhap, trang_thai
) VALUES
-- Kho 1 - Hai Chau - NCC001
(1, 1, 1, 'LO001-CH001', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(2, 2, 1, 'LO002-CH001', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(3, 3, 1, 'LO003-CH001', '2026-12-02', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

-- Kho 2 - Thanh Khe - NCC002
(4, 4, 2, 'LO004-CH002', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(5, 5, 2, 'LO005-CH002', '2026-12-02', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(6, 6, 2, 'LO006-CH002', '2026-12-02', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

-- Kho 3 - Son Tra - NCC003
(7, 7, 3, 'LO007-CH003', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(8, 8, 3, 'LO008-CH003', '2026-12-02', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),

-- Kho 4 - Lien Chieu - NCC004
(9, 9, 4, 'LO009-CH004', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),
(10, 10, 4, 'LO010-CH004', '2026-12-01', '2026-12-18', '2026-12-05', 'DANG_SU_DUNG'),
(11, 11, 4, 'LO011-CH004', '2026-12-01', '2027-12-01', '2026-12-05', 'DANG_SU_DUNG'),
(12, 12, 4, 'LO012-CH004', '2026-12-01', '2027-06-01', '2026-12-05', 'DANG_SU_DUNG'),

-- Kho 5 - Cam Le - NCC005
(13, 13, 5, 'LO013-CH005', '2026-11-20', '2027-05-20', '2026-12-05', 'DANG_SU_DUNG'),
(14, 14, 5, 'LO014-CH005', '2026-11-20', '2027-11-20', '2026-12-05', 'DANG_SU_DUNG'),
(15, 15, 5, 'LO015-CH005', '2026-11-20', '2027-05-20', '2026-12-05', 'DANG_SU_DUNG'),
(16, 16, 5, 'LO016-CH005', '2026-11-20', '2027-11-20', '2026-12-05', 'DANG_SU_DUNG'),
(17, 17, 5, 'LO017-CH005', '2026-11-20', '2027-11-20', '2026-12-05', 'DANG_SU_DUNG'),
(18, 18, 5, 'LO018-CH005', '2026-11-20', '2027-05-20', '2026-12-05', 'DANG_SU_DUNG'),
(19, 19, 5, 'LO019-CH005', '2026-11-20', '2027-11-20', '2026-12-05', 'DANG_SU_DUNG'),
(20, 20, 5, 'LO020-CH005', '2026-11-20', '2027-11-20', '2026-12-05', 'DANG_SU_DUNG');


-- =====================================================
-- 2. TON_KHO BAN DAU
-- =====================================================

INSERT INTO TON_KHO (
    ma_ton_kho, ma_kho, ma_san_pham,
    ma_lo_hang, so_luong
) VALUES
-- Kho 1 - Hai Chau
(1, 1, 1, 1, 50),
(2, 1, 2, 2, 40),
(3, 1, 3, 3, 30),

-- Kho 2 - Thanh Khe
(4, 2, 4, 4, 25),
(5, 2, 5, 5, 20),
(6, 2, 6, 6, 35),

-- Kho 3 - Son Tra
(7, 3, 7, 7, 15),
(8, 3, 8, 8, 32),

-- Kho 4 - Lien Chieu
(9, 4, 9, 9, 38),
(10, 4, 10, 10, 42),
(11, 4, 11, 11, 55),
(12, 4, 12, 12, 22),

-- Kho 5 - Cam Le
(13, 5, 13, 13, 48),
(14, 5, 14, 14, 38),
(15, 5, 15, 15, 27),
(16, 5, 16, 16, 17),
(17, 5, 17, 17, 33),
(18, 5, 18, 18, 30),
(19, 5, 19, 19, 25),
(20, 5, 20, 20, 20);


-- =====================================================
-- 3. PHIEU NHAP
-- Moi phieu nhap chi nhap hang tu mot NCC
-- Tong tien da tinh theo chi tiet phieu nhap
-- =====================================================

INSERT INTO PHIEU_NHAP (
    ma_phieu_nhap, ma_kho, ma_nha_cung_cap,
    ma_nhan_vien, loai_nhap, so_chung_tu,
    ngay_nhap, tong_tien, ghi_chu, trang_thai
) VALUES
(1, 1, 1, 4, 'MUA_NCC', 'PN001-2026', '2026-12-05', 1740000,
 'Nhap hang tu NCC001 cho kho Hai Chau', 'DA_XAC_NHAN'),

(2, 2, 2, 5, 'MUA_NCC', 'PN002-2026', '2026-12-05', 8075000,
 'Nhap hang tu NCC002 cho kho Thanh Khe', 'DA_XAC_NHAN'),

(3, 3, 3, 6, 'MUA_NCC', 'PN003-2026', '2026-12-05', 8170000,
 'Nhap hang tu NCC003 cho kho Son Tra', 'DA_XAC_NHAN'),

(4, 4, 4, 7, 'MUA_NCC', 'PN004-2026', '2026-12-05', 2239000,
 'Nhap hang tu NCC004 cho kho Lien Chieu', 'DA_XAC_NHAN'),

(5, 5, 5, 8, 'MUA_NCC', 'PN005-2026', '2026-12-05', 7026000,
 'Nhap hang tu NCC005 cho kho Cam Le', 'DA_XAC_NHAN');


INSERT INTO CT_PHIEU_NHAP (
    ma_ct_nhap, ma_phieu_nhap, ma_san_pham,
    ma_lo_hang, so_luong, don_gia, thanh_tien
) VALUES
-- PN001 - NCC001 - SP1, SP2, SP3
(1, 1, 1, 1, 50, 12000, 600000),
(2, 1, 2, 2, 40, 15000, 600000),
(3, 1, 3, 3, 30, 18000, 540000),

-- PN002 - NCC002 - SP4, SP5, SP6
(4, 2, 4, 4, 25, 120000, 3000000),
(5, 2, 5, 5, 20, 210000, 4200000),
(6, 2, 6, 6, 35, 25000, 875000),

-- PN003 - NCC003 - SP7, SP8
(7, 3, 7, 7, 15, 150000, 2250000),
(8, 3, 8, 8, 32, 185000, 5920000),

-- PN004 - NCC004 - SP9, SP10, SP11, SP12
(9, 4, 9, 9, 38, 25000, 950000),
(10, 4, 10, 10, 42, 21000, 882000),
(11, 4, 11, 11, 55, 4000, 220000),
(12, 4, 12, 12, 22, 8500, 187000),

-- PN005 - NCC005 - SP13 den SP20
(13, 5, 13, 13, 48, 3500, 168000),
(14, 5, 14, 14, 38, 78000, 2964000),
(15, 5, 15, 15, 27, 27000, 729000),
(16, 5, 16, 16, 17, 26000, 442000),
(17, 5, 17, 17, 33, 16000, 528000),
(18, 5, 18, 18, 30, 35000, 1050000),
(19, 5, 19, 19, 25, 29000, 725000),
(20, 5, 20, 20, 20, 21000, 420000);


-- =====================================================
-- 4. PHIEU XUAT
-- PX002 VA PX005 DA HUY
-- HANG HONG DUOC GHI NHAN RIENG
-- =====================================================

INSERT INTO PHIEU_XUAT (
    ma_phieu_xuat, ma_kho, ma_nhan_vien,
    loai_xuat, so_chung_tu, ngay_xuat,
    ly_do, trang_thai
) VALUES
(1, 1, 4, 'BAN_HANG', 'PX001-2026', '2026-12-06',
 'Xuat hang phuc vu ban hang tai Hai Chau', 'DA_XAC_NHAN'),

(2, 2, 5, 'HANG_HONG', 'PX002-2026', '2026-12-06',
 'Phieu cu ghi nhan hang hong, da chuyen sang phieu hang hong rieng', 'HUY'),

(3, 3, 6, 'HET_HAN', 'PX003-2026', '2026-12-06',
 'Xuat xu ly san pham het han su dung', 'DA_XAC_NHAN'),

(4, 4, 7, 'BAN_HANG', 'PX004-2026', '2026-12-06',
 'Xuat hang phuc vu ban hang tai Lien Chieu', 'DA_XAC_NHAN'),

(5, 5, 8, 'HANG_HONG', 'PX005-2026', '2026-12-06',
 'Phieu cu ghi nhan hang hong, da chuyen sang phieu hang hong rieng', 'HUY');


INSERT INTO CT_PHIEU_XUAT (
    ma_ct_xuat, ma_phieu_xuat,
    ma_san_pham, ma_lo_hang, so_luong
) VALUES
-- PX001 - Ban hang tai kho Hai Chau
(1, 1, 1, 1, 5),
(2, 1, 2, 2, 4),
(3, 1, 3, 3, 3),

-- PX003 - Hang het han tai kho Son Tra
(6, 3, 7, 7, 2),
(7, 3, 8, 8, 3),

-- PX004 - Ban hang tai kho Lien Chieu
(8, 4, 9, 9, 6),
(9, 4, 10, 10, 5),
(10, 4, 11, 11, 4);


-- =====================================================
-- 5. PHIEU DIEU CHUYEN
-- DC001: Kho 1 -> Kho 2, SP1 va SP2
-- DC002: Kho 3 -> Kho 5, SP7 va SP8
-- =====================================================

INSERT INTO PHIEU_DIEU_CHUYEN (
    ma_dieu_chuyen, ma_kho_xuat, ma_kho_nhan,
    ma_yeu_cau_boi, ma_duyet_boi,
    ma_xuat_boi, ma_nhan_boi,
    so_phieu, tao_luc, xuat_luc, nhan_luc,
    trang_thai, ghi_chu
) VALUES
(1, 1, 2, 2, 2, 4, 5,
 'DC001-2026',
 '2026-12-06 08:00:00',
 '2026-12-06 09:00:00',
 '2026-12-06 10:00:00',
 'DA_NHAN',
 'Dieu chuyen SP1 va SP2 tu Hai Chau sang Thanh Khe'),

(2, 3, 5, 3, 2, 6, 8,
 'DC002-2026',
 '2026-12-06 08:30:00',
 '2026-12-06 09:30:00',
 '2026-12-06 11:00:00',
 'DA_NHAN',
 'Dieu chuyen SP7 va SP8 tu Son Tra sang Cam Le');


INSERT INTO CT_DIEU_CHUYEN (
    ma_ct_dieu_chuyen,
    ma_dieu_chuyen,
    ma_san_pham,
    ma_lo_hang,
    so_luong_xuat,
    so_luong_nhan,
    ly_do_chenh_lech
) VALUES
(1, 1, 1, 1, 5, 5, NULL),
(2, 1, 2, 2, 5, 5, NULL),
(3, 2, 7, 7, 3, 3, NULL),
(4, 2, 8, 8, 4, 4, NULL);


-- =====================================================
-- 6. PHIEU KIEM KE
-- =====================================================

INSERT INTO PHIEU_KIEM_KE (
    ma_kiem_ke,
    ma_kho,
    ma_tao_boi,
    ma_duyet_boi,
    so_phieu,
    ngay_kiem_ke,
    trang_thai,
    ghi_chu
) VALUES
(1, 1, 4, 2, 'KK001-2026',
 '2026-12-06 14:00:00',
 'DA_DUYET',
 'Kiem ke dinh ky kho Hai Chau'),

(2, 2, 5, NULL, 'KK002-2026',
 '2026-12-06 14:30:00',
 'CHO_DUYET',
 'Kiem ke hang hoa kho Thanh Khe'),

(3, 3, 6, 2, 'KK003-2026',
 '2026-12-06 15:00:00',
 'DA_DUYET',
 'Kiem ke dinh ky kho Son Tra');


INSERT INTO CT_KIEM_KE (
    ma_kiem_ke,
    ma_san_pham,
    ma_lo_hang,
    so_luong_he_thong,
    so_luong_thuc_te,
    ly_do_chenh_lech
) VALUES
-- KK001 - Kho Hai Chau
(1, 1, 1, 40, 39, 'Thieu 1 san pham so voi he thong'),
(1, 2, 2, 31, 31, 'So luong khop he thong'),

-- KK002 - Kho Thanh Khe
(2, 4, 4, 25, 25, 'So luong khop he thong'),
(2, 5, 5, 20, 18, 'Thieu 2 san pham so voi he thong'),

-- KK003 - Kho Son Tra
(3, 7, 7, 10, 10, 'So luong khop he thong'),
(3, 8, 8, 25, 26, 'Thua 1 san pham so voi he thong');


-- =====================================================
-- 7. PHIEU HANG HONG
-- =====================================================

INSERT INTO PHIEU_HANG_HONG (
    ma_hang_hong,
    ma_kho,
    ma_tao_boi,
    ma_duyet_boi,
    so_phieu,
    ngay_lap,
    ly_do,
    trang_thai
) VALUES
(1, 2, 5, 2, 'HH001-2026',
 '2026-12-06 16:00:00',
 'Ghi nhan san pham bi hu hong trong qua trinh bao quan tai kho Thanh Khe',
 'DA_DUYET'),

(2, 5, 8, 2, 'HH002-2026',
 '2026-12-06 16:30:00',
 'Ghi nhan san pham bi hu hong trong qua trinh kiem tra hang hoa tai kho Cam Le',
 'DA_DUYET');


INSERT INTO CT_HANG_HONG (
    ma_hang_hong,
    ma_san_pham,
    ma_lo_hang,
    so_luong
) VALUES
(1, 4, 4, 2),
(1, 5, 5, 1),
(2, 13, 13, 2),
(2, 14, 14, 2);


-- =====================================================
-- 8. LO HANG NHAN SAU DIEU CHUYEN
-- ID LO HANG: 21 - 24
-- =====================================================

INSERT INTO LO_HANG (
    ma_lo_hang,
    ma_san_pham,
    ma_kho,
    ma_lo_code,
    ngay_san_xuat,
    han_su_dung,
    ngay_nhap,
    trang_thai
) VALUES
(21, 1, 2, 'LO001-CH002-DC001',
 '2026-12-01', '2026-12-10', '2026-12-06', 'DANG_SU_DUNG'),

(22, 2, 2, 'LO002-CH002-DC001',
 '2026-12-01', '2026-12-15', '2026-12-06', 'DANG_SU_DUNG'),

(23, 7, 5, 'LO007-CH005-DC002',
 '2026-12-02', '2026-12-09', '2026-12-06', 'DANG_SU_DUNG'),

(24, 8, 5, 'LO008-CH005-DC002',
 '2026-12-02', '2026-12-10', '2026-12-06', 'DANG_SU_DUNG');


INSERT INTO TON_KHO (
    ma_ton_kho,
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    so_luong
) VALUES
(21, 2, 1, 21, 5),
(22, 2, 2, 22, 5),
(23, 5, 7, 23, 3),
(24, 5, 8, 24, 4);


-- =====================================================
-- 9. CAP NHAT TON KHO THEO CAC GIAO DICH
-- Bao gom dieu chuyen, ban hang, het han, hang hong
-- =====================================================

UPDATE TON_KHO
SET so_luong = CASE ma_lo_hang
    WHEN 1 THEN 40
    WHEN 2 THEN 31
    WHEN 3 THEN 27
    WHEN 4 THEN 23
    WHEN 5 THEN 19
    WHEN 7 THEN 10
    WHEN 8 THEN 25
    WHEN 9 THEN 32
    WHEN 10 THEN 37
    WHEN 11 THEN 51
    WHEN 13 THEN 46
    WHEN 14 THEN 36
    ELSE so_luong
END
WHERE ma_lo_hang IN (
    1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 13, 14
);


-- =====================================================
-- 10. BIEN DONG TON KHO - PHIEU NHAP
-- =====================================================

INSERT INTO BIEN_DONG_TON_KHO (
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    loai_bien_dong,
    so_luong_thay_doi,
    ton_sau,
    loai_chung_tu,
    ma_chung_tu,
    thoi_diem
) VALUES
-- PN001 - Kho 1
(1, 1, 1, 'NHAP', 50, 50, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 2, 2, 'NHAP', 40, 40, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 3, 3, 'NHAP', 30, 30, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),

-- PN002 - Kho 2
(2, 4, 4, 'NHAP', 25, 25, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 5, 5, 'NHAP', 20, 20, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 6, 6, 'NHAP', 35, 35, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),

-- PN003 - Kho 3
(3, 7, 7, 'NHAP', 15, 15, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),
(3, 8, 8, 'NHAP', 32, 32, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),

-- PN004 - Kho 4
(4, 9, 9, 'NHAP', 38, 38, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 10, 10, 'NHAP', 42, 42, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 11, 11, 'NHAP', 55, 55, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 12, 12, 'NHAP', 22, 22, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),

-- PN005 - Kho 5
(5, 13, 13, 'NHAP', 48, 48, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 14, 14, 'NHAP', 38, 38, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 15, 15, 'NHAP', 27, 27, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 16, 16, 'NHAP', 17, 17, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 17, 17, 'NHAP', 33, 33, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 18, 18, 'NHAP', 30, 30, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 19, 19, 'NHAP', 25, 25, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 20, 20, 'NHAP', 20, 20, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00');


-- =====================================================
-- 11. BIEN DONG TON KHO - DIEU CHUYEN
-- =====================================================

INSERT INTO BIEN_DONG_TON_KHO (
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    loai_bien_dong,
    so_luong_thay_doi,
    ton_sau,
    loai_chung_tu,
    ma_chung_tu,
    thoi_diem
) VALUES
-- DC001 - Kho 1 xuat
(1, 1, 1, 'DIEU_CHINH', -5, 45, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),
(1, 2, 2, 'DIEU_CHINH', -5, 35, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),

-- DC001 - Kho 2 nhan
(2, 1, 21, 'DIEU_CHINH', 5, 5, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),
(2, 2, 22, 'DIEU_CHINH', 5, 5, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),

-- DC002 - Kho 3 xuat
(3, 7, 7, 'DIEU_CHINH', -3, 12, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),
(3, 8, 8, 'DIEU_CHINH', -4, 28, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),

-- DC002 - Kho 5 nhan
(5, 7, 23, 'DIEU_CHINH', 3, 3, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),
(5, 8, 24, 'DIEU_CHINH', 4, 4, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00');


-- =====================================================
-- 12. BIEN DONG TON KHO - XUAT BAN VA HET HAN
-- =====================================================

INSERT INTO BIEN_DONG_TON_KHO (
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    loai_bien_dong,
    so_luong_thay_doi,
    ton_sau,
    loai_chung_tu,
    ma_chung_tu,
    thoi_diem
) VALUES
-- PX001 - Ban hang tai kho 1
(1, 1, 1, 'BAN', -5, 40, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),
(1, 2, 2, 'BAN', -4, 31, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),
(1, 3, 3, 'BAN', -3, 27, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),

-- PX003 - Hang het han tai kho 3
(3, 7, 7, 'HAO_HUT', -2, 10, 'PHIEU_XUAT', 'PX003-2026', '2026-12-06 12:00:00'),
(3, 8, 8, 'HAO_HUT', -3, 25, 'PHIEU_XUAT', 'PX003-2026', '2026-12-06 12:00:00'),

-- PX004 - Ban hang tai kho 4
(4, 9, 9, 'BAN', -6, 32, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00'),
(4, 10, 10, 'BAN', -5, 37, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00'),
(4, 11, 11, 'BAN', -4, 51, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00');


-- =====================================================
-- 13. BIEN DONG TON KHO - HANG HONG
-- =====================================================

INSERT INTO BIEN_DONG_TON_KHO (
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    loai_bien_dong,
    so_luong_thay_doi,
    ton_sau,
    loai_chung_tu,
    ma_chung_tu,
    thoi_diem
) VALUES
-- HH001 - Kho Thanh Khe
(2, 4, 4, 'HANG_HONG', -2, 23, 'PHIEU_HANG_HONG', 'HH001-2026', '2026-12-06 16:00:00'),
(2, 5, 5, 'HANG_HONG', -1, 19, 'PHIEU_HANG_HONG', 'HH001-2026', '2026-12-06 16:00:00'),

-- HH002 - Kho Cam Le
(5, 13, 13, 'HANG_HONG', -2, 46, 'PHIEU_HANG_HONG', 'HH002-2026', '2026-12-06 16:30:00'),
(5, 14, 14, 'HANG_HONG', -2, 36, 'PHIEU_HANG_HONG', 'HH002-2026', '2026-12-06 16:30:00');
