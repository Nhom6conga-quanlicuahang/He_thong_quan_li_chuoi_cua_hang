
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

-- =========================================
-- PHAN 2: VAI TRO, QUYEN, NHAN VIEN,
-- KHACH HANG VA TAI KHOAN
-- =========================================

-- 1. VAI TRO
INSERT INTO VAI_TRO (
    ma_vai_tro, ma_vai_tro_code, ten_vai_tro,
    mo_ta, he_thong, trang_thai
) VALUES
(1, 'SUPER_ADMIN', 'Quản trị hệ thống', 'Quản lý toàn bộ hệ thống', 1, 'HOAT_DONG'),
(2, 'CHAIN_MANAGER', 'Quản lý chuỗi', 'Quản lý hoạt động toàn chuỗi', 1, 'HOAT_DONG'),
(3, 'AREA_MANAGER', 'Quản lý khu vực', 'Quản lý các cửa hàng thuộc khu vực', 0, 'HOAT_DONG'),
(4, 'STORE_MANAGER', 'Quản lý cửa hàng', 'Quản lý hoạt động tại cửa hàng', 0, 'HOAT_DONG'),
(5, 'WAREHOUSE_STAFF', 'Nhân viên kho', 'Quản lý hoạt động nhập xuất kho', 0, 'HOAT_DONG'),
(6, 'CASHIER', 'Thu ngân', 'Thực hiện bán hàng và thanh toán', 0, 'HOAT_DONG'),
(7, 'ACCOUNTANT', 'Kế toán', 'Quản lý thu chi và công nợ', 1, 'HOAT_DONG'),
(8, 'CUSTOMER', 'Khách hàng', 'Tài khoản dành cho khách hàng', 0, 'HOAT_DONG');

-- 2. QUYEN
INSERT INTO QUYEN (
    ma_quyen, ma_quyen_code, ten_quyen, nhom_quyen, mo_ta
) VALUES
(1, 'USER_VIEW', 'Xem tài khoản', 'ADMIN', 'Xem danh sách tài khoản'),
(2, 'USER_MANAGE', 'Quản lý tài khoản', 'ADMIN', 'Thêm, sửa, khóa và mở khóa tài khoản'),
(3, 'ROLE_MANAGE', 'Quản lý vai trò', 'ADMIN', 'Quản lý vai trò và quyền hạn'),
(4, 'STORE_MANAGE', 'Quản lý cửa hàng', 'ORGANIZATION', 'Quản lý thông tin cửa hàng'),
(5, 'PRODUCT_MANAGE', 'Quản lý sản phẩm', 'PRODUCT', 'Quản lý danh mục và sản phẩm'),
(6, 'INVENTORY_VIEW', 'Xem tồn kho', 'WAREHOUSE', 'Theo dõi số lượng tồn kho'),
(7, 'INVENTORY_MANAGE', 'Quản lý kho', 'WAREHOUSE', 'Thực hiện nghiệp vụ kho'),
(8, 'POS_SELL', 'Bán hàng', 'POS', 'Tạo hóa đơn bán hàng'),
(9, 'CUSTOMER_MANAGE', 'Quản lý khách hàng', 'CUSTOMER', 'Quản lý thông tin khách hàng'),
(10, 'REPORT_VIEW', 'Xem báo cáo', 'REPORT', 'Xem báo cáo kinh doanh'),
(11, 'ACCOUNTING_MANAGE', 'Quản lý kế toán', 'ACCOUNTING', 'Quản lý thu chi và công nợ'),
(12, 'SYSTEM_BACKUP', 'Sao lưu dữ liệu', 'SYSTEM', 'Sao lưu và phục hồi dữ liệu');

-- 3. GAN QUYEN CHO VAI TRO
INSERT INTO VAI_TRO_QUYEN (ma_vai_tro, ma_quyen) VALUES
-- Quan tri he thong
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),
(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),

-- Quan ly chuoi
(2,1),(2,2),(2,4),(2,5),(2,6),(2,7),
(2,8),(2,9),(2,10),(2,11),

-- Quan ly khu vuc
(3,1),(3,4),(3,5),(3,6),(3,7),(3,8),(3,9),(3,10),

-- Quan ly cua hang
(4,1),(4,5),(4,6),(4,7),(4,8),(4,9),(4,10),

-- Nhan vien kho
(5,5),(5,6),(5,7),

-- Thu ngan
(6,8),(6,9),

-- Ke toan
(7,10),(7,11),

-- Khach hang
(8,9);

-- 4. NHAN VIEN
INSERT INTO NHAN_VIEN (
    ma_nhan_vien, ma_cua_hang, ma_nhan_vien_code,
    ho_ten, ngay_sinh, gioi_tinh, so_dien_thoai,
    email, dia_chi, ngay_vao_lam, trang_thai
) VALUES
(1, NULL, 'NV001', 'Nguyễn Văn An', '1985-03-12', 'NAM',
 '0914000001', 'an@foodchain.vn', 'Đà Nẵng', '2024-01-01', 'DANG_LAM'),

(2, NULL, 'NV002', 'Trần Thị Bình', '1988-06-20', 'NU',
 '0914000002', 'binh@foodchain.vn', 'Đà Nẵng', '2024-01-05', 'DANG_LAM'),

(3, NULL, 'NV003', 'Lê Văn Cường', '1990-08-15', 'NAM',
 '0914000003', 'cuong@foodchain.vn', 'Đà Nẵng', '2024-01-10', 'DANG_LAM'),

