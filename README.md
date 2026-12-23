HỆ THỐNG QUẢN LÝ CHUỖI CỬA HÀNG THỰC PHẨM
1. Giới thiệu dự án
Tên đề tài: Xây dựng hệ thống quản lý chuỗi cửa hàng thực phẩm tại trung tâm thành phố Đà Nẵng.
Nhóm thực hiện: Nhóm 6 con gà.
Ngôn ngữ lập trình: Java JDK 21.
Framework: Spring Boot.
IDE: Visual Studio Code.
Cơ sở dữ liệu: MySQL.
Công cụ quản lý CSDL: MySQL Workbench.
Giao diện: HTML, CSS, JavaScript, Thymeleaf.
Quản lý mã nguồn: Git và GitHub.
Kiến trúc: MVC kết hợp Service và Repository.
1.1. Mục tiêu
Xây dựng website hỗ trợ quản lý hoạt động của chuỗi cửa hàng thực phẩm, bao gồm quản lý tài khoản, nhân sự, cửa hàng, sản phẩm, kho hàng, bán hàng, khách hàng, kế toán và báo cáo.

Hệ thống hỗ trợ phân quyền theo vai trò, quản lý dữ liệu tập trung và theo dõi hoạt động giữa các cửa hàng trong chuỗi.

2. Danh sách thành viên
STT	Họ và tên	Phân hệ phụ trách
1	Phan Thị Thanh Huyền	Database toàn hệ thống + Admin
2	Lý Thị Dung	Giám đốc + Quản lý chuỗi cửa hàng
3	Huỳnh Cát Thanh Trúc	Quản lý kho + Nhân viên kho
4	Huỳnh Anh Tài	Quản lý cửa hàng
5	Đồng Ngọc Phúc	Khách hàng + Thu ngân + Giao diện dùng chung
6	Nguyễn Đức Hoàng	Kế toán
3. Phân chia công việc chi tiết
3.1. Phan Thị Thanh Huyền – Database và Admin
Công việc chính:

Thiết kế cơ sở dữ liệu toàn hệ thống.
Phân tích các thực thể, thuộc tính và mối quan hệ giữa các bảng.
Xây dựng sơ đồ ERD.
Tạo database trên MySQL Workbench.
Viết các file SQL tạo bảng, khóa chính, khóa ngoại và dữ liệu mẫu.
Kiểm tra tính toàn vẹn dữ liệu và các mối quan hệ giữa các bảng.
Xây dựng phân hệ Admin.
Chức năng phân hệ Admin:

Quản lý tài khoản người dùng: thêm, sửa, khóa/mở khóa, đặt lại mật khẩu.
Quản lý vai trò và phân quyền.
Cấu hình thông tin chuỗi và chi nhánh.
Quản lý danh mục và đơn vị tính.
Sao lưu, phục hồi dữ liệu.
Theo dõi nhật ký hoạt động hệ thống.
Thư mục phụ trách: database/, modules/admin/.

3.2. Lý Thị Dung – Giám đốc và Quản lý chuỗi cửa hàng
Phân hệ Giám đốc:

Xem báo cáo tổng hợp doanh thu theo thời gian, khu vực và cửa hàng.
Theo dõi lợi nhuận, chi phí và công nợ.
So sánh hiệu quả tài chính giữa các chi nhánh.
Giám sát hoạt động cửa hàng, kho và nhân sự.
Phê duyệt các đề xuất quan trọng theo quyền được cấp.
Phân hệ Quản lý chuỗi cửa hàng:

Theo dõi đơn hàng theo số lượng và trạng thái, không hiển thị giá trị tiền.
Theo dõi tồn kho và hạn sử dụng ở các chi nhánh; điều phối hàng hóa và cơ sở vật chất giữa các cửa hàng.
Theo dõi đề nghị nhập hàng theo sản phẩm, số lượng và trạng thái.
Giám sát nhân sự và hoạt động vận hành toàn chuỗi.
Không được xem doanh thu, lợi nhuận, chi phí, giá bán hoặc giá trị tiền tệ; các nghiệp vụ tài chính thuộc Kế toán và Giám đốc.
Thư mục phụ trách: modules/director/, modules/chain/.

