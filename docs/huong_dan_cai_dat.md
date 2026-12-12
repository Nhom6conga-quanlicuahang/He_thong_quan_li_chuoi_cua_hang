# Hướng dẫn cài đặt và kiểm thử

## Cấu hình

- Tạo file `.env` ở thư mục gốc (không commit), dựa theo `.env.example`:
  - `DB_USER=root`
  - `DB_PASS=<mật khẩu MySQL>`

## Kết quả kiểm thử

- Ngày: 12/12/2026
- MySQL: 8.0.41, database `foodchain`
- Lệnh: `.\mvnw.cmd clean test`
- Kết quả: 23 test, 0 lỗi, BUILD SUCCESS
- Ghi chú: `FoodchainApplicationTests` chỉ kiểm tra context khởi động, chưa kiểm tra nghiệp vụ.