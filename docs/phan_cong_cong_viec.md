# Phân công công việc

| Thành viên | Phân hệ | Nhánh Git | Package chính |
|---|---|---|---|
| Phan Thị Thanh Huyền | Database + Admin | feature/admin-database | modules/admin/, security/, common/, database/ |
| Lý Thị Dung | Giám đốc + Chuỗi | feature/director-chain | modules/director/, modules/chain/ |
| Huỳnh Cát Thanh Trúc | Kho + NV kho | feature/warehouse-warehouse_staff | modules/warehouse/, modules/warehouse_staff/ |
| Huỳnh Anh Tài | Cửa hàng | feature/store | modules/store/ |
| Đồng Ngọc Phúc | Khách hàng + Thu ngân + UI chung | feature/customer-cashier | modules/customer/, modules/cashier/, templates/layout/, static/ |
| Nguyễn Đức Hoàng | Kế toán | feature/accounting | modules/accounting/ |

## Quyền sở hữu file dùng chung

| File | Người quản lý | Quy ước |
|---|---|---|
| database/schema.sql, database/data/ | Huyền | Đổi bảng/cột phải báo Huyền |
| pom.xml | Huyền + Tài | Không tự nâng phiên bản hay xóa dependency |
| application.properties | Huyền + Tài | Giữ ${DB_USER}, ${DB_PASS}; cấu hình cá nhân qua .env |
| security/SecurityConfig.java, HomeController.java | Huyền | Dùng đúng URL prefix của phân hệ |
| common/ | Cả nhóm | Thống nhất trước khi sửa |
| templates/layout/, static/css/, static/js/ | Phúc | CSS riêng của phân hệ đặt file riêng |

## Vai trò và URL

| Vai trò | URL prefix |
|---|---|
| SUPER_ADMIN | /admin/** |
| DIRECTOR | /director/** |
| CHAIN_MANAGER | /chain/** |
| STORE_MANAGER | /store/** |
| WAREHOUSE_MANAGER | /warehouse/** |
| WAREHOUSE_STAFF | /warehouse-staff/** |
| CASHIER | /cashier/** |
| CUSTOMER | /customer/** |
| ACCOUNTANT | /accounting/** |