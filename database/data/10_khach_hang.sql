USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =============================================
-- 1. PHIEN DANG NHAP KHACH HANG
-- =============================================

INSERT INTO PHIEN_DANG_NHAP (
    ma_tai_khoan,
    ma_truy_cap_ma_hoa,
    bat_dau_luc,
    het_han_luc,
    ket_thuc_luc,
    trang_thai
) VALUES
(14, 'SESSION_KH001_20261201_A8F3', '2026-12-01 08:00:00', '2026-12-31 08:00:00', NULL, 'DANG_HOAT_DONG'),
(15, 'SESSION_KH002_20261201_B7D2', '2026-12-01 09:00:00', '2026-12-31 09:00:00', NULL, 'DANG_HOAT_DONG'),
(16, 'SESSION_KH003_20261202_C6E1', '2026-12-02 08:30:00', '2026-12-31 08:30:00', '2026-12-05 17:00:00', 'DA_KET_THUC'),
(17, 'SESSION_KH004_20261203_D5F4', '2026-12-03 10:00:00', '2026-12-31 10:00:00', NULL, 'DANG_HOAT_DONG'),
(18, 'SESSION_KH005_20261204_E4G3', '2026-12-04 07:45:00', '2026-12-31 07:45:00', '2026-12-06 20:00:00', 'DA_KET_THUC');
-- =============================================
-- 2. VOUCHER
-- =============================================

INSERT INTO VOUCHER (
    ma_voucher_code,
    ten_voucher,
    loai_giam,
    gia_tri_giam,
    gia_tri_don_toi_thieu,
    giam_toi_da,
    ngay_bat_dau,
    ngay_het_han,
    mo_ta,
    trang_thai
) VALUES
('VC001-2026', 'Khach hang moi', 'PHAN_TRAM', 10, 100000, 50000,
 '2026-01-01', '2026-12-31', 'Giam 10% cho don hang tu 100.000 dong', 'HOAT_DONG'),

('VC002-2026', 'Uu dai thanh vien', 'PHAN_TRAM', 15, 200000, 70000,
 '2026-01-01', '2026-12-31', 'Giam 15% cho don hang tu 200.000 dong', 'HOAT_DONG'),

('VC003-2026', 'Giam truc tiep 20K', 'SO_TIEN', 20000, 100000, NULL,
 '2026-01-01', '2026-12-31', 'Giam truc tiep 20.000 dong cho don hang tu 100.000 dong', 'HOAT_DONG'),

('VC004-2026', 'Uu dai mua sam lon', 'SO_TIEN', 50000, 300000, NULL,
 '2026-01-01', '2026-12-31', 'Giam truc tiep 50.000 dong cho don hang tu 300.000 dong', 'HOAT_DONG'),

('VC005-2026', 'Voucher cuoi nam', 'PHAN_TRAM', 20, 400000, 100000,
 '2026-11-01', '2026-12-31', 'Giam 20% cho don hang tu 400.000 dong', 'HOAT_DONG');

 -- =============================================
-- 3. VOUCHER KHACH HANG
-- =============================================

INSERT INTO VOUCHER_KHACH_HANG (
    ma_voucher,
    ma_khach_hang,
    ngay_nhan,
    trang_thai
) VALUES
-- Khach hang 1
(1, 1, '2026-11-01 08:00:00', 'DA_DUNG'),
(3, 1, '2026-11-02 09:00:00', 'CHUA_DUNG'),

-- Khach hang 2
(1, 2, '2026-11-01 08:30:00', 'DA_DUNG'),
(2, 2, '2026-11-03 10:00:00', 'CHUA_DUNG'),

-- Khach hang 3
(2, 3, '2026-11-02 08:00:00', 'DA_DUNG'),
(3, 3, '2026-11-04 09:30:00', 'CHUA_DUNG'),

-- Khach hang 4
(1, 4, '2026-11-03 08:15:00', 'DA_DUNG'),
(4, 4, '2026-11-05 10:00:00', 'CHUA_DUNG'),

-- Khach hang 5
(2, 5, '2026-11-04 08:30:00', 'CHUA_DUNG'),
(5, 5, '2026-11-05 11:00:00', 'CHUA_DUNG'),

-- Khach hang 6
(1, 6, '2026-11-06 08:00:00', 'CHUA_DUNG'),
(3, 6, '2026-11-07 09:00:00', 'CHUA_DUNG'),

-- Khach hang 7
(2, 7, '2026-11-08 08:30:00', 'CHUA_DUNG'),
(4, 7, '2026-11-09 10:00:00', 'CHUA_DUNG'),

-- Khach hang 8
(1, 8, '2026-11-10 08:00:00', 'CHUA_DUNG'),
(5, 8, '2026-11-11 09:30:00', 'CHUA_DUNG');

-- =============================================
-- 4. SU DUNG VOUCHER
-- =============================================

