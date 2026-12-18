
USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =====================================================
-- PHAN 7: BAN HANG TAI CUA HANG
-- NHOM 1: CA LAM VIEC VA CA LAM THUC TE
-- =====================================================

-- 1. CA LAM VIEC
INSERT INTO CA_LAM_VIEC (
    ma_cua_hang,
    ten_ca,
    gio_bat_dau,
    gio_ket_thuc,
    trang_thai
) VALUES
(1, 'Ca sáng', '06:00:00', '14:00:00', 'HOAT_DONG'),
(1, 'Ca chiều', '14:00:00', '22:00:00', 'HOAT_DONG'),
(2, 'Ca sáng', '06:00:00', '14:00:00', 'HOAT_DONG'),
(2, 'Ca chiều', '14:00:00', '22:00:00', 'HOAT_DONG'),
(3, 'Ca sáng', '06:00:00', '14:00:00', 'HOAT_DONG'),
(3, 'Ca chiều', '14:00:00', '22:00:00', 'HOAT_DONG'),
(4, 'Ca sáng', '06:00:00', '14:00:00', 'HOAT_DONG'),
(4, 'Ca chiều', '14:00:00', '22:00:00', 'HOAT_DONG'),
(5, 'Ca sáng', '06:00:00', '14:00:00', 'HOAT_DONG'),
(5, 'Ca chiều', '14:00:00', '22:00:00', 'HOAT_DONG');


-- 2. CA LAM THUC TE
INSERT INTO CA_LAM_THUC_TE (
    ma_ca,
    ma_nhan_vien,
    ngay_lam,
    tien_dau_ca,
    tien_thuc_te,
    tien_ky_vong,
    chenh_lech,
    ly_do_chenh_lech,
    ma_xac_nhan,
    bat_dau_luc,
    ket_thuc_luc,
    trang_thai
) VALUES

-- CUA HANG 1 - HAI CHAU
(1, 9, '2026-12-05', 1000000, 2350000, 2350000, 0, NULL, 4,
 '2026-12-05 06:00:00', '2026-12-05 14:00:00', 'DA_DONG'),
(2, 4, '2026-12-05', 1000000, 3180000, 3180000, 0, NULL, 4,
 '2026-12-05 14:00:00', '2026-12-05 22:00:00', 'DA_DONG'),
(1, 9, '2026-12-06', 1000000, 2480000, 2480000, 0, NULL, 4,
 '2026-12-06 06:00:00', '2026-12-06 14:00:00', 'DA_DONG'),
(2, 4, '2026-12-06', 1000000, 3260000, 3260000, 0, NULL, 4,
 '2026-12-06 14:00:00', '2026-12-06 22:00:00', 'DA_DONG'),

-- CUA HANG 2 - THANH KHE
(3, 10, '2026-12-05', 1000000, 2150000, 2150000, 0, NULL, 5,
 '2026-12-05 06:00:00', '2026-12-05 14:00:00', 'DA_DONG'),
(4, 5, '2026-12-05', 1000000, 2890000, 2890000, 0, NULL, 5,
 '2026-12-05 14:00:00', '2026-12-05 22:00:00', 'DA_DONG'),
(3, 10, '2026-12-06', 1000000, 2280000, 2280000, 0, NULL, 5,
 '2026-12-06 06:00:00', '2026-12-06 14:00:00', 'DA_DONG'),
(4, 5, '2026-12-06', 1000000, 2970000, 2970000, 0, NULL, 5,
 '2026-12-06 14:00:00', '2026-12-06 22:00:00', 'DA_DONG'),

-- CUA HANG 3 - SON TRA
(5, 11, '2026-12-05', 1000000, 2680000, 2680000, 0, NULL, 6,
 '2026-12-05 06:00:00', '2026-12-05 14:00:00', 'DA_DONG'),
(6, 6, '2026-12-05', 1000000, 3420000, 3420000, 0, NULL, 6,
 '2026-12-05 14:00:00', '2026-12-05 22:00:00', 'DA_DONG'),
(5, 11, '2026-12-06', 1000000, 2760000, 2760000, 0, NULL, 6,
 '2026-12-06 06:00:00', '2026-12-06 14:00:00', 'DA_DONG'),
