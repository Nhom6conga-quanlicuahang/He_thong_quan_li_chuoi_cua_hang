
package com.nhom6conga.foodchain.modules.director.controller;

import com.nhom6conga.foodchain.modules.director.dto.StoreMonitoringDTO;
import com.nhom6conga.foodchain.modules.director.dto.StoreMonitoringDetailDTO;
import com.nhom6conga.foodchain.modules.director.service.DirectorMonitoringService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/director")
public class DirectorMonitoringController {

    private final DirectorMonitoringService service;

    public DirectorMonitoringController(DirectorMonitoringService service) {
        this.service = service;
    }

        @GetMapping("/monitoring")
        public String monitoring(
                @RequestParam(required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate ngay,
                Model model) {

        LocalDate today = (ngay != null) ? ngay : LocalDate.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        List<StoreMonitoringDTO> storeList;
        try {
            storeList = service.getMonitoringData(today);
        } catch (RuntimeException ex) {
            storeList = List.of();
            model.addAttribute("errorMessage", "Chưa thể tải dữ liệu giám sát. Kiểm tra dữ liệu cửa hàng và thử lại.");
        }

        // Tổng quan cửa hàng
        long tongCuaHang = storeList.size();

        long cuaHangHoatDong = countStatus(storeList, "HOAT_DONG");
        long cuaHangTamNgung = countStatus(storeList, "TAM_NGUNG");
        long cuaHangDongCua = countStatus(storeList, "DONG_CUA");

        // Tổng quan nhân sự
        long tongNhanVienDangLam =
                sum(storeList, StoreMonitoringDTO::getNhanVienDangLam);

        long tongNhanVienTamNghi =
                sum(storeList, StoreMonitoringDTO::getNhanVienTamNghi);

        long tongNhanVienDaNghi =
                sum(storeList, StoreMonitoringDTO::getNhanVienDaNghi);

        long tongNhanVien =
                tongNhanVienDangLam
                + tongNhanVienTamNghi
                + tongNhanVienDaNghi;

        // Tổng quan kho
        long tongKhoHoatDong =
                sum(storeList, StoreMonitoringDTO::getSoKhoHoatDong);

        long tongSanPhamTonThap =
                sum(storeList, StoreMonitoringDTO::getSanPhamTonThap);

        long tongLoHangSapHetHan =
                sum(storeList, StoreMonitoringDTO::getLoHangSapHetHan);

        long tongLoHangDaHetHan =
                sum(storeList, StoreMonitoringDTO::getLoHangDaHetHan);

        // Tổng quan ca làm việc
        long tongCaDuocPhanCong =
                sum(storeList, StoreMonitoringDTO::getCaDuocPhanCong);

        long tongCaChuaBatDau =
                sum(storeList, StoreMonitoringDTO::getCaChuaBatDau);

        long tongCaDangMo =
                sum(storeList, StoreMonitoringDTO::getCaDangMo);

        long tongCaChoXacNhan =
                sum(storeList, StoreMonitoringDTO::getCaChoXacNhan);
        long tongCaDaDong =
                sum(storeList, StoreMonitoringDTO::getCaDaDong);
        // Phiếu cần xử lý
        long tongPhieuHangHongChoDuyet =
                sum(storeList, StoreMonitoringDTO::getPhieuHangHongChoDuyet);

        long tongPhieuKiemKeChoXuLy =
                sum(storeList, StoreMonitoringDTO::getPhieuKiemKeChoXuLy);

        // Hoạt động nhập xuất trong tuần
        long tongPhieuNhapTrongTuan =
                sum(storeList, StoreMonitoringDTO::getPhieuNhapTrongTuan);

        long tongPhieuXuatTrongTuan =
                sum(storeList, StoreMonitoringDTO::getPhieuXuatTrongTuan);

        // Danh sách cảnh báo: chỉ hiển thị khi có vấn đề
List<Map<String, Object>> alerts = new ArrayList<>();

addAlert(alerts, "EXPIRED", "Lô hàng đã hết hạn còn tồn",
        tongLoHangDaHetHan, "lô hàng còn tồn", "danger");

addAlert(alerts, "SHIFT", "Ca chờ xác nhận",
        tongCaChoXacNhan, "ca làm việc đang chờ xác nhận", "warning");

addAlert(alerts, "KIEM", "Phiếu kiểm kê cần xử lý",
        tongPhieuKiemKeChoXuLy, "phiếu kiểm kê cần xử lý", "warning");

addAlert(alerts, "HONG", "Phiếu hàng hỏng chờ duyệt",
        tongPhieuHangHongChoDuyet, "phiếu hàng hỏng chờ duyệt", "warning");

        // Danh sách khu vực dùng cho bộ lọc
        List<String> areas = storeList.stream()
                .map(item -> item.getTenKhuVuc() == null
                        ? "Chưa phân khu"
                        : item.getTenKhuVuc())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        // Top 5 cửa hàng có nhiều cảnh báo kho nhất
List<StoreMonitoringDTO> top5Kho = storeList.stream()
        .filter(item -> item.getTongCanhBaoKho() > 0)
        .sorted(
                Comparator.comparingLong(
                        (StoreMonitoringDTO item) ->
                                item.getLoHangDaHetHan() * 3
                                + item.getLoHangSapHetHan() * 2
                                + item.getSanPhamTonThap()
                ).reversed()
                .thenComparing(
                        StoreMonitoringDTO::getTenCuaHang,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                )
        )
        .limit(5)
        .toList();

        // Thống kê nhân sự theo khu vực
        Map<String, List<StoreMonitoringDTO>> groupedByArea =
                storeList.stream().collect(
                        Collectors.groupingBy(
                                item -> item.getTenKhuVuc() == null
                                        ? "Chưa phân khu"
                                        : item.getTenKhuVuc(),
                                TreeMap::new,
                                Collectors.toList()
                        )
                );

        List<Map<String, Object>> staffByArea = new ArrayList<>();

        groupedByArea.forEach((area, stores) -> {

            long dangLam = sum(
                    stores,
                    StoreMonitoringDTO::getNhanVienDangLam
            );

            long tamNghi = sum(
                    stores,
                    StoreMonitoringDTO::getNhanVienTamNghi
            );

            long daNghi = sum(
                    stores,
                    StoreMonitoringDTO::getNhanVienDaNghi
            );

            long tong = dangLam + tamNghi + daNghi;

            long tyLeDangLam = tong == 0
                    ? 0
                    : Math.round(dangLam * 100.0 / tong);

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("tenKhuVuc", area);
            item.put("dangLam", dangLam);
            item.put("tamNghi", tamNghi);
            item.put("daNghi", daNghi);
            item.put("tongNhanVien", tong);
            item.put("tyLeDangLam", tyLeDangLam);

            staffByArea.add(item);
        });

        // Dữ liệu chung cho giao diện
        model.addAttribute("currentPage", "monitoring");
        model.addAttribute("pageTitle", "Giám sát hoạt động toàn chuỗi");
        model.addAttribute("ngayBaoCao", today);
        model.addAttribute("ngayChon", today);
        model.addAttribute("gioCapNhat", updatedAt);

        model.addAttribute("storeList", storeList);
        model.addAttribute("totalStoreCount", tongCuaHang);
        model.addAttribute("totalEmployeeCount", tongNhanVien);
        model.addAttribute("totalWarehouseCount", tongKhoHoatDong);
        model.addAttribute("totalLowStock", tongSanPhamTonThap);
        model.addAttribute("totalExpiredLots", tongLoHangDaHetHan);
        model.addAttribute("totalExpiringLots", tongLoHangSapHetHan);
        model.addAttribute("alerts", alerts);
        model.addAttribute("areas", areas);
        model.addAttribute("top5Kho", top5Kho);
        model.addAttribute("staffByArea", staffByArea);

        // Cửa hàng
        model.addAttribute("tongCuaHang", tongCuaHang);
        model.addAttribute("cuaHangHoatDong", cuaHangHoatDong);
        model.addAttribute("cuaHangTamNgung", cuaHangTamNgung);
        model.addAttribute("cuaHangDongCua", cuaHangDongCua);

        // Nhân sự
        model.addAttribute("tongNhanVien", tongNhanVien);
        model.addAttribute("tongNhanVienDangLam", tongNhanVienDangLam);
        model.addAttribute("tongNhanVienTamNghi", tongNhanVienTamNghi);
        model.addAttribute("tongNhanVienDaNghi", tongNhanVienDaNghi);

        // Kho
        model.addAttribute("tongKhoHoatDong", tongKhoHoatDong);
        model.addAttribute("tongSanPhamTonThap", tongSanPhamTonThap);
        model.addAttribute("tongLoHangSapHetHan", tongLoHangSapHetHan);
        model.addAttribute("tongLoHangDaHetHan", tongLoHangDaHetHan);

        // Ca làm việc
        model.addAttribute("tongCaDuocPhanCong", tongCaDuocPhanCong);
        model.addAttribute("tongCaChuaBatDau", tongCaChuaBatDau);
        model.addAttribute("tongCaDangMo", tongCaDangMo);
        model.addAttribute("tongCaChoXacNhan", tongCaChoXacNhan);
        model.addAttribute("tongCaDaDong", tongCaDaDong);

        // Phiếu
        model.addAttribute(
                "tongPhieuHangHongChoDuyet",
                tongPhieuHangHongChoDuyet
        );

        model.addAttribute(
                "tongPhieuKiemKeChoXuLy",
                tongPhieuKiemKeChoXuLy
        );

        // Nhập xuất
        model.addAttribute(
                "tongPhieuNhapTrongTuan",
                tongPhieuNhapTrongTuan
        );

        model.addAttribute(
                "tongPhieuXuatTrongTuan",
                tongPhieuXuatTrongTuan
        );

        return "director/monitoring";
    }

        @GetMapping("/monitoring/store/{storeId}/detail")
        @ResponseBody
        public ResponseEntity<StoreMonitoringDetailDTO> storeDetail(
                @PathVariable Long storeId,
                @RequestParam(required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate ngay) {

        LocalDate ngayChon = (ngay != null) ? ngay : LocalDate.now();

        Optional<StoreMonitoringDetailDTO> detail =
                service.getStoreDetail(storeId, ngayChon);

        if (detail.isEmpty()) {
                return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(detail.get());
        }

    private void addAlert(
                List<Map<String, Object>> alerts,
                String type,
                String title,
                long count,
                String description,
                String level) {

        // Chỉ thêm cảnh báo khi số lượng lớn hơn 0
        if (count <= 0) {
                return;
        }

        Map<String, Object> alert = new LinkedHashMap<>();

        alert.put("type", type);
        alert.put("title", title);
        alert.put("count", count);
        alert.put("description", description);
        alert.put("level", level);

        alerts.add(alert);
        }
    private long countStatus(
            List<StoreMonitoringDTO> list,
            String status) {

        return list.stream()
                .filter(item ->
                        status.equals(item.getTrangThaiCuaHang()))
                .count();
    }

    private long sum(
            List<StoreMonitoringDTO> list,
            Function<StoreMonitoringDTO, Long> getter) {

        return list.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .sum();
    }
}
