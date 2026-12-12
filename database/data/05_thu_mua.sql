
USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =====================================================
-- 1. DE_NGHI_NHAP_HANG
-- 5 de nghi tuong ung voi 5 kho
-- =====================================================

INSERT INTO de_nghi_nhap_hang (
    ma_de_nghi, ma_kho,
    ma_nguoi_de_nghi, ma_nguoi_duyet,
    so_de_nghi, ngay_de_nghi,
    trang_thai, ly_do
) VALUES
(1, 1, 4, 2, 'DN001-2026', '2026-12-03 08:00:00',
 'DA_TAO_DON', 'De nghi nhap rau cu qua phuc vu kinh doanh kho Hai Chau'),

(2, 2, 5, 2, 'DN002-2026', '2026-12-03 08:30:00',
 'DA_TAO_DON', 'De nghi nhap thit va trung cho kho Thanh Khe'),

(3, 3, 6, 2, 'DN003-2026', '2026-12-03 09:00:00',
 'DA_TAO_DON', 'De nghi nhap hai san cho kho Son Tra'),

(4, 4, 7, 2, 'DN004-2026', '2026-12-03 09:30:00',
 'DA_TAO_DON', 'De nghi nhap sua va do uong cho kho Lien Chieu'),

(5, 5, 8, 2, 'DN005-2026', '2026-12-03 10:00:00',
 'DA_TAO_DON', 'De nghi nhap thuc pham dong goi cho kho Cam Le');


-- =====================================================
-- 2. CT_DE_NGHI_NHAP
-- So luong de nghi khop voi phieu nhap thuc te
-- =====================================================

INSERT INTO ct_de_nghi_nhap (
    ma_ct_de_nghi, ma_de_nghi,
    ma_san_pham, so_luong_de_nghi, ghi_chu
) VALUES
-- DN001 - NCC001
(1, 1, 1, 50, 'Rau cai xanh'),
(2, 1, 2, 40, 'Ca rot'),
(3, 1, 3, 30, 'Khoai tay'),

-- DN002 - NCC002
(4, 2, 4, 25, 'Thit heo ba chi'),
(5, 2, 5, 20, 'Thit bo'),
(6, 2, 6, 35, 'Trung ga hop 10 qua'),

-- DN003 - NCC003
(7, 3, 7, 15, 'Ca thu'),
(8, 3, 8, 32, 'Tom su'),

-- DN004 - NCC004
(9, 4, 9, 38, 'Sua tuoi khong duong'),
(10, 4, 10, 42, 'Sua chua co duong'),
(11, 4, 11, 55, 'Nuoc suoi 500ml'),
(12, 4, 12, 22, 'Nuoc ngot co gas'),

-- DN005 - NCC005
(13, 5, 13, 48, 'Mi an lien'),
(14, 5, 14, 38, 'Gao thom 5kg'),
(15, 5, 15, 27, 'Dau xanh'),
(16, 5, 16, 17, 'Nuoc mam'),
(17, 5, 17, 33, 'Duong trang'),
(18, 5, 18, 30, 'Xuc xich dong lanh'),
(19, 5, 19, 25, 'Banh quy bo'),
(20, 5, 20, 20, 'Ca hop sot ca');


-- =====================================================
-- 3. DON_DAT_HANG_NCC
-- Moi de nghi tao mot don dat hang
-- =====================================================

INSERT INTO don_dat_hang_ncc (
    ma_don_dat_hang, ma_de_nghi,
    ma_nha_cung_cap, ma_nguoi_tao,
    so_don, ngay_dat, tong_tien_du_kien, trang_thai
) VALUES
(1, 1, 1, 4, 'DDH001-2026', '2026-12-04 08:00:00',
 1740000, 'DA_GIAO_DU'),

(2, 2, 2, 5, 'DDH002-2026', '2026-12-04 08:30:00',
 8075000, 'DA_GIAO_DU'),

(3, 3, 3, 6, 'DDH003-2026', '2026-12-04 09:00:00',
 8170000, 'DA_GIAO_DU'),

(4, 4, 4, 7, 'DDH004-2026', '2026-12-04 09:30:00',
 2239000, 'DA_GIAO_DU'),

