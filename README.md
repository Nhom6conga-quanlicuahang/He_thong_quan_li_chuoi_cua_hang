HỆ THỐNG QUẢN LÝ CHUỖI CỬA HÀNG THỰC PHẨM
Đề tài: Xây dựng hệ thống quản lý chuỗi cửa hàng thực phẩm tại trung tâm thành phố Đà Nẵng
Nhóm thực hiện: Nhóm 6 con gà

1. Giới thiệu dự án
1.1. Thông tin công nghệ
Thành phần	Công nghệ
Ngôn ngữ lập trình	Java JDK 21
Framework	Spring Boot
IDE	Visual Studio Code
Cơ sở dữ liệu	MySQL
Công cụ quản lý CSDL	MySQL Workbench
Giao diện	HTML, CSS, JavaScript, Thymeleaf
Quản lý mã nguồn	Git và GitHub
Kiến trúc	MVC kết hợp Service và Repository


1.2. Mục tiêu
Xây dựng website hỗ trợ quản lý hoạt động của chuỗi cửa hàng thực phẩm, bao gồm:
- Quản lý tài khoản và nhân sự.
- Quản lý cửa hàng và sản phẩm.
- Quản lý kho hàng.
- Quản lý bán hàng và khách hàng.
- Quản lý kế toán.
- Thống kê và báo cáo.
Hệ thống hỗ trợ phân quyền theo vai trò, quản lý dữ liệu tập trung và theo dõi hoạt động giữa các cửa hàng trong chuỗi.
2. Danh sách thành viên
STT	Họ và tên	Phân hệ phụ trách
1	Phan Thị Thanh Huyền	Database toàn hệ thống và Admin
2	Lý Thị Dung	Giám đốc và Quản lý chuỗi cửa hàng
3	Huỳnh Cát Thanh Trúc	Quản lý kho và Nhân viên kho
4	Huỳnh Anh Tài	Quản lý cửa hàng
5	Đồng Ngọc Phúc	Khách hàng, Thu ngân và Giao diện dùng chung
6	Nguyễn Đức Hoàng	Kế toán


