
USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =====================================================
-- 6. KHUYEN MAI VA TICH DIEM
-- =====================================================

-- 1. CHUONG_TRINH_KHUYEN_MAI
INSERT INTO CHUONG_TRINH_KHUYEN_MAI (
    ma_khuyen_mai,
    ma_khuyen_mai_code,
    ten_khuyen_mai,
    mo_ta,
    loai_giam,
    gia_tri_giam,
    giam_toi_da,
    ngan_sach,
    don_toi_thieu,
    bat_dau,
    ket_thuc,
    nguoi_tao,
    nguoi_duyet,
    trang_thai
) VALUES
(
    1, 'KM001-2026',
    'Ưu đãi rau củ tươi',
    'Giảm giá các sản phẩm rau củ quả',
    'PHAN_TRAM', 10, 30000,
    5000000, 50000,
    '2026-12-01 00:00:00',
    '2027-01-31 23:59:59',
    1, 2, 'DANG_AP_DUNG'
),
(
    2, 'KM002-2026',
    'Giảm 20.000 đồng cho đơn hàng',
    'Giảm trực tiếp 20.000 đồng cho đơn hàng từ 200.000 đồng',
    'SO_TIEN', 20000, NULL,
    3000000, 200000,
    '2026-12-01 00:00:00',
    '2026-12-31 23:59:59',
    1, 2, 'DANG_AP_DUNG'
),
(
    3, 'KM003-2026',
    'Ưu đãi sữa và đồ uống',
    'Giảm 15 phần trăm các sản phẩm sữa và đồ uống',
    'PHAN_TRAM', 15, 30000,
    4000000, 50000,
    '2026-12-01 00:00:00',
    '2027-02-28 23:59:59',
    1, 2, 'DANG_AP_DUNG'
),
(
    4, 'KM004-2026',
    'Khuyến mãi khách hàng thân thiết',
    'Giảm 5 phần trăm cho đơn hàng từ 300.000 đồng',
    'PHAN_TRAM', 5, 50000,
    6000000, 300000,
    '2026-12-01 00:00:00',
    '2027-03-31 23:59:59',
    1, 2, 'DANG_AP_DUNG'
),
(
    5, 'KM005-2026',
    'Ưu đãi tháng 11',
    'Chương trình giảm giá thực phẩm trong tháng 11',
    'PHAN_TRAM', 10, 40000,
    2000000, 100000,
    '2026-11-01 00:00:00',
    '2026-11-30 23:59:59',
    1, 2, 'KET_THUC'
);


-- 2. KM_SAN_PHAM
INSERT INTO KM_SAN_PHAM (
    ma_khuyen_mai,
    ma_san_pham
) VALUES
-- KM001: Rau củ
(1, 1),
(1, 2),
(1, 3),
(1, 14),
(1, 15),

-- KM002: Thực phẩm tươi sống
(2, 4),
(2, 5),
(2, 6),
(2, 7),
(2, 8),
(2, 18),

-- KM003: Sữa và đồ uống
(3, 9),
(3, 10),
(3, 11),
(3, 12),

-- KM004: Một số mặt hàng thiết yếu
(4, 13),
(4, 14),
(4, 15),
(4, 16),
(4, 17),
(4, 19),
(4, 20),

-- KM005: Thực phẩm tháng 11
(5, 4),
(5, 5),
(5, 7),
(5, 8),
(5, 18);


-- 3. CAU_HINH_TICH_DIEM
INSERT INTO CAU_HINH_TICH_DIEM (
    ma_cau_hinh,
    ty_le_tich_diem,
    gia_tri_mot_diem,
    ngay_het_han_thang,
    diem_toi_thieu_doi,
    nguoi_tao,
    nguoi_duyet,
    hieu_luc_tu,
    hieu_luc_den,
    trang_thai
) VALUES
(
    1, 0.0100, 1000,
    12, 100,
    1, 2,
    '2025-01-01 00:00:00',
    '2025-12-31 23:59:59',
    'HET_HIEU_LUC'
),
(
    2, 0.0100, 1000,
    12, 100,
    1, 2,
    '2026-01-01 00:00:00',
    NULL,
    'DANG_AP_DUNG'
);


-- 4. HANG_THANH_VIEN
INSERT INTO HANG_THANH_VIEN (
    ma_hang,
    ma_hang_code,
    ten_hang,
    chi_tieu_toi_thieu,
    quyen_loi,
    trang_thai,
    nguoi_tao,
    nguoi_duyet
) VALUES
(
    1, 'HANG001',
    'Thành viên',
    0,
    'Tích điểm theo giá trị đơn hàng',
    'HOAT_DONG',
    1, 2
),
(
    2, 'HANG002',
    'Bạc',
    1000000,
    'Được hưởng ưu đãi dành cho thành viên hạng Bạc',
    'HOAT_DONG',
    1, 2
),
(
    3, 'HANG003',
    'Vàng',
    5000000,
    'Được hưởng ưu đãi dành cho thành viên hạng Vàng',
    'HOAT_DONG',
    1, 2
),
(
    4, 'HANG004',
    'Kim cương',
    10000000,
    'Được hưởng các ưu đãi cao cấp dành cho thành viên Kim cương',
    'HOAT_DONG',
    1, 2
);


-- 5. LICH_SU_HANG_KHACH
INSERT INTO LICH_SU_HANG_KHACH (
    ma_khach_hang,
    ma_hang,
    tu_ngay,
    den_ngay,
    ly_do
) VALUES
-- Khách hàng KH001: từ Bạc lên Vàng
(1, 2, '2026-01-01 00:00:00',
 '2026-06-30 23:59:59',
 'Đạt điều kiện nâng hạng Vàng'),
(1, 3, '2026-07-01 00:00:00',
 NULL,
 'Nâng hạng thành viên Vàng'),

-- Khách hàng KH002
(2, 2, '2026-02-01 00:00:00',
 NULL,
 'Đạt điều kiện hạng Bạc'),

-- Khách hàng KH003
(3, 3, '2026-01-15 00:00:00',
 NULL,
 'Đạt điều kiện hạng Vàng'),

-- Khách hàng KH004
(4, 1, '2026-03-01 00:00:00',
 NULL,
 'Đăng ký thành viên'),

-- Khách hàng KH005
(5, 4, '2026-01-10 00:00:00',
 NULL,
 'Đạt điều kiện hạng Kim cương'),

-- Khách hàng KH006
(6, 2, '2026-04-01 00:00:00',
 NULL,
 'Đạt điều kiện hạng Bạc'),

-- Khách hàng KH007
(7, 1, '2026-05-01 00:00:00',
 NULL,
 'Đăng ký thành viên'),

-- Khách hàng KH008
(8, 2, '2026-06-01 00:00:00',
 NULL,
 'Đạt điều kiện hạng Bạc');
