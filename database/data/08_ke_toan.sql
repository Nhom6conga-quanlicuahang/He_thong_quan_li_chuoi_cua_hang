USE foodchain;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

INSERT INTO PHIEU_THU (
    so_phieu_thu,
    ma_cua_hang,
    ma_hoa_don,
    ma_nguoi_lap,
    so_tien,
    ngay_thu,
    noi_dung
)
SELECT
    CONCAT('PT-', hd.ma_hoa_don_code),
    hd.ma_cua_hang,
    hd.ma_hoa_don,
    tk.ma_tai_khoan,
    hd.tong_thanh_toan,
    hd.ngay_lap,
    CONCAT('Thu tiền hóa đơn ', hd.ma_hoa_don_code)
FROM HOA_DON hd
JOIN TAI_KHOAN tk
    ON tk.ma_nhan_vien = hd.ma_nhan_vien
WHERE hd.trang_thai NOT IN ('CHO_THANH_TOAN', 'DA_HUY')
  AND hd.tong_thanh_toan > 0
  AND NOT EXISTS (
      SELECT 1
      FROM PHIEU_THU pt
      WHERE pt.ma_hoa_don = hd.ma_hoa_don
  );

  INSERT INTO PHIEU_CHI (
    so_phieu_chi,
    ma_cua_hang,
    ma_nguoi_lap,
    loai_chi,
    so_tien,
    phuong_thuc,
    ngay_chi,
    noi_dung,
    trang_thai
)
VALUES
-- Cửa hàng 1: Hải Châu
('PC001-2026', 1, 4, 'CHI_PHI_HOAT_DONG',
 8000000, 'CHUYEN_KHOAN', '2026-12-01 09:00:00',
 'Chi phí thuê mặt bằng tháng 12/2026', 'DA_CHI'),

('PC002-2026', 1, 4, 'CHI_PHI_HOAT_DONG',
 1500000, 'CHUYEN_KHOAN', '2026-12-03 10:00:00',
 'Chi phí điện nước tháng 12/2026', 'DA_CHI'),

-- Cửa hàng 2: Thanh Khê
('PC003-2026', 2, 5, 'CHI_PHI_HOAT_DONG',
 7500000, 'CHUYEN_KHOAN', '2026-12-01 09:30:00',
 'Chi phí thuê mặt bằng tháng 12/2026', 'DA_CHI'),

('PC004-2026', 2, 5, 'CHI_PHI_HOAT_DONG',
 1300000, 'TIEN_MAT', '2026-12-03 10:30:00',
 'Chi phí điện nước tháng 12/2026', 'DA_CHI'),

-- Cửa hàng 3: Sơn Trà
('PC005-2026', 3, 6, 'CHI_PHI_HOAT_DONG',
 9000000, 'CHUYEN_KHOAN', '2026-12-01 08:30:00',
 'Chi phí thuê mặt bằng tháng 12/2026', 'DA_CHI'),

('PC006-2026', 3, 6, 'CHI_PHI_HOAT_DONG',
 1800000, 'CHUYEN_KHOAN', '2026-12-04 11:00:00',
 'Chi phí điện nước tháng 12/2026', 'DA_DUYET'),

-- Cửa hàng 4: Liên Chiểu
('PC007-2026', 4, 7, 'CHI_PHI_HOAT_DONG',
 6500000, 'CHUYEN_KHOAN', '2026-12-01 08:45:00',
 'Chi phí thuê mặt bằng tháng 12/2026', 'DA_CHI'),

('PC008-2026', 4, 7, 'CHI_PHI_HOAT_DONG',
 1200000, 'TIEN_MAT', '2026-12-04 14:00:00',
 'Chi phí điện nước tháng 12/2026', 'CHO_DUYET'),

-- Cửa hàng 5: Cẩm Lệ
('PC009-2026', 5, 8, 'CHI_PHI_HOAT_DONG',
 7000000, 'CHUYEN_KHOAN', '2026-12-01 09:15:00',
 'Chi phí thuê mặt bằng tháng 12/2026', 'DA_CHI'),

('PC010-2026', 5, 8, 'CHI_PHI_HOAT_DONG',
 1400000, 'CHUYEN_KHOAN', '2026-12-04 15:00:00',
 'Chi phí điện nước tháng 12/2026', 'CHO_DUYET');

 INSERT INTO DE_NGHI_CHI_PHI (
    ma_cua_hang,
    ma_nguoi_de_nghi,
    ma_ke_toan_kiem_tra,
    ma_nguoi_duyet,
    so_de_nghi,
    noi_dung,
    so_tien_de_xuat,
    chung_tu_minh_chung,
    trang_thai,
    tao_luc
)
VALUES
-- Hải Châu: đã thanh toán
(1, 4, 3, 2, 'DNC001-2026',
 'Đề nghị thanh toán chi phí thuê mặt bằng tháng 12/2026',
 8000000,
 'CHUNGTU-DNC001-2026',
 'DA_THANH_TOAN',
 '2026-12-01 08:00:00'),

