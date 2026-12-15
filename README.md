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

Theo dõi doanh thu, lợi nhuận, đơn hàng và tình trạng tồn kho toàn chuỗi.
Điều phối hàng hóa giữa các chi nhánh.
Thiết lập và duyệt chính sách giá bán.
Quản lý chương trình khuyến mãi trên toàn hệ thống.
Theo dõi các đề nghị nhập hàng và hoạt động vận hành chuỗi.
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
Chức năng phụ trách:

Theo dõi doanh thu chi nhánh.
Phân tích sản phẩm bán chạy và bán chậm.
Quản lý nhân viên cửa hàng.
Phân ca làm việc và chấm công.
Giám sát tồn kho tại cửa hàng.
Gửi đề xuất vận hành lên cấp trên.
Báo hỏng và gửi yêu cầu sửa chữa thiết bị.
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
```text
FOOD-CHAIN-MANAGEMENT/
│
├── src/
│   ├── main/
│   │   │
│   │   ├── java/
│   │   │   └── com/nhom6conga/foodchain/
│   │   │       │
│   │   │       ├── FoodChainApplication.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   └── WebConfig.java
│   │   │       │       # Tài phối hợp Huyền cấu hình ban đầu
│   │   │       │
│   │   │       ├── security/
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   └── CustomUserDetailsService.java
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
├── .gitignore
├── pom.xml
└── README.md
Lưu ý về cấu trúc:
```
Cây thư mục trên là cấu trúc đề xuất để nhóm thống nhất khi bắt đầu code.
Mỗi thành viên chịu trách nhiệm các file trong module được giao.
Các thư mục entity/, repository/ của từng module chỉ tạo khi thực sự cần; không tạo Entity trùng cho cùng một bảng dữ liệu.
Các thành viên phải thống nhất cách dùng Entity và Repository dùng chung trước khi triển khai.
Các tên bảng, thuộc tính và quan hệ trong Database phải căn cứ vào thiết kế dữ liệu của báo cáo, không tự ý đặt thêm tùy tiện.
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

