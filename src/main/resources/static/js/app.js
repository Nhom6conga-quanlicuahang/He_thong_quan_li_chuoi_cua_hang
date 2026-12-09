// ==========================================================================
// CORE APP SHELL & COMPONENTS DÙNG CHUNG CHO 9 PHÂN HỆ
// ==========================================================================
const ROLES_CONFIG = {
  admin: {
    label: "1. Admin (Quản trị)",
    user: "Đồng Ngọc Phúc (Admin)",
    modules: [
      { id: "adm-users", code: "MOD-01", name: "Quản lý tài khoản" },
      { id: "adm-rbac", code: "MOD-02", name: "Phân quyền hệ thống" },
      { id: "adm-branches", code: "MOD-03", name: "Cấu hình chi nhánh ĐN" },
      { id: "adm-catalog", code: "MOD-04", name: "Danh mục & ĐVT" },
      { id: "adm-backup", code: "MOD-05", name: "Sao lưu & Phục hồi" },
      { id: "adm-logs", code: "MOD-06", name: "Giám sát & Nhật ký" }
    ]
  },
  director: {
    label: "2. Giám đốc",
    user: "Phan Thị Thanh Huyền (Giám đốc)",
    modules: [
      { id: "dir-kpi", code: "MOD-01", name: "Phân tích kinh doanh" },
      { id: "dir-approve", code: "MOD-03", name: "Phê duyệt đề xuất" }
    ]
  },
  chain_mgr: {
    label: "3. Quản lý chuỗi",
    user: "Lý Thị Dung (QL Chuỗi)",
    modules: [
      { id: "chn-ops", code: "MOD-01", name: "Vận hành & Điều chuyển" },
      { id: "chn-promo", code: "MOD-06", name: "Khuyến mãi & Hạng thẻ" }
    ]
  },
  store_mgr: {
    label: "4. Quản lý cửa hàng",
    user: "Huỳnh Cát Thanh Trúc (QLCH)",
    modules: [
      { id: "str-staff", code: "MOD-01", name: "Nhân sự & Phân ca" },
      { id: "str-req", code: "MOD-04", name: "Đề nghị nhập hàng & Thiết bị" }
    ]
  },
  wh_mgr: {
    label: "5. Quản lý kho",
    user: "Huỳnh Anh Tài (QL Kho)",
    modules: [
      { id: "whm-fefo", code: "MOD-01", name: "Giám sát tồn & Lô FEFO" },
      { id: "whm-slip", code: "MOD-02", name: "Duyệt phiếu nhập/xuất" }
    ]
  },
  wh_staff: {
    label: "6. Nhân viên kho",
    user: "Phạm Văn Nam (NV Kho)",
    modules: [
      { id: "whs-io", code: "MOD-01", name: "Tiếp nhận & Kiểm kê lô" }
    ]
  },
  cashier: {
    label: "7. Thu ngân (POS)",
    user: "Nguyễn Đức Hoàng (Thu ngân)",
    modules: [
      { id: "pos-sale", code: "MOD-01", name: "Bán hàng tại quầy POS" },
      { id: "pos-shift", code: "MOD-07", name: "Đối soát & Đóng ca" }
    ]
  },
  accountant: {
    label: "8. Kế toán",
    user: "Trần Minh Thư (Kế toán)",
    modules: [
      { id: "acc-debt", code: "MOD-01", name: "Công nợ NCC & Đối soát" }
    ]
  },
  customer: {
    label: "9. Khách hàng thành viên",
    user: "Lê Văn Minh (Hội viên Vàng)",
    modules: [
      { id: "cus-portal", code: "MOD-01", name: "Thẻ hội viên & Tra cứu giá" }
    ]
  }
};

let currentRole = "admin";
let currentModule = "adm-users";
let posCart = [
  { id: "SP001", name: "Thịt ba rọi heo mát MEATDeli 500g", price: 89000, qty: 2 },
  { id: "SP004", name: "Sữa tươi tiệt trùng Vinamilk 1L", price: 34500, qty: 1 }
];

function formatVND(num) {
  return num.toLocaleString("vi-VN") + " đ";
}

function showToast(msg) {
  const t = document.getElementById("sharedToast");
  t.textContent = msg;
  t.style.display = "block";
  clearTimeout(window._toastTimer);
  window._toastTimer = setTimeout(() => { t.style.display = "none"; }, 3000);
}