3.3. Huỳnh Cát Thanh Trúc – Quản lý kho và Nhân viên kho
Phân hệ Quản lý kho:

Giám sát tồn kho.
Theo dõi hàng hóa dưới ngưỡng tồn kho tối thiểu.
Theo dõi sản phẩm sắp hết hạn theo lô.
Lập kế hoạch kiểm kê.
Phê duyệt phiếu nhập và xuất kho.
Phân hệ Nhân viên kho:

Quét mã sản phẩm.
Tiếp nhận hàng hóa.
Thực hiện nhập kho và xuất kho theo phân quyền.
Kiểm đếm hàng hóa.
Cập nhật số lượng hàng hóa và tình trạng kho.
Hỗ trợ kiểm kê hàng hóa.
Thư mục phụ trách: modules/warehouse/, modules/warehouse_staff/.

3.4. Huỳnh Anh Tài – Quản lý cửa hàng
Chức năng phụ trách vật chất và nhân sự tại cửa hàng:

Quản lý nhân viên cửa hàng, phân ca làm việc và chấm công.
Theo dõi số lượng tồn kho, hàng sắp hết và hạn sử dụng; không xem giá trị tiền tệ.
Theo dõi sản phẩm bán chạy và bán chậm theo số lượng.
Gửi đề xuất vận hành lên cấp trên.
Báo hỏng và gửi yêu cầu sửa chữa thiết bị.
Thông tin doanh thu, lợi nhuận, chi phí và giá trị tiền tệ chỉ dành cho Giám đốc và Kế toán.
Công việc phối hợp:

Hỗ trợ Huyền kiểm tra cấu trúc và mối quan hệ dữ liệu khi tích hợp.
Phối hợp kiểm tra kết nối ứng dụng với MySQL.
Không tự ý tạo bảng trùng với cấu trúc Database chung.
Thư mục phụ trách: modules/store/.

3.5. Đồng Ngọc Phúc – Khách hàng, Thu ngân và giao diện dùng chung
Phân hệ Khách hàng:

Đăng ký tài khoản/thẻ thành viên.
Tra cứu thông tin sản phẩm.
Xem chương trình khuyến mãi.
Theo dõi điểm thưởng.
Xem lịch sử hóa đơn.

Khách hàng chỉ tra cứu sản phẩm/ưu đãi và xem hóa đơn đã mua trực tiếp tại cửa hàng. Việc chọn hàng, thanh toán và ghi nhận hóa đơn do thu ngân thực hiện tại POS; không có giỏ hàng hoặc checkout trực tuyến.
Phân hệ Thu ngân:

Thực hiện nghiệp vụ bán hàng tại quầy.
Tra cứu sản phẩm và thông tin khách hàng.
Chọn phương thức thanh toán.
Ghi nhận giao dịch thanh toán.
Quản lý thông tin thành viên và điểm thưởng theo quyền được cấp.
Công việc dùng chung:

Xây dựng giao diện bố cục chung.
Tạo header, sidebar, footer và các thành phần giao diện tái sử dụng.
Thiết lập CSS và JavaScript dùng chung.
Phối hợp thống nhất giao diện giữa các phân hệ.
Thư mục phụ trách: modules/customer/, modules/cashier/, templates/layout/, static/.

3.6. Nguyễn Đức Hoàng – Kế toán
Chức năng phụ trách:

Quản lý các nghiệp vụ thu chi.
Theo dõi doanh thu và chi phí.
Quản lý công nợ.
Theo dõi các khoản thanh toán.
Thực hiện nghiệp vụ kế toán theo quyền được cấp.
Tổng hợp số liệu phục vụ báo cáo tài chính.
Phối hợp kiểm tra số liệu với phân hệ Giám đốc và Quản lý chuỗi.
Thư mục phụ trách: modules/accounting/.