3. Phân chia công việc chi tiết
3.1. Phan Thị Thanh Huyền – Database và Admin
Công việc chính
- Thiết kế cơ sở dữ liệu toàn hệ thống.
- Phân tích các thực thể, thuộc tính và mối quan hệ giữa các bảng.
- Xây dựng sơ đồ ERD.
- Tạo database trên MySQL Workbench.
- Viết các file SQL tạo bảng, khóa chính, khóa ngoại và dữ liệu mẫu.
- Kiểm tra tính toàn vẹn dữ liệu và các mối quan hệ giữa các bảng.
- Xây dựng phân hệ Admin.
Chức năng phân hệ Admin
- Quản lý tài khoản người dùng: thêm, sửa, khóa/mở khóa, đặt lại mật khẩu.
- Quản lý vai trò và phân quyền.
- Cấu hình thông tin chuỗi và chi nhánh.
- Quản lý danh mục và đơn vị tính.
- Sao lưu, phục hồi dữ liệu.
- Theo dõi nhật ký hoạt động hệ thống.
Thư mục phụ trách: database/, modules/admin/.
3.2. Lý Thị Dung – Giám đốc và Quản lý chuỗi cửa hàng
Phân hệ Giám đốc
- Xem báo cáo tổng hợp doanh thu theo thời gian, khu vực và cửa hàng.
- Theo dõi lợi nhuận, chi phí và công nợ.
- So sánh hiệu quả tài chính giữa các chi nhánh.
- Giám sát hoạt động cửa hàng, kho và nhân sự.
- Phê duyệt các đề xuất quan trọng theo quyền được cấp.
Phân hệ Quản lý chuỗi cửa hàng
- Theo dõi doanh thu, lợi nhuận, đơn hàng và tình trạng tồn kho toàn chuỗi.
- Điều phối hàng hóa giữa các chi nhánh.
- Thiết lập và duyệt chính sách giá bán.
- Quản lý chương trình khuyến mãi trên toàn hệ thống.
- Theo dõi các đề nghị nhập hàng và hoạt động vận hành chuỗi.
Thư mục phụ trách: modules/director/, modules/chain/.
3.3. Huỳnh Cát Thanh Trúc – Quản lý kho và Nhân viên kho
Phân hệ Quản lý kho
- Giám sát tồn kho.
- Theo dõi hàng hóa dưới ngưỡng tồn kho tối thiểu.
- Theo dõi sản phẩm sắp hết hạn theo lô.
- Lập kế hoạch kiểm kê.
- Phê duyệt phiếu nhập và xuất kho.
Phân hệ Nhân viên kho
- Quét mã sản phẩm.
- Tiếp nhận hàng hóa.
- Thực hiện nhập kho và xuất kho theo phân quyền.
- Kiểm đếm hàng hóa.
- Cập nhật số lượng hàng hóa và tình trạng kho.
- Hỗ trợ kiểm kê hàng hóa.
Thư mục phụ trách: modules/warehouse/, modules/warehouse_staff/.
3.4. Huỳnh Anh Tài – Quản lý cửa hàng
Chức năng phụ trách
- Theo dõi doanh thu chi nhánh.
- Phân tích sản phẩm bán chạy và bán chậm.
- Quản lý nhân viên cửa hàng.
- Phân ca làm việc và chấm công.
- Giám sát tồn kho tại cửa hàng.
- Gửi đề xuất vận hành lên cấp trên.
- Báo hỏng và gửi yêu cầu sửa chữa thiết bị.
Công việc phối hợp
- Hỗ trợ Huyền kiểm tra cấu trúc và mối quan hệ dữ liệu khi tích hợp.
- Phối hợp kiểm tra kết nối ứng dụng với MySQL.
- Không tự ý tạo bảng trùng với cấu trúc Database chung.
Thư mục phụ trách: modules/store/.
3.5. Đồng Ngọc Phúc – Khách hàng, Thu ngân và Giao diện dùng chung
Phân hệ Khách hàng
- Đăng ký tài khoản/thẻ thành viên.
- Tra cứu thông tin sản phẩm.
- Xem chương trình khuyến mãi.
- Theo dõi điểm thưởng.
- Xem lịch sử hóa đơn.
Phân hệ Thu ngân
- Thực hiện nghiệp vụ bán hàng tại quầy.
- Tra cứu sản phẩm và thông tin khách hàng.
- Chọn phương thức thanh toán.
- Ghi nhận giao dịch thanh toán.
- Quản lý thông tin thành viên và điểm thưởng theo quyền được cấp.
Công việc dùng chung
- Xây dựng giao diện bố cục chung.
- Tạo header, sidebar, footer và các thành phần giao diện tái sử dụng.
- Thiết lập CSS và JavaScript dùng chung.
- Phối hợp thống nhất giao diện giữa các phân hệ.
Thư mục phụ trách: modules/customer/, modules/cashier/, templates/layout/, static/.
3.6. Nguyễn Đức Hoàng – Kế toán
Chức năng phụ trách
- Quản lý các nghiệp vụ thu chi.
- Theo dõi doanh thu và chi phí.
- Quản lý công nợ.
- Theo dõi các khoản thanh toán.
- Thực hiện nghiệp vụ kế toán theo quyền được cấp.
- Tổng hợp số liệu phục vụ báo cáo tài chính.
- Phối hợp kiểm tra số liệu với phân hệ Giám đốc và Quản lý chuỗi.
Thư mục phụ trách: modules/accounting/.
4. Cấu trúc thư mục dự án
Dự án được tổ chức theo kiến trúc MVC kết hợp Service và Repository. Tên thành viên được ghi bên cạnh thư mục để xác định người chịu trách nhiệm chính.
FOOD-CHAIN-MANAGEMENT/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/nhom6conga/foodchain/
│   │   │       ├── FoodChainApplication.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   └── WebConfig.java
│   │   │       │   # Tài phối hợp Huyền cấu hình ban đầu
│   │   │       │
│   │   │       ├── security/
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   └── CustomUserDetailsService.java
│   │   │       │   # Huyền - Admin, đăng nhập và phân quyền
│   │   │       │
│   │   │       ├── common/
│   │   │       │   ├── exception/
│   │   │       │   ├── util/
│   │   │       │   └── constant/
│   │   │       │   # Cả nhóm phối hợp, thống nhất trước khi sửa
│   │   │       │
│   │   │       └── modules/
│   │   │           ├── admin/             # PHAN THỊ THANH HUYỀN
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── director/          # LÝ THỊ DUNG
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── chain/             # LÝ THỊ DUNG
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── warehouse/         # HUỲNH CÁT THANH TRÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── warehouse_staff/   # HUỲNH CÁT THANH TRÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── store/             # HUỲNH ANH TÀI
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── customer/          # ĐỒNG NGỌC PHÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           ├── cashier/           # ĐỒNG NGỌC PHÚC
│   │   │           │   ├── controller/
│   │   │           │   ├── service/
│   │   │           │   ├── repository/
│   │   │           │   └── entity/
│   │   │           │
│   │   │           └── accounting/        # NGUYỄN ĐỨC HOÀNG
│   │   │               ├── controller/
│   │   │               ├── service/
│   │   │               ├── repository/
│   │   │               └── entity/
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── layout/                # ĐỒNG NGỌC PHÚC
│   │       │   │   ├── base.html
│   │       │   │   ├── header.html
│   │       │   │   ├── sidebar.html
│   │       │   │   └── footer.html
│   │       │   │
│   │       │   ├── admin/                 # PHAN THỊ THANH HUYỀN
│   │       │   ├── director/              # LÝ THỊ DUNG
│   │       │   ├── chain/                 # LÝ THỊ DUNG
│   │       │   ├── warehouse/             # HUỲNH CÁT THANH TRÚC
│   │       │   ├── warehouse_staff/       # HUỲNH CÁT THANH TRÚC
│   │       │   ├── store/                 # HUỲNH ANH TÀI
│   │       │   ├── customer/              # ĐỒNG NGỌC PHÚC
│   │       │   ├── cashier/               # ĐỒNG NGỌC PHÚC
│   │       │   └── accounting/            # NGUYỄN ĐỨC HOÀNG
│   │       │
│   │       ├── static/
│   │       │   ├── css/                   # ĐỒNG NGỌC PHÚC
│   │       │   ├── js/                    # ĐỒNG NGỌC PHÚC
│   │       │   └── images/                # ĐỒNG NGỌC PHÚC
│   │       │
│   │       └── application.properties     # Huyền + Tài phối hợp
│   │
│   └── test/
│       └── java/com/nhom6conga/foodchain/
│           ├── admin/                     # PHAN THỊ THANH HUYỀN
│           ├── director/                  # LÝ THỊ DUNG
│           ├── chain/                     # LÝ THỊ DUNG
│           ├── warehouse/                 # HUỲNH CÁT THANH TRÚC
│           ├── warehouse_staff/           # HUỲNH CÁT THANH TRÚC
│           ├── store/                     # HUỲNH ANH TÀI
│           ├── customer/                  # ĐỒNG NGỌC PHÚC
│           ├── cashier/                   # ĐỒNG NGỌC PHÚC
│           └── accounting/                # NGUYỄN ĐỨC HOÀNG
│
├── database/                              # PHAN THỊ THANH HUYỀN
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
Lưu ý về cấu trúc
- Cây thư mục trên là cấu trúc đề xuất để nhóm thống nhất khi bắt đầu code.
- Mỗi thành viên chịu trách nhiệm các file trong module được giao.
- Các thư mục entity/, repository/ của từng module chỉ tạo khi thực sự cần.
- Không tạo Entity trùng cho cùng một bảng dữ liệu.
- Các thành viên phải thống nhất cách dùng Entity và Repository dùng chung trước khi triển khai.
- Tên bảng, thuộc tính và quan hệ trong Database phải căn cứ vào thiết kế dữ liệu của báo cáo, không tự ý đặt thêm tùy tiện.
5. Quy định làm việc với Database
Người chịu trách nhiệm chính: Phan Thị Thanh Huyền.