function openModal(title, bodyHtml) {
  document.getElementById("modalTitle").textContent = title;
  document.getElementById("modalBody").innerHTML = bodyHtml;
  document.getElementById("sharedModal").classList.add("open");
}

function closeModal() {
  document.getElementById("sharedModal").classList.remove("open");
}

function renderRoleBar() {
  const bar = document.getElementById("roleBar");
  let html = '<span class="role-bar-label">Chuyển phân hệ (9 vai trò):</span>';
  for (const [key, cfg] of Object.entries(ROLES_CONFIG)) {
    html += `<button class="role-btn ${key === currentRole ? "active" : ""}" onclick="switchRole('${key}')">${cfg.label}</button>`;
  }
  bar.innerHTML = html;
}

function switchRole(roleKey) {
  currentRole = roleKey;
  currentModule = ROLES_CONFIG[roleKey].modules[0].id;
  renderRoleBar();
  renderSidebar();
  renderContent();
}

function switchModule(modId) {
  currentModule = modId;
  renderSidebar();
  renderContent();
}

function renderSidebar() {
  const cfg = ROLES_CONFIG[currentRole];
  document.getElementById("currentUserDisplay").textContent = cfg.user;
  const nav = document.getElementById("sidebarNav");
  nav.innerHTML = cfg.modules.map(m => `
    <li class="nav-item ${m.id === currentModule ? "active" : ""}" onclick="switchModule('${m.id}')">
      <span>${m.name}</span>
      <span class="nav-code">${m.code}</span>
    </li>
  `).join("");
}