4. Cấu trúc thư mục dự án
Cấu trúc dưới đây được tổ chức theo kiến trúc MVC kết hợp Service và Repository. Tên thành viên được ghi ngay cạnh thư mục để xác định người chịu trách nhiệm chính.
~~~ text
FOOD-CHAIN-MANAGEMENT/
│
├── src/
│   ├── main/
│   │   │
│   │   ├── java/
│   │   │   └── com/nhom6conga/foodchain/
│   │   │       │
│   │   │       ├── FoodchainApplication.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   └── WebConfig.java
│   │   │       │       # Tài phối hợp Huyền cấu hình ban đầu
│   │   │       │
│   │   │       ├── security/
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   └── DatabaseUserDetailsService.java
│   │   │       │       # Huyền - Admin, đăng nhập và phân quyền
│   │   │       │
│   │   │       ├── common/
│   │   │       │   ├── exception/
│   │   │       │   ├── util/
│   │   │       │   └── constant/
│   │   │       │       # Cả nhóm phối hợp, thống nhất trước khi sửa
│   │   │       │
│   │   │       └── modules/
│   │   │           │
│   │   │           ├── admin/                 # PHAN THỊ THANH HUYỀN
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── director/              # LÝ THỊ DUNG
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── chain/                 # LÝ THỊ DUNG
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── warehouse/             # HUỲNH CÁT THANH TRÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── warehouse_staff/       # HUỲNH CÁT THANH TRÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── store/                 # HUỲNH ANH TÀI
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── customer/              # ĐỒNG NGỌC PHÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── cashier/               # ĐỒNG NGỌC PHÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           └── accounting/            # NGUYỄN ĐỨC HOÀNG
│   │   │               ├── controller/
│   │   │               ├── service/
│   │   │               ├── repository/
│   │   │               └── entity/
│   │   │
│   │   └── resources/
│   │       │
│   │       ├── templates/
│   │       │   ├── layout/                    # ĐỒNG NGỌC PHÚC
│   │       │   │   ├── base.html
│   │       │   │   ├── header.html
│   │       │   │   ├── sidebar.html
│   │       │   │   └── footer.html
│   │       │   │
│   │       │   ├── admin/                     # PHAN THỊ THANH HUYỀN
│   │       │   ├── director/                  # LÝ THỊ DUNG
│   │       │   ├── chain/                     # LÝ THỊ DUNG
│   │       │   ├── warehouse/                 # HUỲNH CÁT THANH TRÚC
│   │       │   ├── warehouse_staff/           # HUỲNH CÁT THANH TRÚC
│   │       │   ├── store/                     # HUỲNH ANH TÀI
│   │       │   ├── customer/                  # ĐỒNG NGỌC PHÚC
│   │       │   ├── cashier/                   # ĐỒNG NGỌC PHÚC
│   │       │   └── accounting/                # NGUYỄN ĐỨC HOÀNG
│   │       │
│   │       ├── static/
│   │       │   ├── css/                       # ĐỒNG NGỌC PHÚC
│   │       │   ├── js/                        # ĐỒNG NGỌC PHÚC
│   │       │   └── images/                    # ĐỒNG NGỌC PHÚC
│   │       │
│   │       └── application.properties         # Huyền + Tài phối hợp
│   │
│   └── test/
│       └── java/com/nhom6conga/foodchain/
│           ├── admin/                         # PHAN THỊ THANH HUYỀN
│           ├── director/                      # LÝ THỊ DUNG
│           ├── chain/                         # LÝ THỊ DUNG
│           ├── warehouse/                     # HUỲNH CÁT THANH TRÚC
│           ├── warehouse_staff/               # HUỲNH CÁT THANH TRÚC
│           ├── store/                         # HUỲNH ANH TÀI
│           ├── customer/                      # ĐỒNG NGỌC PHÚC
│           ├── cashier/                       # ĐỒNG NGỌC PHÚC
│           └── accounting/                    # NGUYỄN ĐỨC HOÀNG
│
├── database/                                  # PHAN THỊ THANH HUYỀN
│   ├── ERD/
│   │   └── database_erd.png
│   ├── schema.sql
│   ├── data.sql
│   └── README_DATABASE.md
│
├── docs/
│   ├── phan_cong_cong_viec.md
│   └── huong_dan_cai_dat.md
│
├── .env.example
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
Lưu ý về cấu trúc:
~~~
Cây thư mục trên là cấu trúc đề xuất để nhóm thống nhất khi bắt đầu code.
Mỗi thành viên chịu trách nhiệm các file trong module được giao.
Các thư mục entity/, repository/ của từng module chỉ tạo khi thực sự cần; không tạo Entity trùng cho cùng một bảng dữ liệu.
Các thành viên phải thống nhất cách dùng Entity và Repository dùng chung trước khi triển khai.
Các tên bảng, thuộc tính và quan hệ trong Database phải căn cứ vào thiết kế dữ liệu của báo cáo, không tự ý đặt thêm tùy tiện.