Huyền quản lý cấu trúc Database chung, nhưng mỗi thành viên phải cung cấp yêu cầu dữ liệu thuộc phân hệ mình.
5.1. Quy trình thực hiện
1. Thành viên phân tích chức năng và xác định dữ liệu cần sử dụng.
2. Thành viên gửi danh sách thực thể, trường dữ liệu và nghiệp vụ liên quan cho Huyền.
3. Huyền tổng hợp, đối chiếu và thiết kế ERD toàn hệ thống.
4. Huyền tạo database, bảng, khóa chính, khóa ngoại và các ràng buộc.
5. Huyền viết schema.sql và data.sql.
6. Các thành viên kết nối và kiểm tra module với Database chung.
7. Nếu cần thay đổi bảng hoặc thuộc tính, phải trao đổi với Huyền trước khi sửa.
5.2. Quy tắc quan trọng
- Chỉ sử dụng một Database chung cho toàn hệ thống.
- Không tự tạo một Database riêng cho từng phân hệ.
- Không tạo bảng trùng lặp.
- Không tự ý đổi tên bảng, cột hoặc khóa ngoại đã thống nhất.
- Không lưu mật khẩu dưới dạng văn bản thuần.
- Mọi thay đổi cấu trúc Database phải được cập nhật vào file SQL chung.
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


