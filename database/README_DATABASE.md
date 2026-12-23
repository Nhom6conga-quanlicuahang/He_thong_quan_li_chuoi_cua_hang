# FOODCHAIN DATABASE

## 1. Giới thiệu

**FoodChain** là cơ sở dữ liệu phục vụ hệ thống quản lý chuỗi cửa hàng thực phẩm. Database được thiết kế nhằm quản lý các hoạt động của chuỗi cửa hàng, từ tổ chức, tài khoản, sản phẩm, kho hàng, thu mua, bán hàng đến kế toán và chăm sóc khách hàng.

Cơ sở dữ liệu được xây dựng bằng **MySQL**, gồm 67 bảng được tổ chức thành 10 nhóm dữ liệu chính.

## 2. Công nghệ sử dụng

- Hệ quản trị cơ sở dữ liệu: MySQL.
- Công cụ quản lý và truy vấn: MySQL Workbench.
- Công cụ thiết kế mô hình dữ liệu: MySQL Workbench.
- Định dạng lưu trữ mã nguồn: SQL.

## 3. Cấu trúc thư mục

```text
database/
│
├── data/
│   ├── 01_to_chuc.sql
│   ├── 02_tai_khoan.sql
│   ├── 03_san_pham.sql
│   ├── 04_kho.sql
│   ├── 05_thu_mua.sql
│   ├── 06_khuyen_mai.sql
│   ├── 07_ban_hang.sql
│   ├── 08_ke_toan.sql
│   ├── 09_he_thong.sql
│   └── 10_khach_hang.sql
│
├── migrations/
│   └── Các script cập nhật database đã được khởi tạo
│
├── ERD/
│   └── ERD.mwb
│
├── data.sql
├── schema.sql
└── README_DATABASE.md
```

### Mô tả các file

| File | Chức năng |
|---|---|
| `schema.sql` | Tạo database và cấu trúc các bảng |
| `data.sql` | File chạy tổng, lần lượt nạp dữ liệu từ 10 file SQL |
| `01_to_chuc.sql` | Dữ liệu tổ chức, chuỗi cửa hàng, khu vực và cửa hàng |
| `02_tai_khoan.sql` | Dữ liệu tài khoản, vai trò và quyền |
| `03_san_pham.sql` | Dữ liệu sản phẩm, danh mục và đơn vị tính |
| `04_kho.sql` | Dữ liệu kho hàng, lô hàng, nhập, xuất và kiểm kê |
| `05_thu_mua.sql` | Dữ liệu nhà cung cấp, đề nghị và đơn đặt hàng |
| `06_khuyen_mai.sql` | Dữ liệu chương trình khuyến mãi và tích điểm |
| `07_ban_hang.sql` | Dữ liệu ca làm việc, hóa đơn, thanh toán và trả hàng |
| `08_ke_toan.sql` | Dữ liệu phiếu thu, phiếu chi và kế hoạch doanh thu |
| `09_he_thong.sql` | Dữ liệu nhật ký, cấu hình và lịch sử sao lưu |
| `10_khach_hang.sql` | Dữ liệu phiên đăng nhập, voucher và đánh giá sản phẩm |
| `ERD.mwb` | Mô hình thực thể - liên kết của cơ sở dữ liệu |
| `migrations/` | Các script cập nhật cho database đã được khởi tạo |

## 4. Các nhóm chức năng dữ liệu

Cơ sở dữ liệu được chia thành 10 nhóm:

1. **Tổ chức:** Quản lý chuỗi cửa hàng, khu vực, cửa hàng và các đơn vị tổ chức.
2. **Tài khoản:** Quản lý tài khoản, vai trò, quyền và phân quyền.
3. **Sản phẩm:** Quản lý danh mục, sản phẩm, đơn vị tính và thông tin nhà cung cấp của sản phẩm.
4. **Kho:** Quản lý kho hàng, tồn kho, lô hàng, nhập kho, xuất kho, điều chuyển, kiểm kê và hàng hỏng.
5. **Thu mua:** Quản lý nhà cung cấp, đề nghị nhập hàng, đơn đặt hàng và công nợ nhà cung cấp.
6. **Khuyến mãi:** Quản lý chương trình khuyến mãi, sản phẩm áp dụng và tích điểm khách hàng.
7. **Bán hàng:** Quản lý ca làm việc, hóa đơn, chi tiết hóa đơn, thanh toán và trả hàng.
8. **Kế toán:** Quản lý phiếu thu, phiếu chi, đề nghị chi phí và kế hoạch doanh thu.
9. **Hệ thống:** Quản lý đề xuất phê duyệt, nhật ký đăng nhập, nhật ký hoạt động, cấu hình hệ thống và lịch sử sao lưu.
10. **Khách hàng:** Quản lý phiên đăng nhập, voucher khách hàng, sử dụng voucher, đánh giá sản phẩm và hình ảnh đánh giá.

