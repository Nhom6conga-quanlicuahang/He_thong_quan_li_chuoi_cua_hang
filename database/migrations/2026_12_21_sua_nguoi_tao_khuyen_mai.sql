USE foodchain;

SET NAMES utf8mb4;

START TRANSACTION;

UPDATE chuong_trinh_khuyen_mai
SET nguoi_tao = (
        SELECT ma_tai_khoan
        FROM tai_khoan
        WHERE ten_dang_nhap = 'quanlychuoi'
    ),
    nguoi_duyet = (
        SELECT ma_tai_khoan
        FROM tai_khoan
        WHERE ten_dang_nhap = 'giamdoc'
    )
WHERE ma_khuyen_mai_code IN (
    'KM001-2026',
    'KM002-2026',
    'KM003-2026',
    'KM004-2026',
    'KM005-2026'
);

SELECT ROW_COUNT() AS so_khuyen_mai_da_cap_nhat;

COMMIT;
