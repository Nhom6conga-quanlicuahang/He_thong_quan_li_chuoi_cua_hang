package com.nhom6conga.foodchain.modules.chain.controller;

import com.nhom6conga.foodchain.modules.chain.service.ChainTransfersService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/chain/transfers")
public class ChainTransfersController {
    private final ChainTransfersService service;
    public ChainTransfersController(ChainTransfersService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate denNgay,
                       @RequestParam(required=false, defaultValue="") String trangThai,
                       @RequestParam(required=false, defaultValue="") String tuKhoa,
                       @RequestParam(required=false) Long chiTietId,
                       @RequestParam(required=false, defaultValue="false") boolean taoMoi,
                       Principal principal, Model model) {
        LocalDate today=LocalDate.now();
        if(tuNgay==null) tuNgay=today.withDayOfMonth(1);
        if(denNgay==null) denNgay=today;
        base(model,"transfers","Điều phối hàng hóa");
        model.addAttribute("tuNgay",tuNgay); model.addAttribute("denNgay",denNgay);
        model.addAttribute("trangThai",trangThai); model.addAttribute("tuKhoa",tuKhoa);
        model.addAttribute("taoMoi",taoMoi);
        model.addAttribute("warehouseOptions",List.of());
        try {
            model.addAttribute("warehouseOptions",service.warehouses(principal.getName()));
            if(denNgay.isBefore(tuNgay)) throw new IllegalArgumentException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
            List<Map<String,Object>> rows=service.transfers(principal.getName(),tuNgay,denNgay,trangThai,tuKhoa);
            model.addAttribute("transferList",rows);
            model.addAttribute("tongPhieu",rows.size());
            model.addAttribute("choDuyet",count(rows,"CHO_DUYET"));
            model.addAttribute("dangXuLy",count(rows,"DA_DUYET")+count(rows,"DANG_VAN_CHUYEN"));
            model.addAttribute("daNhan",count(rows,"DA_NHAN"));
            model.addAttribute("canXuLyChenhLech",count(rows,"CHO_XU_LY_CHENH_LECH"));
            if(chiTietId!=null) {
                Map<String,Object> detail=service.transferDetail(principal.getName(),chiTietId);
                model.addAttribute("transfer",detail);
                model.addAttribute("transferItems",detail.get("chiTietHang"));
            }
        } catch(Exception ex) {
            model.addAttribute("errorMessage",message(ex)); empty(model);
        }
        return "chain/transfers";
    }

    @GetMapping("/create")
    public String createForm() {
        return "redirect:/chain/transfers?taoMoi=true#taoPhieu";
    }

    @GetMapping("/source-stock")
    @ResponseBody
    public List<Map<String,Object>> sourceStock(@RequestParam Long maKho, Principal p) {
        return service.sourceStock(p.getName(),maKho);
    }

    @PostMapping
    public String create(@RequestParam Long maKhoXuat, @RequestParam Long maKhoNhan,
                         @RequestParam("maSanPham") List<Long> products,
                         @RequestParam("maLoHang") List<String> lots,
                         @RequestParam("soLuong") List<BigDecimal> quantities,
                         @RequestParam(required=false) String ghiChu, Principal p, RedirectAttributes ra) {
        try {
            long id=service.create(p.getName(),maKhoXuat,maKhoNhan,products,lots,quantities,ghiChu);
            ra.addFlashAttribute("successMessage","Đã tạo yêu cầu điều phối. Phiếu đang chờ duyệt.");
            return "redirect:/chain/transfers?chiTietId="+id+"#chiTietPhieu";
        } catch(Exception ex) { ra.addFlashAttribute("errorMessage",message(ex)); return "redirect:/chain/transfers?taoMoi=true#taoPhieu"; }
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable long id, Principal p, RedirectAttributes ra) { return action(id,p,ra,()->service.approve(p.getName(),id),"Đã phê duyệt phiếu điều phối."); }
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable long id, @RequestParam(required=false) String lyDo, Principal p, RedirectAttributes ra) { return action(id,p,ra,()->service.reject(p.getName(),id,lyDo),"Đã từ chối phiếu điều phối."); }
    @PostMapping("/{id}/dispatch")
    public String dispatch(@PathVariable long id, Principal p, RedirectAttributes ra) { return action(id,p,ra,()->service.dispatch(p.getName(),id),"Đã xuất kho. Phiếu đang vận chuyển."); }

    @PostMapping("/{id}/resolve-difference")
    public String resolveDifference(@PathVariable long id, Principal p, RedirectAttributes ra) { return action(id,p,ra,()->service.resolveDifference(p.getName(),id),"Đã xác nhận xử lý chênh lệch. Phiếu đã hoàn tất."); }

    @PostMapping("/{id}/receive")
    public String receive(@PathVariable long id, @RequestParam Map<String,String> params, Principal p, RedirectAttributes ra) {
        try {
            Map<Long,BigDecimal> received=new LinkedHashMap<>();
            params.forEach((key,value)->{
                if(key.startsWith("soLuongNhan_") && value!=null && !value.isBlank()) {
                    received.put(Long.parseLong(key.substring("soLuongNhan_".length())),new BigDecimal(value));
                }
            });
            Map<Long,String> reasons=new HashMap<>();
            params.forEach((key,value)->{ if(key.startsWith("lyDo_") && value!=null) reasons.put(Long.parseLong(key.substring(5)),value); });
            boolean mismatch=service.receive(p.getName(),id,received,reasons);
            ra.addFlashAttribute("successMessage",mismatch?"Đã ghi nhận nhận hàng. Phiếu có chênh lệch, cần xử lý.":"Đã xác nhận nhận hàng và hoàn tất điều phối.");
        } catch(Exception ex) { ra.addFlashAttribute("errorMessage",message(ex)); }
        return "redirect:/chain/transfers?chiTietId="+id+"#chiTietPhieu";
    }

    private String action(long id,Principal p,RedirectAttributes ra,Runnable work,String success) {
        try { work.run(); ra.addFlashAttribute("successMessage",success); }
        catch(Exception ex) { ra.addFlashAttribute("errorMessage",message(ex)); }
        return "redirect:/chain/transfers?chiTietId="+id+"#chiTietPhieu";
    }
    private long count(List<Map<String,Object>> rows,String status) { return rows.stream().filter(r->status.equals(String.valueOf(r.get("trangThai")))).count(); }
    private void base(Model m,String page,String title){m.addAttribute("currentPage",page);m.addAttribute("pageTitle",title);}
    private void empty(Model m){m.addAttribute("transferList",List.of());m.addAttribute("tongPhieu",0);m.addAttribute("choDuyet",0);m.addAttribute("dangXuLy",0);m.addAttribute("daNhan",0);m.addAttribute("canXuLyChenhLech",0);m.addAttribute("transfer",null);m.addAttribute("transferItems",List.of());}
    private String message(Exception e){ if(e instanceof AccessDeniedException) return e.getMessage(); if(e instanceof IllegalArgumentException) return e.getMessage(); return "Không thể xử lý điều phối hàng hóa: "+e.getMessage(); }
}
