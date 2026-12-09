// ==========================================================================
// DỮ LIỆU MẪU ĐỒNG BỘ 10 BẢNG SQL - HỆ THỐNG CHUỖI THỰC PHẨM ĐÀ NẴNG
// ==========================================================================
const MOCK_DB = {
  branches: [
    { id: "CH01", name: "CN Hải Châu (120 Nguyễn Văn Linh)", district: "Hải Châu", status: "Hoạt động", revenue: 148500000, orders: 412 },
    { id: "CH02", name: "CN Thanh Khê (245 Điện Biên Phủ)", district: "Thanh Khê", status: "Hoạt động", revenue: 126400000, orders: 368 },
    { id: "CH03", name: "CN Sơn Trà (88 Ngô Quyền)", district: "Sơn Trà", status: "Hoạt động", revenue: 112900000, orders: 315 },
    { id: "CH04", name: "CN Ngũ Hành Sơn (410 Lê Văn Hiến)", district: "Ngũ Hành Sơn", status: "Hoạt động", revenue: 98200000, orders: 274 }
  ],
  users: [
    { id: "TK01", username: "admin.dn", fullName: "Đồng Ngọc Phúc", role: "Admin", branch: "Toàn chuỗi", status: "Hoạt động", lastLogin: "07/12/2026 08:15" },
    { id: "TK02", username: "giamdoc.dn", fullName: "Phan Thị Thanh Huyền", role: "Giám đốc", branch: "Toàn chuỗi", status: "Hoạt động", lastLogin: "07/12/2026 08:30" },
    { id: "TK03", username: "qlchuoi.dn", fullName: "Lý Thị Dung", role: "Quản lý chuỗi", branch: "Toàn chuỗi", status: "Hoạt động", lastLogin: "07/12/2026 09:05" },
    { id: "TK04", username: "qlch.hc01", fullName: "Huỳnh Cát Thanh Trúc", role: "Quản lý cửa hàng", branch: "CN Hải Châu", status: "Hoạt động", lastLogin: "07/12/2026 07:45" },
    { id: "TK05", username: "qlkho.hc01", fullName: "Huỳnh Anh Tài", role: "Quản lý kho", branch: "Kho Trung Tâm ĐN", status: "Hoạt động", lastLogin: "07/12/2026 07:30" },
    { id: "TK06", username: "thungan.hc01", fullName: "Nguyễn Đức Hoàng", role: "Thu ngân", branch: "CN Hải Châu", status: "Hoạt động", lastLogin: "07/12/2026 07:55" },
    { id: "TK07", username: "ketoan.dn", fullName: "Trần Minh Thư", role: "Kế toán", branch: "Văn phòng ĐN", status: "Hoạt động", lastLogin: "07/12/2026 08:10" }
  ],
  products: [
    { id: "SP001", barcode: "89350011001", name: "Thịt ba rọi heo mát MEATDeli 500g", category: "Thực phẩm tươi sống", unit: "Khay", price: 89000, stock: 42, batch: "LO-261205", exp: "09/12/2026", fefo: "Cận hạn (2 ngày)" },
    { id: "SP002", barcode: "89350011002", name: "Cá thu cắt lát tươi Đà Nẵng 500g", category: "Thủy hải sản", unit: "Khay", price: 115000, stock: 18, batch: "LO-261206", exp: "08/12/2026", fefo: "Cận hạn (1 ngày)" },
    { id: "SP003", barcode: "89350011003", name: "Rau cải ngọt hữu cơ VietGAP 400g", category: "Rau - Củ - Quả", unit: "Túi", price: 18000, stock: 65, batch: "LO-261207", exp: "11/12/2026", fefo: "An toàn" },
    { id: "SP004", barcode: "89350011004", name: "Sữa tươi tiệt trùng Vinamilk 1L", category: "Bơ sữa & Đồ uống", unit: "Hộp", price: 34500, stock: 120, batch: "LO-261015", exp: "15/04/2027", fefo: "An toàn" },
    { id: "SP005", barcode: "89350011005", name: "Gạo ST25 thơm đặc sản túi 5kg", category: "Gạo & Nông sản", unit: "Túi", price: 165000, stock: 30, batch: "LO-261101", exp: "01/05/2027", fefo: "An toàn" },
    { id: "SP006", barcode: "89350011006", name: "Trứng gà ta sạch hộp 10 quả", category: "Thực phẩm tươi sống", unit: "Hộp", price: 36000, stock: 9, batch: "LO-261201", exp: "14/12/2026", fefo: "Sắp hết tồn" }
  ],
  proposals: [
    { id: "DX-101", type: "Mở chi nhánh mới", branch: "Quận Liên Chiểu", proposer: "Lý Thị Dung", amount: "450.000.000 đ", status: "Chờ duyệt" },
    { id: "DX-102", type: "Tăng lương nhân sự", branch: "CN Hải Châu", proposer: "Huỳnh Cát Thanh Trúc", amount: "12.500.000 đ/tháng", status: "Chờ duyệt" },
    { id: "DX-103", type: "Sửa chữa tủ mát", branch: "CN Sơn Trà", proposer: "Huỳnh Anh Tài", amount: "4.800.000 đ", status: "Đã duyệt" }
  ],
  debts: [
    { id: "CN-201", supplier: "Công ty CP Chăn nuôi C.P. Việt Nam", invoice: "HDM-8821", total: 85000000, paid: 50000000, due: "15/12/2026", status: "Còn nợ" },
    { id: "CN-202", supplier: "HTX Rau sạch Hòa Vang Đà Nẵng", invoice: "HDM-8834", total: 24500000, paid: 24500000, due: "05/12/2026", status: "Đã tất toán" },
    { id: "CN-203", supplier: "Công ty Sữa Việt Nam (Vinamilk)", invoice: "HDM-8840", total: 62000000, paid: 30000000, due: "20/12/2026", status: "Còn nợ" }
  ],
  member: {
    id: "KH-9088",
    name: "Lê Văn Minh",
    phone: "0905 123 456",
    tier: "Hội viên Vàng (Ưu đãi 5%)",
    points: 1450,
    vouchers: [
      { code: "DANANG50K", desc: "Giảm 50.000đ cho đơn từ 400.000đ", exp: "31/12/2026" },
      { code: "FRESH20", desc: "Giảm 20% nhóm Thực phẩm tươi sống", exp: "15/12/2026" }
    ]
  }
};