4.1. Bảng phân quyền 9 vai trò chuẩn

| STT | Module | Mã vai trò | URL prefix | Phạm vi hoạt động |
|---|---|---|---|---|
| 1 | Admin | `SUPER_ADMIN` | `/admin/**` | Toàn hệ thống (`TOAN_HE_THONG`) |
| 2 | Giám đốc | `DIRECTOR` | `/director/**` | Toàn hệ thống (`TOAN_HE_THONG`) |
| 3 | Quản lý chuỗi | `CHAIN_MANAGER` | `/chain/**` | Toàn chuỗi (`TOAN_CHUOI`) |
| 4 | Quản lý cửa hàng | `STORE_MANAGER` | `/store/**` | Cửa hàng được giao (`CUA_HANG`) |
| 5 | Quản lý kho | `WAREHOUSE_MANAGER` | `/warehouse/**` | Kho được giao (`KHO`) |
| 6 | Nhân viên kho | `WAREHOUSE_STAFF` | `/warehouse-staff/**` | Kho được phân công (`KHO`) |
| 7 | Nhân viên thu ngân | `CASHIER` | `/cashier/**` | Cửa hàng làm việc (`CUA_HANG`) |
| 8 | Khách hàng | `CUSTOMER` | `/customer/**` | Toàn hệ thống (`TOAN_HE_THONG`) |
| 9 | Kế toán | `ACCOUNTANT` | `/accounting/**` | Toàn hệ thống (`TOAN_HE_THONG`) |

5. Quy định làm việc với Database
Người chịu trách nhiệm chính: Phan Thị Thanh Huyền.

Huyền quản lý cấu trúc Database chung, nhưng mỗi thành viên phải cung cấp yêu cầu dữ liệu thuộc phân hệ mình.

Quy trình thực hiện:

Thành viên phân tích chức năng và xác định dữ liệu cần sử dụng.
Thành viên gửi danh sách thực thể, trường dữ liệu và nghiệp vụ liên quan cho Huyền.
Huyền tổng hợp, đối chiếu và thiết kế ERD toàn hệ thống.
Huyền tạo database, bảng, khóa chính, khóa ngoại và các ràng buộc.
Huyền viết schema.sql và data.sql.
Các thành viên kết nối và kiểm tra module với Database chung.
Nếu cần thay đổi bảng hoặc thuộc tính, phải trao đổi với Huyền trước khi sửa.
Quy tắc quan trọng:

Chỉ sử dụng một Database chung cho toàn hệ thống.
Không tự tạo một Database riêng cho từng phân hệ.
Không tạo bảng trùng lặp.
Không tự ý đổi tên bảng, cột hoặc khóa ngoại đã thống nhất.
Không lưu mật khẩu dưới dạng văn bản thuần.
Mọi thay đổi cấu trúc Database phải được cập nhật vào file SQL chung.
6. Quy định phối hợp giữa các thành viên
Công việc	Người phụ trách	Người phối hợp
Thiết kế ERD toàn hệ thống	Huyền	Cả nhóm cung cấp yêu cầu dữ liệu
Tạo Database và file SQL	Huyền	Các thành viên kiểm tra dữ liệu module
Phân hệ Admin	Huyền	Dung phối hợp rà soát vai trò
Cấu hình kết nối MySQL	Huyền	Tài hỗ trợ
Cấu hình Spring Boot ban đầu	Tài	Huyền phối hợp
Đăng nhập và phân quyền	Huyền	Các thành viên kiểm tra quyền module
Giao diện dùng chung	Phúc	Cả nhóm thống nhất
Kiểm thử chức năng	Từng thành viên	Các thành viên liên quan
Tích hợp toàn hệ thống	Cả nhóm	Tài hỗ trợ kỹ thuật, Huyền quản lý Database