(6, 6, '2026-12-06', 1000000, 3510000, 3510000, 0, NULL, 6,
 '2026-12-06 14:00:00', '2026-12-06 22:00:00', 'DA_DONG'),

-- CUA HANG 4 - LIEN CHIEU
(7, 12, '2026-12-05', 1000000, 2450000, 2450000, 0, NULL, 7,
 '2026-12-05 06:00:00', '2026-12-05 14:00:00', 'DA_DONG'),
(8, 7, '2026-12-05', 1000000, 3150000, 3150000, 0, NULL, 7,
 '2026-12-05 14:00:00', '2026-12-05 22:00:00', 'DA_DONG'),
(7, 12, '2026-12-06', 1000000, 2530000, 2530000, 0, NULL, 7,
 '2026-12-06 06:00:00', '2026-12-06 14:00:00', 'DA_DONG'),
(8, 7, '2026-12-06', 1000000, 3220000, 3220000, 0, NULL, 7,
 '2026-12-06 14:00:00', '2026-12-06 22:00:00', 'DA_DONG'),

-- CUA HANG 5 - CAM LE
(9, 13, '2026-12-05', 1000000, 2320000, 2320000, 0, NULL, 8,
 '2026-12-05 06:00:00', '2026-12-05 14:00:00', 'DA_DONG'),
(10, 8, '2026-12-05', 1000000, 3050000, 3050000, 0, NULL, 8,
 '2026-12-05 14:00:00', '2026-12-05 22:00:00', 'DA_DONG'),
(9, 13, '2026-12-06', 1000000, 2410000, 2410000, 0, NULL, 8,
 '2026-12-06 06:00:00', '2026-12-06 14:00:00', 'DA_DONG'),
(10, 8, '2026-12-06', 1000000, 3120000, 3120000, 0, NULL, 8,
 '2026-12-06 14:00:00', '2026-12-06 22:00:00', 'DA_DONG');


INSERT INTO HOA_DON (
    ma_hoa_don_code,
    ma_cua_hang,
    ma_ca_lam,
    ma_nhan_vien,
    ma_khach_hang,
    ngay_lap,
    tong_tien_hang,
    tien_giam,
    diem_su_dung,
    tong_thanh_toan,
    trang_thai,
    ghi_chu
) VALUES

-- CUA HANG 1: HAI CHAU
('HD001-2026', 1, 1, 9, 1, '2026-12-05 08:15:00', 65000, 6500, 0, 58500, 'DA_THANH_TOAN', 'Ap dung KM001 - rau cu'),
('HD002-2026', 1, 2, 4, 2, '2026-12-05 15:20:00', 145000, 0, 0, 145000, 'HOAN_MOT_PHAN', 'Khach mua thit tuoi'),
('HD003-2026', 1, 3, 9, 3, '2026-12-06 09:10:00', 132000, 13200, 0, 118800, 'DA_THANH_TOAN', 'Ap dung KM001 - rau cu'),
('HD004-2026', 1, 4, 4, 4, '2026-12-06 16:30:00', 95000, 9500, 0, 85500, 'DA_THANH_TOAN', 'Ap dung KM001 - gao'),

