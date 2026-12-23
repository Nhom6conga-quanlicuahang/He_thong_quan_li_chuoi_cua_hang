package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class ChainTransfersRepository {
    private final NamedParameterJdbcTemplate jdbc;
    public ChainTransfersRepository(NamedParameterJdbcTemplate jdbc){this.jdbc=jdbc;}
    private MapSqlParameterSource scope(boolean all,List<Long> areas){return new MapSqlParameterSource().addValue("all",all).addValue("areas",areas==null||areas.isEmpty()?List.of(-1L):areas);}

    public List<Map<String,Object>> list(boolean all,List<Long> areas,LocalDate from,LocalDate to,String status,String keyword){
        String sql="""
          SELECT dc.ma_dieu_chuyen AS maDieuChuyen,dc.so_phieu AS soPhieu,
          DATE_FORMAT(dc.tao_luc,'%d/%m/%Y %H:%i') AS taoLuc,
          kvx.ten_khu_vuc AS khuVucXuat,chx.ten_cua_hang AS cuaHangXuat,kx.ten_kho AS khoXuat,
          kkn.ten_khu_vuc AS khuVucNhan,chn.ten_cua_hang AS cuaHangNhan,kn.ten_kho AS khoNhan,
          tk.ten_dang_nhap AS nguoiTao,dc.trang_thai AS trangThai,dc.ghi_chu AS ghiChu,
          (SELECT COUNT(*) FROM ct_dieu_chuyen ct WHERE ct.ma_dieu_chuyen=dc.ma_dieu_chuyen) AS soDongHang
          FROM phieu_dieu_chuyen dc JOIN kho kx ON dc.ma_kho_xuat=kx.ma_kho
          JOIN cua_hang chx ON kx.ma_cua_hang=chx.ma_cua_hang JOIN khu_vuc kvx ON chx.ma_khu_vuc=kvx.ma_khu_vuc
          JOIN kho kn ON dc.ma_kho_nhan=kn.ma_kho JOIN cua_hang chn ON kn.ma_cua_hang=chn.ma_cua_hang
          JOIN khu_vuc kkn ON chn.ma_khu_vuc=kkn.ma_khu_vuc JOIN tai_khoan tk ON dc.ma_yeu_cau_boi=tk.ma_tai_khoan
          WHERE dc.tao_luc>=:fromDate AND dc.tao_luc<:toDate AND (:status='' OR dc.trang_thai=:status)
          AND (:keyword='' OR dc.so_phieu LIKE CONCAT('%',:keyword,'%') OR kx.ten_kho LIKE CONCAT('%',:keyword,'%')
          OR kn.ten_kho LIKE CONCAT('%',:keyword,'%') OR chx.ten_cua_hang LIKE CONCAT('%',:keyword,'%')
          OR chn.ten_cua_hang LIKE CONCAT('%',:keyword,'%'))
          AND (:all=TRUE OR kvx.ma_khu_vuc IN (:areas) OR kkn.ma_khu_vuc IN (:areas))
          ORDER BY dc.tao_luc DESC,dc.ma_dieu_chuyen DESC
          """;
        return jdbc.queryForList(sql,scope(all,areas).addValue("fromDate",from.atStartOfDay()).addValue("toDate",to.plusDays(1).atStartOfDay()).addValue("status",status==null?"":status).addValue("keyword",keyword==null?"":keyword.trim()));
    }
    public Map<String,Object> header(long id,boolean all,List<Long> areas){
        String sql="""
          SELECT dc.ma_dieu_chuyen AS maDieuChuyen,dc.so_phieu AS soPhieu,
          DATE_FORMAT(dc.tao_luc,'%d/%m/%Y %H:%i:%s') AS taoLuc,DATE_FORMAT(dc.xuat_luc,'%d/%m/%Y %H:%i:%s') AS xuatLuc,
          DATE_FORMAT(dc.nhan_luc,'%d/%m/%Y %H:%i:%s') AS nhanLuc,kvx.ten_khu_vuc AS khuVucXuat,chx.ten_cua_hang AS cuaHangXuat,
          kx.ma_kho_code AS maKhoXuat,kx.ma_kho AS idKhoXuat,kx.ten_kho AS khoXuat,kkn.ten_khu_vuc AS khuVucNhan,
          chn.ten_cua_hang AS cuaHangNhan,kn.ma_kho_code AS maKhoNhan,kn.ma_kho AS idKhoNhan,kn.ten_kho AS khoNhan,
          yc.ten_dang_nhap AS nguoiTao,COALESCE(dv.ten_dang_nhap,'-') AS nguoiDuyet,
          COALESCE(xv.ten_dang_nhap,'-') AS nguoiXuat,COALESCE(nv.ten_dang_nhap,'-') AS nguoiNhan,
          dc.trang_thai AS trangThai,dc.ghi_chu AS ghiChu
          FROM phieu_dieu_chuyen dc JOIN kho kx ON dc.ma_kho_xuat=kx.ma_kho JOIN cua_hang chx ON kx.ma_cua_hang=chx.ma_cua_hang
          JOIN khu_vuc kvx ON chx.ma_khu_vuc=kvx.ma_khu_vuc JOIN kho kn ON dc.ma_kho_nhan=kn.ma_kho
          JOIN cua_hang chn ON kn.ma_cua_hang=chn.ma_cua_hang JOIN khu_vuc kkn ON chn.ma_khu_vuc=kkn.ma_khu_vuc
          JOIN tai_khoan yc ON dc.ma_yeu_cau_boi=yc.ma_tai_khoan LEFT JOIN tai_khoan dv ON dc.ma_duyet_boi=dv.ma_tai_khoan
          LEFT JOIN tai_khoan xv ON dc.ma_xuat_boi=xv.ma_tai_khoan LEFT JOIN tai_khoan nv ON dc.ma_nhan_boi=nv.ma_tai_khoan
          WHERE dc.ma_dieu_chuyen=:id AND (:all=TRUE OR kvx.ma_khu_vuc IN (:areas) OR kkn.ma_khu_vuc IN (:areas))
          """;
        List<Map<String,Object>> rows=jdbc.queryForList(sql,scope(all,areas).addValue("id",id));return rows.isEmpty()?null:rows.get(0);
    }
    public List<Map<String,Object>> items(long id){List<Map<String,Object>> rows=jdbc.queryForList("""
      SELECT ct.ma_ct_dieu_chuyen AS maCtDieuChuyen,sp.ma_san_pham_code AS maSanPham,sp.ma_san_pham AS idSanPham,
      sp.ten_san_pham AS tenSanPham,dv.ten_don_vi AS donVi,lh.ma_lo_code AS maLoHang,lh.han_su_dung AS hanSuDungDate,
      DATE_FORMAT(lh.han_su_dung,'%d/%m/%Y') AS hanSuDung,ct.so_luong_xuat AS soLuongXuat,ct.so_luong_nhan AS soLuongNhan,
      CASE WHEN ct.so_luong_nhan IS NULL THEN NULL ELSE ct.so_luong_nhan-ct.so_luong_xuat END AS chenhLech,
      ct.ly_do_chenh_lech AS lyDoChenhLech FROM ct_dieu_chuyen ct JOIN san_pham sp ON ct.ma_san_pham=sp.ma_san_pham
      JOIN don_vi_tinh dv ON sp.ma_don_vi=dv.ma_don_vi LEFT JOIN lo_hang lh ON ct.ma_lo_hang=lh.ma_lo_hang
      WHERE ct.ma_dieu_chuyen=:id ORDER BY sp.ten_san_pham,ct.ma_ct_dieu_chuyen
        """,Map.of("id",id));rows.forEach(row->{for(String field:List.of("soLuongXuat","soLuongNhan","chenhLech")){Object value=row.get(field);if(value instanceof BigDecimal number)row.put(field,number.stripTrailingZeros().toPlainString());}});return rows;}
    public List<Map<String,Object>> warehouses(boolean all,List<Long> areas){return jdbc.queryForList("""
      SELECT k.ma_kho AS id,k.ten_kho AS tenKho,k.ma_kho_code AS maKho,ch.ten_cua_hang AS cuaHang,kv.ten_khu_vuc AS khuVuc
      FROM kho k JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
      WHERE k.trang_thai='HOAT_DONG' AND (:all=TRUE OR kv.ma_khu_vuc IN (:areas)) ORDER BY kv.ten_khu_vuc,ch.ten_cua_hang
      """,scope(all,areas));}
    public List<Map<String,Object>> sourceStock(long warehouse,boolean all,List<Long> areas){return jdbc.queryForList("""
      SELECT tk.ma_san_pham AS idSanPham,tk.ma_lo_hang AS idLoHang,sp.ma_san_pham_code AS maSanPham,
      sp.ten_san_pham AS tenSanPham,dv.ten_don_vi AS donVi,lh.ma_lo_code AS maLoHang,
      DATE_FORMAT(lh.han_su_dung,'%d/%m/%Y') AS hanSuDung,tk.so_luong AS soLuongTon
      FROM ton_kho tk JOIN kho k ON tk.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
      JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc JOIN san_pham sp ON tk.ma_san_pham=sp.ma_san_pham
      JOIN don_vi_tinh dv ON sp.ma_don_vi=dv.ma_don_vi LEFT JOIN lo_hang lh ON tk.ma_lo_hang=lh.ma_lo_hang
      WHERE tk.ma_kho=:warehouse AND tk.so_luong>0 AND sp.trang_thai='DANG_KINH_DOANH'
      AND (lh.ma_lo_hang IS NULL OR ((lh.han_su_dung IS NULL OR lh.han_su_dung>=CURRENT_DATE) AND lh.trang_thai='DANG_SU_DUNG'))
      AND (:all=TRUE OR kv.ma_khu_vuc IN (:areas)) ORDER BY sp.ten_san_pham,lh.han_su_dung
      """,scope(all,areas).addValue("warehouse",warehouse));}
    public Long accountId(String username){return jdbc.queryForObject("SELECT ma_tai_khoan FROM tai_khoan WHERE ten_dang_nhap=:u AND trang_thai='HOAT_DONG'",Map.of("u",username),Long.class);}
    public List<Long> assignedWarehouseIds(String username,String role){return jdbc.query("SELECT DISTINCT tv.ma_pham_vi FROM tai_khoan tk JOIN tai_khoan_vai_tro tv ON tv.ma_tai_khoan=tk.ma_tai_khoan JOIN vai_tro vt ON vt.ma_vai_tro=tv.ma_vai_tro WHERE tk.ten_dang_nhap=:u AND tk.trang_thai='HOAT_DONG' AND vt.ma_vai_tro_code=:role AND vt.trang_thai='HOAT_DONG' AND tv.pham_vi_loai='KHO'",new MapSqlParameterSource().addValue("u",username).addValue("role",role),(rs,n)->rs.getLong(1));}
    public Map<String,Object> warehouse(long id){List<Map<String,Object>> r=jdbc.queryForList("SELECT k.ma_kho,ch.ma_khu_vuc FROM kho k JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang WHERE k.ma_kho=:id AND k.trang_thai='HOAT_DONG'",Map.of("id",id));return r.isEmpty()?null:r.get(0);}
    public long insertHeader(long source,long target,long account,String number,String note){jdbc.update("INSERT INTO phieu_dieu_chuyen(ma_kho_xuat,ma_kho_nhan,ma_yeu_cau_boi,so_phieu,trang_thai,ghi_chu) VALUES(:s,:t,:a,:n,'CHO_DUYET',:note)",new MapSqlParameterSource().addValue("s",source).addValue("t",target).addValue("a",account).addValue("n",number).addValue("note",note));return jdbc.queryForObject("SELECT LAST_INSERT_ID()",Map.of(),Long.class);}
    public void insertItem(long id,long product,Long lot,BigDecimal qty){jdbc.update("INSERT INTO ct_dieu_chuyen(ma_dieu_chuyen,ma_san_pham,ma_lo_hang,so_luong_xuat) VALUES(:id,:p,:l,:q)",new MapSqlParameterSource().addValue("id",id).addValue("p",product).addValue("l",lot).addValue("q",qty));}
    public Map<String,Object> lockHeader(long id){List<Map<String,Object>> r=jdbc.queryForList("SELECT * FROM phieu_dieu_chuyen WHERE ma_dieu_chuyen=:id FOR UPDATE",Map.of("id",id));return r.isEmpty()?null:r.get(0);}
    public void approve(long id,long account){jdbc.update("UPDATE phieu_dieu_chuyen SET trang_thai='DA_DUYET',ma_duyet_boi=:a WHERE ma_dieu_chuyen=:id AND trang_thai='CHO_DUYET'",Map.of("a",account,"id",id));}
    public void reject(long id,long account,String note){jdbc.update("UPDATE phieu_dieu_chuyen SET trang_thai='TU_CHOI',ma_duyet_boi=:a,ghi_chu=CONCAT(COALESCE(ghi_chu,''),CASE WHEN :note='' THEN '' ELSE CONCAT(' | Từ chối: ',:note) END) WHERE ma_dieu_chuyen=:id AND trang_thai='CHO_DUYET'",Map.of("a",account,"id",id,"note",note==null?"":note));}
    public List<Map<String,Object>> lockItems(long id){return jdbc.queryForList("SELECT * FROM ct_dieu_chuyen WHERE ma_dieu_chuyen=:id ORDER BY ma_ct_dieu_chuyen FOR UPDATE",Map.of("id",id));}
    public BigDecimal lockStock(long warehouse,long product,Long lot){List<BigDecimal> r=jdbc.query("SELECT tk.so_luong FROM ton_kho tk WHERE tk.ma_kho=:k AND tk.ma_san_pham=:p AND ((:l IS NULL AND tk.ma_lo_hang IS NULL) OR tk.ma_lo_hang=:l) AND (tk.ma_lo_hang IS NULL OR EXISTS (SELECT 1 FROM lo_hang lh WHERE lh.ma_lo_hang=tk.ma_lo_hang AND (lh.han_su_dung IS NULL OR lh.han_su_dung>=CURRENT_DATE) AND lh.trang_thai='DANG_SU_DUNG')) FOR UPDATE",new MapSqlParameterSource().addValue("k",warehouse).addValue("p",product).addValue("l",lot),(rs,n)->rs.getBigDecimal(1));return r.isEmpty()?BigDecimal.ZERO:r.get(0);}
    public void changeStock(long warehouse,long product,Long lot,BigDecimal delta){jdbc.update("UPDATE ton_kho SET so_luong=so_luong+:delta WHERE ma_kho=:k AND ma_san_pham=:p AND ((:l IS NULL AND ma_lo_hang IS NULL) OR ma_lo_hang=:l)",new MapSqlParameterSource().addValue("delta",delta).addValue("k",warehouse).addValue("p",product).addValue("l",lot));}
    public void addStock(long warehouse,long product,Long lot,BigDecimal qty){jdbc.update("INSERT INTO ton_kho(ma_kho,ma_san_pham,ma_lo_hang,so_luong) VALUES(:k,:p,:l,:q) ON DUPLICATE KEY UPDATE so_luong=so_luong+VALUES(so_luong)",new MapSqlParameterSource().addValue("k",warehouse).addValue("p",product).addValue("l",lot).addValue("q",qty));}
    public void movement(long warehouse,long product,Long lot,String type,BigDecimal delta,BigDecimal after,String voucher){jdbc.update("INSERT INTO bien_dong_ton_kho(ma_kho,ma_san_pham,ma_lo_hang,loai_bien_dong,so_luong_thay_doi,ton_sau,loai_chung_tu,ma_chung_tu) VALUES(:k,:p,:l,:type,:delta,:after,'DIEU_CHUYEN',:voucher)",new MapSqlParameterSource().addValue("k",warehouse).addValue("p",product).addValue("l",lot).addValue("type",type).addValue("delta",delta).addValue("after",after).addValue("voucher",voucher));}
    public void markDispatched(long id,long account){jdbc.update("UPDATE phieu_dieu_chuyen SET trang_thai='DANG_VAN_CHUYEN',ma_xuat_boi=:a,xuat_luc=NOW() WHERE ma_dieu_chuyen=:id",Map.of("a",account,"id",id));}
    public void receiveItem(long itemId,BigDecimal qty,String reason){jdbc.update("UPDATE ct_dieu_chuyen SET so_luong_nhan=:q,ly_do_chenh_lech=:r WHERE ma_ct_dieu_chuyen=:id",new MapSqlParameterSource().addValue("q",qty).addValue("r",reason).addValue("id",itemId));}
    public void markReceived(long id,long account,boolean mismatch){jdbc.update("UPDATE phieu_dieu_chuyen SET trang_thai=:status,ma_nhan_boi=:a,nhan_luc=NOW() WHERE ma_dieu_chuyen=:id",Map.of("status",mismatch?"CHO_XU_LY_CHENH_LECH":"DA_NHAN","a",account,"id",id));}

    public Long findOrCreateDestinationLot(long sourceLot,long targetWarehouse){
        List<Map<String,Object>> source=jdbc.queryForList("SELECT ma_san_pham,ma_lo_code,ngay_san_xuat,han_su_dung FROM lo_hang WHERE ma_lo_hang=:id",Map.of("id",sourceLot));
        if(source.isEmpty()) throw new IllegalArgumentException("Không tìm thấy lô hàng nguồn.");
        Map<String,Object> lot=source.get(0);
        MapSqlParameterSource p=new MapSqlParameterSource().addValue("warehouse",targetWarehouse).addValue("product",lot.get("ma_san_pham")).addValue("code",lot.get("ma_lo_code"));
        List<Long> existing=jdbc.query("SELECT ma_lo_hang FROM lo_hang WHERE ma_kho=:warehouse AND ma_san_pham=:product AND ma_lo_code=:code",p,(rs,n)->rs.getLong(1));
        if(!existing.isEmpty()) return existing.get(0);
        jdbc.update("INSERT INTO lo_hang(ma_san_pham,ma_kho,ma_lo_code,ngay_san_xuat,han_su_dung,ngay_nhap,trang_thai) VALUES(:product,:warehouse,:code,:manufactured,:expiry,:received,'DANG_SU_DUNG')",
          p.addValue("manufactured",lot.get("ngay_san_xuat")).addValue("expiry",lot.get("han_su_dung")).addValue("received",LocalDate.now()));
        return jdbc.queryForObject("SELECT ma_lo_hang FROM lo_hang WHERE ma_kho=:warehouse AND ma_san_pham=:product AND ma_lo_code=:code",p,Long.class);
    }
    public void resolveDifference(long id){jdbc.update("UPDATE phieu_dieu_chuyen SET trang_thai='DA_NHAN' WHERE ma_dieu_chuyen=:id AND trang_thai='CHO_XU_LY_CHENH_LECH'",Map.of("id",id));}
}
