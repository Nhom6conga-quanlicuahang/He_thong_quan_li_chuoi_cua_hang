package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainInventoryService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chain/inventory")
public class ChainInventoryController {

    private final ChainInventoryService service;

    public ChainInventoryController(ChainInventoryService service) {
        this.service = service;
    }

    @GetMapping
    public String inventory(
            @RequestParam(required = false, defaultValue = "") String tuKhoa,
            @RequestParam(required = false, defaultValue = "") String tinhTrang,
            @RequestParam(required = false) Long maKhuVuc,
            @RequestParam(required = false) Long maCuaHang,
            @RequestParam(required = false) Long maKho,
            @RequestParam(required = false) Long maDanhMuc,
            @RequestParam(required = false, defaultValue = "30") Integer soNgayHetHan,
            @RequestParam(required = false, defaultValue = "") String sapXep,
            Principal principal,
            Model model) {

        model.addAttribute("currentPage", "inventory");
        model.addAttribute("pageTitle", "Theo dõi tồn kho");
        model.addAttribute("tuKhoa", tuKhoa);
        model.addAttribute("tinhTrang", tinhTrang);
        model.addAttribute("maKhuVuc", maKhuVuc);
        model.addAttribute("maCuaHang", maCuaHang);
        model.addAttribute("maKho", maKho);
        model.addAttribute("maDanhMuc", maDanhMuc);
        model.addAttribute("soNgayHetHan", soNgayHetHan);
        model.addAttribute("sapXep", sapXep);

        try {
            Map<String, List<Map<String, Object>>> options =
                    service.inventoryFilterOptions(principal.getName());
            model.addAttribute("regionOptions", options.getOrDefault("regions", List.of()));
            model.addAttribute("storeOptions", options.getOrDefault("stores", List.of()));
            model.addAttribute("warehouseOptions", options.getOrDefault("warehouses", List.of()));
            model.addAttribute("categoryOptions", options.getOrDefault("categories", List.of()));

            List<Map<String, Object>> rows = service.inventory(
                    principal.getName(), tuKhoa, tinhTrang, maKhuVuc, maCuaHang,
                    maKho, maDanhMuc, soNgayHetHan, sapXep);

            model.addAttribute("inventoryList", rows);
            model.addAttribute("tongDongTonKho", rows.size());
            model.addAttribute("soDongTonThap", countInventoryStatus(rows, "TON_THAP"));
            model.addAttribute("soDongSapHetHan", countInventoryStatus(rows, "SAP_HET_HAN"));
            model.addAttribute("soDongHetHan", countInventoryStatus(rows, "HET_HAN"));
        } catch (AccessDeniedException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            setEmptyInventory(model);
            setEmptyOptions(model);
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Không thể tải dữ liệu tồn kho: " + ex.getMessage());
            setEmptyInventory(model);
            setEmptyOptions(model);
        }
        return "chain/inventory";
    }

    @GetMapping("/detail")
    @ResponseBody
    public Map<String, Object> inventoryDetail(
            @RequestParam Long maSanPham,
            @RequestParam Long maKho,
            Principal principal) {
        return service.inventoryDetail(principal.getName(), maSanPham, maKho);
    }

    private long countInventoryStatus(List<Map<String, Object>> rows, String status) {
        return rows.stream()
                .filter(row -> status.equals(String.valueOf(row.get("tinhTrang"))))
                .count();
    }

    private void setEmptyInventory(Model model) {
        model.addAttribute("inventoryList", List.of());
        model.addAttribute("tongDongTonKho", 0);
        model.addAttribute("soDongTonThap", 0);
        model.addAttribute("soDongSapHetHan", 0);
        model.addAttribute("soDongHetHan", 0);
    }

    private void setEmptyOptions(Model model) {
        model.addAttribute("regionOptions", List.of());
        model.addAttribute("storeOptions", List.of());
        model.addAttribute("warehouseOptions", List.of());
        model.addAttribute("categoryOptions", List.of());
    }
}