-- CUA HANG 2: THANH KHE
('HD005-2026', 2, 5, 10, 5, '2026-12-05 09:00:00', 322000, 20000, 0, 302000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD006-2026', 2, 6, 5, 6, '2026-12-05 17:00:00', 250000, 20000, 0, 230000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD007-2026', 2, 7, 10, 7, '2026-12-06 10:30:00', 212000, 20000, 0, 192000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD008-2026', 2, 8, 5, 8, '2026-12-06 18:00:00', 320000, 20000, 0, 300000, 'DA_THANH_TOAN', 'Ap dung KM002'),

-- CUA HANG 3: SON TRA
('HD009-2026', 3, 9, 11, 1, '2026-12-05 07:45:00', 180000, 0, 0, 180000, 'HOAN_MOT_PHAN', 'Khach mua ca thu'),
('HD010-2026', 3, 10, 6, 2, '2026-12-05 16:15:00', 440000, 20000, 0, 420000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD011-2026', 3, 11, 11, 3, '2026-12-06 08:30:00', 220000, 20000, 0, 200000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD012-2026', 3, 12, 6, 4, '2026-12-06 19:00:00', 400000, 20000, 0, 380000, 'DA_THANH_TOAN', 'Ap dung KM002'),

-- CUA HANG 4: LIEN CHIEU
('HD013-2026', 4, 13, 12, 5, '2026-12-05 08:00:00', 96000, 14400, 0, 81600, 'DA_THANH_TOAN', 'Ap dung KM003 - sua va do uong'),
('HD014-2026', 4, 14, 7, 6, '2026-12-05 15:45:00', 164000, 24600, 0, 139400, 'DA_THANH_TOAN', 'Ap dung KM003 - sua va do uong'),
('HD015-2026', 4, 15, 12, 7, '2026-12-06 09:30:00', 128000, 19200, 0, 108800, 'DA_THANH_TOAN', 'Ap dung KM003 - sua'),
('HD016-2026', 4, 16, 7, 8, '2026-12-06 17:15:00', 180000, 27000, 0, 153000, 'DA_THANH_TOAN', 'Ap dung KM003 - sua'),

-- CUA HANG 5: CAM LE
('HD017-2026', 5, 17, 13, 1, '2026-12-05 07:30:00', 135000, 13000, 0, 122000, 'DA_THANH_TOAN', 'Ap dung KM001 - gao va dau xanh'),
('HD018-2026', 5, 18, 8, 2, '2026-12-05 16:00:00', 190000, 0, 0, 190000, 'DA_THANH_TOAN', 'Khach mua gao va thuc pham'),
('HD019-2026', 5, 19, 13, 3, '2026-12-06 10:00:00', 226000, 20000, 0, 206000, 'DA_THANH_TOAN', 'Ap dung KM002'),
('HD020-2026', 5, 20, 8, 4, '2026-12-06 18:30:00', 140000, 0, 0, 140000, 'HOAN_MOT_PHAN', 'Khach mua hang dong goi');


-- 2. CHI TIET HOA DON
INSERT INTO CT_HOA_DON (
    ma_hoa_don,
    ma_san_pham,
    ma_lo_hang,
    ten_san_pham_luc_ban,
    don_vi_luc_ban,
    so_luong,
    don_gia,
    tien_giam,
    thanh_tien
) VALUES

-- HD001: 65.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 1, NULL, 'Rau cải xanh', 'Kilogram', 1, 18000, 0, 18000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 2, NULL, 'Cà rốt', 'Kilogram', 1, 22000, 0, 22000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 3, NULL, 'Khoai tây', 'Kilogram', 1, 25000, 0, 25000),

-- HD002: 145.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD002-2026'), 4, NULL, 'Thịt heo ba chỉ', 'Kilogram', 1, 145000, 0, 145000),

-- HD003: 132.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'), 1, NULL, 'Rau cải xanh', 'Kilogram', 4, 18000, 0, 72000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'), 2, NULL, 'Cà rốt', 'Kilogram', 2.727, 22000, 0, 60000),

-- HD004: 95.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD004-2026'), 14, NULL, 'Gạo thơm 5kg', 'Gói', 1, 95000, 0, 95000),

-- HD005: 322.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'), 4, NULL, 'Thịt heo ba chỉ', 'Kilogram', 2, 145000, 0, 290000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'), 6, NULL, 'Trứng gà hộp 10 quả', 'Hộp', 1, 32000, 0, 32000),

-- HD006: 250.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD006-2026'), 5, NULL, 'Thịt bò', 'Kilogram', 1, 250000, 0, 250000),

-- HD007: 212.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'), 4, NULL, 'Thịt heo ba chỉ', 'Kilogram', 1, 145000, 0, 145000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'), 6, NULL, 'Trứng gà hộp 10 quả', 'Hộp', 1, 32000, 0, 32000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'), 2, NULL, 'Cà rốt', 'Kilogram', 1.591, 22000, 0, 35000),

-- HD008: 320.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 5, NULL, 'Thịt bò', 'Kilogram', 1, 250000, 0, 250000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 6, NULL, 'Trứng gà hộp 10 quả', 'Hộp', 1, 32000, 0, 32000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 19, NULL, 'Bánh quy bơ', 'Gói', 1, 38000, 0, 38000),

-- HD009: 180.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'), 7, NULL, 'Cá thu', 'Kilogram', 1, 180000, 0, 180000),

-- HD010: 440.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'), 8, NULL, 'Tôm sú', 'Kilogram', 2, 220000, 0, 440000),

