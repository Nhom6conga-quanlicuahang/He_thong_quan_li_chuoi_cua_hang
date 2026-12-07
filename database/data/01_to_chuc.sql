USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =========================================
-- 1. CHUOI CUA HANG
-- =========================================
INSERT INTO CHUOI_CUA_HANG (
    ma_chuoi, ten_chuoi, ma_so_thue, dia_chi,
    so_dien_thoai, email, trang_thai
) VALUES (
    1,
    'Chuỗi cửa hàng thực phẩm FoodChain Đà Nẵng',
    '0402256789',
    'Thành phố Đà Nẵng, Việt Nam',
    '02363888888',
    'contact@foodchain.vn',
    'HOAT_DONG'
);

-- =========================================
-- 2. KHU VUC
-- =========================================
INSERT INTO KHU_VUC (
    ma_khu_vuc, ma_chuoi, ten_khu_vuc, mo_ta, trang_thai
) VALUES
(1, 1, 'Khu vực Trung tâm', 'Quản lý các cửa hàng khu vực Hải Châu và Thanh Khê', 'HOAT_DONG'),
(2, 1, 'Khu vực Phía Đông', 'Quản lý cửa hàng khu vực Sơn Trà', 'HOAT_DONG'),
(3, 1, 'Khu vực Phía Tây và Nam', 'Quản lý các cửa hàng Liên Chiểu và Cẩm Lệ', 'HOAT_DONG');

-- =========================================
-- 3. CUA HANG
-- =========================================
INSERT INTO CUA_HANG (
    ma_cua_hang, ma_khu_vuc, ma_cua_hang_cha,
    ma_cua_hang_code, ten_cua_hang, dia_chi,
    so_dien_thoai, email, ngay_khai_truong, trang_thai
) VALUES
(
    1, 1, NULL, 'CH001',
    'FoodChain Hải Châu',
    'Quận Hải Châu, Thành phố Đà Nẵng, Việt Nam',
    '0905000001', 'haichau@foodchain.vn',
    '2024-01-10', 'HOAT_DONG'
),
(
    2, 1, NULL, 'CH002',
    'FoodChain Thanh Khê',
    'Quận Thanh Khê, Thành phố Đà Nẵng, Việt Nam',
    '0905000002', 'thanhkhe@foodchain.vn',
    '2024-02-15', 'HOAT_DONG'
),
(
    3, 2, NULL, 'CH003',
    'FoodChain Sơn Trà',
    'Quận Sơn Trà, Thành phố Đà Nẵng, Việt Nam',
    '0905000003', 'sontra@foodchain.vn',
    '2024-03-20', 'HOAT_DONG'
),
(
    4, 3, NULL, 'CH004',
    'FoodChain Liên Chiểu',
    'Quận Liên Chiểu, Thành phố Đà Nẵng, Việt Nam',
    '0905000004', 'lienchieu@foodchain.vn',
    '2024-04-25', 'HOAT_DONG'
),
(
    5, 3, NULL, 'CH005',
    'FoodChain Cẩm Lệ',
    'Quận Cẩm Lệ, Thành phố Đà Nẵng, Việt Nam',
    '0905000005', 'camle@foodchain.vn',
    '2024-05-30', 'HOAT_DONG'
);

-- =========================================
-- 4. KHO
-- =========================================
INSERT INTO KHO (
    ma_kho, ma_cua_hang, ma_kho_code,
    ten_kho, dia_chi, trang_thai
) VALUES
(1, 1, 'KHO001', 'Kho FoodChain Hải Châu', 'Quận Hải Châu, Đà Nẵng, Việt Nam', 'HOAT_DONG'),
(2, 2, 'KHO002', 'Kho FoodChain Thanh Khê', 'Quận Thanh Khê, Đà Nẵng, Việt Nam', 'HOAT_DONG'),
(3, 3, 'KHO003', 'Kho FoodChain Sơn Trà', 'Quận Sơn Trà, Đà Nẵng, Việt Nam', 'HOAT_DONG'),
(4, 4, 'KHO004', 'Kho FoodChain Liên Chiểu', 'Quận Liên Chiểu, Đà Nẵng, Việt Nam', 'HOAT_DONG'),
(5, 5, 'KHO005', 'Kho FoodChain Cẩm Lệ', 'Quận Cẩm Lệ, Đà Nẵng, Việt Nam', 'HOAT_DONG');