INSERT INTO SU_DUNG_VOUCHER (
    ma_voucher_kh,
    ma_hoa_don,
    thoi_diem_su_dung,
    so_tien_giam,
    so_tien_thanh_toan_cuoi
) VALUES
(1, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'), '2026-12-05 07:45:00', 18000, 162000),
(3, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'), '2026-12-05 16:15:00', 42000, 378000),
(5, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'), '2026-12-06 08:30:00', 30000, 170000),
(7, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), '2026-12-06 19:00:00', 38000, 342000);

-- =============================================
-- 5. DANH GIA SAN PHAM
-- =============================================

INSERT INTO DANH_GIA_SAN_PHAM (
    ma_khach_hang,
    ma_san_pham,
    ma_hoa_don,
    so_sao,
    phan_loai,
    nhan_xet,
    trang_thai,
    ngay_danh_gia
) VALUES
-- KH001 - HD001, san pham 1
(1, 1, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 5, 'CHAT_LUONG', 'Rau tuoi xanh, dong goi can than.', 'DA_DUYET', '2026-12-05 12:00:00'),

-- KH001 - HD009, san pham 7
(1, 7, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'), 4, 'CHAT_LUONG', 'Ca tuoi, chat luong tot.', 'DA_DUYET', '2026-12-05 14:00:00'),

-- KH001 - HD017, san pham 13
(1, 13, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 5, 'CHAT_LUONG', 'San pham tien loi, gia hop ly.', 'CHO_DUYET', '2026-12-05 18:00:00'),

-- KH002 - HD002, san pham 4
(2, 4, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD002-2026'), 5, 'CHAT_LUONG', 'Thit tuoi, chat luong tot.', 'DA_DUYET', '2026-12-05 19:30:00'),

-- KH002 - HD010, san pham 8
(2, 8, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'), 4, 'CHAT_LUONG', 'Tom tuoi, dong goi tot.', 'DA_DUYET', '2026-12-06 09:00:00'),

-- KH002 - HD018, san pham 14
(2, 14, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD018-2026'), 5, 'CHAT_LUONG', 'Gao thom, chat luong tot.', 'CHO_DUYET', '2026-12-06 10:30:00'),

-- KH003 - HD003, san pham 1
(3, 1, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'), 4, 'CHAT_LUONG', 'Rau tuoi, se tiep tuc ung ho.', 'DA_DUYET', '2026-12-06 12:30:00'),

-- KH003 - HD011, san pham 8
(3, 8, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'), 5, 'CHAT_LUONG', 'Tom tuoi ngon, giao hang nhanh.', 'DA_DUYET', '2026-12-06 14:00:00'),

-- KH003 - HD019, san pham 16
(3, 16, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 3, 'CHAT_LUONG', 'Chat luong tam on.', 'TU_CHOI', '2026-12-06 15:00:00'),

-- KH004 - HD004, san pham 14
(4, 14, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD004-2026'), 5, 'CHAT_LUONG', 'Gao ngon, bao bi nguyen ven.', 'DA_DUYET', '2026-12-06 19:15:00'),

-- KH004 - HD012, san pham 7
(4, 7, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), 4, 'CHAT_LUONG', 'Ca tuoi, gia ca phu hop.', 'CHO_DUYET', '2026-12-06 20:00:00'),

-- KH004 - HD020, san pham 19
(4, 19, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'), 5, 'CHAT_LUONG', 'Banh quy ngon, dong goi dep.', 'DA_DUYET', '2026-12-06 21:00:00'),

-- KH005 - HD005, san pham 4
(5, 4, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'), 5, 'CHAT_LUONG', 'Thit tuoi, se mua lai.', 'DA_DUYET', '2026-12-05 14:00:00'),

-- KH006 - HD014, san pham 9
(6, 9, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 4, 'CHAT_LUONG', 'Sua tuoi chat luong tot.', 'CHO_DUYET', '2026-12-05 20:00:00'),

-- KH008 - HD008, san pham 19
(8, 19, (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 5, 'CHAT_LUONG', 'Banh quy ngon, vi vua an.', 'DA_DUYET', '2026-12-06 20:30:00');

-- =============================================
-- 6. HINH ANH DANH GIA
-- =============================================

INSERT INTO HINH_ANH_DANH_GIA (
    ma_danh_gia,
    duong_dan,
    dung_luong,
    thu_tu
) VALUES
(1, '/uploads/reviews/DG001_rau_cai_xanh_1.jpg', 245000, 1),
(1, '/uploads/reviews/DG001_rau_cai_xanh_2.jpg', 318000, 2),

(2, '/uploads/reviews/DG002_ca_thu_1.jpg', 286000, 1),

(3, '/uploads/reviews/DG003_mi_an_lien_1.jpg', 195000, 1),

(4, '/uploads/reviews/DG004_thit_heo_1.jpg', 352000, 1),

(5, '/uploads/reviews/DG005_tom_su_1.jpg', 410000, 1),
(5, '/uploads/reviews/DG005_tom_su_2.jpg', 295000, 2),

(7, '/uploads/reviews/DG007_rau_cai_1.jpg', 225000, 1),

(10, '/uploads/reviews/DG010_gao_thom_1.jpg', 385000, 1),

(12, '/uploads/reviews/DG012_banh_quy_1.jpg', 275000, 1);