6.1. Bảng quy ước phân hệ, Entity dùng chung và tệp chia sẻ

| Thành viên | Nhánh Git | Package Java & Templates | URL Prefix | Role DB (`ROLE_*`) | Entity/Bảng tự quản lý | Entity PHẢI dùng lại (không tạo mới) | Lưu ý phối hợp |
|---|---|---|---|---|---|---|---|
| Phan Thị Thanh Huyền *(Database + Admin)* | `feature/admin-database` | `modules/admin/`, `modules/store/` *(phần cửa hàng gốc)*, `templates/admin/` | `/admin/**` | `SUPER_ADMIN` | `TaiKhoan`, `VaiTro`, `Quyen`, `TaiKhoanVaiTro`, `ChuoiCuaHang`, `KhuVuc`, `DanhMucSanPham`, `DonViTinh`, `LichSaoLuu`, `NhatKyHoatDong`, `CuaHang` *(ở `modules/store/`)* | — | Phụ trách DB chung (`database/`), `SecurityConfig` và điều phối Entity dùng chung. |
| Lý Thị Dung *(Giám đốc + Chuỗi)* | `feature/director-chain` | `modules/director/`, `modules/chain/`, `templates/director/`, `templates/chain/` | `/director/**`, `/chain/**` | `CHAIN_MANAGER`, `AREA_MANAGER` | `ChuongTrinhKhuyenMai`, `KmSanPham`, `LichSuGiaBan`, `PhieuDieuChuyen`, `CtDieuChuyen`, `DeXuatPheDuyet` *(chốt với Tài)*, `HoaDon` *(chốt 1 bản với Phúc)* | `CuaHang` (`modules/store`), `KhuVuc` (`modules/admin`), `SanPham`, `NhaCungCap`, `TonKho` (`modules/warehouse`) | Không tạo lại `CuaHang`, `KhuVuc` trong `modules/director/entity/`; kéo `develop` mới nhất trước khi mở PR. |
| Huỳnh Cát Thanh Trúc *(Quản lý kho + NV kho)* | `feature/warehouse-warehouse_staff` *(hoặc `feature/warehouse`)* | `modules/warehouse/`, `modules/warehouse_staff/`, `templates/warehouse/`, `templates/warehouse_staff/` | `/warehouse/**`, `/warehouse-staff/**` | `WAREHOUSE_STAFF` | `Kho`, `TonKho`, `LoHang`, `BienDongTonKho`, `PhieuNhap`, `CtPhieuNhap`, `PhieuXuat`, `CtPhieuXuat`, `PhieuKiemKe`, `CtKiemKe`, `PhieuHangHong`, `CtHangHong`, `SanPham`, `NhaCungCap`, `NhanVien` | `CuaHang` (`modules/store`), `DanhMucSanPham`, `DonViTinh`, `TaiKhoan` (`modules/admin`) | Các module khác dùng lại `SanPham`, `NhanVien`, `Kho`, `TonKho`, `NhaCungCap`, `PhieuHangHong` từ `modules/warehouse/entity/`. |
| Huỳnh Anh Tài *(Quản lý cửa hàng)* | `feature/store` | `modules/store/`, `templates/store/` | `/store/**` *(hoặc `/cua-hang/**`)* | `STORE_MANAGER` | `CaLamViec`, `CaLamThucTe`, `DeNghiNhapHang`, `CtDeNghiNhap` *(thống nhất với Dung/Trúc)* | `CuaHang` (`modules/store`), `KhuVuc` (`modules/admin`), `NhanVien`, `SanPham`, `Kho`, `TonKho`, `PhieuHangHong` (`modules/warehouse`), `HoaDon` | Dùng trực tiếp `CuaHang`, `CuaHangRepository`, `CuaHangService` có sẵn trong `modules/store/`; không tạo package `store` trùng ở ngoài `modules/`. |
| Đồng Ngọc Phúc *(Khách hàng + Thu ngân + UI chung)* | `feature/customer-cashier` | `modules/customer/`, `modules/cashier/`, `templates/customer/`, `templates/cashier/`, `templates/layout/`, `static/` | `/customer/**`, `/cashier/**` | `CUSTOMER`, `CASHIER` | `KhachHang`, `SoDuDiem`, `HangThanhVien`, `LichSuDiem`, `Voucher`, `VoucherKhachHang`, `SuDungVoucher`, `DanhGiaSanPham`, `HinhAnhDanhGia`, `CtHoaDon`, `ThanhToan`, `PhieuTraHang`, `CtTraHang`, `PhieuHoanTien`, `HoaDon` *(chốt 1 bản với Dung)* | `CuaHang` (`modules/store`), `TaiKhoan` (`modules/admin`), `SanPham` (`modules/warehouse`) | Thống nhất dùng chung 1 bộ Thymeleaf layout (`header`, `sidebar`, `footer`) và CSS/JS chung với các module khác. |
| Nguyễn Đức Hoàng *(Kế toán)* | `feature/accounting` | `modules/accounting/`, `templates/accounting/` | `/accounting/**` | `ACCOUNTANT` | `PhieuThu`, `PhieuChi`, `DeNghiChiPhi`, `CongNoNcc`, `ThanhToanNcc`, `KeHoachDoanhThu` *(chốt với Dung)* | `CuaHang` (`modules/store`), `TaiKhoan` (`modules/admin`), `NhaCungCap` (`modules/warehouse`), `HoaDon` | Không tạo lại `CuaHang`, `NhaCungCap`, `HoaDon`, `TaiKhoan`; đối chiếu tên bảng/cột trong `database/schema.sql`. |

