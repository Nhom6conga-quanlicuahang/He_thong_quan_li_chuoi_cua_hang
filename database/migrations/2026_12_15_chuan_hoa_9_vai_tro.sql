-- ============================================================
-- MIGRATION: Chuẩn hóa 9 vai trò chuẩn (bỏ AREA_MANAGER)
-- Yêu cầu: Sao lưu database trước khi chạy:
--   mysqldump -u root -p foodchain > backup_foodchain.sql
-- ============================================================

USE foodchain;

SET NAMES utf8mb4;

START TRANSACTION;

-- 1. Mở rộng phạm vi hoạt động để hỗ trợ TOAN_CHUOI và KHO (giữ nguyên KHU_VUC)
ALTER TABLE `tai_khoan_vai_tro`
    MODIFY COLUMN `pham_vi_loai`
        ENUM('TOAN_HE_THONG', 'TOAN_CHUOI', 'KHU_VUC', 'CUA_HANG', 'KHO')
        NOT NULL DEFAULT 'TOAN_HE_THONG';

-- 2. Thêm 2 vai trò chuẩn mới nếu chưa tồn tại
INSERT INTO `vai_tro` (`ma_vai_tro_code`, `ten_vai_tro`, `mo_ta`, `he_thong`, `trang_thai`)
SELECT 'DIRECTOR', 'Giám đốc', 'Giám sát tài chính và phê duyệt cấp cao toàn hệ thống', 1, 'HOAT_DONG'
WHERE NOT EXISTS (
    SELECT 1 FROM `vai_tro` WHERE `ma_vai_tro_code` = 'DIRECTOR'
);

INSERT INTO `vai_tro` (`ma_vai_tro_code`, `ten_vai_tro`, `mo_ta`, `he_thong`, `trang_thai`)
SELECT 'WAREHOUSE_MANAGER', 'Quản lý kho', 'Giám sát tồn kho, kiểm kê và phê duyệt nhập xuất kho', 0, 'HOAT_DONG'
WHERE NOT EXISTS (
    SELECT 1 FROM `vai_tro` WHERE `ma_vai_tro_code` = 'WAREHOUSE_MANAGER'
);

-- 3. Chuyển dữ liệu tài khoản đang gán AREA_MANAGER sang DIRECTOR (không xóa tài khoản)
SET @area_role_id = (SELECT `ma_vai_tro` FROM `vai_tro` WHERE `ma_vai_tro_code` = 'AREA_MANAGER' LIMIT 1);
SET @director_role_id = (SELECT `ma_vai_tro` FROM `vai_tro` WHERE `ma_vai_tro_code` = 'DIRECTOR' LIMIT 1);
SET @chain_role_id = (SELECT `ma_vai_tro` FROM `vai_tro` WHERE `ma_vai_tro_code` = 'CHAIN_MANAGER' LIMIT 1);
SET @wm_role_id = (SELECT `ma_vai_tro` FROM `vai_tro` WHERE `ma_vai_tro_code` = 'WAREHOUSE_MANAGER' LIMIT 1);

-- Xóa bản ghi AREA_MANAGER nếu tài khoản đó đã có sẵn DIRECTOR
DELETE tv_old
FROM `tai_khoan_vai_tro` tv_old
JOIN `tai_khoan_vai_tro` tv_new
  ON tv_new.`ma_tai_khoan` = tv_old.`ma_tai_khoan`
 AND tv_new.`ma_vai_tro` = @director_role_id
WHERE tv_old.`ma_vai_tro` = @area_role_id;

-- Chuyển các bản ghi AREA_MANAGER còn lại sang DIRECTOR với phạm vi toàn hệ thống
UPDATE `tai_khoan_vai_tro`
SET `ma_vai_tro` = @director_role_id,
    `pham_vi_loai` = 'TOAN_HE_THONG',
    `ma_pham_vi` = 0
WHERE `ma_vai_tro` = @area_role_id;

-- Chuẩn hóa phạm vi cho Quản lý chuỗi (toàn chuỗi = 1)
UPDATE `tai_khoan_vai_tro`
SET `pham_vi_loai` = 'TOAN_CHUOI',
    `ma_pham_vi` = 1
WHERE `ma_vai_tro` = @chain_role_id
  AND `pham_vi_loai` = 'TOAN_HE_THONG';

-- 4. Phân bổ quyền cho DIRECTOR và WAREHOUSE_MANAGER (không xóa quyền dùng chung)
INSERT IGNORE INTO `vai_tro_quyen` (`ma_vai_tro`, `ma_quyen`)
SELECT @director_role_id, q.`ma_quyen`
FROM `quyen` q
WHERE q.`ma_quyen_code` IN ('USER_VIEW', 'STORE_MANAGE', 'INVENTORY_VIEW', 'REPORT_VIEW', 'ACCOUNTING_MANAGE');

INSERT IGNORE INTO `vai_tro_quyen` (`ma_vai_tro`, `ma_quyen`)
SELECT @wm_role_id, q.`ma_quyen`
FROM `quyen` q
WHERE q.`ma_quyen_code` IN ('PRODUCT_MANAGE', 'INVENTORY_VIEW', 'INVENTORY_MANAGE', 'REPORT_VIEW');

-- 5. Gỡ liên kết quyền của AREA_MANAGER và xóa vai trò AREA_MANAGER
DELETE FROM `vai_tro_quyen`
WHERE `ma_vai_tro` = @area_role_id;

DELETE FROM `vai_tro`
WHERE `ma_vai_tro_code` = 'AREA_MANAGER';

COMMIT;