(4, 1, 'NV004', 'Phạm Thị Dung', '1995-02-10', 'NU',
 '0914000004', 'dung@foodchain.vn', 'Hải Châu, Đà Nẵng', '2024-02-01', 'DANG_LAM'),

(5, 2, 'NV005', 'Hoàng Văn Đức', '1993-04-18', 'NAM',
 '0914000005', 'duc@foodchain.vn', 'Thanh Khê, Đà Nẵng', '2024-02-10', 'DANG_LAM'),

(6, 3, 'NV006', 'Võ Thị Hạnh', '1996-07-22', 'NU',
 '0914000006', 'hanh@foodchain.vn', 'Sơn Trà, Đà Nẵng', '2024-03-01', 'DANG_LAM'),

(7, 4, 'NV007', 'Đặng Văn Hùng', '1992-09-14', 'NAM',
 '0914000007', 'hung@foodchain.vn', 'Liên Chiểu, Đà Nẵng', '2024-03-10', 'DANG_LAM'),

(8, 5, 'NV008', 'Bùi Thị Lan', '1997-11-05', 'NU',
 '0914000008', 'lan@foodchain.vn', 'Cẩm Lệ, Đà Nẵng', '2024-04-01', 'DANG_LAM'),

(9, 1, 'NV009', 'Nguyễn Văn Minh', '1998-01-16', 'NAM',
 '0914000009', 'minh@foodchain.vn', 'Hải Châu, Đà Nẵng', '2024-04-05', 'DANG_LAM'),

(10, 2, 'NV010', 'Trần Thị Ngọc', '1999-05-21', 'NU',
 '0914000010', 'ngoc@foodchain.vn', 'Thanh Khê, Đà Nẵng', '2024-04-10', 'DANG_LAM'),

(11, 3, 'NV011', 'Lê Văn Phúc', '1996-12-09', 'NAM',
 '0914000011', 'phuc@foodchain.vn', 'Sơn Trà, Đà Nẵng', '2024-05-01', 'DANG_LAM'),

(12, 4, 'NV012', 'Phạm Thị Quỳnh', '1998-10-25', 'NU',
 '0914000012', 'quynh@foodchain.vn', 'Liên Chiểu, Đà Nẵng', '2024-05-05', 'DANG_LAM'),

(13, 5, 'NV013', 'Hoàng Văn Sơn', '1995-06-30', 'NAM',
 '0914000013', 'son@foodchain.vn', 'Cẩm Lệ, Đà Nẵng', '2024-05-10', 'DANG_LAM');

-- 5. KHACH HANG
INSERT INTO KHACH_HANG (
    ma_khach_hang, ma_khach_hang_code, ho_ten,
    so_dien_thoai, email, ngay_sinh, gioi_tinh,
    dia_chi, ngay_dang_ky, trang_thai
) VALUES
(1, 'KH001', 'Nguyễn Thị Mai', '0935000001', 'mai@gmail.com',
 '1995-02-15', 'NU', 'Hải Châu, Đà Nẵng', '2025-01-10', 'HOAT_DONG'),

(2, 'KH002', 'Trần Văn Nam', '0935000002', 'nam@gmail.com',
 '1990-05-20', 'NAM', 'Thanh Khê, Đà Nẵng', '2025-01-15', 'HOAT_DONG'),

(3, 'KH003', 'Lê Thị Hoa', '0935000003', 'hoa@gmail.com',
 '1998-07-12', 'NU', 'Sơn Trà, Đà Nẵng', '2025-02-01', 'HOAT_DONG'),

(4, 'KH004', 'Phạm Văn Long', '0935000004', 'long@gmail.com',
 '1989-09-25', 'NAM', 'Liên Chiểu, Đà Nẵng', '2025-02-10', 'HOAT_DONG'),

(5, 'KH005', 'Hoàng Thị Thảo', '0935000005', 'thao@gmail.com',
 '1997-12-05', 'NU', 'Cẩm Lệ, Đà Nẵng', '2025-03-01', 'HOAT_DONG'),

(6, 'KH006', 'Đặng Văn Tuấn', '0935000006', 'tuan@gmail.com',
 '1992-04-18', 'NAM', 'Hải Châu, Đà Nẵng', '2025-03-15', 'HOAT_DONG'),

(7, 'KH007', 'Võ Thị Hương', '0935000007', 'huong@gmail.com',
 '1996-08-22', 'NU', 'Thanh Khê, Đà Nẵng', '2025-04-01', 'HOAT_DONG'),

(8, 'KH008', 'Bùi Văn Hải', '0935000008', 'hai@gmail.com',
 '1991-11-11', 'NAM', 'Sơn Trà, Đà Nẵng', '2025-04-15', 'HOAT_DONG');

