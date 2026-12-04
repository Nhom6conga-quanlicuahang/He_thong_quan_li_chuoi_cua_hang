

CREATE DATABASE IF NOT EXISTS food_chain
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE foodchain;

-- ============================================================
-- 1. PHÂN QUYỀN VÀ TÀI KHOẢN
-- ============================================================

CREATE TABLE vai_tro (
  ma_vai_tro   INT AUTO_INCREMENT PRIMARY KEY,
  ten_vai_tro  VARCHAR(50) NOT NULL UNIQUE,
  mo_ta        VARCHAR(255)
);

CREATE TABLE quyen (
  ma_quyen     INT AUTO_INCREMENT PRIMARY KEY,
  ten_quyen    VARCHAR(100) NOT NULL UNIQUE,
  mo_ta        VARCHAR(255)
);

CREATE TABLE vai_tro_quyen (
  ma_vai_tro   INT NOT NULL,
  ma_quyen     INT NOT NULL,
  PRIMARY KEY (ma_vai_tro, ma_quyen),
  FOREIGN KEY (ma_vai_tro) REFERENCES vai_tro(ma_vai_tro) ON DELETE CASCADE,
  FOREIGN KEY (ma_quyen)   REFERENCES quyen(ma_quyen)     ON DELETE CASCADE
);

-- ============================================================
-- 2. CHUỖI VÀ CHI NHÁNH
-- ============================================================

CREATE TABLE chi_nhanh (
  ma_chi_nhanh   INT AUTO_INCREMENT PRIMARY KEY,
  ten_chi_nhanh  VARCHAR(100) NOT NULL,
  dia_chi        VARCHAR(255) NOT NULL,
  so_dien_thoai  VARCHAR(20),
  trang_thai     TINYINT NOT NULL DEFAULT 1   -- 1: hoạt động, 0: ngừng
);

-- Chỉ có một dòng, lưu thông tin chung của chuỗi
CREATE TABLE cau_hinh_chuoi (
  ma_cau_hinh    TINYINT PRIMARY KEY DEFAULT 1,
  ten_chuoi      VARCHAR(150) NOT NULL,
  dia_chi_tru_so VARCHAR(255),
  ma_so_thue     VARCHAR(20),
  so_dien_thoai  VARCHAR(20),
  email          VARCHAR(100)
);

-- ============================================================
-- 3. NHÂN SỰ
-- ============================================================

CREATE TABLE nhan_vien (
  ma_nhan_vien   INT AUTO_INCREMENT PRIMARY KEY,
  ho_ten         VARCHAR(100) NOT NULL,
  ngay_sinh      DATE,
  gioi_tinh      ENUM('NAM', 'NU', 'KHAC'),
  so_dien_thoai  VARCHAR(20),
  email          VARCHAR(100) UNIQUE,
  dia_chi        VARCHAR(255),
  chuc_vu        VARCHAR(50) NOT NULL,
  ma_chi_nhanh   INT,                          -- NULL: nhân viên văn phòng chuỗi
  ngay_vao_lam   DATE NOT NULL,
  luong_co_ban   DECIMAL(15,2),
  trang_thai     TINYINT NOT NULL DEFAULT 1,
  FOREIGN KEY (ma_chi_nhanh) REFERENCES chi_nhanh(ma_chi_nhanh)
);

CREATE TABLE tai_khoan (
  ma_tai_khoan       INT AUTO_INCREMENT PRIMARY KEY,
  ten_dang_nhap      VARCHAR(50) NOT NULL UNIQUE,
  mat_khau           VARCHAR(255) NOT NULL,    -- lưu BCrypt, không lưu plain text
  ma_vai_tro         INT NOT NULL,
  ma_nhan_vien       INT UNIQUE,               -- NULL nếu là tài khoản quản trị không gắn nhân viên
  trang_thai         TINYINT NOT NULL DEFAULT 1, -- 1: hoạt động, 0: khóa
  ngay_tao           DATETIME DEFAULT CURRENT_TIMESTAMP,
  lan_dang_nhap_cuoi DATETIME,
  FOREIGN KEY (ma_vai_tro)   REFERENCES vai_tro(ma_vai_tro),
  FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien) ON DELETE SET NULL
);

CREATE TABLE nhat_ky_hoat_dong (
  ma_nhat_ky     BIGINT AUTO_INCREMENT PRIMARY KEY,
  ma_tai_khoan   INT,
  hanh_dong      VARCHAR(100) NOT NULL,
  doi_tuong      VARCHAR(100),
  noi_dung       TEXT,
  thoi_gian      DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_nhat_ky_thoi_gian (thoi_gian),
  FOREIGN KEY (ma_tai_khoan) REFERENCES tai_khoan(ma_tai_khoan) ON DELETE SET NULL
);