Quy ước chống trùng Entity (JPA/Hibernate):
- Trong Spring Boot + Hibernate, mỗi bảng trong MySQL chỉ được có đúng 1 class `@Entity` duy nhất trong toàn bộ project (dù nằm khác package).
- Khi cần dữ liệu từ bảng do module khác quản lý, import trực tiếp Entity và Repository của module gốc đó (ví dụ `com.nhom6conga.foodchain.modules.store.entity.CuaHang`) hoặc dùng DTO + query trên repository riêng, tuyệt đối không tạo class `@Entity` trùng tên bảng.

Quy ước tệp dùng chung:

| Tệp / Thư mục | Người quản lý chính | Quy ước sử dụng |
|---|---|---|
| `database/schema.sql`, `database/data/**` | Huyền | Mọi thay đổi bảng/cột/khóa ngoại phải báo Huyền cập nhật vào file SQL chung; không tự tạo bảng riêng. |
| `pom.xml` | Huyền + Tài | Không tự nâng/hạ phiên bản hoặc xóa dependency có sẵn; cần thêm thư viện mới phải thống nhất với nhóm. |
| `src/main/resources/application.properties` | Huyền + Tài | Giữ nguyên biến `${DB_USER}` và `${DB_PASS}`; không commit mật khẩu cá nhân hay đổi sang tên biến khác (`DB_USERNAME`). Máy cá nhân cấu hình qua `.env`. |
| `security/SecurityConfig.java`, `HomeController.java` | Huyền | Các thành viên dùng đúng URL prefix của phân hệ mình; Huyền cập nhật phân quyền và điều hướng sau khi các module tích hợp vào `develop`. |
| `common/` (`constant/`, `exception/`, `util/`) | Cả nhóm | Thống nhất trước khi sửa; dùng chung hằng vai trò, hằng trạng thái và tiện ích lấy thông tin tài khoản/cửa hàng đang đăng nhập. |
| `templates/layout/`, `static/css/`, `static/js/` | Phúc *(cả nhóm thống nhất)* | Dùng chung bộ fragment Thymeleaf (`header`, `sidebar`, `footer`) và CSS/JS chung; CSS riêng của từng phân hệ đặt file riêng (ví dụ `director.css`, `warehouse.css`). |
| Quy trình nhánh `feature/*` -> `develop` -> `main` | Cả nhóm | Luôn `git pull origin develop` về nhánh cá nhân và chạy kiểm thử ổn định trước khi tạo/cập nhật PR. Không push trực tiếp vào `main`.

