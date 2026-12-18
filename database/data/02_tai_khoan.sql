USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =========================================
-- 1. VAI TRO
-- =========================================
INSERT INTO vai_tro (
    ma_vai_tro, ma_vai_tro_code, ten_vai_tro,
    mo_ta, he_thong, trang_thai
) VALUES
(1, 'SUPER_ADMIN', 'Quản trị hệ thống', 'Quản lý toàn bộ hệ thống', 1, 'HOAT_DONG'),
(2, 'CHAIN_MANAGER', 'Quản lý chuỗi', 'Quản lý hoạt động toàn chuỗi', 1, 'HOAT_DONG'),
(3, 'DIRECTOR', 'Giám đốc', 'Giám sát tài chính và phê duyệt cấp cao toàn hệ thống', 1, 'HOAT_DONG'),
(4, 'STORE_MANAGER', 'Quản lý cửa hàng', 'Quản lý hoạt động tại cửa hàng', 0, 'HOAT_DONG'),
(5, 'WAREHOUSE_STAFF', 'Nhân viên kho', 'Thực hiện nghiệp vụ nhập xuất và kiểm đếm kho', 0, 'HOAT_DONG'),
(6, 'CASHIER', 'Thu ngân', 'Thực hiện bán hàng và thanh toán', 0, 'HOAT_DONG'),
(7, 'ACCOUNTANT', 'Kế toán', 'Quản lý thu chi và công nợ', 1, 'HOAT_DONG'),
(8, 'CUSTOMER', 'Khách hàng', 'Tài khoản dành cho khách hàng', 0, 'HOAT_DONG'),
(9, 'WAREHOUSE_MANAGER', 'Quản lý kho', 'Giám sát tồn kho, kiểm kê và phê duyệt nhập xuất kho', 0, 'HOAT_DONG');

-- =========================================
-- 2. quyen
-- =========================================
INSERT INTO quyen (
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

-- =========================================
-- 3. GAN quyen CHO VAI TRO
-- =========================================
INSERT INTO vai_tro_quyen (ma_vai_tro, ma_quyen) VALUES
-- Quan tri he thong
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),
(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),

-- Quan ly chuoi
(2,1),(2,2),(2,4),(2,5),(2,6),(2,7),
(2,8),(2,9),(2,10),(2,11),

-- Giam doc
(3,1),(3,4),(3,6),(3,10),(3,11),

-- Quan ly cua hang
(4,1),(4,5),(4,6),(4,7),(4,8),(4,9),(4,10),

-- Nhan vien kho
(5,5),(5,6),(5,7),

-- Thu ngan
(6,8),(6,9),

-- Ke toan
(7,10),(7,11),

-- Khach hang
(8,9),

-- Quan ly kho
(9,5),(9,6),(9,7),(9,10);

-- =========================================
-- 4. NHAN VIEN
-- =========================================
INSERT INTO nhan_vien (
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
 '0914000013', 'son@foodchain.vn', 'Cẩm Lệ, Đà Nẵng', '2024-05-10', 'DANG_LAM'),

(14, 1, 'NV014', 'Nguyễn Hữu Tâm', '1994-03-10', 'NAM',
 '0914000014', 'tam@foodchain.vn', 'Hải Châu, Đà Nẵng', '2024-06-01', 'DANG_LAM'),

(15, 1, 'NV015', 'Trần Minh Quân', '1997-07-18', 'NAM',
 '0914000015', 'quan@foodchain.vn', 'Hải Châu, Đà Nẵng', '2024-06-05', 'DANG_LAM'),

(16, NULL, 'NV016', 'Lê Thị Thanh Tâm', '1991-09-25', 'NU',
 '0914000016', 'thanhtam@foodchain.vn', 'Đà Nẵng', '2024-06-10', 'DANG_LAM');

-- =========================================
-- 5. KHACH HANG
-- =========================================
INSERT INTO khach_hang (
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

-- =========================================
-- 6. TAI KHOAN
-- =========================================
-- Mat khau demo 123456 duoc ma hoa bang BCrypt cho tat ca tai khoan mau.
INSERT INTO tai_khoan (
    ma_tai_khoan, ten_dang_nhap, mat_khau_hash,
    ma_nhan_vien, ma_khach_hang, trang_thai,
    doi_mat_khau_lan_dau, tao_luc, cap_nhat_luc
) VALUES
(1, 'admin', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 1, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(2, 'quanlychuoi', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 2, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(3, 'giamdoc', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 3, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(4, 'ql_haichau', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 4, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(5, 'ql_thanhkhe', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 5, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(6, 'ql_sontra', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 6, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(7, 'ql_lienchieu', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 7, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(8, 'ql_camle', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 8, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(9, 'nhanvien_hc', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 9, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(10, 'nhanvien_tk', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 10, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(11, 'nhanvien_st', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 11, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(12, 'nhanvien_lc', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 12, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(13, 'nhanvien_cl', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 13, NULL, 'HOAT_DONG', 1, NOW(), NOW()),

(14, 'khachhang01', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', NULL, 1, 'HOAT_DONG', 1, NOW(), NOW()),
(15, 'khachhang02', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', NULL, 2, 'HOAT_DONG', 1, NOW(), NOW()),
(16, 'khachhang03', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', NULL, 3, 'HOAT_DONG', 1, NOW(), NOW()),
(17, 'khachhang04', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', NULL, 4, 'HOAT_DONG', 1, NOW(), NOW()),
(18, 'khachhang05', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', NULL, 5, 'HOAT_DONG', 1, NOW(), NOW()),

(19, 'quanlykho', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 14, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(20, 'nhanvienkho', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 15, NULL, 'HOAT_DONG', 1, NOW(), NOW()),
(21, 'ketoan', '$2a$10$rAbbXDcS9nBI8DwyExFk6eNETMGh1Vs0UPBTtpquMcTZ2AoBlmX42', 16, NULL, 'HOAT_DONG', 1, NOW(), NOW());

-- =========================================
-- 7. GAN VAI TRO CHO TAI KHOAN
-- =========================================
INSERT INTO tai_khoan_vai_tro (
    ma_gan_vai_tro, ma_tai_khoan, ma_vai_tro,
    pham_vi_loai, ma_pham_vi
) VALUES
(1, 1, 1, 'TOAN_HE_THONG', 0),
(2, 2, 2, 'TOAN_CHUOI', 1),
(3, 3, 3, 'TOAN_HE_THONG', 0),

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
(18, 18, 8, 'TOAN_HE_THONG', 0),
(19, 19, 9, 'KHO', 1),
(20, 20, 5, 'KHO', 1),
(21, 21, 7, 'TOAN_HE_THONG', 0);
