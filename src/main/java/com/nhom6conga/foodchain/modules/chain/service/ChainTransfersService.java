package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.dto.ChainUserScopeDTO;
import com.nhom6conga.foodchain.modules.chain.repository.ChainRevenueRepository;
import com.nhom6conga.foodchain.modules.chain.repository.ChainTransfersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ChainTransfersService {
    private final ChainTransfersRepository repository;
    private final ChainRevenueRepository scopeRepository;
    public ChainTransfersService(ChainTransfersRepository repository,ChainRevenueRepository scopeRepository){this.repository=repository;this.scopeRepository=scopeRepository;}

    private Scope scope(String username){
        if(username==null||username.isBlank()) throw new AccessDeniedException("Không xác định được tài khoản đăng nhập.");
        List<ChainUserScopeDTO> rows=scopeRepository.getUserScopes(username);
        if(rows==null||rows.isEmpty()) throw new AccessDeniedException("Tài khoản chưa được phân quyền quản lý chuỗi.");
        boolean all=rows.stream().anyMatch(x->("CHAIN_MANAGER".equals(x.getMaVaiTroCode())&&("TOAN_CHUOI".equals(x.getPhamViLoai())||"TOAN_HE_THONG".equals(x.getPhamViLoai())))||"DIRECTOR".equals(x.getMaVaiTroCode()));
        List<Long> areas=rows.stream().filter(x->"CHAIN_MANAGER".equals(x.getMaVaiTroCode())&&"KHU_VUC".equals(x.getPhamViLoai())).map(ChainUserScopeDTO::getMaPhamVi).filter(Objects::nonNull).distinct().toList();
        if(!all&&areas.isEmpty()) throw new AccessDeniedException("Tài khoản chưa được phân công khu vực hợp lệ.");
        return new Scope(all,all?List.of(-1L):areas,rows.get(0).getMaTaiKhoan());
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> transfers(String username,LocalDate from,LocalDate to,String status,String keyword){
        if(from==null||to==null||from.isAfter(to)) throw new IllegalArgumentException("Khoảng thời gian điều phối không hợp lệ.");
        List<String> allowed=List.of("CHO_DUYET","DA_DUYET","DANG_VAN_CHUYEN","DA_NHAN","CHO_XU_LY_CHENH_LECH","TU_CHOI","HUY");
        if(status!=null&&!status.isBlank()&&!allowed.contains(status)) throw new IllegalArgumentException("Trạng thái phiếu điều phối không hợp lệ.");
        Scope s=scope(username);return repository.list(s.all,s.areas,from,to,status,keyword);
    }
    @Transactional(readOnly=true)
    public Map<String,Object> transferDetail(String username,long id){if(id<=0)throw new IllegalArgumentException("Mã phiếu không hợp lệ.");Scope s=scope(username);Map<String,Object> h=repository.header(id,s.all,s.areas);if(h==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy phiếu hoặc bạn không có quyền xem.");h.put("chiTietHang",repository.items(id));return h;}
    @Transactional(readOnly=true)
    public List<Map<String,Object>> warehouses(String username){Scope s=scope(username);return repository.warehouses(s.all,s.areas);}
    @Transactional(readOnly=true)
    public List<Map<String,Object>> sourceStock(String username,long warehouse){Scope s=scope(username);ensureWarehouseInScope(repository.warehouse(warehouse),s);return repository.sourceStock(warehouse,s.all,s.areas);}

    @Transactional
    public long create(String username,long source,long target,List<Long> products,List<String> lots,List<BigDecimal> quantities,String note){
        Scope s=scope(username);
        if(source<=0||target<=0||source==target)throw new IllegalArgumentException("Kho xuất và kho nhận phải khác nhau.");
        ensureWarehouseInScope(repository.warehouse(source),s);ensureWarehouseInScope(repository.warehouse(target),s);
        if(products==null||lots==null||quantities==null||products.isEmpty()||products.size()!=lots.size()||products.size()!=quantities.size())throw new IllegalArgumentException("Danh sách sản phẩm điều phối không hợp lệ.");
        String number="DC-"+System.currentTimeMillis();
        long id=repository.insertHeader(source,target,s.accountId,number,note==null?null:note.trim());
        Set<String> unique=new HashSet<>();
        for(int i=0;i<products.size();i++){
            Long product=products.get(i);BigDecimal qty=quantities.get(i);String lotText=lots.get(i);
            if(product==null||product<=0||qty==null||qty.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Sản phẩm và số lượng phải hợp lệ, số lượng lớn hơn 0.");
            Long lot=(lotText==null||lotText.isBlank()||"null".equalsIgnoreCase(lotText))?null:Long.valueOf(lotText);
            if(!unique.add(product+":"+lot))throw new IllegalArgumentException("Sản phẩm/lô hàng bị lặp trong phiếu.");
            BigDecimal available=repository.lockStock(source,product,lot);
            if(available.compareTo(qty)<0)throw new IllegalArgumentException("Tồn kho nguồn không đủ cho sản phẩm mã "+product+" (khả dụng: "+available+").");
            repository.insertItem(id,product,lot,qty);
        }
        return id;
    }
    @Transactional
    public void approve(String username,long id){Scope s=scope(username);lockAccessible(id,s);Map<String,Object> h=repository.lockHeader(id);requireStatus(h,"CHO_DUYET");repository.approve(id,s.accountId);}
    @Transactional
    public void reject(String username,long id,String note){Scope s=scope(username);lockAccessible(id,s);Map<String,Object> h=repository.lockHeader(id);requireStatus(h,"CHO_DUYET");repository.reject(id,s.accountId,note);}
    @Transactional
    public void dispatch(String username,long id){Scope s=scope(username);lockAccessible(id,s);Map<String,Object> h=repository.lockHeader(id);requireStatus(h,"DA_DUYET");long source=((Number)h.get("ma_kho_xuat")).longValue();String voucher=String.valueOf(h.get("so_phieu"));List<Map<String,Object>> items=repository.lockItems(id);if(items.isEmpty())throw new IllegalArgumentException("Phiếu chưa có sản phẩm.");
        for(Map<String,Object> item:items){long product=((Number)item.get("ma_san_pham")).longValue();Long lot=item.get("ma_lo_hang")==null?null:((Number)item.get("ma_lo_hang")).longValue();BigDecimal qty=(BigDecimal)item.get("so_luong_xuat");BigDecimal current=repository.lockStock(source,product,lot);if(current.compareTo(qty)<0)throw new IllegalArgumentException("Tồn kho đã thay đổi, không đủ xuất cho sản phẩm mã "+product+".");BigDecimal after=current.subtract(qty);repository.changeStock(source,product,lot,qty.negate());repository.movement(source,product,lot,"XUAT",qty.negate(),after,voucher);}
        repository.markDispatched(id,s.accountId);
    }
    @Transactional
    public boolean receive(String username,long id,Map<Long,BigDecimal> received,Map<Long,String> reasons){Scope s=scope(username);lockAccessible(id,s);Map<String,Object> h=repository.lockHeader(id);requireStatus(h,"DANG_VAN_CHUYEN");long target=((Number)h.get("ma_kho_nhan")).longValue();long source=((Number)h.get("ma_kho_xuat")).longValue();String voucher=String.valueOf(h.get("so_phieu"));List<Map<String,Object>> items=repository.lockItems(id);if(received==null||received.size()!=items.size())throw new IllegalArgumentException("Vui lòng nhập số lượng thực nhận cho tất cả mặt hàng.");boolean mismatch=false;
        for(Map<String,Object> item:items){long itemId=((Number)item.get("ma_ct_dieu_chuyen")).longValue();BigDecimal qty=received.get(itemId);BigDecimal sent=(BigDecimal)item.get("so_luong_xuat");if(qty==null||qty.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Số lượng thực nhận không hợp lệ.");if(qty.compareTo(sent)!=0){mismatch=true;if(reasons.getOrDefault(itemId,"").isBlank())throw new IllegalArgumentException("Cần nhập lý do chênh lệch cho mặt hàng có số lượng nhận khác số lượng xuất.");}
            Long sourceLot=item.get("ma_lo_hang")==null?null:((Number)item.get("ma_lo_hang")).longValue();long product=((Number)item.get("ma_san_pham")).longValue();Long destinationLot=sourceLot==null?null:repository.findOrCreateDestinationLot(sourceLot,target);if(qty.compareTo(BigDecimal.ZERO)>0){repository.addStock(target,product,destinationLot,qty);BigDecimal after=repository.lockStock(target,product,destinationLot);repository.movement(target,product,destinationLot,"NHAP",qty,after,voucher);}repository.receiveItem(itemId,qty,reasons.getOrDefault(itemId,""));
        }
        repository.markReceived(id,s.accountId,mismatch);return mismatch;
    }
    @Transactional
    public void resolveDifference(String username,long id){Scope s=scope(username);lockAccessible(id,s);Map<String,Object> h=repository.lockHeader(id);requireStatus(h,"CHO_XU_LY_CHENH_LECH");repository.resolveDifference(id);}

    @Transactional
    public boolean receiveAtWarehouse(String username,long id,Map<Long,BigDecimal> received,Map<Long,String> reasons){
        Map<String,Object> h=repository.lockHeader(id);
        if(h==null) throw new IllegalArgumentException("KhÃ´ng tÃ¬m tháº¥y phiáº¿u Ä‘iá»u chuyá»ƒn.");
        long target=((Number)h.get("ma_kho_nhan")).longValue();
        List<Long> assigned=repository.assignedWarehouseIds(username,"WAREHOUSE_STAFF");
        if(assigned.isEmpty()) assigned=repository.assignedWarehouseIds(username,"WAREHOUSE_MANAGER");
        if(!assigned.contains(target)) throw new AccessDeniedException("TÃ i khoáº£n khÃ´ng Ä‘Æ°á»£c phÃ¢n cÃ´ng táº¡i kho nháº­n cÃ»a phiáº¿u nÃ y.");
        requireStatus(h,"DANG_VAN_CHUYEN");
        List<Map<String,Object>> items=repository.lockItems(id);
        if(received==null||received.size()!=items.size()) throw new IllegalArgumentException("Vui lÃ²ng nháº­p sá»‘ lÆ°á»£ng thá»±c nháº­n cho táº¥t cáº£ máº·t hÃ ng.");
        boolean mismatch=false; String voucher=String.valueOf(h.get("so_phieu")); long account=repository.accountId(username);
        for(Map<String,Object> item:items){long itemId=((Number)item.get("ma_ct_dieu_chuyen")).longValue();BigDecimal qty=received.get(itemId);BigDecimal sent=(BigDecimal)item.get("so_luong_xuat");if(qty==null||qty.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Sá»‘ lÆ°á»£ng thá»±c nháº­n khÃ´ng há»£p lá»‡.");String reason=reasons==null?"":reasons.getOrDefault(itemId,"").trim();if(qty.compareTo(sent)!=0){mismatch=true;if(reason.isBlank())throw new IllegalArgumentException("Nháº­n lá»‡ch sá»‘ lÆ°á»£ng pháº£i ghi lÃ½ do.");}Long lot=item.get("ma_lo_hang")==null?null:((Number)item.get("ma_lo_hang")).longValue();long product=((Number)item.get("ma_san_pham")).longValue();Long destLot=lot==null?null:repository.findOrCreateDestinationLot(lot,target);if(qty.compareTo(BigDecimal.ZERO)>0){repository.addStock(target,product,destLot,qty);BigDecimal after=repository.lockStock(target,product,destLot);repository.movement(target,product,destLot,"NHAP",qty,after,voucher);}repository.receiveItem(itemId,qty,reason);}
        repository.markReceived(id,account,mismatch);return mismatch;
    }
    private void lockAccessible(long id,Scope s){Map<String,Object> h=repository.header(id,s.all,s.areas);if(h==null)throw new AccessDeniedException("Phiếu không tồn tại hoặc nằm ngoài phạm vi quản lý.");}
    private void ensureWarehouseInScope(Map<String,Object> w,Scope s){if(w==null)throw new IllegalArgumentException("Kho không tồn tại hoặc đang ngừng hoạt động.");long area=((Number)w.get("ma_khu_vuc")).longValue();if(!s.all&&!s.areas.contains(area))throw new AccessDeniedException("Kho nằm ngoài khu vực được phân quyền.");}
    private void requireStatus(Map<String,Object> h,String expected){if(h==null)throw new IllegalArgumentException("Không tìm thấy phiếu điều phối.");if(!expected.equals(String.valueOf(h.get("trang_thai"))))throw new IllegalStateException("Phiếu không ở trạng thái phù hợp để thực hiện thao tác này.");}
    private record Scope(boolean all,List<Long> areas,long accountId){}
}