7. Quy tắc code chung
7.1. Quy tắc kiến trúc
Mỗi module tổ chức theo cấu trúc:

controller/: Tiếp nhận yêu cầu từ giao diện và trả kết quả.
service/: Xử lý nghiệp vụ.
repository/: Truy vấn và thao tác dữ liệu.
entity/: Ánh xạ các bảng dữ liệu cần sử dụng.
Luồng xử lý:

View → Controller → Service → Repository → Database

7.2. Quy tắc đặt tên
Tên class: PascalCase, ví dụ ProductController.
Tên method và biến: camelCase, ví dụ getProductList().
Tên package: chữ thường, ví dụ controller, service.
Tên file HTML: chữ thường, có thể dùng dấu gạch ngang.
Tên bảng và cột Database: tuân theo quy ước đã thống nhất trong file SQL.
7.3. Quy tắc phối hợp
Không chỉnh sửa file thuộc module của thành viên khác khi chưa trao đổi.
Không tự ý thay đổi cấu trúc thư mục chung.
Không commit file .env, mật khẩu hoặc thông tin kết nối nhạy cảm.
Không đưa logic nghiệp vụ vào Controller.
Không truy vấn Database trực tiếp trong giao diện.
Phải kiểm tra chức năng trước khi tạo Pull Request.
Khi gặp lỗi liên quan đến Database, gửi thông báo và nội dung lỗi cho Huyền để phối hợp xử lý.
8. Quy trình làm việc với Git và GitHub
8.1. Các nhánh chính
main: Phiên bản ổn định để hoàn thiện và bàn giao.
develop: Nhánh tích hợp chức năng của các thành viên.
8.2. Nhánh riêng của từng thành viên
Thành viên	Nhánh Git
Phan Thị Thanh Huyền	feature/admin-database
Lý Thị Dung	feature/director-chain
Huỳnh Cát Thanh Trúc	feature/warehouse-warehouse_staff
Huỳnh Anh Tài	feature/store
Đồng Ngọc Phúc	feature/customer-cashier
Nguyễn Đức Hoàng	feature/accounting
8.3. Quy trình làm việc
Bước 1: Clone dự án

git clone <LINK_GITHUB>
cd FOOD-CHAIN-MANAGEMENT
Bước 2: Chuyển sang nhánh develop

git checkout develop
git pull origin develop
Bước 3: Tạo nhánh cá nhân

Ví dụ Huyền:

git checkout -b feature/admin-database
Bước 4: Thực hiện công việc và commit

git add .
git commit -m "feat: implement admin and database"
Bước 5: Push nhánh lên GitHub

git push -u origin feature/admin-database
Bước 6: Tạo Pull Request

Tạo Pull Request từ nhánh cá nhân vào develop.
Các thành viên kiểm tra thay đổi trước khi hợp nhất.
Không tự ý push trực tiếp vào main.
Sau khi kiểm thử và tích hợp ổn định, nhóm mới đưa phiên bản lên main.
9. Hướng dẫn cài đặt và chạy dự án
9.1. Công cụ cần cài đặt
Java JDK 21.
Visual Studio Code.
Extension Pack for Java.
Spring Boot Extension Pack.
MySQL Server 8.0.
MySQL Workbench.
Git.
9.2. Cấu hình Database
Mở MySQL Workbench.
Tạo kết nối đến MySQL Server.
Mở file database/schema.sql.
Chạy file để tạo cấu trúc Database.
Mở file database/data.sql.
Chạy file để thêm dữ liệu mẫu.
Lưu ý: nếu đã có database foodchain cũ, xóa trước khi chạy lại (DROP DATABASE foodchain;), vì dữ liệu mẫu dùng khóa cố định và sẽ báo lỗi trùng khóa khi nạp lần hai.

