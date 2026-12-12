USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =====================================================
-- DE_XUAT_PHE_DUYET
-- =====================================================

INSERT INTO de_xuat_phe_duyet (
    loai_de_xuat,
    bang_tham_chieu,
    ma_ban_ghi,
    ma_nguoi_de_xuat,
    ma_nguoi_phe_duyet,
    noi_dung,
    trang_thai,
    tao_luc,
    xu_ly_luc
) VALUES
(
    'PHE_DUYET_KHUYEN_MAI',
    'CHUONG_TRINH_KHUYEN_MAI',
    1,
    1,
    2,
    'Đề xuất phê duyệt chương trình khuyến mãi KM001-2026.',
    'DA_DUYET',
    '2026-01-05 08:30:00',
    '2026-01-05 10:00:00'
),
(
    'PHE_DUYET_NHAP_HANG',
    'DE_NGHI_NHAP_HANG',
    1,
    4,
    2,
    'Đề xuất phê duyệt đề nghị nhập hàng DN001-2026 của cửa hàng Hải Châu.',
    'DA_DUYET',
    '2026-01-08 09:00:00',
    '2026-01-08 14:00:00'
),
(
    'PHE_DUYET_DIEU_CHUYEN',
    'PHIEU_DIEU_CHUYEN',
    1,
    2,
    2,
    'Đề xuất xác nhận điều chuyển hàng theo phiếu DC001-2026.',
    'DA_DUYET',
    '2026-01-10 08:00:00',
    '2026-01-10 11:00:00'
),
(
    'PHE_DUYET_KIEM_KE',
    'PHIEU_KIEM_KE',
    2,
    5,
    NULL,
    'Đề xuất phê duyệt kết quả kiểm kê theo phiếu KK002-2026.',
    'CHO_DUYET',
    '2026-01-12 09:30:00',
    NULL
),
(
    'PHE_DUYET_XU_LY_HANG_HONG',
    'PHIEU_HANG_HONG',
    1,
    5,
    2,
    'Đề xuất phê duyệt phương án xử lý hàng hỏng theo phiếu HH001-2026.',
    'DA_DUYET',
    '2026-01-15 08:30:00',
    '2026-01-15 10:30:00'
),
(
    'PHE_DUYET_CHI_PHI',
    'DE_NGHI_CHI_PHI',
    4,
    7,
    NULL,
    'Đề xuất phê duyệt khoản chi phí theo đề nghị DNC004-2026.',
    'CHO_DUYET',
    '2026-01-18 09:00:00',
    NULL
),
(
    'PHE_DUYET_KE_HOACH_DOANH_THU',
    'KE_HOACH_DOANH_THU',
    7,
    6,
    NULL,
    'Đề xuất phê duyệt kế hoạch doanh thu cửa hàng Sơn Trà năm 2027.',
    'CHO_DUYET',
    '2026-01-20 08:00:00',
    NULL
);
-- =====================================================
-- NHAT_KY_DANG_NHAP
-- =====================================================

INSERT INTO nhat_ky_dang_nhap (
    ma_tai_khoan,
    ten_dang_nhap,
    dia_chi_ip,
    thiet_bi,
    ket_qua,
    thoi_gian
) VALUES
(1, 'admin', '192.168.1.101', 'Chrome / Windows 11', 'THANH_CONG', '2026-01-05 07:30:00'),
(2, 'quanlychuoi', '192.168.1.102', 'Chrome / Windows 11', 'THANH_CONG', '2026-01-05 07:45:00'),
(3, 'quanlykhuvuc', '192.168.1.103', 'Edge / Windows 11', 'THANH_CONG', '2026-01-05 08:00:00'),
(4, 'ql_haichau', '192.168.1.104', 'Chrome / Windows 10', 'THANH_CONG', '2026-01-05 08:10:00'),
(5, 'ql_thanhkhe', '192.168.1.105', 'Chrome / Windows 11', 'THANH_CONG', '2026-01-05 08:15:00'),
(6, 'ql_sontra', '192.168.1.106', 'Firefox / Windows 11', 'THANH_CONG', '2026-01-05 08:20:00'),
(7, 'ql_lienchieu', '192.168.1.107', 'Chrome / Windows 11', 'THANH_CONG', '2026-01-05 08:25:00'),
(8, 'ql_camle', '192.168.1.108', 'Edge / Windows 10', 'THANH_CONG', '2026-01-05 08:30:00'),
(9, 'nhanvien_hc', '192.168.1.109', 'Chrome / Android', 'THANH_CONG', '2026-01-05 08:35:00'),
(10, 'nhanvien_tk', '192.168.1.110', 'Chrome / Android', 'THANH_CONG', '2026-01-05 08:40:00'),
(11, 'nhanvien_st', '192.168.1.111', 'Chrome / Android', 'THAT_BAI', '2026-01-05 08:45:00'),
(12, 'nhanvien_lc', '192.168.1.112', 'Chrome / Android', 'THANH_CONG', '2026-01-05 08:50:00'),
(13, 'nhanvien_cl', '192.168.1.113', 'Chrome / Android', 'THANH_CONG', '2026-01-05 08:55:00'),
(11, 'nhanvien_st', '192.168.1.111', 'Chrome / Android', 'THANH_CONG', '2026-01-05 09:10:00'),
(4, 'ql_haichau', '192.168.1.104', 'Chrome / Windows 10', 'THAT_BAI', '2026-01-05 09:15:00');