6.1. Bảng quy ước phân hệ, vai trò và Entity dùng chung
A. Phân quyền 9 phân hệ
STT	Phân hệ	Role DB	URL Prefix	Quyền hạn chính
1	Admin	SUPER_ADMIN	/admin/**	Quản lý tài khoản, vai trò, phân quyền, cấu hình hệ thống, danh mục, sao lưu và nhật ký hoạt động.
2	Giám đốc	DIRECTOR	/director/**	Xem báo cáo tổng hợp toàn chuỗi, doanh thu, lợi nhuận, chi phí, công nợ; giám sát hoạt động và phê duyệt đề xuất quan trọng.
3	Quản lý chuỗi	CHAIN_MANAGER	/chain/**	Theo dõi hoạt động toàn chuỗi, điều phối hàng hóa, quản lý giá bán, khuyến mãi và đề nghị nhập hàng.
4	Quản lý cửa hàng	STORE_MANAGER	/store/**	Quản lý hoạt động cửa hàng, doanh thu, nhân viên, ca làm việc, tồn kho và đề xuất vận hành.
5	Quản lý kho	WAREHOUSE_MANAGER	/warehouse/**	Giám sát tồn kho, hàng sắp hết hạn, kiểm kê, phê duyệt phiếu nhập và xuất kho.
6	Nhân viên kho	WAREHOUSE_STAFF	/warehouse-staff/**	Tiếp nhận hàng, nhập kho, xuất kho, kiểm đếm và cập nhật tình trạng hàng hóa theo quyền được cấp.
7	Nhân viên thu ngân	CASHIER	/cashier/**	Bán hàng tại quầy, lập hóa đơn, thanh toán và xử lý nghiệp vụ khách hàng tại quầy.
8	Khách hàng	CUSTOMER	/customer/**	Đăng ký thành viên, tra cứu sản phẩm, xem khuyến mãi, điểm thưởng và lịch sử hóa đơn.
9	Kế toán	ACCOUNTANT	/accounting/**	Quản lý thu chi, doanh thu, chi phí, công nợ, thanh toán và báo cáo tài chính.
B. Phân công Entity và thư mục theo thành viên
Thành viên	Package Java và Templates	Entity/Bảng phụ trách chính	Entity phải dùng lại
Phan Thị Thanh Huyền	modules/admin/, templates/admin/	TaiKhoan, VaiTro, Quyen, TaiKhoanVaiTro, ChuoiCuaHang, KhuVuc, DanhMucSanPham, DonViTinh, LichSaoLuu, NhatKyHoatDong	Các Entity dùng chung của những module khác
Lý Thị Dung	modules/director/, modules/chain/, templates/director/, templates/chain/	ChuongTrinhKhuyenMai, KmSanPham, LichSuGiaBan, PhieuDieuChuyen, CtDieuChuyen, DeXuatPheDuyet	CuaHang, KhuVuc, SanPham, NhaCungCap, TonKho, HoaDon
Huỳnh Cát Thanh Trúc	modules/warehouse/, modules/warehouse_staff/, templates/warehouse/, templates/warehouse_staff/	Kho, TonKho, LoHang, BienDongTonKho, PhieuNhap, CtPhieuNhap, PhieuXuat, CtPhieuXuat, PhieuKiemKe, CtKiemKe, PhieuHangHong, CtHangHong, SanPham, NhaCungCap, NhanVien	CuaHang, DanhMucSanPham, DonViTinh, TaiKhoan
Huỳnh Anh Tài	modules/store/, templates/store/	CuaHang, CaLamViec, CaLamThucTe, DeNghiNhapHang, CtDeNghiNhap	KhuVuc, NhanVien, SanPham, Kho, TonKho, PhieuHangHong, HoaDon
Đồng Ngọc Phúc	modules/customer/, modules/cashier/, templates/customer/, templates/cashier/	KhachHang, SoDuDiem, HangThanhVien, LichSuDiem, Voucher, VoucherKhachHang, SuDungVoucher, DanhGiaSanPham, HinhAnhDanhGia, CtHoaDon, ThanhToan, PhieuTraHang, CtTraHang, PhieuHoanTien	CuaHang, TaiKhoan, SanPham, HoaDon
Nguyễn Đức Hoàng	modules/accounting/, templates/accounting/	PhieuThu, PhieuChi, DeNghiChiPhi, CongNoNcc, ThanhToanNcc, KeHoachDoanhThu	CuaHang, TaiKhoan, NhaCungCap, HoaDon
Lưu ý: Bảng Entity trên là phân công quản lý chính. Những bảng dùng chung như HoaDon, SanPham, CuaHang chỉ được có một Entity duy nhất trong toàn bộ dự án.
C. Quy tắc phân quyền bắt buộc
1. Mỗi phân hệ tương ứng với một mã vai trò riêng.
2. Không gộp DIRECTOR và CHAIN_MANAGER.
3. Không gộp WAREHOUSE_MANAGER và WAREHOUSE_STAFF.
4. Không sử dụng AREA_MANAGER vì không có trong đặc tả.
5. Người dùng chỉ được truy cập chức năng thuộc vai trò được cấp.
6. Các phân hệ quản lý dữ liệu theo phạm vi được phân công; không mặc định nhân viên cửa hàng này có thể truy cập dữ liệu cửa hàng khác.
7. Admin quản trị tài khoản, vai trò và cấu hình hệ thống; không mặc định Admin thay thế các nghiệp vụ chuyên môn của từng phân hệ.
8. Giám đốc có quyền theo dõi, giám sát và phê duyệt theo nghiệp vụ; Quản lý chuỗi chịu trách nhiệm vận hành toàn chuỗi.
D. Quy tắc cấu hình Spring Security
Các URL cần được phân quyền độc lập:
.requestMatchers("/admin/**")
    .hasRole("SUPER_ADMIN")

.requestMatchers("/director/**")
    .hasRole("DIRECTOR")

.requestMatchers("/chain/**")
    .hasRole("CHAIN_MANAGER")

.requestMatchers("/store/**")
    .hasRole("STORE_MANAGER")

.requestMatchers("/warehouse/**")
    .hasRole("WAREHOUSE_MANAGER")

.requestMatchers("/warehouse-staff/**")
    .hasRole("WAREHOUSE_STAFF")

.requestMatchers("/cashier/**")
    .hasRole("CASHIER")

.requestMatchers("/customer/**")
    .hasRole("CUSTOMER")

.requestMatchers("/accounting/**")
    .hasRole("ACCOUNTANT")


Đây là các quy tắc phân quyền theo vai trò; phạm vi cửa hàng, kho và dữ liệu thực tế vẫn phải được kiểm tra trong Service.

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
Huỳnh Cát Thanh Trúc	feature/warehouse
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
MySQL Server.
MySQL Workbench.
Git.
9.2. Cấu hình Database
Mở MySQL Workbench.
Tạo kết nối đến MySQL Server.
Mở file database/schema.sql.
Chạy file để tạo cấu trúc Database.
Mở file database/data.sql.
Chạy file để thêm dữ liệu mẫu.
9.3. Cấu hình ứng dụng
Cấu hình thông tin kết nối Database trong application.properties theo thông tin MySQL của máy chạy dự án.

Không sử dụng mật khẩu cá nhân của một thành viên để commit công khai lên GitHub.

9.4. Chạy dự án
Mở Terminal tại thư mục dự án và chạy:

mvn clean install
Sau khi build thành công:

mvn spring-boot:run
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