7. Quy tắc code chung
7.1. Quy tắc kiến trúc
Mỗi module được tổ chức theo cấu trúc:
Thư mục	Trách nhiệm
controller/	Tiếp nhận yêu cầu từ giao diện và trả kết quả
service/	Xử lý nghiệp vụ
repository/	Truy vấn và thao tác dữ liệu
entity/	Ánh xạ các bảng dữ liệu cần sử dụng


Luồng xử lý:
View → Controller → Service → Repository → Database
7.2. Quy tắc đặt tên
- Tên class: PascalCase, ví dụ ProductController.
- Tên method và biến: camelCase, ví dụ getProductList().
- Tên package: chữ thường, ví dụ controller, service.
- Tên file HTML: chữ thường, có thể dùng dấu gạch ngang.
- Tên bảng và cột Database: tuân theo quy ước đã thống nhất trong file SQL.
7.3. Quy tắc phối hợp
- Không chỉnh sửa file thuộc module của thành viên khác khi chưa trao đổi.
- Không tự ý thay đổi cấu trúc thư mục chung.
- Không commit file .env, mật khẩu hoặc thông tin kết nối nhạy cảm.
- Không đưa logic nghiệp vụ vào Controller.
- Không truy vấn Database trực tiếp trong giao diện.
- Phải kiểm tra chức năng trước khi tạo Pull Request.
- Khi gặp lỗi liên quan đến Database, gửi thông báo và nội dung lỗi cho Huyền để phối hợp xử lý.
8. Quy trình làm việc với Git và GitHub
8.1. Các nhánh chính
Nhánh	Mục đích
main	Phiên bản ổn định để hoàn thiện và bàn giao
develop	Nhánh tích hợp chức năng của các thành viên


8.2. Nhánh riêng của từng thành viên
Thành viên	Nhánh Git
Phan Thị Thanh Huyền	feature/admin-database
Lý Thị Dung	feature/director-chain
Huỳnh Cát Thanh Trúc	feature/warehouse
Huỳnh Anh Tài	feature/store
Đồng Ngọc Phúc	feature/customer-cashier
Nguyễn Đức Hoàng	feature/accounting


8.3. Quy trình làm việc
Bước 1. Clone dự án
git clone <LINK_GITHUB>
cd FOOD-CHAIN-MANAGEMENT
Bước 2. Chuyển sang nhánh develop và cập nhật mã nguồn
git checkout develop
git pull origin develop
Bước 3. Tạo nhánh cá nhân