-- ============================================================
-- 4. CA LÀM VIỆC VÀ CHẤM CÔNG
-- ============================================================

CREATE TABLE ca_lam_viec (
  ma_ca          INT AUTO_INCREMENT PRIMARY KEY,
  ten_ca         VARCHAR(50) NOT NULL,
  gio_bat_dau    TIME NOT NULL,
  gio_ket_thuc   TIME NOT NULL
);

CREATE TABLE phan_ca (
  ma_phan_ca     INT AUTO_INCREMENT PRIMARY KEY,
  ma_nhan_vien   INT NOT NULL,
  ma_ca          INT NOT NULL,
  ngay_lam       DATE NOT NULL,
  UNIQUE (ma_nhan_vien, ma_ca, ngay_lam),
  FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien),
  FOREIGN KEY (ma_ca)        REFERENCES ca_lam_viec(ma_ca)
);

CREATE TABLE cham_cong (
  ma_cham_cong   INT AUTO_INCREMENT PRIMARY KEY,
  ma_nhan_vien   INT NOT NULL,
  ngay           DATE NOT NULL,
  gio_vao        DATETIME,
  gio_ra         DATETIME,
  ghi_chu        VARCHAR(255),
  UNIQUE (ma_nhan_vien, ngay),
  FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien)
);

-- ============================================================
-- 5. DANH MỤC VÀ SẢN PHẨM
-- ============================================================

CREATE TABLE danh_muc (
  ma_danh_muc   INT AUTO_INCREMENT PRIMARY KEY,
  ten_danh_muc  VARCHAR(100) NOT NULL UNIQUE,
  mo_ta         VARCHAR(255)
);

CREATE TABLE don_vi_tinh (
  ma_don_vi     INT AUTO_INCREMENT PRIMARY KEY,
  ten_don_vi    VARCHAR(50) NOT NULL UNIQUE,   -- ví dụ: kg, hộp, chai
  ky_hieu       VARCHAR(10)
);

CREATE TABLE san_pham (
  ma_san_pham     INT AUTO_INCREMENT PRIMARY KEY,
  ma_vach         VARCHAR(50) UNIQUE,
  ten_san_pham    VARCHAR(150) NOT NULL,
  ma_danh_muc     INT,
  ma_don_vi       INT NOT NULL,
  gia_von         DECIMAL(15,2) NOT NULL DEFAULT 0,
  gia_ban         DECIMAL(15,2) NOT NULL,
  ton_toi_thieu   DECIMAL(12,2) NOT NULL DEFAULT 0,
  trang_thai      TINYINT NOT NULL DEFAULT 1,
  CHECK (gia_ban >= 0 AND gia_von >= 0),
  FOREIGN KEY (ma_danh_muc) REFERENCES danh_muc(ma_danh_muc) ON DELETE SET NULL,
  FOREIGN KEY (ma_don_vi)   REFERENCES don_vi_tinh(ma_don_vi)
);

CREATE TABLE nha_cung_cap (
  ma_nha_cung_cap  INT AUTO_INCREMENT PRIMARY KEY,
  ten_nha_cung_cap VARCHAR(150) NOT NULL,
  dia_chi          VARCHAR(255),
  so_dien_thoai    VARCHAR(20),
  email            VARCHAR(100),
  ma_so_thue       VARCHAR(20) UNIQUE
);

-- ============================================================
-- 6. KHO VÀ TỒN KHO
-- ============================================================

CREATE TABLE kho (
  ma_kho         INT AUTO_INCREMENT PRIMARY KEY,
  ten_kho        VARCHAR(100) NOT NULL,
  ma_chi_nhanh   INT UNIQUE,                   -- NULL: kho tổng của chuỗi
  FOREIGN KEY (ma_chi_nhanh) REFERENCES chi_nhanh(ma_chi_nhanh)
);