-- HD011: 220.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'), 8, NULL, 'Tôm sú', 'Kilogram', 1, 220000, 0, 220000),

-- HD012: 400.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), 7, NULL, 'Cá thu', 'Kilogram', 1, 180000, 0, 180000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), 8, NULL, 'Tôm sú', 'Kilogram', 1, 220000, 0, 220000),

-- HD013: 96.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD013-2026'), 9, NULL, 'Sữa tươi không đường', 'Chai', 2, 32000, 0, 64000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD013-2026'), 11, NULL, 'Nước suối 500ml', 'Chai', 4, 6000, 0, 24000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD013-2026'), 12, NULL, 'Nước ngọt có gas', 'Lon', 0.667, 12000, 0, 8000),

-- HD014: 164.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 9, NULL, 'Sữa tươi không đường', 'Chai', 3, 32000, 0, 96000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 10, NULL, 'Sữa chua có đường', 'Hộp', 2, 28000, 0, 56000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 11, NULL, 'Nước suối 500ml', 'Chai', 2, 6000, 0, 12000),

-- HD015: 128.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD015-2026'), 9, NULL, 'Sữa tươi không đường', 'Chai', 4, 32000, 0, 128000),

-- HD016: 180.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'), 9, NULL, 'Sữa tươi không đường', 'Chai', 3, 32000, 0, 96000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'), 10, NULL, 'Sữa chua có đường', 'Hộp', 3, 28000, 0, 84000),

-- HD017: 135.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 13, NULL, 'Mì ăn liền', 'Gói', 1, 5000, 0, 5000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 14, NULL, 'Gạo thơm 5kg', 'Gói', 1, 95000, 0, 95000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 15, NULL, 'Đậu xanh', 'Gói', 1, 35000, 0, 35000),

-- HD018: 190.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD018-2026'), 14, NULL, 'Gạo thơm 5kg', 'Gói', 2, 95000, 0, 190000),

-- HD019: 226.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 16, NULL, 'Nước mắm', 'Chai', 2, 35000, 0, 70000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 17, NULL, 'Đường trắng', 'Gói', 3, 22000, 0, 66000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 18, NULL, 'Xúc xích đông lạnh', 'Gói', 2, 45000, 0, 90000),

-- HD020: 140.000
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'), 19, NULL, 'Bánh quy bơ', 'Gói', 2, 38000, 0, 76000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'), 20, NULL, 'Cá hộp sốt cà', 'Lon', 2, 28000, 0, 56000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'), 13, NULL, 'Mì ăn liền', 'Gói', 1.6, 5000, 0, 8000);


-- =====================================================
-- 3. AP DUNG KHUYEN MAI
-- =====================================================

INSERT INTO AP_DUNG_KHUYEN_MAI (
    ma_hoa_don,
    ma_khuyen_mai,
    so_tien_giam
) VALUES

-- KM001: GIAM 10% SAN PHAM RAU CU
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 1, 6500),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'), 1, 13200),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD004-2026'), 1, 9500),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 1, 13000),

-- KM002: GIAM 20.000 DONG CHO DON TU 200.000 DONG
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD006-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), 2, 20000),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 2, 20000),

-- KM003: GIAM 15% SAN PHAM SUA VA DO UONG
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD013-2026'), 3, 14400),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 3, 24600),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD015-2026'), 3, 19200),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'), 3, 27000);

-- =====================================================
-- 4. THANH TOAN
-- =====================================================

INSERT INTO THANH_TOAN (
    ma_hoa_don,
    phuong_thuc,
    so_tien,
    ma_giao_dich_ngan_hang,
    anh_minh_chung,
    xac_nhan_boi,
    xac_nhan_luc,
    trang_thai
) VALUES

-- CUA HANG 1
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD001-2026'), 'TIEN_MAT', 58500, NULL, NULL, 4, '2026-12-05 08:16:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD002-2026'), 'QR_NGAN_HANG', 145000, 'FC202612050001', NULL, 4, '2026-12-05 15:21:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'), 'TIEN_MAT', 118800, NULL, NULL, 4, '2026-12-06 09:11:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD004-2026'), 'QR_NGAN_HANG', 85500, 'FC202612060001', NULL, 4, '2026-12-06 16:31:00', 'DA_THANH_TOAN'),