Ví dụ đối với Huyền:
git checkout -b feature/admin-database
Bước 4. Thực hiện công việc và commit
git add .
git commit -m "feat: implement admin and database"
Bước 5. Push nhánh lên GitHub
git push -u origin feature/admin-database
Bước 6. Tạo Pull Request
- Tạo Pull Request từ nhánh cá nhân vào develop.
- Các thành viên kiểm tra thay đổi trước khi hợp nhất.
- Không tự ý push trực tiếp vào main.
- Sau khi kiểm thử và tích hợp ổn định, nhóm mới đưa phiên bản lên main.
9. Hướng dẫn cài đặt và chạy dự án
9.1. Công cụ cần cài đặt
- Java JDK 21.
- Visual Studio Code.
- Extension Pack for Java.
- Spring Boot Extension Pack.
- MySQL Server.
- MySQL Workbench.
- Git.
9.2. Cấu hình Database
1. Mở MySQL Workbench.
2. Tạo kết nối đến MySQL Server.
3. Mở file database/schema.sql.
4. Chạy file để tạo cấu trúc Database.
5. Mở file database/data.sql.
6. Chạy file để thêm dữ liệu mẫu.
9.3. Cấu hình ứng dụng
Cấu hình thông tin kết nối Database trong application.properties theo thông tin MySQL của máy chạy dự án.
Lưu ý bảo mật: Không sử dụng mật khẩu cá nhân của một thành viên để commit công khai lên GitHub.

9.4. Chạy dự án
Mở Terminal tại thư mục dự án và chạy lệnh build:
mvn clean install
Sau khi build thành công, khởi chạy ứng dụng:
mvn spring-boot:run
Mở trình duyệt và truy cập:

http://localhost:8080
10. Nguyên tắc hoàn thành dự án
- Mỗi thành viên hoàn thành chức năng thuộc phân hệ được giao.
- Mỗi module phải có Controller, Service, Repository phù hợp với nghiệp vụ.
- Các chức năng phải sử dụng Database chung.
- Các chức năng cần kiểm tra dữ liệu đầu vào và quyền truy cập.
- Mỗi thành viên tự kiểm thử module của mình.
- Các module phải được tích hợp và kiểm thử cùng nhau trước khi hoàn thiện.
- README và tài liệu hướng dẫn phải được cập nhật khi có thay đổi lớn.
Lưu ý cuối
README này là tài liệu phân công và hướng dẫn triển khai. Danh sách chức năng được tóm tắt theo các nhóm người dùng trong báo cáo. Khi code chi tiết, từng thành viên cần đối chiếu các module và mô tả chức năng tương ứng tại Mục 4, đồng thời đối chiếu thiết kế dữ liệu tại Mục 6 để không bỏ sót hoặc tự thêm nghiệp vụ ngoài phạm vi đề tài

## 11. Nhiệm vụ 2: Đăng ký cloud server kết nối GitHub và MySQL

### 11.1. Mục tiêu

Đưa ứng dụng web FOOD-CHAIN-MANAGEMENT lên một cloud server, lấy mã nguồn trực tiếp từ GitHub, và kết nối với cơ sở dữ liệu MySQL trên cùng nền tảng. Ứng dụng phải truy cập được bằng một đường dẫn công khai, đường dẫn này được đưa vào báo cáo cuối kỳ để thầy kiểm tra.

Nền tảng được chọn: **Railway**. Lý do: Railway có dịch vụ MySQL chạy trong cùng project với dịch vụ web, và kết nối trực tiếp với repository GitHub.

Người phụ trách: Phan Thị Thanh Huyền (cấu hình Database trên cloud) và Huỳnh Anh Tài (cấu hình Spring Boot và biến môi trường), theo mục 6 của tài liệu này. Cả nhóm cùng kiểm tra đường dẫn cuối cùng trước khi nộp.

> Gói miễn phí, hạn mức và giao diện của Railway thay đổi theo thời gian. Trước khi đăng ký, kiểm tra trên trang chính thức của Railway.

### 11.2. Điều kiện trước khi bắt đầu

| Hạng mục | Yêu cầu |
|---|---|
| Repository | `FOOD-CHAIN-MANAGEMENT` đã tạo trên GitHub, nhánh `main` chứa code chạy được |
| Cấu trúc Maven | `pom.xml` nằm ở thư mục gốc, `java.version` là 21 |
| Ứng dụng | Có lớp `FoodChainApplication.java` ở package `com.nhom6conga.foodchain` |
| Database | `database/schema.sql` và `database/data.sql` đã được commit |
| Tài khoản | Người đăng ký Railway có tài khoản GitHub và là thành viên của repository |
| Công cụ trên máy cá nhân | Node.js (để cài Railway CLI), MySQL Workbench (tùy chọn) |