(5, 5, 5, 8, 'DDH005-2026', '2026-12-04 10:00:00',
 7026000, 'DA_GIAO_DU');


-- =====================================================
-- 4. CT_DON_DAT_HANG_NCC
-- Don gia va so luong khop voi CT_PHIEU_NHAP
-- Tat ca hang da nhan du
-- =====================================================

INSERT INTO ct_don_dat_hang_ncc (
    ma_ct_don, ma_don_dat_hang,
    ma_san_pham, so_luong_dat,
    don_gia, so_luong_da_nhan
) VALUES
-- DDH001 - NCC001
(1, 1, 1, 50, 12000, 50),
(2, 1, 2, 40, 15000, 40),
(3, 1, 3, 30, 18000, 30),

-- DDH002 - NCC002
(4, 2, 4, 25, 120000, 25),
(5, 2, 5, 20, 210000, 20),
(6, 2, 6, 35, 25000, 35),

-- DDH003 - NCC003
(7, 3, 7, 15, 150000, 15),
(8, 3, 8, 32, 185000, 32),

-- DDH004 - NCC004
(9, 4, 9, 38, 25000, 38),
(10, 4, 10, 42, 21000, 42),
(11, 4, 11, 55, 4000, 55),
(12, 4, 12, 22, 8500, 22),

-- DDH005 - NCC005
(13, 5, 13, 48, 3500, 48),
(14, 5, 14, 38, 78000, 38),
(15, 5, 15, 27, 27000, 27),
(16, 5, 16, 17, 26000, 17),
(17, 5, 17, 33, 16000, 33),
(18, 5, 18, 30, 35000, 30),
(19, 5, 19, 25, 29000, 25),
(20, 5, 20, 20, 21000, 20);


-- =====================================================
-- 5. CONG_NO_NCC
-- Moi phieu nhap phat sinh mot khoan cong no
-- =====================================================

INSERT INTO cong_no_ncc (
    ma_cong_no, ma_nha_cung_cap, ma_phieu_nhap,
    tong_phai_tra, da_thanh_toan,
    con_phai_tra, trang_thai
) VALUES
-- NCC001 - Thanh toan mot phan
(1, 1, 1, 1740000, 1000000,
 740000, 'THANH_TOAN_MOT_PHAN'),

-- NCC002 - Chua thanh toan
(2, 2, 2, 8075000, 0,
 8075000, 'CHUA_THANH_TOAN'),

-- NCC003 - Thanh toan mot phan
(3, 3, 3, 8170000, 3000000,
 5170000, 'THANH_TOAN_MOT_PHAN'),

-- NCC004 - Da thanh toan
(4, 4, 4, 2239000, 2239000,
 0, 'DA_THANH_TOAN'),

-- NCC005 - Thanh toan mot phan
(5, 5, 5, 7026000, 2000000,
 5026000, 'THANH_TOAN_MOT_PHAN');


-- =====================================================
-- 6. THANH_TOAN_NCC
-- Cac giao dich thanh toan da duoc xac nhan
-- =====================================================

INSERT INTO thanh_toan_ncc (
    ma_thanh_toan_ncc, ma_cong_no,
    ma_nguoi_thuc_hien, so_phieu_chi,
    so_tien, ngay_thanh_toan,
    ma_giao_dich_ngan_hang, trang_thai, ghi_chu
) VALUES
(1, 1, 1, 'PCN001-2026', 1000000,
 '2026-12-06 09:00:00', 'GD-NCC001-001',
 'DA_XAC_NHAN', 'Thanh toan mot phan cong no NCC001'),

(2, 3, 1, 'PCN002-2026', 3000000,
 '2026-12-06 10:00:00', 'GD-NCC003-001',
 'DA_XAC_NHAN', 'Thanh toan mot phan cong no NCC003'),

(3, 4, 1, 'PCN003-2026', 2239000,
 '2026-12-06 11:00:00', 'GD-NCC004-001',
 'DA_XAC_NHAN', 'Thanh toan toan bo cong no NCC004'),

(4, 5, 1, 'PCN004-2026', 2000000,
 '2026-12-06 14:00:00', 'GD-NCC005-001',
 'DA_XAC_NHAN', 'Thanh toan mot phan cong no NCC005');
