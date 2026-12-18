# Hướng dẫn cài đặt và chạy dự án

## 1. Công cụ cần cài đặt

- Java JDK 21
- Visual Studio Code, kèm Extension Pack for Java và Spring Boot Extension Pack
- MySQL Server 8.0
- MySQL Workbench
- Git

## 2. Cấu hình Database

1. Mở MySQL Workbench và tạo kết nối đến MySQL Server.
2. Mở file `database/schema.sql` và chạy để tạo cấu trúc database.
3. Mở file `database/data.sql` và chạy để thêm dữ liệu mẫu.

Lưu ý: nếu đã có database `foodchain` cũ, xóa trước khi chạy lại (`DROP DATABASE foodchain;`), vì dữ liệu mẫu dùng khóa cố định và sẽ báo lỗi trùng khóa khi nạp lần hai.

## 3. Cấu hình ứng dụng

Thông tin kết nối được đọc từ file `.env` ở thư mục gốc của dự án (cùng cấp `pom.xml`). File này không được commit.

1. Sao chép `.env.example` thành `.env`.
2. Điền thông tin MySQL của máy bạn:

```
DB_USER=root
DB_PASS=<mật khẩu MySQL của bạn>
```

Không commit file `.env` và không đưa mật khẩu cá nhân vào mã nguồn hay tài liệu.

## 4. Chạy dự án

Mở Terminal tại thư mục dự án:

```
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

Sau khi ứng dụng khởi động, mở trình duyệt và truy cập `http://localhost:8080`.

Tài khoản mẫu: `admin`, mật khẩu `123456`.

## 5. Kiểm thử

```
.\mvnw.cmd clean test
```

## Kết quả kiểm thử

- Ngày: 12/12/2026
- MySQL: 8.0.41, database `foodchain`
- Lệnh: `.\mvnw.cmd clean test`
- Kết quả: 23 test, 0 lỗi, BUILD SUCCESS
- Ghi chú: `FoodchainApplicationTests` chỉ kiểm tra context khởi động, chưa kiểm tra nghiệp vụ.