-- Thanh Khê: đã thanh toán
(2, 5, 3, 2, 'DNC002-2026',
 'Đề nghị thanh toán chi phí thuê mặt bằng tháng 12/2026',
 7500000,
 'CHUNGTU-DNC002-2026',
 'DA_THANH_TOAN',
 '2026-12-01 08:30:00'),

-- Sơn Trà: đã duyệt, chờ thanh toán
(3, 6, 3, 2, 'DNC003-2026',
 'Đề nghị thanh toán chi phí điện nước tháng 12/2026',
 1800000,
 'CHUNGTU-DNC003-2026',
 'DA_DUYET',
 '2026-12-03 09:00:00'),

-- Liên Chiểu: chờ quản lý chuỗi duyệt
(4, 7, 3, NULL, 'DNC004-2026',
 'Đề nghị thanh toán chi phí điện nước tháng 12/2026',
 1200000,
 'CHUNGTU-DNC004-2026',
 'CHO_DUYET',
 '2026-12-04 09:30:00'),

-- Cẩm Lệ: chờ kiểm tra
(5, 8, NULL, NULL, 'DNC005-2026',
 'Đề nghị thanh toán chi phí điện nước tháng 12/2026',
 1400000,
 'CHUNGTU-DNC005-2026',
 'CHO_KIEM_TRA',
 '2026-12-04 10:00:00'),

-- Hải Châu: bị từ chối
(1, 4, 3, 2, 'DNC006-2026',
 'Đề nghị mua bổ sung thiết bị phục vụ cửa hàng',
 2500000,
 'CHUNGTU-DNC006-2026',
 'TU_CHOI',
 '2026-12-05 09:00:00');

 INSERT INTO KE_HOACH_DOANH_THU (
    ma_khu_vuc,
    ma_cua_hang,
    cap_ke_hoach,
    chu_ky,
    nam,
    quy,
    so_tien_muc_tieu,
    ma_nguoi_lap,
    ma_nguoi_duyet,
    ma_ke_hoach_cha,
    trang_thai
)
VALUES (
    NULL,
    NULL,
    'TOAN_CHUOI',
    'NAM',
    2027,
    NULL,
    6000000000,
    2,
    1,
    NULL,
    'DA_DUYET'
);

INSERT INTO KE_HOACH_DOANH_THU (
    ma_khu_vuc,
    ma_cua_hang,
    cap_ke_hoach,
    chu_ky,
    nam,
    quy,
    so_tien_muc_tieu,
    ma_nguoi_lap,
    ma_nguoi_duyet,
    ma_ke_hoach_cha,
    trang_thai
)
SELECT
    kv.ma_khu_vuc,
    NULL,
    'KHU_VUC',
    'NAM',
    2027,
    NULL,
    ds.so_tien_muc_tieu,
    3,
    2,
    cha.ma_ke_hoach,
    'DA_DUYET'
FROM (
    SELECT 1 AS ma_khu_vuc, 2400000000 AS so_tien_muc_tieu
    UNION ALL
    SELECT 2, 1200000000
    UNION ALL
    SELECT 3, 2400000000
) ds
JOIN KHU_VUC kv
    ON kv.ma_khu_vuc = ds.ma_khu_vuc
JOIN KE_HOACH_DOANH_THU cha
    ON cha.cap_ke_hoach = 'TOAN_CHUOI'
   AND cha.chu_ky = 'NAM'
   AND cha.nam = 2027;

   INSERT INTO KE_HOACH_DOANH_THU (
    ma_khu_vuc,
    ma_cua_hang,
    cap_ke_hoach,
    chu_ky,
    nam,
    quy,
    so_tien_muc_tieu,
    ma_nguoi_lap,
    ma_nguoi_duyet,
    ma_ke_hoach_cha,
    trang_thai
)
SELECT
    NULL,
    ch.ma_cua_hang,
    'CUA_HANG',
    'NAM',
    2027,
    NULL,
    ds.so_tien_muc_tieu,
    ds.ma_nguoi_lap,
    NULL,
    cha.ma_ke_hoach,
    'CHO_DUYET'
FROM (
    SELECT 'CH001' AS ma_cua_hang_code,
           1300000000 AS so_tien_muc_tieu,
           4 AS ma_nguoi_lap
    UNION ALL
    SELECT 'CH002', 1100000000, 5
    UNION ALL
    SELECT 'CH003', 1200000000, 6
    UNION ALL
    SELECT 'CH004', 1300000000, 7
    UNION ALL
    SELECT 'CH005', 1100000000, 8
) ds
JOIN CUA_HANG ch
    ON ch.ma_cua_hang_code = ds.ma_cua_hang_code
JOIN KE_HOACH_DOANH_THU cha
    ON cha.ma_khu_vuc = ch.ma_khu_vuc
   AND cha.cap_ke_hoach = 'KHU_VUC'
   AND cha.chu_ky = 'NAM'
   AND cha.nam = 2027;