-- CUA HANG 2
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'), 'TIEN_MAT', 302000, NULL, NULL, 5, '2026-12-05 09:01:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD006-2026'), 'QR_NGAN_HANG', 230000, 'FC202612050002', NULL, 5, '2026-12-05 17:01:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'), 'TIEN_MAT', 192000, NULL, NULL, 5, '2026-12-06 10:31:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'), 'QR_NGAN_HANG', 300000, 'FC202612060002', NULL, 5, '2026-12-06 18:01:00', 'DA_THANH_TOAN'),

-- CUA HANG 3
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'), 'TIEN_MAT', 180000, NULL, NULL, 6, '2026-12-05 07:46:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'), 'QR_NGAN_HANG', 420000, 'FC202612050003', NULL, 6, '2026-12-05 16:16:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'), 'TIEN_MAT', 200000, NULL, NULL, 6, '2026-12-06 08:31:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'), 'QR_NGAN_HANG', 380000, 'FC202612060003', NULL, 6, '2026-12-06 19:01:00', 'DA_THANH_TOAN'),

-- CUA HANG 4
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD013-2026'), 'TIEN_MAT', 81600, NULL, NULL, 7, '2026-12-05 08:01:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'), 'QR_NGAN_HANG', 139400, 'FC202612050004', NULL, 7, '2026-12-05 15:46:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD015-2026'), 'TIEN_MAT', 108800, NULL, NULL, 7, '2026-12-06 09:31:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'), 'QR_NGAN_HANG', 153000, 'FC202612060004', NULL, 7, '2026-12-06 17:16:00', 'DA_THANH_TOAN'),

-- CUA HANG 5
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'), 'TIEN_MAT', 122000, NULL, NULL, 8, '2026-12-05 07:31:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD018-2026'), 'QR_NGAN_HANG', 190000, 'FC202612050005', NULL, 8, '2026-12-05 16:01:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'), 'TIEN_MAT', 206000, NULL, NULL, 8, '2026-12-06 10:01:00', 'DA_THANH_TOAN'),
((SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'), 'QR_NGAN_HANG', 140000, 'FC202612060005', NULL, 8, '2026-12-06 18:31:00', 'DA_THANH_TOAN');
-- 1. Cap nhat hoa don HD018
UPDATE HOA_DON
SET tien_giam = 19000,
    tong_thanh_toan = 171000,
    ghi_chu = 'Ap dung KM001 - gao'
WHERE ma_hoa_don_code = 'HD018-2026';

-- 2. Them khuyen mai KM001 cho HD018
INSERT INTO AP_DUNG_KHUYEN_MAI (
    ma_hoa_don,
    ma_khuyen_mai,
    so_tien_giam
)
SELECT ma_hoa_don, 1, 19000
FROM HOA_DON
WHERE ma_hoa_don_code = 'HD018-2026';

-- 3. Cap nhat thanh toan HD018
UPDATE THANH_TOAN
SET so_tien = 171000
WHERE ma_hoa_don = (
    SELECT ma_hoa_don
    FROM HOA_DON
    WHERE ma_hoa_don_code = 'HD018-2026'
);


-- =====================================================
-- 5. SO DU DIEM
-- =====================================================

INSERT INTO SO_DU_DIEM (
    ma_khach_hang,
    diem_hien_co
) VALUES
(1, 2),
(2, 6),
(3, 5),
(4, 4),
(5, 3),
(6, 3),
(7, 2),
(8, 4);


-- =====================================================
-- 6. LICH SU DIEM
-- Chi ghi nhan cac hoa don co diem tich luy > 0
-- Moi diem het han sau 12 thang
-- =====================================================

INSERT INTO LICH_SU_DIEM (
    ma_khach_hang,
    ma_hoa_don,
    loai_giao_dich,
    diem_thay_doi,
    diem_con_lai,
    het_han_luc,
    ghi_chu,
    tao_luc
) VALUES

-- KH001: NGUYEN THI MAI
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD017-2026'),
 'TICH_DIEM', 1, 1, '2027-12-05 07:30:00',
 'Tich diem tu hoa don HD017-2026', '2026-12-05 07:30:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD009-2026'),
 'TICH_DIEM', 1, 2, '2027-12-05 07:45:00',
 'Tich diem tu hoa don HD009-2026', '2026-12-05 07:45:00'),