Trước khi đẩy lên Railway, kiểm tra ứng dụng chạy được trên máy cá nhân bằng `mvn spring-boot:run` và truy cập được `http://localhost:8080`. Nếu không chạy được trên máy, Railway cũng không chạy được.

### 11.3. Bước 1: Đăng ký tài khoản Railway

1. Truy cập `railway.com` và chọn đăng nhập bằng GitHub.
2. Khi GitHub yêu cầu cấp quyền, chọn **Only select repositories** và chỉ chọn `FOOD-CHAIN-MANAGEMENT`. Không cấp quyền cho toàn bộ tài khoản GitHub.
3. Vào **Account Settings** để kiểm tra gói đang dùng và số credit còn lại.
4. Ghi lại email đăng ký. Email này cần được thông báo cho cả nhóm, để khi cần đổi quyền thì ai cũng biết tài khoản nào đang quản lý project.

### 11.4. Bước 2: Tạo project và dịch vụ MySQL

1. Chọn **New Project** và đặt tên `foodchain`.
2. Trong project, chọn **+ New → Database → MySQL**. Có thể dùng tổ hợp `Ctrl/Cmd + K`, gõ `MySQL`.
3. Railway tạo một dịch vụ MySQL, chạy bằng image MySQL chính thức.
4. Mở dịch vụ MySQL, chọn tab **Variables** và ghi lại các biến sau. Không ghi giá trị mật khẩu vào tài liệu nộp:
   - `MYSQLHOST`
   - `MYSQLPORT`
   - `MYSQLUSER`
   - `MYSQLPASSWORD`
   - `MYSQLDATABASE`
   - `MYSQL_URL`
5. Dịch vụ MySQL mặc định chỉ truy cập được từ bên trong project. Điều này là đúng về bảo mật, vì ứng dụng web và MySQL nằm cùng project nên vẫn kết nối được với nhau.

### 11.5. Bước 3: Thêm dịch vụ web từ GitHub

1. Trong cùng project, chọn **+ New → GitHub Repo**, chọn repository `FOOD-CHAIN-MANAGEMENT`.
2. Chọn nhánh `main`. Chỉ dùng `main` khi đã được cả nhóm xác nhận ổn định; trong giai đoạn phát triển có thể dùng `develop`.
3. Railway đọc cấu trúc Maven và tự build. Nếu build thành công, bỏ qua mục 11.9.
4. Đợi build xong. Lúc này ứng dụng có thể chưa khởi động được vì chưa cấu hình biến database.

### 11.6. Bước 4: Khai báo biến môi trường cho dịch vụ web

Vào dịch vụ web, chọn tab **Variables**, thêm các biến sau. Dùng cú pháp `${{Tên_Service.BIẾN}}` để lấy giá trị từ dịch vụ MySQL, không gõ tay mật khẩu.

| Tên biến | Giá trị |
|---|---|
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=utf8` |
| `DB_USER` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `SPRING_PROFILES_ACTIVE` | `prod` |

Lưu ý:

- Tên `MySQL` trong `${{MySQL.…}}` phải trùng với tên dịch vụ MySQL trong project. Nếu đổi tên dịch vụ, cập nhật lại toàn bộ biến.
- Không đặt các biến này trong file `application.properties` được commit lên GitHub.

### 11.7. Bước 5: Cấu hình application.properties

Trong `src/main/resources/application.properties`, dùng biến môi trường và cổng do Railway cấp:

```properties
server.port=${PORT:8080}

spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/foodchain?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=utf8}
spring.datasource.username=${DB_USER:foodchain_app}
spring.datasource.password=${DB_PASSWORD:}
```

Giải thích:

- `server.port=${PORT:8080}`: Railway cấp cổng qua biến `PORT`. Nếu ứng dụng không đọc biến này, Railway không gửi được traffic tới ứng dụng và trang sẽ báo lỗi 502.
- Giá trị sau dấu `:` là giá trị mặc định, chỉ dùng khi chạy trên máy cá nhân. Không đặt mật khẩu thật vào đây.
- Giá trị mặc định của `DB_USER` không nên là `root`, để tránh vô tình chạy ứng dụng bằng tài khoản quản trị trên máy cá nhân.

Commit và push lên nhánh `main`. Railway tự build lại khi có commit mới.

### 11.8. Bước 6: Tạo cấu trúc và dữ liệu mẫu trong MySQL trên Railway

Cần chạy `schema.sql` và `data.sql` trên MySQL của Railway. Có hai cách.

#### Cách 1: Railway CLI (khuyến nghị)

Cài Railway CLI trên máy cá nhân:

```bash
npm install -g @railway/cli
railway login
```

Liên kết thư mục dự án với project `foodchain`:

```bash
cd FOOD-CHAIN-MANAGEMENT
railway link
```

Mở phiên MySQL trên dịch vụ MySQL của project:

```bash
railway connect MySQL
```

Trong phiên mysql, chạy hai file bằng đường dẫn tuyệt đối:

```sql
SOURCE /duong/dan/tuyet/doi/FOOD-CHAIN-MANAGEMENT/database/schema.sql;
SOURCE /duong/dan/tuyet/doi/FOOD-CHAIN-MANAGEMENT/database/data.sql;
```

Kiểm tra kết quả:

```sql
SHOW TABLES;
SELECT COUNT(*) FROM TAI_KHOAN;
```

#### Cách 2: Bật Public Access tạm thời

Dùng khi không cài được Railway CLI.

1. Vào dịch vụ MySQL → **Settings → Networking**, bật **Public Access**. Railway cấp host và port công khai.
2. Trong MySQL Workbench, tạo kết nối mới với host, port, user và password lấy từ tab Variables.
3. Mở `schema.sql`, chạy toàn bộ. Sau đó mở `data.sql`, chạy toàn bộ.
4. Kiểm tra số bảng và dữ liệu mẫu.
5. **Tắt Public Access** ngay sau khi nạp xong.

Dữ liệu vẫn được giữ khi tắt Public Access. Chỉ người có quyền trong project mới cần truy cập MySQL.

#### Lưu ý về tên database

File `schema.sql` có dòng `use foodchain;`. Nếu tên database trên Railway (`MYSQLDATABASE`) khác `foodchain`, sửa dòng này cho khớp trước khi chạy file.

### 11.9. Bước 7 (tùy chọn): Dùng Dockerfile nếu build lỗi

Nếu Railway không tự build được Maven project, thêm file `Dockerfile` ở thư mục gốc repository:

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Commit, push, và Railway sẽ build lại theo Dockerfile. Không cần đổi cấu hình khác.

### 11.10. Bước 8: Tạo đường dẫn công khai

1. Vào dịch vụ web → **Settings → Networking → Generate Domain**.
2. Railway cấp một địa chỉ dạng `https://<tên>.up.railway.app`.
3. Ghi lại địa chỉ này. Đây là link sẽ đưa vào báo cáo.

### 11.11. Bước 9: Kiểm tra sau khi triển khai

| Hạng mục | Cách kiểm tra | Kết quả mong đợi |
|---|---|---|
| Build | Tab **Deployments** của dịch vụ web | Trạng thái Success |
| Khởi động | Tab **Deployments → View Logs** | Có dòng `Started FoodChainApplication` |
| Kết nối DB | Trong log | Không có lỗi `Access denied` hoặc `Communications link failure` |
| Trang chủ | Mở link trên trình duyệt | Hiển thị giao diện |
| Đăng nhập | Dùng tài khoản mẫu của từng vai trò trong `data.sql` | Vào đúng trang theo vai trò |
| Dữ liệu | Đăng nhập và mở một danh sách có dữ liệu | Hiển thị dữ liệu mẫu |
| Bảo mật MySQL | Thử kết nối từ máy ngoài tới host công khai (nếu đã bật) | Không kết nối được sau khi đã tắt Public Access |
| Mật khẩu | Kiểm tra cột `mat_khau_hash` trong `TAI_KHOAN` | Không phải văn bản thuần |