CREATE TABLE ton_kho (
  ma_kho         INT NOT NULL,
  ma_san_pham    INT NOT NULL,
  so_luong       DECIMAL(12,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (ma_kho, ma_san_pham),
  CHECK (so_luong >= 0),
  FOREIGN KEY (ma_kho)      REFERENCES kho(ma_kho),
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE lo_hang (
  ma_lo          INT AUTO_INCREMENT PRIMARY KEY,
  ma_kho         INT NOT NULL,
  ma_san_pham    INT NOT NULL,
  so_lo          VARCHAR(50) NOT NULL,
  so_luong_con   DECIMAL(12,2) NOT NULL DEFAULT 0,
  ngay_nhap      DATE NOT NULL,
  han_su_dung    DATE,
  INDEX idx_lo_han_su_dung (han_su_dung),
  FOREIGN KEY (ma_kho)      REFERENCES kho(ma_kho),
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE phieu_kho (
  ma_phieu          INT AUTO_INCREMENT PRIMARY KEY,
  loai_phieu        ENUM('NHAP', 'XUAT', 'DIEU_CHUYEN') NOT NULL,
  ma_kho_nguon      INT,
  ma_kho_dich       INT,
  ma_nha_cung_cap   INT,
  ngay_lap          DATETIME DEFAULT CURRENT_TIMESTAMP,
  nguoi_lap         INT NOT NULL,
  nguoi_duyet       INT,
  trang_thai        ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  ghi_chu           VARCHAR(255),
  FOREIGN KEY (ma_kho_nguon)    REFERENCES kho(ma_kho),
  FOREIGN KEY (ma_kho_dich)     REFERENCES kho(ma_kho),
  FOREIGN KEY (ma_nha_cung_cap) REFERENCES nha_cung_cap(ma_nha_cung_cap),
  FOREIGN KEY (nguoi_lap)       REFERENCES nhan_vien(ma_nhan_vien),
  FOREIGN KEY (nguoi_duyet)     REFERENCES nhan_vien(ma_nhan_vien)
);

CREATE TABLE chi_tiet_phieu_kho (
  ma_phieu       INT NOT NULL,
  ma_san_pham    INT NOT NULL,
  so_luong       DECIMAL(12,2) NOT NULL,
  don_gia        DECIMAL(15,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (ma_phieu, ma_san_pham),
  CHECK (so_luong > 0),
  FOREIGN KEY (ma_phieu)    REFERENCES phieu_kho(ma_phieu) ON DELETE CASCADE,
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE kiem_ke (
  ma_kiem_ke        INT AUTO_INCREMENT PRIMARY KEY,
  ma_kho            INT NOT NULL,
  ngay_bat_dau      DATETIME DEFAULT CURRENT_TIMESTAMP,
  ngay_ket_thuc     DATETIME,
  nguoi_thuc_hien   INT NOT NULL,
  trang_thai        ENUM('DANG_KIEM', 'HOAN_THANH') NOT NULL DEFAULT 'DANG_KIEM',
  FOREIGN KEY (ma_kho)          REFERENCES kho(ma_kho),
  FOREIGN KEY (nguoi_thuc_hien) REFERENCES nhan_vien(ma_nhan_vien)
);

CREATE TABLE chi_tiet_kiem_ke (
  ma_kiem_ke          INT NOT NULL,
  ma_san_pham         INT NOT NULL,
  so_luong_he_thong   DECIMAL(12,2) NOT NULL,
  so_luong_thuc_te    DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (ma_kiem_ke, ma_san_pham),
  FOREIGN KEY (ma_kiem_ke)  REFERENCES kiem_ke(ma_kiem_ke) ON DELETE CASCADE,
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

-- ============================================================
-- 7. KHÁCH HÀNG, KHUYẾN MÃI, GIÁ
-- ============================================================

CREATE TABLE khach_hang (
  ma_khach_hang   INT AUTO_INCREMENT PRIMARY KEY,
  ho_ten          VARCHAR(100) NOT NULL,
  so_dien_thoai   VARCHAR(20) UNIQUE,
  email           VARCHAR(100),
  ngay_dang_ky    DATE NOT NULL DEFAULT (CURRENT_DATE),
  diem_thuong     INT NOT NULL DEFAULT 0,
  trang_thai      TINYINT NOT NULL DEFAULT 1,
  CHECK (diem_thuong >= 0)
);

CREATE TABLE khuyen_mai (
  ma_khuyen_mai   INT AUTO_INCREMENT PRIMARY KEY,
  ten_khuyen_mai  VARCHAR(150) NOT NULL,
  loai_giam       ENUM('PHAN_TRAM', 'SO_TIEN') NOT NULL,
  gia_tri         DECIMAL(15,2) NOT NULL,
  ngay_bat_dau    DATE NOT NULL,
  ngay_ket_thuc   DATE NOT NULL,
  trang_thai      TINYINT NOT NULL DEFAULT 1,
  CHECK (ngay_ket_thuc >= ngay_bat_dau),
  CHECK (gia_tri >= 0)
);

CREATE TABLE khuyen_mai_san_pham (
  ma_khuyen_mai   INT NOT NULL,
  ma_san_pham     INT NOT NULL,
  PRIMARY KEY (ma_khuyen_mai, ma_san_pham),
  FOREIGN KEY (ma_khuyen_mai) REFERENCES khuyen_mai(ma_khuyen_mai) ON DELETE CASCADE,
  FOREIGN KEY (ma_san_pham)   REFERENCES san_pham(ma_san_pham)     ON DELETE CASCADE
);

CREATE TABLE chinh_sach_gia (
  ma_chinh_sach   INT AUTO_INCREMENT PRIMARY KEY,
  ma_san_pham     INT NOT NULL,
  gia_moi         DECIMAL(15,2) NOT NULL,
  ngay_hieu_luc   DATE NOT NULL,
  nguoi_duyet     INT,
  ghi_chu         VARCHAR(255),
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham),
  FOREIGN KEY (nguoi_duyet) REFERENCES nhan_vien(ma_nhan_vien)
);

-- ============================================================
-- 8. BÁN HÀNG VÀ THANH TOÁN
-- ============================================================

CREATE TABLE hoa_don (
  ma_hoa_don      BIGINT AUTO_INCREMENT PRIMARY KEY,
  ma_chi_nhanh    INT NOT NULL,
  ma_khach_hang   INT,                          -- NULL: khách vãng lai
  ma_nhan_vien    INT NOT NULL,                 -- thu ngân lập hóa đơn
  ma_khuyen_mai   INT,
  ngay_lap        DATETIME DEFAULT CURRENT_TIMESTAMP,
  tong_tien       DECIMAL(15,2) NOT NULL DEFAULT 0,
  giam_gia        DECIMAL(15,2) NOT NULL DEFAULT 0,
  thanh_tien      DECIMAL(15,2) NOT NULL DEFAULT 0,
  trang_thai      ENUM('CHO_THANH_TOAN', 'DA_THANH_TOAN', 'HUY') NOT NULL DEFAULT 'CHO_THANH_TOAN',
  INDEX idx_hoa_don_ngay (ngay_lap),
  FOREIGN KEY (ma_chi_nhanh)  REFERENCES chi_nhanh(ma_chi_nhanh),
  FOREIGN KEY (ma_khach_hang) REFERENCES khach_hang(ma_khach_hang) ON DELETE SET NULL,
  FOREIGN KEY (ma_nhan_vien)  REFERENCES nhan_vien(ma_nhan_vien),
  FOREIGN KEY (ma_khuyen_mai) REFERENCES khuyen_mai(ma_khuyen_mai) ON DELETE SET NULL
);

CREATE TABLE chi_tiet_hoa_don (
  ma_hoa_don      BIGINT NOT NULL,
  ma_san_pham     INT NOT NULL,
  so_luong        DECIMAL(12,2) NOT NULL,
  don_gia         DECIMAL(15,2) NOT NULL,
  thanh_tien      DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (ma_hoa_don, ma_san_pham),
  CHECK (so_luong > 0),
  FOREIGN KEY (ma_hoa_don)  REFERENCES hoa_don(ma_hoa_don) ON DELETE CASCADE,
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE thanh_toan (
  ma_thanh_toan   BIGINT AUTO_INCREMENT PRIMARY KEY,
  ma_hoa_don      BIGINT NOT NULL,
  phuong_thuc     ENUM('TIEN_MAT', 'THE', 'CHUYEN_KHOAN', 'VI_DIEN_TU') NOT NULL,
  so_tien         DECIMAL(15,2) NOT NULL,
  thoi_gian       DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ma_hoa_don) REFERENCES hoa_don(ma_hoa_don)
);

CREATE TABLE lich_su_diem (
  ma_lich_su      BIGINT AUTO_INCREMENT PRIMARY KEY,
  ma_khach_hang   INT NOT NULL,
  ma_hoa_don      BIGINT,
  so_diem         INT NOT NULL,                 -- âm khi đổi điểm
  ly_do           VARCHAR(255),
  ngay            DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ma_khach_hang) REFERENCES khach_hang(ma_khach_hang),
  FOREIGN KEY (ma_hoa_don)    REFERENCES hoa_don(ma_hoa_don) ON DELETE SET NULL
);

-- ============================================================
-- 9. ĐỀ XUẤT NHẬP HÀNG, VẬN HÀNH, BÁO HỎNG CỦA CHI NHÁNH
-- ============================================================

CREATE TABLE de_xuat_nhap_hang (
  ma_de_xuat        INT AUTO_INCREMENT PRIMARY KEY,
  ma_chi_nhanh      INT NOT NULL,
  nguoi_de_xuat     INT NOT NULL,
  ngay_de_xuat      DATETIME DEFAULT CURRENT_TIMESTAMP,
  trang_thai        ENUM('CHO_DUYET', 'DA_DUYET', 'TU_CHOI') NOT NULL DEFAULT 'CHO_DUYET',
  nguoi_duyet       INT,
  ghi_chu           VARCHAR(255),
  FOREIGN KEY (ma_chi_nhanh)   REFERENCES chi_nhanh(ma_chi_nhanh),
  FOREIGN KEY (nguoi_de_xuat)  REFERENCES nhan_vien(ma_nhan_vien),
  FOREIGN KEY (nguoi_duyet)    REFERENCES nhan_vien(ma_nhan_vien)
);

CREATE TABLE chi_tiet_de_xuat (
  ma_de_xuat      INT NOT NULL,
  ma_san_pham     INT NOT NULL,
  so_luong        DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (ma_de_xuat, ma_san_pham),
  CHECK (so_luong > 0),
  FOREIGN KEY (ma_de_xuat)  REFERENCES de_xuat_nhap_hang(ma_de_xuat) ON DELETE CASCADE,
  FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE de_xuat_van_hanh (
  ma_de_xuat_vh   INT AUTO_INCREMENT PRIMARY KEY,
  ma_chi_nhanh    INT NOT NULL,
  nguoi_gui       INT NOT NULL,
  tieu_de         VARCHAR(200) NOT NULL,
  noi_dung        TEXT,
  trang_thai      ENUM('MOI', 'DANG_XU_LY', 'DA_XU_LY') NOT NULL DEFAULT 'MOI',
  ngay_gui        DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ma_chi_nhanh) REFERENCES chi_nhanh(ma_chi_nhanh),
  FOREIGN KEY (nguoi_gui)    REFERENCES nhan_vien(ma_nhan_vien)
);

CREATE TABLE bao_hong_thiet_bi (
  ma_bao_hong     INT AUTO_INCREMENT PRIMARY KEY,
  ma_chi_nhanh    INT NOT NULL,
  nguoi_bao       INT NOT NULL,
  ten_thiet_bi    VARCHAR(150) NOT NULL,
  mo_ta           TEXT,
  trang_thai      ENUM('CHO_SUA', 'DANG_SUA', 'DA_SUA') NOT NULL DEFAULT 'CHO_SUA',
  ngay_bao        DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (ma_chi_nhanh) REFERENCES chi_nhanh(ma_chi_nhanh),
  FOREIGN KEY (nguoi_bao)    REFERENCES nhan_vien(ma_nhan_vien)
);

-- ============================================================
-- 10. KẾ TOÁN
-- ============================================================

CREATE TABLE giao_dich_tai_chinh (
  ma_giao_dich      BIGINT AUTO_INCREMENT PRIMARY KEY,
  loai              ENUM('THU', 'CHI') NOT NULL,
  ma_chi_nhanh      INT,                        -- NULL: giao dịch cấp chuỗi
  so_tien           DECIMAL(15,2) NOT NULL,
  noi_dung          VARCHAR(255),
  ngay              DATETIME DEFAULT CURRENT_TIMESTAMP,
  nguoi_thuc_hien   INT NOT NULL,
  CHECK (so_tien > 0),
  INDEX idx_gd_ngay (ngay),
  FOREIGN KEY (ma_chi_nhanh)    REFERENCES chi_nhanh(ma_chi_nhanh),
  FOREIGN KEY (nguoi_thuc_hien) REFERENCES nhan_vien(ma_nhan_vien)
);

CREATE TABLE cong_no (
  ma_cong_no         INT AUTO_INCREMENT PRIMARY KEY,
  ma_khach_hang      INT,
  ma_nha_cung_cap    INT,
  so_tien_no         DECIMAL(15,2) NOT NULL,
  so_tien_da_tra     DECIMAL(15,2) NOT NULL DEFAULT 0,
  ngay_phat_sinh     DATE NOT NULL,
  han_thanh_toan     DATE,
  trang_thai         ENUM('CHUA_TRA', 'TRA_MOT_PHAN', 'DA_TRA') NOT NULL DEFAULT 'CHUA_TRA',
  -- Mỗi khoản nợ thuộc đúng một đối tượng: khách hàng hoặc nhà cung cấp
  CHECK ((ma_khach_hang IS NULL) <> (ma_nha_cung_cap IS NULL)),
  CHECK (so_tien_da_tra >= 0 AND so_tien_da_tra <= so_tien_no),
  FOREIGN KEY (ma_khach_hang)   REFERENCES khach_hang(ma_khach_hang),
  FOREIGN KEY (ma_nha_cung_cap) REFERENCES nha_cung_cap(ma_nha_cung_cap)
);