-- KH002: TRAN VAN NAM
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD002-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD002-2026'),
 'TICH_DIEM', 1, 1, '2027-12-05 15:20:00',
 'Tich diem tu hoa don HD002-2026', '2026-12-05 15:20:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD018-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD018-2026'),
 'TICH_DIEM', 1, 2, '2027-12-05 16:00:00',
 'Tich diem tu hoa don HD018-2026', '2026-12-05 16:00:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD010-2026'),
 'TICH_DIEM', 4, 6, '2027-12-05 16:15:00',
 'Tich diem tu hoa don HD010-2026', '2026-12-05 16:15:00'),

-- KH003: LE THI HOA
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD011-2026'),
 'TICH_DIEM', 2, 2, '2027-12-06 08:30:00',
 'Tich diem tu hoa don HD011-2026', '2026-12-06 08:30:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD003-2026'),
 'TICH_DIEM', 1, 3, '2027-12-06 09:10:00',
 'Tich diem tu hoa don HD003-2026', '2026-12-06 09:10:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD019-2026'),
 'TICH_DIEM', 2, 5, '2027-12-06 10:00:00',
 'Tich diem tu hoa don HD019-2026', '2026-12-06 10:00:00'),

-- KH004: PHAM VAN LONG
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD020-2026'),
 'TICH_DIEM', 1, 1, '2027-12-06 18:30:00',
 'Tich diem tu hoa don HD020-2026', '2026-12-06 18:30:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD012-2026'),
 'TICH_DIEM', 3, 4, '2027-12-06 19:00:00',
 'Tich diem tu hoa don HD012-2026', '2026-12-06 19:00:00'),

-- KH005: HOANG THI THAO
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD005-2026'),
 'TICH_DIEM', 3, 3, '2027-12-05 09:00:00',
 'Tich diem tu hoa don HD005-2026', '2026-12-05 09:00:00'),

-- KH006: DANG VAN TUAN
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD014-2026'),
 'TICH_DIEM', 1, 1, '2027-12-05 15:45:00',
 'Tich diem tu hoa don HD014-2026', '2026-12-05 15:45:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD006-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD006-2026'),
 'TICH_DIEM', 2, 3, '2027-12-05 17:00:00',
 'Tich diem tu hoa don HD006-2026', '2026-12-05 17:00:00'),

-- KH007: VO THI HUONG
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD015-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD015-2026'),
 'TICH_DIEM', 1, 1, '2027-12-06 09:30:00',
 'Tich diem tu hoa don HD015-2026', '2026-12-06 09:30:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD007-2026'),
 'TICH_DIEM', 1, 2, '2027-12-06 10:30:00',
 'Tich diem tu hoa don HD007-2026', '2026-12-06 10:30:00'),

