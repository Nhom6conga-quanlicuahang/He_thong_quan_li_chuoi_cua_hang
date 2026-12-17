USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

INSERT INTO don_vi_tinh (
    ma_don_vi, ma_don_vi_code, ten_don_vi, mo_ta, trang_thai
) VALUES
(1, 'KG', 'Kilogram', 'Đơn vị tính theo kilogram', 'SU_DUNG'),
(2, 'GOI', 'Gói', 'Đơn vị tính theo gói sản phẩm', 'SU_DUNG'),
(3, 'CHAI', 'Chai', 'Đơn vị tính theo chai', 'SU_DUNG'),
(4, 'HOP', 'Hộp', 'Đơn vị tính theo hộp', 'SU_DUNG'),
(5, 'LON', 'Lon', 'Đơn vị tính theo lon', 'SU_DUNG'),
(6, 'TUI', 'Túi', 'Đơn vị tính theo túi', 'SU_DUNG');

INSERT INTO danh_muc_san_pham (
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

INSERT INTO nha_cung_cap (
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

 INSERT INTO san_pham (
    ma_san_pham, ma_danh_muc, ma_don_vi,
    ma_san_pham_code, ma_vach, ten_san_pham,
    mo_ta, gia_ban, quan_ly_lo,
    theo_doi_han_su_dung, muc_ton_toi_thieu, trang_thai
) VALUES
(1, 1, 1, 'SP001', '8938501000001', 'Rau cải xanh',
 'Rau cải xanh tươi', 18000, 1, 1, 10, 'DANG_KINH_DOANH'),
(2, 1, 1, 'SP002', '8938501000002', 'Cà rốt',
 'Cà rốt tươi', 22000, 1, 1, 10, 'DANG_KINH_DOANH'),
(3, 1, 1, 'SP003', '8938501000003', 'Khoai tây',
 'Khoai tây loại ngon', 25000, 1, 1, 10, 'DANG_KINH_DOANH'),
(4, 2, 1, 'SP004', '8938501000004', 'Thịt heo ba chỉ',
 'Thịt heo ba chỉ tươi', 145000, 1, 1, 8, 'DANG_KINH_DOANH'),
(5, 2, 1, 'SP005', '8938501000005', 'Thịt bò',
 'Thịt bò tươi', 250000, 1, 1, 5, 'DANG_KINH_DOANH'),
(6, 2, 4, 'SP006', '8938501000006', 'Trứng gà hộp 10 quả',
 'Hộp gồm 10 quả trứng gà', 32000, 1, 1, 10, 'DANG_KINH_DOANH'),
(7, 3, 1, 'SP007', '8938501000007', 'Cá thu',
 'Cá thu tươi', 180000, 1, 1, 5, 'DANG_KINH_DOANH'),
(8, 3, 1, 'SP008', '8938501000008', 'Tôm sú',
 'Tôm sú tươi', 220000, 1, 1, 5, 'DANG_KINH_DOANH'),
(9, 4, 3, 'SP009', '8938501000009', 'Sữa tươi không đường',
 'Sữa tươi đóng chai', 32000, 1, 1, 10, 'DANG_KINH_DOANH'),
(10, 4, 4, 'SP010', '8938501000010', 'Sữa chua có đường',
 'Sữa chua đóng hộp', 28000, 1, 1, 10, 'DANG_KINH_DOANH'),
(11, 5, 3, 'SP011', '8938501000011', 'Nước suối 500ml',
 'Nước uống đóng chai', 6000, 1, 1, 20, 'DANG_KINH_DOANH'),
(12, 5, 5, 'SP012', '8938501000012', 'Nước ngọt có gas',
 'Nước giải khát đóng lon', 12000, 1, 1, 20, 'DANG_KINH_DOANH'),
(13, 6, 2, 'SP013', '8938501000013', 'Mì ăn liền',
 'Mì ăn liền đóng gói', 5000, 1, 1, 30, 'DANG_KINH_DOANH'),
(14, 6, 2, 'SP014', '8938501000014', 'Gạo thơm 5kg',
 'Gạo thơm túi 5kg', 95000, 1, 1, 10, 'DANG_KINH_DOANH'),
(15, 6, 2, 'SP015', '8938501000015', 'Đậu xanh',
 'Đậu xanh đóng gói', 35000, 1, 1, 10, 'DANG_KINH_DOANH'),
(16, 7, 3, 'SP016', '8938501000016', 'Nước mắm',
 'Nước mắm chai 500ml', 35000, 1, 1, 10, 'DANG_KINH_DOANH'),
(17, 7, 2, 'SP017', '8938501000017', 'Đường trắng',
 'Đường trắng đóng gói', 22000, 1, 1, 10, 'DANG_KINH_DOANH'),
(18, 8, 2, 'SP018', '8938501000018', 'Xúc xích đông lạnh',
 'Xúc xích đóng gói bảo quản đông lạnh', 45000, 1, 1, 10, 'DANG_KINH_DOANH'),
(19, 9, 2, 'SP019', '8938501000019', 'Bánh quy bơ',
 'Bánh quy đóng gói', 38000, 1, 1, 10, 'DANG_KINH_DOANH'),
(20, 10, 5, 'SP020', '8938501000020', 'Cá hộp sốt cà',
 'Cá hộp sốt cà chua', 28000, 1, 1, 10, 'DANG_KINH_DOANH');

 INSERT INTO san_pham_nha_cung_cap (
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