## 5. Hướng dẫn cài đặt cơ sở dữ liệu

### Bước 1. Chuẩn bị

Cài đặt và mở MySQL Workbench, kết nối đến MySQL Server.

Tải hoặc sao chép toàn bộ thư mục `database` về máy tính, bảo đảm các thư mục và file SQL vẫn giữ nguyên cấu trúc.

### Bước 2. Tạo cấu trúc database

Mở file `schema.sql` bằng MySQL Workbench và thực thi toàn bộ nội dung để tạo database, bảng, khóa chính, khóa ngoại và các ràng buộc dữ liệu.

### Bước 3. Nạp dữ liệu

File `data.sql` được sử dụng làm file chạy tổng. File này lần lượt gọi 10 file dữ liệu trong thư mục `data` theo thứ tự:

```text
01_to_chuc.sql
02_tai_khoan.sql
03_san_pham.sql
04_kho.sql
05_thu_mua.sql
06_khuyen_mai.sql
07_ban_hang.sql
08_ke_toan.sql
09_he_thong.sql
10_khach_hang.sql
```

Để chạy file tổng bằng MySQL Command Line Client trên Windows:

Mở Command Prompt và chuyển đến thư mục `database`:

```cmd
cd /d "ĐƯỜNG_DẪN_ĐẾN_THƯ_MỤC_DATABASE"
```

Sau đó thực thi:

```cmd
mysql -u root -p < data.sql
```

Nhập mật khẩu MySQL khi được yêu cầu.

**Lưu ý:** File `data.sql` sử dụng lệnh `SOURCE` để gọi các file con. Vì vậy, cần chạy bằng MySQL Command Line Client và thực hiện lệnh từ thư mục `database` để các đường dẫn tương đối hoạt động chính xác.

### Bước 4. Kiểm tra dữ liệu

Sau khi nạp dữ liệu thành công, kết nối đến database `foodchain` và kiểm tra:

```sql
USE foodchain;

SHOW TABLES;
```

Kiểm tra số lượng bản ghi của một số bảng:

```sql
SELECT COUNT(*) FROM CHUOI_CUA_HANG;
SELECT COUNT(*) FROM CUA_HANG;
SELECT COUNT(*) FROM SAN_PHAM;
SELECT COUNT(*) FROM KHACH_HANG;
SELECT COUNT(*) FROM HOA_DON;
```

Có thể sử dụng thêm các câu truy vấn trong quá trình kiểm thử để kiểm tra dữ liệu và mối liên kết giữa các bảng.

## 6. Lưu ý khi sử dụng

- Cần chạy `schema.sql` trước khi chạy `data.sql`.
- Nên sử dụng database trống mới tạo để nạp dữ liệu lần đầu.
- Không chạy lặp lại `data.sql` trên database đã có dữ liệu nếu chưa xử lý dữ liệu cũ, vì các câu lệnh INSERT có thể bị trùng khóa hoặc tạo dữ liệu trùng lặp.
- Không tự ý đổi tên hoặc di chuyển các file SQL trong thư mục `data`, vì file `data.sql` đang gọi chúng theo đường dẫn tương đối.
- Khi chỉnh sửa dữ liệu của một nhóm, nên cập nhật trực tiếp file SQL tương ứng trong thư mục `data`.
- File `data.sql` chỉ đóng vai trò điều phối việc chạy các file dữ liệu, không thay thế các file SQL thành phần.
- Với database đã có dữ liệu, không chạy lại `data.sql`; hãy sao lưu trước và chỉ chạy migration cần thiết trong thư mục `migrations/`. Migration sửa người tạo khuyến mãi cập nhật các mã mẫu `KM001-2026` đến `KM005-2026` sang tài khoản `quanlychuoi`, và người duyệt sang tài khoản `giamdoc`.
- File `ERD.mwb` được sử dụng để xem và chỉnh sửa mô hình cơ sở dữ liệu bằng MySQL Workbench.

## 7. Mục đích sử dụng

Cơ sở dữ liệu FoodChain được xây dựng làm nền tảng lưu trữ và quản lý dữ liệu cho hệ thống quản lý chuỗi cửa hàng thực phẩm, hỗ trợ các nghiệp vụ quản lý tổ chức, sản phẩm, kho hàng, thu mua, bán hàng, kế toán, hệ thống và khách hàng.

---

**FOODCHAIN DATABASE**  
*MySQL Database Design and Implementation*