### 11.12. Bước 10: Nội dung đưa vào báo cáo cuối kỳ

Mỗi nhóm ghi các mục sau vào báo cáo:

1. **Đường dẫn ứng dụng**: `https://<tên>.up.railway.app`.
2. **Nền tảng và dịch vụ**: Railway, gồm một dịch vụ web (Spring Boot) và một dịch vụ MySQL trong cùng project.
3. **Sơ đồ triển khai**: GitHub → Railway (web) → Railway (MySQL). Vẽ bằng công cụ bất kỳ.
4. **Nhánh và commit đang chạy**: ví dụ `main`, commit `abc1234`. Lấy từ tab Deployments.
5. **Tài khoản demo**: liệt kê tên đăng nhập theo từng vai trò. Không ghi mật khẩu thật. Nếu cần, tạo tài khoản riêng cho thầy trước khi nộp.
6. **Ảnh chụp màn hình**: trang chủ, trang đăng nhập, một chức năng có dữ liệu.
7. **Ghi chú**: nếu có chức năng chưa hoàn thiện, ghi rõ.

Không đưa vào báo cáo: mật khẩu, khóa API, link tới Railway dashboard, hoặc các biến môi trường có giá trị thật.

### 11.13. Bảo mật

- Không commit `.env`, mật khẩu hay token lên GitHub.
- Không để Public Access của MySQL bật lâu dài.
- Biến môi trường chỉ đặt trong tab Variables của Railway.
- Không dùng tài khoản `root` của MySQL cho ứng dụng.
- Nếu nghi ngờ mật khẩu bị lộ, vào dịch vụ MySQL, đổi mật khẩu, sau đó cập nhật biến `DB_PASSWORD` trên dịch vụ web (dùng lại cú pháp tham chiếu nếu Railway đã tự cập nhật).
- Khi một thành viên rời nhóm, gỡ thành viên đó khỏi project Railway và khỏi repository GitHub.

### 11.14. Sự cố thường gặp

| Hiện tượng | Nguyên nhân thường gặp | Cách xử lý |
|---|---|---|
| Build thất bại | Thiếu `pom.xml` ở thư mục gốc, hoặc Java version không phải 21 | Kiểm tra `java.version` trong pom; thêm Dockerfile ở mục 11.9 |
| Trang báo 502 | Ứng dụng không lắng nghe đúng cổng | Đảm bảo `server.port=${PORT:8080}` |
| Log báo `Access denied for user` | Biến `DB_USER` hoặc `DB_PASSWORD` sai hoặc chưa được tham chiếu | Kiểm tra lại tab Variables của dịch vụ web |
| Log báo `Unknown database` | Chưa tạo database hoặc tên không khớp | Kiểm tra `MYSQLDATABASE` và dòng `use` trong `schema.sql` |
| Trang chạy nhưng không có dữ liệu | Chưa nạp `data.sql` | Chạy lại mục 11.8 |
| Lỗi `Table ... doesn't exist` | Chưa nạp `schema.sql` | Chạy lại mục 11.8 |
| Lỗi font tiếng Việt | Thiếu `utf8mb4` | Kiểm tra tham số `characterEncoding` trong `DB_URL` |
| Lưu thay đổi xong ứng dụng vẫn cũ | Railway chưa build lại | Kiểm tra commit đã push lên đúng nhánh được cấu hình |

### 11.15. Quy trình cập nhật sau khi triển khai

1. Mỗi thành viên làm việc trên nhánh cá nhân theo mục 8.
2. Khi merge vào `develop`, kiểm tra trên môi trường local.
3. Khi nhóm chốt bản để nộp, merge vào `main`. Railway tự build và deploy lại.
4. Nếu `schema.sql` thay đổi, chạy file mới trên một bản sao hoặc database thử trước. Không chạy trực tiếp trên dữ liệu đang dùng để nộp nếu chưa kiểm tra.
5. Ghi lại commit đang chạy vào báo cáo trước ngày nộp..
