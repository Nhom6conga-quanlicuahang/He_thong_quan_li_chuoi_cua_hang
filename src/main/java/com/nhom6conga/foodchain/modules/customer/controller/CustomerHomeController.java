package com.nhom6conga.foodchain.modules.customer.controller;

import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import com.nhom6conga.foodchain.modules.customer.entity.KhachHang;
import com.nhom6conga.foodchain.modules.customer.entity.VoucherKhachHang;
import com.nhom6conga.foodchain.modules.customer.repository.KhachHangRepository;
import com.nhom6conga.foodchain.modules.customer.repository.LichSuDiemRepository;
import com.nhom6conga.foodchain.modules.customer.repository.SoDuDiemRepository;
import com.nhom6conga.foodchain.modules.customer.repository.VoucherKhachHangRepository;
import com.nhom6conga.foodchain.modules.customer.service.CustomerShopService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerHomeController {

    private static final String SESSION_STORE_KEY = "CUSTOMER_STORE_ID";

    private final TaiKhoanRepository taiKhoanRepository;
    private final KhachHangRepository khachHangRepository;
    private final SoDuDiemRepository soDuDiemRepository;
    private final LichSuDiemRepository lichSuDiemRepository;
    private final VoucherKhachHangRepository voucherKhachHangRepository;
    private final CustomerShopService shopService;

    public CustomerHomeController(TaiKhoanRepository taiKhoanRepository,
                                  KhachHangRepository khachHangRepository,
                                  SoDuDiemRepository soDuDiemRepository,
                                  LichSuDiemRepository lichSuDiemRepository,
                                  VoucherKhachHangRepository voucherKhachHangRepository,
                                  CustomerShopService shopService) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.khachHangRepository = khachHangRepository;
        this.soDuDiemRepository = soDuDiemRepository;
        this.lichSuDiemRepository = lichSuDiemRepository;
        this.voucherKhachHangRepository = voucherKhachHangRepository;
        this.shopService = shopService;
    }

    /** Trang thành viên kiêm tra cứu hàng hóa còn bán tại cửa hàng đã chọn. */
    @GetMapping
    public String home(Authentication authentication,
                       HttpSession session,
                       @RequestParam(required = false) Long storeId,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String sort,
                       Model model) {
        Long selectedStoreId = resolveStore(session, storeId);
        KhachHang customer = loadMemberModel(authentication, model);
        model.addAttribute("stores", shopService.activeStores());
        model.addAttribute("selectedStoreId", selectedStoreId);
        model.addAttribute("categories", shopService.activeCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("products", shopService.catalog(selectedStoreId, categoryId, keyword, sort));
        model.addAttribute("recentInvoices", shopService.customerOrders(customer == null ? null : customer.getMaKhachHang())
                .stream().limit(5).toList());
        model.addAttribute("activeNav", "shop");
        return "customer/index";
    }

    /** Chỉ hiển thị hóa đơn đã phát sinh tại quầy POS, không có đặt hàng online. */
    @GetMapping("/orders")
    public String orders(Authentication authentication, Model model) {
        KhachHang customer = loadMemberModel(authentication, model);
        model.addAttribute("orders", shopService.customerOrders(customer == null ? null : customer.getMaKhachHang()));
        model.addAttribute("activeNav", "orders");
        return "customer/orders";
    }

    @GetMapping("/account")
    public String account() {
        return "redirect:/customer";
    }

    private KhachHang loadMemberModel(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        KhachHang customer = taiKhoanRepository.findByTenDangNhap(authentication.getName())
                .map(taiKhoan -> taiKhoan.getmaKhachHang())
                .filter(maKhachHang -> maKhachHang != null)
                .flatMap(khachHangRepository::findById)
                .orElse(null);
        model.addAttribute("khachHang", customer);
        model.addAttribute("diemHienCo", customer == null ? BigDecimal.ZERO
                : soDuDiemRepository.findById(customer.getMaKhachHang())
                        .map(diem -> diem.getDiemHienCo()).orElse(BigDecimal.ZERO));
        model.addAttribute("lichSuDiem", customer == null ? List.of()
                : lichSuDiemRepository.findTop5ByMaKhachHangOrderByTaoLucDesc(customer.getMaKhachHang()));
        model.addAttribute("voucherChuaDung", customer == null ? 0
                : voucherKhachHangRepository.countByMaKhachHangAndTrangThai(
                        customer.getMaKhachHang(), VoucherKhachHang.TrangThai.CHUA_DUNG));
        model.addAttribute("danhSachVoucher", customer == null ? List.of()
                : voucherKhachHangRepository.findByMaKhachHangOrderByNgayNhanDesc(customer.getMaKhachHang()));
        return customer;
    }

    private Long resolveStore(HttpSession session, Long requestedStoreId) {
        Long sessionStoreId = session.getAttribute(SESSION_STORE_KEY) instanceof Long value ? value : null;
        Long selectedStoreId = shopService.resolveStoreId(requestedStoreId != null ? requestedStoreId : sessionStoreId);
        if (selectedStoreId != null) session.setAttribute(SESSION_STORE_KEY, selectedStoreId);
        return selectedStoreId;
    }
}
