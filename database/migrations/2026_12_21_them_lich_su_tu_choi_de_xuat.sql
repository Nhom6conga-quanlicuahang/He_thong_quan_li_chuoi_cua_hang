USE foodchain;

CREATE TABLE IF NOT EXISTS `lich_su_tu_choi_de_xuat` (
  `ma_lich_su` BIGINT NOT NULL AUTO_INCREMENT,
  `loai_de_xuat` VARCHAR(40) NOT NULL,
  `ma_ban_ghi` BIGINT NOT NULL,
  `ma_nguoi_tu_choi` BIGINT NOT NULL,
  `ly_do` VARCHAR(1000) NOT NULL,
  `tu_choi_luc` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ma_lich_su`),
  KEY `idx_tu_choi_de_xuat` (`loai_de_xuat`, `ma_ban_ghi`, `tu_choi_luc`),
  CONSTRAINT `lich_su_tu_choi_de_xuat_ibfk_1` FOREIGN KEY (`ma_nguoi_tu_choi`) REFERENCES `tai_khoan` (`ma_tai_khoan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