-- =====================================================
-- NHAT_KY_HOAT_DONG
-- =====================================================

INSERT INTO nhat_ky_hoat_dong (
    ma_tai_khoan,
    hanh_dong,
    doi_tuong,
    ma_doi_tuong,
    du_lieu_truoc,
    du_lieu_sau,
    dia_chi_ip,
    tao_luc
) VALUES
(
    1, 'TAO_TAI_KHOAN', 'TAI_KHOAN', 13,
    NULL,
    JSON_OBJECT('ten_dang_nhap', 'nhanvien_cl', 'trang_thai', 'HOAT_DONG'),
    '192.168.1.101', '2026-01-05 09:20:00'
),
(
    2, 'CAP_NHAT_CHUONG_TRINH_KHUYEN_MAI', 'CHUONG_TRINH_KHUYEN_MAI', 1,
    JSON_OBJECT('trang_thai', 'CHO_DUYET'),
    JSON_OBJECT('trang_thai', 'DANG_AP_DUNG'),
    '192.168.1.102', '2026-01-05 09:30:00'
),
(
    3, 'TAO_KE_HOACH_DOANH_THU', 'KE_HOACH_DOANH_THU', 2,
    NULL,
    JSON_OBJECT('ma_ke_hoach', 2, 'trang_thai', 'DA_DUYET'),
    '192.168.1.103', '2026-01-05 09:40:00'
),
(
    4, 'TAO_PHIEU_CHI', 'PHIEU_CHI', 1,
    NULL,
    JSON_OBJECT('so_phieu', 'PC001-2026', 'trang_thai', 'DA_CHI'),
    '192.168.1.104', '2026-01-05 10:00:00'
),
(
    5, 'TAO_PHIEU_KIEM_KE', 'PHIEU_KIEM_KE', 1,
    NULL,
    JSON_OBJECT('so_phieu', 'KK001-2026', 'trang_thai', 'DA_DUYET'),
    '192.168.1.105', '2026-01-05 10:15:00'
),
(
    6, 'TAO_KE_HOACH_DOANH_THU', 'KE_HOACH_DOANH_THU', 7,
    NULL,
    JSON_OBJECT('ma_ke_hoach', 7, 'trang_thai', 'CHO_DUYET'),
    '192.168.1.106', '2026-01-05 10:30:00'
),
(
    7, 'TAO_PHIEU_DIEU_CHUYEN', 'PHIEU_DIEU_CHUYEN', 1,
    NULL,
    JSON_OBJECT('so_phieu', 'DC001-2026', 'trang_thai', 'DA_NHAN'),
    '192.168.1.107', '2026-01-05 10:45:00'
),
(
    8, 'TAO_PHIEU_HANG_HONG', 'PHIEU_HANG_HONG', 2,
    NULL,
    JSON_OBJECT('so_phieu', 'HH002-2026', 'trang_thai', 'DA_DUYET'),
    '192.168.1.108', '2026-01-05 11:00:00'
),
(
    9, 'TAO_HOA_DON', 'HOA_DON', 1,
    NULL,
    JSON_OBJECT('ma_hoa_don', 'HD001-2026'),
    '192.168.1.109', '2026-01-05 11:15:00'
),
(
    10, 'TAO_PHIEU_THU', 'PHIEU_THU', 2,
    NULL,
    JSON_OBJECT('ma_phieu_thu', 'PT-HD002-2026'),
    '192.168.1.110', '2026-01-05 11:30:00'
),
(
    11, 'TAO_PHIEU_TRA_HANG', 'PHIEU_TRA_HANG', 1,
    NULL,
    JSON_OBJECT('trang_thai', 'DA_HOAN_TIEN'),
    '192.168.1.111', '2026-01-05 11:45:00'
),
(
    12, 'TAO_DE_NGHI_NHAP_HANG', 'DE_NGHI_NHAP_HANG', 4,
    NULL,
    JSON_OBJECT('so_de_nghi', 'DN004-2026', 'trang_thai', 'DA_TAO_DON'),
    '192.168.1.112', '2026-01-05 12:00:00'
),
(
    13, 'TAO_PHIEU_NHAP', 'PHIEU_NHAP', 5,
    NULL,
    JSON_OBJECT('ma_phieu_nhap', 5),
    '192.168.1.113', '2026-01-05 12:15:00'
),
(
    2, 'PHE_DUYET_DE_XUAT', 'DE_XUAT_PHE_DUYET', 1,
    JSON_OBJECT('trang_thai', 'CHO_DUYET'),
    JSON_OBJECT('trang_thai', 'DA_DUYET'),
    '192.168.1.102', '2026-01-05 13:00:00'
),
(
    3, 'TAO_DE_XUAT_PHE_DUYET', 'DE_XUAT_PHE_DUYET', 4,
    NULL,
    JSON_OBJECT('trang_thai', 'CHO_DUYET'),
    '192.168.1.103', '2026-01-05 13:15:00'
);