9.3. Cấu hình ứng dụng
Tạo file .env ở thư mục gốc của dự án (cùng cấp pom.xml), dựa theo file .env.example, rồi điền thông tin MySQL của máy chạy dự án:
DB_USER=root
DB_PASS=<mật khẩu MySQL của bạn>
Không sửa application.properties để điền mật khẩu. File application.properties đọc DB_USER và DB_PASS từ .env.

Mặc định `VIETQR_MODE=DEMO`: ứng dụng tạo QR mô phỏng tại máy, chứa mã hóa đơn và số tiền; QR này không dùng để chuyển khoản và không gọi dịch vụ tạo QR bên ngoài. Thu ngân bấm **Mô phỏng thanh toán thành công** để lưu kết quả vào database và cập nhật hóa đơn.

Khi hóa đơn QR còn chờ, thu ngân có thể thêm món vào chính hóa đơn đó: QR cũ được đánh dấu thất bại và hệ thống tạo QR mới theo tổng tiền đã cập nhật. Nếu QR thất bại và khách trả tiền mặt, thu ngân nhập số tiền nhận; hệ thống lưu lần QR thất bại, ghi thanh toán tiền mặt và giữ nguyên hóa đơn/tồn kho đã trừ. Nếu hóa đơn đã thanh toán xong, món mua thêm được tạo thành hóa đơn mới.

Tại quầy, khuyến mãi còn hiệu lực được tự tính cho sản phẩm thuộc chương trình; nếu một sản phẩm có nhiều ưu đãi, áp dụng mức giảm tốt nhất. Sau khi chọn khách hàng, thu ngân có thể chọn một voucher chưa dùng của khách. Voucher được tính sau khuyến mãi và điều kiện đơn tối thiểu được kiểm tra trên số tiền còn lại. Màn hình hiển thị tạm tính, từng khoản giảm và tổng phải trả trước khi tạo hóa đơn; khi thêm món vào hóa đơn QR đang chờ, hệ thống tính lại ưu đãi và tạo QR mới.

Chỉ khi cần nhận tiền thật mới đặt `VIETQR_MODE=BANK_TRANSFER` và điền `VIETQR_BANK_ID`, `VIETQR_ACCOUNT_NUMBER`, `VIETQR_ACCOUNT_NAME` theo tài khoản nhận tiền của cửa hàng. Khách chuyển khoản bằng ứng dụng ngân hàng; thu ngân tự kiểm tra và xác nhận. Không có webhook hoặc xác minh tự động. Không commit thông tin tài khoản ngân hàng lên GitHub.

Không sử dụng mật khẩu cá nhân của một thành viên để commit công khai lên GitHub.

9.4. Chạy dự án
Mở Terminal tại thư mục dự án và chạy:

mvn clean install
Hoặc dùng Maven Wrapper có sẵn trong dự án (Windows):

.\mvnw.cmd clean install
Sau khi build thành công:

mvn spring-boot:run
Hoặc:

.\mvnw.cmd spring-boot:run
Mở trình duyệt và truy cập:

http://localhost:8080
10. Nguyên tắc hoàn thành dự án
Mỗi thành viên hoàn thành chức năng thuộc phân hệ được giao.
Mỗi module phải có Controller, Service, Repository phù hợp với nghiệp vụ.
Các chức năng phải sử dụng Database chung.
Các chức năng cần kiểm tra dữ liệu đầu vào và quyền truy cập.
Mỗi thành viên tự kiểm thử module của mình.
Các module phải được tích hợp và kiểm thử cùng nhau trước khi hoàn thiện.
README và tài liệu hướng dẫn phải được cập nhật khi có thay đổi lớn.
Lưu ý cuối: README này là tài liệu phân công và hướng dẫn triển khai. Danh sách chức năng được tóm tắt theo các nhóm người dùng trong báo cáo; khi code chi tiết, từng thành viên cần đối chiếu các module và mô tả chức năng tương ứng tại Mục 4, đồng thời đối chiếu thiết kế dữ liệu tại Mục 6 để không bỏ sót hoặc tự thêm nghiệp vụ ngoài phạm vi đề tài.