function renderContent() {
  const cfg = ROLES_CONFIG[currentRole];
  const modObj = cfg.modules.find(m => m.id === currentModule);
  document.getElementById("pageTitle").textContent = modObj.name;
  document.getElementById("pageSub").textContent = `Phân hệ: ${cfg.label} • Mã chức năng: ${modObj.code}`;

  const container = document.getElementById("contentBody");

  // 1. ADMIN - QUẢN LÝ TÀI KHOẢN
  if (currentModule === "adm-users") {
    container.innerHTML = `
      <div class="kpi-grid">
        <div class="stat-card"><div class="stat-label">Tổng tài khoản nội bộ</div><div class="stat-value">${MOCK_DB.users.length}</div><div class="stat-trend trend-up">100% đã gán chi nhánh</div></div>
        <div class="stat-card"><div class="stat-label">Chi nhánh hoạt động</div><div class="stat-value">4 / 4</div><div class="stat-trend">Trung tâm TP. Đà Nẵng</div></div>
        <div class="stat-card"><div class="stat-label">Nhóm vai trò RBAC</div><div class="stat-value">9 vai trò</div><div class="stat-trend trend-up">Chuẩn đặc tả SRS</div></div>
      </div>
      <div class="card">
        <div class="card-header">
          <div class="card-title">Danh sách tài khoản người dùng (ADM-01 → ADM-06)</div>
          <div class="filter-bar">
            <input class="form-control" id="userSearchInput" placeholder="Tìm họ tên, username..." onkeyup="filterUsersTable()">
            <button class="btn btn-primary" onclick="openAddUserModal()">+ Thêm tài khoản</button>
          </div>
        </div>
        <div class="table-wrap">
          <table id="usersTable">
            <thead>
              <tr><th>Mã TK</th><th>Tên đăng nhập</th><th>Họ và tên</th><th>Vai trò</th><th>Chi nhánh</th><th>Trạng thái</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
              ${MOCK_DB.users.map((u, idx) => `
                <tr>
                  <td><strong>${u.id}</strong></td>
                  <td>${u.username}</td>
                  <td>${u.fullName}</td>
                  <td><span class="badge badge-info">${u.role}</span></td>
                  <td>${u.branch}</td>
                  <td><span class="badge ${u.status === 'Hoạt động' ? 'badge-success' : 'badge-danger'}">${u.status}</span></td>
                  <td>
                    <button class="btn btn-outline btn-sm" onclick="toggleUserLock(${idx})">${u.status === 'Hoạt động' ? 'Khóa' : 'Mở khóa'}</button>
                    <button class="btn btn-outline btn-sm" onclick="showToast('Đã đặt lại mật khẩu mặc định cho ${u.username}')">Reset MK</button>
                  </td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 2. ADMIN - CẤU HÌNH CHI NHÁNH
  if (currentModule === "adm-branches") {
    container.innerHTML = `
      <div class="card">
        <div class="card-header">
          <div class="card-title">Danh sách 4 chi nhánh chuỗi thực phẩm tại Đà Nẵng (ADM-11 → ADM-14)</div>
          <button class="btn btn-primary" onclick="showToast('Đã đồng bộ tọa độ định tuyến kho Đà Nẵng')">Đồng bộ định tuyến kho</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Mã CN</th><th>Tên & Địa chỉ chi nhánh</th><th>Quận</th><th>Đơn trong ngày</th><th>Doanh thu hôm nay</th><th>Trạng thái</th></tr></thead>
            <tbody>
              ${MOCK_DB.branches.map(b => `
                <tr>
                  <td><strong>${b.id}</strong></td>
                  <td>${b.name}</td>
                  <td>${b.district}</td>
                  <td>${b.orders} đơn</td>
                  <td><strong>${formatVND(b.revenue)}</strong></td>
                  <td><span class="badge badge-success">${b.status}</span></td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 3. GIÁM ĐỐC - KPI & DUYỆT ĐỀ XUẤT
  if (currentRole === "director") {
    const totalRev = MOCK_DB.branches.reduce((s, b) => s + b.revenue, 0);
    container.innerHTML = `
      <div class="kpi-grid">
        <div class="stat-card"><div class="stat-label">Doanh thu toàn chuỗi hôm nay</div><div class="stat-value">${formatVND(totalRev)}</div><div class="stat-trend trend-up">+12.4% so với hôm qua</div></div>
        <div class="stat-card"><div class="stat-label">Lợi nhuận gộp ước tính</div><div class="stat-value">${formatVND(Math.round(totalRev * 0.24))}</div><div class="stat-trend trend-up">Biên lợi nhuận 24.0%</div></div>
        <div class="stat-card"><div class="stat-label">Đề xuất chờ Giám đốc duyệt</div><div class="stat-value">${MOCK_DB.proposals.filter(p => p.status === 'Chờ duyệt').length} phiếu</div><div class="stat-trend trend-warn">Cần xử lý trong ngày</div></div>
      </div>
      <div class="card">
        <div class="card-header"><div class="card-title">Phê duyệt đề xuất vận hành & đầu tư (GD-15 → GD-17)</div></div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Mã ĐX</th><th>Loại đề xuất</th><th>Phạm vi</th><th>Người đề xuất</th><th>Ngân sách dự kiến</th><th>Trạng thái</th><th>Quyết định</th></tr></thead>
            <tbody>
              ${MOCK_DB.proposals.map((p, idx) => `
                <tr>
                  <td><strong>${p.id}</strong></td>
                  <td>${p.type}</td>
                  <td>${p.branch}</td>
                  <td>${p.proposer}</td>
                  <td><strong>${p.amount}</strong></td>
                  <td><span class="badge ${p.status === 'Đã duyệt' ? 'badge-success' : 'badge-warning'}">${p.status}</span></td>
                  <td>
                    ${p.status === 'Chờ duyệt' ? `<button class="btn btn-primary btn-sm" onclick="approveProposal(${idx})">Phê duyệt</button>` : 'Đã xử lý'}
                  </td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 4. QUẢN LÝ KHO & NHÂN VIÊN KHO - TỒN KHO & CẢNH BÁO HẠN SỬ DỤNG FEFO
  if (currentRole === "wh_mgr" || currentRole === "wh_staff") {
    container.innerHTML = `
      <div class="kpi-grid">
        <div class="stat-card"><div class="stat-label">Tổng mã SKU đang quản lý</div><div class="stat-value">${MOCK_DB.products.length} mặt hàng</div><div class="stat-trend">Kho Trung Tâm & 4 chi nhánh</div></div>
        <div class="stat-card"><div class="stat-label">Cảnh báo lô cận hạn (FEFO)</div><div class="stat-value">2 lô hàng</div><div class="stat-trend trend-down">Ưu tiên xuất bán ngay</div></div>
        <div class="stat-card"><div class="stat-label">Mặt hàng dưới định mức tồn</div><div class="stat-value">1 mặt hàng</div><div class="stat-trend trend-warn">Trứng gà ta sạch (còn 9 hộp)</div></div>
      </div>
      <div class="card">
        <div class="card-header">
          <div class="card-title">Theo dõi tồn kho theo lô & Cảnh báo hạn sử dụng FEFO (QLK-01, NVK-08)</div>
          <button class="btn btn-primary" onclick="showToast('Đã đẩy thông báo giảm giá xả hàng cận hạn sang quầy POS!')">Đẩy hàng cận hạn sang POS</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Mã SP</th><th>Tên thực phẩm</th><th>Số lô</th><th>Hạn sử dụng</th><th>Tồn kho</th><th>Cảnh báo FEFO</th></tr></thead>
            <tbody>
              ${MOCK_DB.products.map(p => `
                <tr>
                  <td><strong>${p.id}</strong></td>
                  <td>${p.name}</td>
                  <td>${p.batch}</td>
                  <td><strong>${p.exp}</strong></td>
                  <td>${p.stock} ${p.unit}</td>
                  <td><span class="badge ${p.fefo === 'An toàn' ? 'badge-success' : 'badge-danger'}">${p.fefo}</span></td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 5. THU NGÂN (POS) - BÁN HÀNG TẠI QUẦY
  if (currentRole === "cashier") {
    const subtotal = posCart.reduce((s, item) => s + item.price * item.qty, 0);
    const discount = Math.round(subtotal * 0.05);
    const total = subtotal - discount;
    container.innerHTML = `
      <div class="pos-layout">
        <div class="card">
          <div class="card-header">
            <div class="card-title">Danh mục thực phẩm quét mã vạch (TN-01)</div>
            <input class="form-control" style="width:220px" placeholder="Quét mã vạch hoặc nhập tên..." onkeyup="showToast('Đang lọc mã: ' + this.value)">
          </div>
          <div class="product-grid">
            ${MOCK_DB.products.map(p => `
              <div class="product-item" onclick="addToPosCart('${p.id}')">
                <div style="font-size:11px;color:#64748b">${p.barcode}</div>
                <div style="font-weight:700;margin:4px 0;font-size:13px">${p.name}</div>
                <div class="product-price">${formatVND(p.price)} / ${p.unit}</div>
                <div style="font-size:11px;margin-top:4px;color:${p.fefo !== 'An toàn' ? '#dc2626' : '#16a34a'}">Tồn: ${p.stock} (${p.fefo})</div>
              </div>
            `).join("")}
          </div>
        </div>
        <div class="card">
          <div class="card-header"><div class="card-title">Hóa đơn thanh toán POS (TN-04 → TN-13)</div></div>
          <div style="background:#fff1f2;padding:10px;border-radius:8px;margin-bottom:12px;font-size:12px">
            <strong>Hội viên:</strong> ${MOCK_DB.member.name} (${MOCK_DB.member.phone}) • <span style="color:#d9232e;font-weight:700">${MOCK_DB.member.tier}</span>
          </div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Mặt hàng</th><th>SL</th><th>Thành tiền</th><th></th></tr></thead>
              <tbody>
                ${posCart.map((c, i) => `
                  <tr>
                    <td>${c.name}</td>
                    <td><strong>${c.qty}</strong></td>
                    <td>${formatVND(c.price * c.qty)}</td>
                    <td><button class="btn btn-outline btn-sm" onclick="removePosItem(${i})">X</button></td>
                  </tr>
                `).join("")}
              </tbody>
            </table>
          </div>
          <div style="margin-top:16px;border-top:1px dashed #cbd5e1;padding-top:12px">
            <div style="display:flex;justify-content:space-between;margin-bottom:6px"><span>Tạm tính:</span><span>${formatVND(subtotal)}</span></div>
            <div style="display:flex;justify-content:space-between;margin-bottom:6px;color:#16a34a"><span>Ưu đãi Hội viên Vàng (5%):</span><span>-${formatVND(discount)}</span></div>
            <div style="display:flex;justify-content:space-between;font-size:17px;font-weight:800;color:#d9232e;margin-bottom:14px"><span>KHÁCH CẦN TRẢ:</span><span>${formatVND(total)}</span></div>
            <div style="display:flex;gap:8px">
              <button class="btn btn-primary" style="flex:1" onclick="checkoutPos('Tiền mặt', ${total})">Thanh toán Tiền mặt</button>
              <button class="btn btn-outline" style="flex:1" onclick="checkoutPos('VietQR Chuyển khoản', ${total})">Quét mã VietQR</button>
            </div>
          </div>
        </div>
      </div>`;
    return;
  }

  // 6. KẾ TOÁN - CÔNG NỢ & ĐỐI SOÁT
  if (currentRole === "accountant") {
    container.innerHTML = `
      <div class="card">
        <div class="card-header">
          <div class="card-title">Quản lý công nợ nhà cung cấp & Khóa kỳ kế toán (KT-01 → KT-07)</div>
          <button class="btn btn-primary" onclick="showToast('Đã khóa sổ kỳ kế toán tháng 11/2026 thành công!')">Khóa kỳ kế toán</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Mã CN</th><th>Nhà cung cấp</th><th>Hóa đơn mua</th><th>Tổng nợ</th><th>Đã thanh toán</th><th>Hạn thanh toán</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
            <tbody>
              ${MOCK_DB.debts.map((d, idx) => `
                <tr>
                  <td><strong>${d.id}</strong></td>
                  <td>${d.supplier}</td>
                  <td>${d.invoice}</td>
                  <td>${formatVND(d.total)}</td>
                  <td>${formatVND(d.paid)}</td>
                  <td>${d.due}</td>
                  <td><span class="badge ${d.status === 'Đã tất toán' ? 'badge-success' : 'badge-warning'}">${d.status}</span></td>
                  <td>${d.status === 'Còn nợ' ? `<button class="btn btn-primary btn-sm" onclick="payDebt(${idx})">Tất toán</button>` : 'Hoàn tất'}</td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 7. KHÁCH HÀNG THÀNH VIÊN
  if (currentRole === "customer") {
    container.innerHTML = `
      <div class="kpi-grid">
        <div class="stat-card"><div class="stat-label">Hạng thẻ hội viên</div><div class="stat-value" style="color:#d9232e">${MOCK_DB.member.tier}</div><div class="stat-trend">Mã thẻ: ${MOCK_DB.member.id}</div></div>
        <div class="stat-card"><div class="stat-label">Điểm thưởng tích lũy</div><div class="stat-value">${MOCK_DB.member.points} điểm</div><div class="stat-trend trend-up">Tương đương 145.000 đ</div></div>
        <div class="stat-card"><div class="stat-label">Ví E-Voucher khả dụng</div><div class="stat-value">${MOCK_DB.member.vouchers.length} mã</div><div class="stat-trend">Áp dụng tại 4 chi nhánh ĐN</div></div>
      </div>
      <div class="card">
        <div class="card-header"><div class="card-title">Tra cứu giá thực phẩm & Ví Voucher ưu đãi (KH-01 → KH-09)</div></div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Sản phẩm thực phẩm</th><th>ĐVT</th><th>Giá niêm yết</th><th>Giá Hội viên Vàng (-5%)</th><th>Tình trạng hàng</th></tr></thead>
            <tbody>
              ${MOCK_DB.products.map(p => `
                <tr>
                  <td><strong>${p.name}</strong></td>
                  <td>${p.unit}</td>
                  <td>${formatVND(p.price)}</td>
                  <td style="color:#d9232e;font-weight:700">${formatVND(Math.round(p.price * 0.95))}</td>
                  <td><span class="badge badge-success">Sẵn hàng tại Đà Nẵng</span></td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>`;
    return;
  }

  // 8. CÁC PHÂN HỆ CÒN LẠI (QUẢN LÝ CHUỖI, QUẢN LÝ CỬA HÀNG, CÁC TAB PHỤ)
  container.innerHTML = `
    <div class="card">
      <div class="card-header">
        <div class="card-title">Không gian nghiệp vụ: ${modObj.name} (${modObj.code})</div>
        <button class="btn btn-primary" onclick="showToast('Đã lưu dữ liệu nghiệp vụ ${modObj.code} thành công!')">+ Tạo phiếu nghiệp vụ mới</button>
      </div>
      <p style="color:#64748b;margin-bottom:16px">Khung giao diện chuẩn hóa sẵn sàng kết nối API Backend cho phân hệ <strong>${cfg.label}</strong> tại 4 chi nhánh trung tâm TP. Đà Nẵng.</p>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Chi nhánh</th><th>Phụ trách</th><th>Chỉ số vận hành</th><th>Trạng thái đồng bộ</th></tr></thead>
          <tbody>
            ${MOCK_DB.branches.map(b => `
              <tr>
                <td><strong>${b.name}</strong></td>
                <td>${cfg.user}</td>
                <td>${b.orders} giao dịch / ${formatVND(b.revenue)}</td>
                <td><span class="badge badge-success">Đã đồng bộ CSDL</span></td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

// Các hàm tương tác mẫu
function filterUsersTable() {
  const q = document.getElementById("userSearchInput").value.toLowerCase();
  const rows = document.querySelectorAll("#usersTable tbody tr");
  rows.forEach(r => {
    r.style.display = r.textContent.toLowerCase().includes(q) ? "" : "none";
  });
}

function openAddUserModal() {
  openModal("Thêm tài khoản người dùng mới (ADM-02)", `
    <div class="form-group"><label>Họ và tên nhân viên</label><input class="form-control" id="newFullName" placeholder="VD: Nguyễn Văn An"></div>
    <div class="form-group"><label>Tên đăng nhập</label><input class="form-control" id="newUsername" placeholder="VD: thungan.st03"></div>
    <div class="form-group"><label>Vai trò phân hệ</label>
      <select class="form-control" id="newRole">
        <option>Thu ngân</option><option>Nhân viên kho</option><option>Quản lý cửa hàng</option><option>Quản lý kho</option><option>Kế toán</option>
      </select>
    </div>
    <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:16px">
      <button class="btn btn-outline" onclick="closeModal()">Hủy</button>
      <button class="btn btn-primary" onclick="saveNewUser()">Lưu tài khoản</button>
    </div>
  `);
}

function saveNewUser() {
  const fullName = document.getElementById("newFullName").value.trim();
  const username = document.getElementById("newUsername").value.trim();
  const role = document.getElementById("newRole").value;
  if (!fullName || !username) { showToast("Vui lòng nhập đầy đủ họ tên và tên đăng nhập!"); return; }
  MOCK_DB.users.push({
    id: "TK0" + (MOCK_DB.users.length + 1),
    username, fullName, role,
    branch: document.getElementById("branchSelector").value,
    status: "Hoạt động",
    lastLogin: "Vừa tạo"
  });
  closeModal();
  renderContent();
  showToast("Đã thêm tài khoản " + username + " thành công!");
}

function toggleUserLock(idx) {
  MOCK_DB.users[idx].status = MOCK_DB.users[idx].status === "Hoạt động" ? "Đã khóa" : "Hoạt động";
  renderContent();
  showToast("Đã cập nhật trạng thái tài khoản " + MOCK_DB.users[idx].username);
}

function approveProposal(idx) {
  MOCK_DB.proposals[idx].status = "Đã duyệt";
  renderContent();
  showToast("Giám đốc đã phê duyệt đề xuất " + MOCK_DB.proposals[idx].id);
}

function addToPosCart(prodId) {
  const p = MOCK_DB.products.find(x => x.id === prodId);
  const existing = posCart.find(x => x.id === prodId);
  if (existing) existing.qty += 1;
  else posCart.push({ id: p.id, name: p.name, price: p.price, qty: 1 });
  renderContent();
}

function removePosItem(idx) {
  posCart.splice(idx, 1);
  renderContent();
}

function checkoutPos(method, total) {
  if (!posCart.length) { showToast("Giỏ hàng đang trống!"); return; }
  openModal("Xác nhận thanh toán POS thành công", `
    <p style="margin-bottom:10px">Hình thức thanh toán: <strong>${method}</strong></p>
    <p style="margin-bottom:10px">Tổng thanh toán: <strong style="color:#d9232e;font-size:16px">${formatVND(total)}</strong></p>
    <p style="color:#16a34a;font-size:13px">Đã trừ tồn kho theo lô FEFO và cộng +${Math.floor(total/10000)} điểm cho Hội viên Vàng.</p>
    <div style="text-align:right;margin-top:16px"><button class="btn btn-primary" onclick="finishPos()">In hóa đơn & Hoàn tất</button></div>
  `);
}

function finishPos() {
  posCart = [];
  closeModal();
  renderContent();
  showToast("Đã xuất hóa đơn POS và đồng bộ dữ liệu lên hệ thống!");
}

function payDebt(idx) {
  MOCK_DB.debts[idx].paid = MOCK_DB.debts[idx].total;
  MOCK_DB.debts[idx].status = "Đã tất toán";
  renderContent();
  showToast("Đã lập phiếu chi tất toán công nợ " + MOCK_DB.debts[idx].id);
}

window.addEventListener("DOMContentLoaded", () => {
  renderRoleBar();
  renderSidebar();
  renderContent();
});