-- =====================================================
-- CAU_HINH_HE_THONG
-- =====================================================

INSERT INTO cau_hinh_he_thong (
    khoa_cau_hinh,
    gia_tri,
    mo_ta,
    cap_nhat_boi,
    cap_nhat_luc
) VALUES
(
    'TEN_HE_THONG',
    'FoodChain',
    'Tên hệ thống quản lý chuỗi cửa hàng thực phẩm.',
    1,
    '2026-01-01 08:00:00'
),
(
    'PHIEN_BAN',
    '1.0.0',
    'Phiên bản hiện tại của hệ thống.',
    1,
    '2026-01-01 08:00:00'
),
(
    'DON_VI_TIEN_TE',
    'VND',
    'Đơn vị tiền tệ sử dụng trong hệ thống.',
    1,
    '2026-01-01 08:00:00'
),
(
    'NGON_NGU_MAC_DINH',
    'vi',
    'Ngôn ngữ hiển thị mặc định.',
    1,
    '2026-01-01 08:00:00'
),
(
    'MUI_GIO',
    'Asia/Ho_Chi_Minh',
    'Múi giờ sử dụng trong hệ thống.',
    1,
    '2026-01-01 08:00:00'
),
(
    'THOI_GIAN_PHIEN_DANG_NHAP',
    '30',
    'Thời gian hết hạn phiên đăng nhập tính bằng phút.',
    1,
    '2026-01-01 08:00:00'
),
(
    'SO_LAN_DANG_NHAP_TOI_DA',
    '5',
    'Số lần đăng nhập thất bại tối đa trước khi áp dụng biện pháp bảo vệ.',
    1,
    '2026-01-01 08:00:00'
),
(
    'BAT_NHAT_KY_HOAT_DONG',
    'true',
    'Bật chức năng ghi nhận nhật ký hoạt động.',
    1,
    '2026-01-01 08:00:00'
),
(
    'BAT_SAO_LUU_TU_DONG',
    'true',
    'Cho phép thực hiện sao lưu dữ liệu tự động.',
    1,
    '2026-01-01 08:00:00'
),
(
    'TAN_SUAT_SAO_LUU',
    'HANG_NGAY',
    'Tần suất sao lưu dữ liệu hệ thống.',
    1,
    '2026-01-01 08:00:00'
);

-- =====================================================
-- LICH_SAO_LUU
-- =====================================================

INSERT INTO lich_sao_luu (
    ten_tep_sao_luu,
    duong_dan,
    loai_sao_luu,
    trang_thai,
    thuc_hien_boi,
    thoi_gian,
    ghi_chu
) VALUES
(
    'foodchain_backup_20260101.sql',
    '/backup/2026/01/foodchain_backup_20260101.sql',
    'THU_CONG',
    'THANH_CONG',
    1,
    '2026-01-01 08:00:00',
    'Sao lưu dữ liệu đầu năm.'
),
(
    'foodchain_backup_20260102.sql',
    '/backup/2026/01/foodchain_backup_20260102.sql',
    'TU_DONG',
    'THANH_CONG',
    NULL,
    '2026-01-02 02:00:00',
    'Sao lưu tự động hằng ngày.'
),
(
    'foodchain_backup_20260103.sql',
    '/backup/2026/01/foodchain_backup_20260103.sql',
    'TU_DONG',
    'THAT_BAI',
    NULL,
    '2026-01-03 02:00:00',
    'Sao lưu tự động thất bại do lỗi kết nối cơ sở dữ liệu.'
),
(
    'foodchain_backup_20260104.sql',
    '/backup/2026/01/foodchain_backup_20260104.sql',
    'THU_CONG',
    'THANH_CONG',
    2,
    '2026-01-04 09:30:00',
    'Quản lý chuỗi thực hiện sao lưu thủ công.'
),
(
    'foodchain_backup_20260105.sql',
    '/backup/2026/01/foodchain_backup_20260105.sql',
    'TU_DONG',
    'THANH_CONG',
    NULL,
    '2026-01-05 02:00:00',
    'Sao lưu tự động hằng ngày.'
);