-- 6. TAI KHOAN
-- Tam thoi dung chuoi danh dau cho mat khau demo.
-- Se thay bang BCrypt hash cua "123456" khi hoan thien phan dang nhap.
INSERT INTO TAI_KHOAN (
    ma_tai_khoan, ten_dang_nhap, mat_khau_hash,
    ma_nhan_vien, ma_khach_hang, trang_thai,
    doi_mat_khau_lan_dau, tao_luc, cap_nhat_luc
) VALUES
(1, 'admin', 'CHUA_TAO_BCRYPT_HASH_123456', 1, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(2, 'quanlychuoi', 'CHUA_TAO_BCRYPT_HASH_123456', 2, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(3, 'quanlykhuvuc', 'CHUA_TAO_BCRYPT_HASH_123456', 3, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(4, 'ql_haichau', 'CHUA_TAO_BCRYPT_HASH_123456', 4, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(5, 'ql_thanhkhe', 'CHUA_TAO_BCRYPT_HASH_123456', 5, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(6, 'ql_sontra', 'CHUA_TAO_BCRYPT_HASH_123456', 6, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(7, 'ql_lienchieu', 'CHUA_TAO_BCRYPT_HASH_123456', 7, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(8, 'ql_camle', 'CHUA_TAO_BCRYPT_HASH_123456', 8, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(9, 'nhanvien_hc', 'CHUA_TAO_BCRYPT_HASH_123456', 9, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(10, 'nhanvien_tk', 'CHUA_TAO_BCRYPT_HASH_123456', 10, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(11, 'nhanvien_st', 'CHUA_TAO_BCRYPT_HASH_123456', 11, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(12, 'nhanvien_lc', 'CHUA_TAO_BCRYPT_HASH_123456', 12, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(13, 'nhanvien_cl', 'CHUA_TAO_BCRYPT_HASH_123456', 13, NULL, 'HOAT_DONG', 1, NOW(), NOW()),

(14, 'khachhang01', 'CHUA_TAO_BCRYPT_HASH_123456', NULL, 1, 'HOAT_DONG', 1, NOW(), NOW()),
(15, 'khachhang02', 'CHUA_TAO_BCRYPT_HASH_123456', NULL, 2, 'HOAT_DONG', 1, NOW(), NOW()),
(16, 'khachhang03', 'CHUA_TAO_BCRYPT_HASH_123456', NULL, 3, 'HOAT_DONG', 1, NOW(), NOW()),
(17, 'khachhang04', 'CHUA_TAO_BCRYPT_HASH_123456', NULL, 4, 'HOAT_DONG', 1, NOW(), NOW()),
(18, 'khachhang05', 'CHUA_TAO_BCRYPT_HASH_123456', NULL, 5, 'HOAT_DONG', 1, NOW(), NOW());

-- 7. GAN VAI TRO CHO TAI KHOAN

INSERT INTO TAI_KHOAN_VAI_TRO (
    ma_gan_vai_tro, ma_tai_khoan, ma_vai_tro,
    pham_vi_loai, ma_pham_vi
) VALUES
(1, 1, 1, 'TOAN_HE_THONG', 0),
(2, 2, 2, 'TOAN_HE_THONG', 0),
(3, 3, 3, 'KHU_VUC', 1),

(4, 4, 4, 'CUA_HANG', 1),
(5, 5, 4, 'CUA_HANG', 2),
(6, 6, 4, 'CUA_HANG', 3),
(7, 7, 4, 'CUA_HANG', 4),
(8, 8, 4, 'CUA_HANG', 5),

(9, 9, 6, 'CUA_HANG', 1),
(10, 10, 6, 'CUA_HANG', 2),
(11, 11, 6, 'CUA_HANG', 3),
(12, 12, 6, 'CUA_HANG', 4),
(13, 13, 6, 'CUA_HANG', 5),

(14, 14, 8, 'TOAN_HE_THONG', 0),
(15, 15, 8, 'TOAN_HE_THONG', 0),
(16, 16, 8, 'TOAN_HE_THONG', 0),
(17, 17, 8, 'TOAN_HE_THONG', 0),
(18, 18, 8, 'TOAN_HE_THONG', 0);


-- =========================================
-- PHAN 3: DON VI TINH, DANH MUC, SAN PHAM,
-- NHA CUNG CAP VA SAN PHAM NHA CUNG CAP
-- =========================================

-- 1. DON VI TINH
INSERT INTO DON_VI_TINH (
    ma_don_vi, ma_don_vi_code, ten_don_vi, mo_ta, trang_thai
) VALUES
(1, 'KG', 'Kilogram', 'Đơn vị tính theo kilogram', 'SU_DUNG'),
(2, 'GOI', 'Gói', 'Đơn vị tính theo gói sản phẩm', 'SU_DUNG'),
(3, 'CHAI', 'Chai', 'Đơn vị tính theo chai', 'SU_DUNG'),
(4, 'HOP', 'Hộp', 'Đơn vị tính theo hộp', 'SU_DUNG'),
(5, 'LON', 'Lon', 'Đơn vị tính theo lon', 'SU_DUNG'),
(6, 'TUI', 'Túi', 'Đơn vị tính theo túi', 'SU_DUNG');

-- 2. DANH MUC SAN PHAM
INSERT INTO DANH_MUC_SAN_PHAM (
    ma_danh_muc, ma_danh_muc_cha,
    ma_danh_muc_code, ten_danh_muc, mo_ta, trang_thai
) VALUES
(1, NULL, 'DM001', 'Rau củ quả', 'Các loại rau xanh và củ quả tươi', 'HOAT_DONG'),
(2, NULL, 'DM002', 'Thịt và trứng', 'Các loại thịt và trứng', 'HOAT_DONG'),
(3, NULL, 'DM003', 'Hải sản', 'Các loại cá và hải sản tươi sống', 'HOAT_DONG'),
(4, NULL, 'DM004', 'Sữa và sản phẩm từ sữa', 'Sữa tươi, sữa chua và các sản phẩm từ sữa', 'HOAT_DONG'),
(5, NULL, 'DM005', 'Đồ uống', 'Nước uống và nước giải khát', 'HOAT_DONG'),
(6, NULL, 'DM006', 'Thực phẩm khô', 'Các loại thực phẩm khô và ngũ cốc', 'HOAT_DONG'),
(7, NULL, 'DM007', 'Gia vị', 'Gia vị và nguyên liệu nấu ăn', 'HOAT_DONG'),
(8, NULL, 'DM008', 'Đồ đông lạnh', 'Thực phẩm được bảo quản đông lạnh', 'HOAT_DONG'),
(9, NULL, 'DM009', 'Bánh kẹo', 'Các loại bánh và kẹo đóng gói', 'HOAT_DONG'),
(10, NULL, 'DM010', 'Đồ hộp', 'Thực phẩm đóng hộp và đóng gói sẵn', 'HOAT_DONG');

-- 3. NHA CUNG CAP
INSERT INTO NHA_CUNG_CAP (
    ma_nha_cung_cap, ma_ncc_code, ten_nha_cung_cap,
    ma_so_thue, nguoi_lien_he, so_dien_thoai,
    email, dia_chi, so_tai_khoan, ten_ngan_hang, trang_thai
) VALUES
(1, 'NCC001', 'Công ty TNHH Thực phẩm Xanh Đà Nẵng',
 '0401000001', 'Nguyễn Văn Bình', '0906000001',
 'xanh@ncc.vn', 'Hải Châu, Đà Nẵng',
 '123456789001', 'Vietcombank', 'DANG_HOP_TAC'),

(2, 'NCC002', 'Công ty TNHH Nông sản Miền Trung',
 '0401000002', 'Trần Thị Hương', '0906000002',
 'nongsan@ncc.vn', 'Cẩm Lệ, Đà Nẵng',
 '123456789002', 'BIDV', 'DANG_HOP_TAC'),

(3, 'NCC003', 'Công ty Thực phẩm Biển Việt',
 '0401000003', 'Lê Văn Thành', '0906000003',
 'bienviet@ncc.vn', 'Sơn Trà, Đà Nẵng',
 '123456789003', 'Agribank', 'DANG_HOP_TAC'),

(4, 'NCC004', 'Công ty Sữa và Đồ uống Đại Phát',
 '0401000004', 'Phạm Thị Mai', '0906000004',
 'daiphat@ncc.vn', 'Thanh Khê, Đà Nẵng',
 '123456789004', 'VietinBank', 'DANG_HOP_TAC'),

(5, 'NCC005', 'Công ty Thực phẩm Đóng gói An Phú',
 '0401000005', 'Hoàng Văn Nam', '0906000005',
 'anphu@ncc.vn', 'Liên Chiểu, Đà Nẵng',
 '123456789005', 'MB Bank', 'DANG_HOP_TAC');

-- 4. SAN PHAM
-- Lưu ý:
-- quan_ly_lo = 1: Có quản lý lô hàng
-- theo_doi_han_su_dung = 1: Có theo dõi hạn sử dụng
-- Sản phẩm có hạn sử dụng đều được bật quản lý lô.

INSERT INTO SAN_PHAM (
    ma_san_pham, ma_danh_muc, ma_don_vi,
    ma_san_pham_code, ma_vach, ten_san_pham,
    mo_ta, gia_ban, quan_ly_lo,
    theo_doi_han_su_dung, muc_ton_toi_thieu, trang_thai
) VALUES
-- Rau củ quả
(1, 1, 1, 'SP001', '8938501000001', 'Rau cải xanh',
 'Rau cải xanh tươi', 18000, 1, 1, 10, 'DANG_KINH_DOANH'),

(2, 1, 1, 'SP002', '8938501000002', 'Cà rốt',
 'Cà rốt tươi', 22000, 1, 1, 10, 'DANG_KINH_DOANH'),

(3, 1, 1, 'SP003', '8938501000003', 'Khoai tây',
 'Khoai tây loại ngon', 25000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Thịt và trứng
(4, 2, 1, 'SP004', '8938501000004', 'Thịt heo ba chỉ',
 'Thịt heo ba chỉ tươi', 145000, 1, 1, 8, 'DANG_KINH_DOANH'),

(5, 2, 1, 'SP005', '8938501000005', 'Thịt bò',
 'Thịt bò tươi', 250000, 1, 1, 5, 'DANG_KINH_DOANH'),

(6, 2, 4, 'SP006', '8938501000006', 'Trứng gà hộp 10 quả',
 'Hộp gồm 10 quả trứng gà', 32000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Hải sản
(7, 3, 1, 'SP007', '8938501000007', 'Cá thu',
 'Cá thu tươi', 180000, 1, 1, 5, 'DANG_KINH_DOANH'),

(8, 3, 1, 'SP008', '8938501000008', 'Tôm sú',
 'Tôm sú tươi', 220000, 1, 1, 5, 'DANG_KINH_DOANH'),

-- Sữa và sản phẩm từ sữa
(9, 4, 3, 'SP009', '8938501000009', 'Sữa tươi không đường',
 'Sữa tươi đóng chai', 32000, 1, 1, 10, 'DANG_KINH_DOANH'),

(10, 4, 4, 'SP010', '8938501000010', 'Sữa chua có đường',
 'Sữa chua đóng hộp', 28000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Đồ uống
(11, 5, 3, 'SP011', '8938501000011', 'Nước suối 500ml',
 'Nước uống đóng chai', 6000, 1, 1, 20, 'DANG_KINH_DOANH'),

(12, 5, 5, 'SP012', '8938501000012', 'Nước ngọt có gas',
 'Nước giải khát đóng lon', 12000, 1, 1, 20, 'DANG_KINH_DOANH'),

-- Thực phẩm khô
(13, 6, 2, 'SP013', '8938501000013', 'Mì ăn liền',
 'Mì ăn liền đóng gói', 5000, 1, 1, 30, 'DANG_KINH_DOANH'),

(14, 6, 2, 'SP014', '8938501000014', 'Gạo thơm 5kg',
 'Gạo thơm túi 5kg', 95000, 1, 1, 10, 'DANG_KINH_DOANH'),

(15, 6, 2, 'SP015', '8938501000015', 'Đậu xanh',
 'Đậu xanh đóng gói', 35000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Gia vị
(16, 7, 3, 'SP016', '8938501000016', 'Nước mắm',
 'Nước mắm chai 500ml', 35000, 1, 1, 10, 'DANG_KINH_DOANH'),

(17, 7, 2, 'SP017', '8938501000017', 'Đường trắng',
 'Đường trắng đóng gói', 22000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Đồ đông lạnh
(18, 8, 2, 'SP018', '8938501000018', 'Xúc xích đông lạnh',
 'Xúc xích đóng gói bảo quản đông lạnh', 45000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Bánh kẹo
(19, 9, 2, 'SP019', '8938501000019', 'Bánh quy bơ',
 'Bánh quy đóng gói', 38000, 1, 1, 10, 'DANG_KINH_DOANH'),

-- Đồ hộp
(20, 10, 5, 'SP020', '8938501000020', 'Cá hộp sốt cà',
 'Cá hộp sốt cà chua', 28000, 1, 1, 10, 'DANG_KINH_DOANH');

-- 5. LIEN KET SAN PHAM VA NHA CUNG CAP
INSERT INTO SAN_PHAM_NHA_CUNG_CAP (
    ma_san_pham, ma_nha_cung_cap,
    ma_san_pham_ncc, gia_nhap_tham_khao,
    thoi_gian_giao_du_kien
) VALUES
(1, 1, 'XANH-SP001', 12000, 1),
(2, 1, 'XANH-SP002', 15000, 1),
(3, 1, 'XANH-SP003', 18000, 1),
(4, 2, 'NONGSAN-SP004', 120000, 1),
(5, 2, 'NONGSAN-SP005', 210000, 2),
(6, 2, 'NONGSAN-SP006', 25000, 1),
(7, 3, 'BIENViet-SP007', 150000, 1),
(8, 3, 'BIENViet-SP008', 185000, 1),
(9, 4, 'DAIPHAT-SP009', 25000, 1),
(10, 4, 'DAIPHAT-SP010', 21000, 1),
(11, 4, 'DAIPHAT-SP011', 4000, 1),
(12, 4, 'DAIPHAT-SP012', 8500, 1),
(13, 5, 'ANPHU-SP013', 3500, 2),
(14, 5, 'ANPHU-SP014', 78000, 2),
(15, 5, 'ANPHU-SP015', 27000, 2),
(16, 5, 'ANPHU-SP016', 26000, 2),
(17, 5, 'ANPHU-SP017', 16000, 2),
(18, 5, 'ANPHU-SP018', 35000, 2),
(19, 5, 'ANPHU-SP019', 29000, 2),
(20, 5, 'ANPHU-SP020', 21000, 2);

INSERT INTO LO_HANG (
    ma_lo_hang, ma_san_pham, ma_kho, ma_lo_code,
    ngay_san_xuat, han_su_dung, ngay_nhap, trang_thai
) VALUES
(1, 1, 1, 'LO001-CH001', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(2, 2, 1, 'LO002-CH001', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(3, 4, 1, 'LO004-CH001', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(4, 7, 1, 'LO007-CH001', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(5, 9, 1, 'LO009-CH001', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

(6, 1, 2, 'LO001-CH002', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(7, 2, 2, 'LO002-CH002', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(8, 4, 2, 'LO004-CH002', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(9, 7, 2, 'LO007-CH002', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(10, 9, 2, 'LO009-CH002', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

(11, 1, 3, 'LO001-CH003', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(12, 2, 3, 'LO002-CH003', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(13, 4, 3, 'LO004-CH003', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(14, 7, 3, 'LO007-CH003', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(15, 9, 3, 'LO009-CH003', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

(16, 1, 4, 'LO001-CH004', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(17, 2, 4, 'LO002-CH004', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(18, 4, 4, 'LO004-CH004', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(19, 7, 4, 'LO007-CH004', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(20, 9, 4, 'LO009-CH004', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG'),

(21, 1, 5, 'LO001-CH005', '2026-12-01', '2026-12-10', '2026-12-05', 'DANG_SU_DUNG'),
(22, 2, 5, 'LO002-CH005', '2026-12-01', '2026-12-15', '2026-12-05', 'DANG_SU_DUNG'),
(23, 4, 5, 'LO004-CH005', '2026-12-02', '2026-12-12', '2026-12-05', 'DANG_SU_DUNG'),
(24, 7, 5, 'LO007-CH005', '2026-12-02', '2026-12-09', '2026-12-05', 'DANG_SU_DUNG'),
(25, 9, 5, 'LO009-CH005', '2026-12-01', '2026-12-20', '2026-12-05', 'DANG_SU_DUNG');
INSERT INTO TON_KHO (
    ma_ton_kho, ma_kho, ma_san_pham,
    ma_lo_hang, so_luong
) VALUES
-- Kho 1 - Hải Châu
(1, 1, 1, 1, 50),
(2, 1, 2, 2, 40),
(3, 1, 4, 3, 30),
(4, 1, 7, 4, 20),
(5, 1, 9, 5, 35),

-- Kho 2 - Thanh Khê
(6, 2, 1, 6, 45),
(7, 2, 2, 7, 35),
(8, 2, 4, 8, 25),
(9, 2, 7, 9, 18),
(10, 2, 9, 10, 30),

-- Kho 3 - Sơn Trà
(11, 3, 1, 11, 40),
(12, 3, 2, 12, 30),
(13, 3, 4, 13, 28),
(14, 3, 7, 14, 15),
(15, 3, 9, 15, 32),

-- Kho 4 - Liên Chiểu
(16, 4, 1, 16, 55),
(17, 4, 2, 17, 42),
(18, 4, 4, 18, 32),
(19, 4, 7, 19, 22),
(20, 4, 9, 20, 38),

-- Kho 5 - Cẩm Lệ
(21, 5, 1, 21, 48),
(22, 5, 2, 22, 38),
(23, 5, 4, 23, 27),
(24, 5, 7, 24, 17),
(25, 5, 9, 25, 33);

INSERT INTO PHIEU_NHAP (
    ma_phieu_nhap, ma_kho, ma_nha_cung_cap,
    ma_nhan_vien, loai_nhap, so_chung_tu,
    ngay_nhap, tong_tien, ghi_chu, trang_thai
) VALUES
(1, 1, 1, 4, 'MUA_NCC', 'PN001-2026', '2026-12-05', 1850000,
 'Nhập hàng thực phẩm cho kho Hải Châu', 'DA_XAC_NHAN'),

(2, 2, 2, 5, 'MUA_NCC', 'PN002-2026', '2026-12-05', 1650000,
 'Nhập hàng thực phẩm cho kho Thanh Khê', 'DA_XAC_NHAN'),

(3, 3, 3, 6, 'MUA_NCC', 'PN003-2026', '2026-12-05', 2100000,
 'Nhập hàng thực phẩm cho kho Sơn Trà', 'DA_XAC_NHAN'),

(4, 4, 4, 7, 'MUA_NCC', 'PN004-2026', '2026-12-05', 1450000,
 'Nhập hàng thực phẩm cho kho Liên Chiểu', 'DA_XAC_NHAN'),

(5, 5, 5, 8, 'MUA_NCC', 'PN005-2026', '2026-12-05', 1750000,
 'Nhập hàng thực phẩm cho kho Cẩm Lệ', 'DA_XAC_NHAN');
 
 INSERT INTO CT_PHIEU_NHAP (
    ma_ct_nhap, ma_phieu_nhap, ma_san_pham,
    ma_lo_hang, so_luong, don_gia, thanh_tien
) VALUES
-- Phiếu nhập 1 - Hải Châu
(1, 1, 1, 1, 50, 12000, 600000),
(2, 1, 2, 2, 40, 15000, 600000),
(3, 1, 4, 3, 30, 120000, 360000),
(4, 1, 7, 4, 20, 150000, 300000),
(5, 1, 9, 5, 35, 25000, 875000),

-- Phiếu nhập 2 - Thanh Khê
(6, 2, 1, 6, 45, 12000, 540000),
(7, 2, 2, 7, 35, 15000, 525000),
(8, 2, 4, 8, 25, 120000, 300000),
(9, 2, 7, 9, 18, 150000, 270000),
(10, 2, 9, 10, 30, 25000, 750000),

-- Phiếu nhập 3 - Sơn Trà
(11, 3, 1, 11, 40, 12000, 480000),
(12, 3, 2, 12, 30, 15000, 450000),
(13, 3, 4, 13, 28, 120000, 336000),
(14, 3, 7, 14, 15, 150000, 225000),
(15, 3, 9, 15, 32, 25000, 800000),

-- Phiếu nhập 4 - Liên Chiểu
(16, 4, 1, 16, 55, 12000, 660000),
(17, 4, 2, 17, 42, 15000, 630000),
(18, 4, 4, 18, 32, 120000, 384000),
(19, 4, 7, 19, 22, 150000, 330000),
(20, 4, 9, 20, 38, 25000, 950000),

-- Phiếu nhập 5 - Cẩm Lệ
(21, 5, 1, 21, 48, 12000, 576000),
(22, 5, 2, 22, 38, 15000, 570000),
(23, 5, 4, 23, 27, 120000, 324000),
(24, 5, 7, 24, 17, 150000, 255000),
(25, 5, 9, 25, 25000, 1, 25000);

INSERT INTO PHIEU_XUAT (
    ma_phieu_xuat, ma_kho, ma_nhan_vien,
    loai_xuat, so_chung_tu, ngay_xuat,
    ly_do, trang_thai
) VALUES
(1, 1, 4, 'BAN_HANG', 'PX001-2026', '2026-12-06',
 'Xuất hàng phục vụ bán hàng tại Hải Châu', 'DA_XAC_NHAN'),

(2, 2, 5, 'HANG_HONG', 'PX002-2026', '2026-12-06',
 'Xuất xử lý một số sản phẩm bị hư hỏng', 'DA_XAC_NHAN'),

(3, 3, 6, 'HET_HAN', 'PX003-2026', '2026-12-06',
 'Xuất xử lý sản phẩm hết hạn sử dụng', 'DA_XAC_NHAN'),

(4, 4, 7, 'BAN_HANG', 'PX004-2026', '2026-12-06',
 'Xuất hàng phục vụ bán hàng tại Liên Chiểu', 'DA_XAC_NHAN'),

(5, 5, 8, 'HANG_HONG', 'PX005-2026', '2026-12-06',
 'Xuất xử lý sản phẩm bị hư hỏng', 'DA_XAC_NHAN');
 
 INSERT INTO CT_PHIEU_XUAT (
    ma_ct_xuat, ma_phieu_xuat,
    ma_san_pham, ma_lo_hang, so_luong
) VALUES
-- Kho Hải Châu: xuất bán hàng
(1, 1, 1, 1, 5),
(2, 1, 2, 2, 4),
(3, 1, 4, 3, 3),

-- Kho Thanh Khê: xuất hàng hỏng
(4, 2, 1, 6, 2),
(5, 2, 2, 7, 1),

-- Kho Sơn Trà: xuất hàng hết hạn
(6, 3, 7, 14, 2),
(7, 3, 9, 15, 3),

-- Kho Liên Chiểu: xuất bán hàng
(8, 4, 1, 16, 6),
(9, 4, 2, 17, 5),
(10, 4, 4, 18, 4),

-- Kho Cẩm Lệ: xuất hàng hỏng
(11, 5, 7, 24, 2),
(12, 5, 9, 25, 2);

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
 'Điều chuyển rau củ và thực phẩm từ Hải Châu sang Thanh Khê'),

(2, 3, 5, 3, 2, 6, 8,
 'DC002-2026',
 '2026-12-06 08:30:00',
 '2026-12-06 09:30:00',
 '2026-12-06 11:00:00',
 'DA_NHAN',
 'Điều chuyển hàng hóa từ Sơn Trà sang Cẩm Lệ');
 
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
(3, 2, 4, 13, 3, 3, NULL),
(4, 2, 9, 15, 4, 4, NULL);
 
 INSERT INTO PHIEU_KIEM_KE (
    ma_kho,
    ma_tao_boi,
    ma_duyet_boi,
    so_phieu,
    ngay_kiem_ke,
    trang_thai,
    ghi_chu
) VALUES
(1, 4, 2, 'KK001-2026',
 '2026-12-06 14:00:00',
 'DA_DUYET',
 'Kiểm kê định kỳ kho Hải Châu'),

(2, 5, NULL, 'KK002-2026',
 '2026-12-06 14:30:00',
 'CHO_DUYET',
 'Kiểm kê hàng hóa kho Thanh Khê'),

(3, 6, 2, 'KK003-2026',
 '2026-12-06 15:00:00',
 'DA_DUYET',
 'Kiểm kê định kỳ kho Sơn Trà');
 
INSERT INTO CT_KIEM_KE (
    ma_kiem_ke,
    ma_san_pham,
    ma_lo_hang,
    so_luong_he_thong,
    so_luong_thuc_te,
    ly_do_chenh_lech
) VALUES
(1, 1, 1, 50, 49, 'Thiếu 1 kg so với hệ thống'),
(1, 2, 2, 40, 40, 'Số lượng khớp hệ thống'),

(2, 1, 6, 45, 45, 'Số lượng khớp hệ thống'),
(2, 2, 7, 35, 33, 'Thiếu 2 kg so với hệ thống'),

(3, 4, 13, 28, 28, 'Số lượng khớp hệ thống'),
(3, 9, 15, 32, 34, 'Thừa 2 sản phẩm so với hệ thống');

INSERT INTO PHIEU_HANG_HONG (
    ma_kho,
    ma_tao_boi,
    ma_duyet_boi,
    so_phieu,
    ngay_lap,
    ly_do,
    trang_thai
) VALUES
(2, 5, 2, 'HH001-2026',
 '2026-12-06 16:00:00',
 'Ghi nhận sản phẩm bị hư hỏng trong quá trình bảo quản tại kho Thanh Khê',
 'DA_DUYET'),

(5, 8, 2, 'HH002-2026',
 '2026-12-06 16:30:00',
 'Ghi nhận sản phẩm bị hư hỏng trong quá trình kiểm tra hàng hóa tại kho Cẩm Lệ',
 'DA_DUYET');
 
 INSERT INTO CT_HANG_HONG (
    ma_hang_hong,
    ma_san_pham,
    ma_lo_hang,
    so_luong
) VALUES
(1, 1, 6, 2),
(1, 2, 7, 1),
(2, 7, 24, 2),
(2, 9, 25, 1);

INSERT INTO LO_HANG (
    ma_san_pham,
    ma_kho,
    ma_lo_code,
    ngay_san_xuat,
    han_su_dung,
    ngay_nhap,
    trang_thai
)
VALUES
(1, 2, 'LO001-CH002-DC001', '2026-12-01', '2026-12-10', '2026-12-06', 'DANG_SU_DUNG'),
(2, 2, 'LO002-CH002-DC001', '2026-12-01', '2026-12-15', '2026-12-06', 'DANG_SU_DUNG'),
(4, 5, 'LO004-CH005-DC002', '2026-12-02', '2026-12-12', '2026-12-06', 'DANG_SU_DUNG'),
(9, 5, 'LO009-CH005-DC002', '2026-12-01', '2026-12-20', '2026-12-06', 'DANG_SU_DUNG');

INSERT INTO TON_KHO (
    ma_kho,
    ma_san_pham,
    ma_lo_hang,
    so_luong
)
VALUES
(2, 1, 26, 5),
(2, 2, 27, 5),
(5, 4, 28, 3),
(5, 9, 29, 4);

UPDATE TON_KHO
SET so_luong = CASE ma_lo_hang
    WHEN 1 THEN so_luong - 5
    WHEN 2 THEN so_luong - 5
    WHEN 13 THEN so_luong - 3
    WHEN 15 THEN so_luong - 4
END
WHERE ma_lo_hang IN (1, 2, 13, 15);

SELECT
    px.ma_phieu_xuat,
    px.loai_xuat,
    px.trang_thai,
    ct.ma_san_pham,
    ct.ma_lo_hang,
    ct.so_luong
FROM PHIEU_XUAT px
JOIN CT_PHIEU_XUAT ct
    ON px.ma_phieu_xuat = ct.ma_phieu_xuat
ORDER BY px.ma_phieu_xuat, ct.ma_ct_phieu_xuat;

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
)
VALUES
-- Phiếu nhập PN001-2026
(1, 1, 1, 'NHAP', 50, 50, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 2, 2, 'NHAP', 40, 40, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 4, 3, 'NHAP', 30, 30, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 7, 4, 'NHAP', 20, 20, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),
(1, 9, 5, 'NHAP', 35, 35, 'PHIEU_NHAP', 'PN001-2026', '2026-12-05 00:00:00'),

-- Phiếu nhập PN002-2026
(2, 1, 6, 'NHAP', 45, 45, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 2, 7, 'NHAP', 35, 35, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 4, 8, 'NHAP', 25, 25, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 7, 9, 'NHAP', 18, 18, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),
(2, 9, 10, 'NHAP', 30, 30, 'PHIEU_NHAP', 'PN002-2026', '2026-12-05 00:00:00'),

-- Phiếu nhập PN003-2026
(3, 1, 11, 'NHAP', 40, 40, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),
(3, 2, 12, 'NHAP', 30, 30, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),
(3, 4, 13, 'NHAP', 28, 28, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),
(3, 7, 14, 'NHAP', 15, 15, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),
(3, 9, 15, 'NHAP', 32, 32, 'PHIEU_NHAP', 'PN003-2026', '2026-12-05 00:00:00'),

-- Phiếu nhập PN004-2026
(4, 1, 16, 'NHAP', 55, 55, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 2, 17, 'NHAP', 42, 42, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 4, 18, 'NHAP', 32, 32, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 7, 19, 'NHAP', 22, 22, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),
(4, 9, 20, 'NHAP', 38, 38, 'PHIEU_NHAP', 'PN004-2026', '2026-12-05 00:00:00'),

-- Phiếu nhập PN005-2026
(5, 1, 21, 'NHAP', 48, 48, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 2, 22, 'NHAP', 38, 38, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 4, 23, 'NHAP', 27, 27, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 7, 24, 'NHAP', 17, 17, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00'),
(5, 9, 25, 'NHAP', 38, 38, 'PHIEU_NHAP', 'PN005-2026', '2026-12-05 00:00:00');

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
)
VALUES
-- DC001: Kho 1 xuất
(1, 1, 1, 'DIEU_CHINH', -5, 45, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),
(1, 2, 2, 'DIEU_CHINH', -5, 35, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),

-- DC001: Kho 2 nhận
(2, 1, 26, 'DIEU_CHINH', 5, 5, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),
(2, 2, 27, 'DIEU_CHINH', 5, 5, 'PHIEU_DIEU_CHUYEN', 'DC001-2026', '2026-12-06 10:00:00'),

-- DC002: Kho 3 xuất
(3, 4, 13, 'DIEU_CHINH', -3, 25, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),
(3, 9, 15, 'DIEU_CHINH', -4, 28, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),

-- DC002: Kho 5 nhận
(5, 4, 28, 'DIEU_CHINH', 3, 3, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00'),
(5, 9, 29, 'DIEU_CHINH', 4, 4, 'PHIEU_DIEU_CHUYEN', 'DC002-2026', '2026-12-06 11:00:00');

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
)
VALUES
-- PX001: Bán hàng tại kho 1
(1, 1, 1, 'BAN', -5, 40, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),
(1, 2, 2, 'BAN', -4, 31, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),
(1, 4, 3, 'BAN', -3, 27, 'PHIEU_XUAT', 'PX001-2026', '2026-12-06 12:00:00'),

-- PX002: Hàng hỏng tại kho 2
(2, 1, 6, 'HANG_HONG', -2, 43, 'PHIEU_XUAT', 'PX002-2026', '2026-12-06 12:00:00'),
(2, 2, 7, 'HANG_HONG', -1, 34, 'PHIEU_XUAT', 'PX002-2026', '2026-12-06 12:00:00'),

-- PX003: Hàng hết hạn tại kho 3
(3, 7, 14, 'HAO_HUT', -2, 13, 'PHIEU_XUAT', 'PX003-2026', '2026-12-06 12:00:00'),
(3, 9, 15, 'HAO_HUT', -3, 25, 'PHIEU_XUAT', 'PX003-2026', '2026-12-06 12:00:00'),

-- PX004: Bán hàng tại kho 4
(4, 1, 16, 'BAN', -6, 49, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00'),
(4, 2, 17, 'BAN', -5, 37, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00'),
(4, 4, 18, 'BAN', -4, 28, 'PHIEU_XUAT', 'PX004-2026', '2026-12-06 12:00:00'),

-- PX005: Hàng hỏng tại kho 5
(5, 7, 24, 'HANG_HONG', -2, 15, 'PHIEU_XUAT', 'PX005-2026', '2026-12-06 12:00:00'),
(5, 9, 25, 'HANG_HONG', -2, 36, 'PHIEU_XUAT', 'PX005-2026', '2026-12-06 12:00:00');