-- KH008: BUI VAN HAI
((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD016-2026'),
 'TICH_DIEM', 1, 1, '2027-12-06 17:15:00',
 'Tich diem tu hoa don HD016-2026', '2026-12-06 17:15:00'),

((SELECT ma_khach_hang FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'),
 (SELECT ma_hoa_don FROM HOA_DON WHERE ma_hoa_don_code = 'HD008-2026'),
 'TICH_DIEM', 3, 4, '2027-12-06 18:00:00',
 'Tich diem tu hoa don HD008-2026', '2026-12-06 18:00:00');
-- =====================================================
-- 7. TRA HANG VA HOAN TIEN
-- =====================================================

-- 7.1. PHIEU TRA HANG

INSERT INTO PHIEU_TRA_HANG (
    ma_hoa_don,
    ma_cua_hang,
    ma_nguoi_tao,
    ma_nguoi_duyet,
    so_phieu,
    ngay_tra,
    ly_do,
    tong_tien_hoan,
    trang_thai
) VALUES

-- CUA HANG 1 - HAI CHAU
(
    (SELECT ma_hoa_don FROM HOA_DON
     WHERE ma_hoa_don_code = 'HD002-2026'),
    1, 9, 4,
    'TH001-2026',
    '2026-12-07 09:00:00',
    'Khach tra lai mot phan thit heo do khong dap ung nhu cau',
    29000,
    'DA_HOAN_TIEN'
),

-- CUA HANG 3 - SON TRA
(
    (SELECT ma_hoa_don FROM HOA_DON
     WHERE ma_hoa_don_code = 'HD009-2026'),
    3, 11, 6,
    'TH002-2026',
    '2026-12-07 10:30:00',
    'Khach tra lai mot phan ca thu do san pham khong dat yeu cau',
    45000,
    'DA_HOAN_TIEN'
),

-- CUA HANG 5 - CAM LE
(
    (SELECT ma_hoa_don FROM HOA_DON
     WHERE ma_hoa_don_code = 'HD020-2026'),
    5, 13, 8,
    'TH003-2026',
    '2026-12-07 14:00:00',
    'Khach tra lai mot so san pham do mua nham',
    66000,
    'DA_HOAN_TIEN'
);


-- =====================================================
-- 7.2. CHI TIET TRA HANG
-- =====================================================

INSERT INTO CT_TRA_HANG (
    ma_tra_hang,
    ma_ct_hoa_don,
    so_luong_tra,
    tien_hoan
) VALUES

-- TH001 - HD002: TRA 0.2 KG THIT HEO BA CHI
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH001-2026'),
    (
        SELECT ct.ma_ct_hoa_don
        FROM CT_HOA_DON ct
        JOIN HOA_DON hd ON ct.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD002-2026'
          AND ct.ma_san_pham = 4
    ),
    0.200,
    29000
),

-- TH002 - HD009: TRA 0.25 KG CA THU
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH002-2026'),
    (
        SELECT ct.ma_ct_hoa_don
        FROM CT_HOA_DON ct
        JOIN HOA_DON hd ON ct.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD009-2026'
          AND ct.ma_san_pham = 7
    ),
    0.250,
    45000
),

-- TH003 - HD020: TRA 1 GOI BANH QUY BO
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH003-2026'),
    (
        SELECT ct.ma_ct_hoa_don
        FROM CT_HOA_DON ct
        JOIN HOA_DON hd ON ct.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD020-2026'
          AND ct.ma_san_pham = 19
    ),
    1.000,
    38000
),

-- TH003 - HD020: TRA 1 LON CA HOP SOT CA
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH003-2026'),
    (
        SELECT ct.ma_ct_hoa_don
        FROM CT_HOA_DON ct
        JOIN HOA_DON hd ON ct.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD020-2026'
          AND ct.ma_san_pham = 20
    ),
    1.000,
    28000
);


-- =====================================================
-- 7.3. PHIEU HOAN TIEN
-- =====================================================

INSERT INTO PHIEU_HOAN_TIEN (
    ma_tra_hang,
    ma_thanh_toan_goc,
    ma_nguoi_thuc_hien,
    so_tien,
    phuong_thuc,
    ma_giao_dich_ngan_hang,
    ngay_hoan,
    trang_thai,
    khach_xac_nhan
) VALUES

-- HOAN TIEN HD002 - QR NGAN HANG
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH001-2026'),
    (
        SELECT tt.ma_thanh_toan
        FROM THANH_TOAN tt
        JOIN HOA_DON hd ON tt.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD002-2026'
    ),
    4,
    29000,
    'QR_NGAN_HANG',
    'REF202612070001',
    '2026-12-07 09:15:00',
    'DA_HOAN',
    1
),

-- HOAN TIEN HD009 - TIEN MAT
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH002-2026'),
    (
        SELECT tt.ma_thanh_toan
        FROM THANH_TOAN tt
        JOIN HOA_DON hd ON tt.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD009-2026'
    ),
    6,
    45000,
    'TIEN_MAT',
    NULL,
    '2026-12-07 10:45:00',
    'DA_HOAN',
    1
),

-- HOAN TIEN HD020 - QR NGAN HANG
(
    (SELECT ma_tra_hang FROM PHIEU_TRA_HANG
     WHERE so_phieu = 'TH003-2026'),
    (
        SELECT tt.ma_thanh_toan
        FROM THANH_TOAN tt
        JOIN HOA_DON hd ON tt.ma_hoa_don = hd.ma_hoa_don
        WHERE hd.ma_hoa_don_code = 'HD020-2026'
    ),
    8,
    66000,
    'QR_NGAN_HANG',
    'REF202612070002',
    '2026-12-07 14:15:00',
    'DA_HOAN',
    1
);