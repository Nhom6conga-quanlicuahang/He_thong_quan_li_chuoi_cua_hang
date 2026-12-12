package com.nhom6conga.foodchain.modules.chain.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@Repository
public class ChainManagementRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public ChainManagementRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private MapSqlParameterSource scopeParams(boolean all, List<Long> areas) {
        return new MapSqlParameterSource()
                .addValue("xemToanChuoi", all)
                .addValue("maKhuVucList", areas == null || areas.isEmpty() ? List.of(-1L) : areas);
    }

    public List<Map<String, Object>> getInventory(boolean all, List<Long> areas, String keyword) {
        String sql = """
            SELECT
                kv.ten_khu_vuc AS tenKhuVuc,
                ch.ten_cua_hang AS tenCuaHang,
                k.ten_kho AS tenKho,
                sp.ma_san_pham_code AS maSanPham,
                sp.ten_san_pham AS tenSanPham,
                dv.ten_don_vi AS donVi,
                COALESCE(SUM(tk.so_luong), 0) AS soLuongTon,
                sp.muc_ton_toi_thieu AS mucTonToiThieu,
                DATE_FORMAT(MIN(CASE
                    WHEN tk.so_luong > 0 THEN lh.han_su_dung
                    ELSE NULL
                END), '%d/%m/%Y') AS hanSuDungGanNhat,
                CASE
                    WHEN MIN(CASE WHEN tk.so_luong > 0 THEN lh.han_su_dung END) < CURRENT_DATE
                        THEN 'HET_HAN'
                    WHEN MIN(CASE WHEN tk.so_luong > 0 THEN lh.han_su_dung END)
                         <= DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY)
                        THEN 'SAP_HET_HAN'
                    WHEN COALESCE(SUM(tk.so_luong), 0) <= sp.muc_ton_toi_thieu
                        THEN 'TON_THAP'
                    ELSE 'BINH_THUONG'
                END AS tinhTrang
            FROM ton_kho tk
            JOIN kho k ON tk.ma_kho = k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc = kv.ma_khu_vuc
            JOIN san_pham sp ON tk.ma_san_pham = sp.ma_san_pham
            JOIN don_vi_tinh dv ON sp.ma_don_vi = dv.ma_don_vi
            LEFT JOIN lo_hang lh ON tk.ma_lo_hang = lh.ma_lo_hang
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
              AND (
                    :keyword = ''
                    OR sp.ma_san_pham_code LIKE CONCAT('%', :keyword, '%')
                    OR sp.ten_san_pham LIKE CONCAT('%', :keyword, '%')
                    OR ch.ten_cua_hang LIKE CONCAT('%', :keyword, '%')
                    OR k.ten_kho LIKE CONCAT('%', :keyword, '%')
                  )
            GROUP BY
                kv.ma_khu_vuc, kv.ten_khu_vuc,
                ch.ma_cua_hang, ch.ten_cua_hang,
                k.ma_kho, k.ten_kho,
                sp.ma_san_pham, sp.ma_san_pham_code,
                sp.ten_san_pham, dv.ten_don_vi, sp.muc_ton_toi_thieu
            ORDER BY kv.ten_khu_vuc, ch.ten_cua_hang, sp.ten_san_pham
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("keyword", keyword == null ? "" : keyword.trim());
        return jdbc.queryForList(sql, params);
    }

    public List<Map<String, Object>> getTransfers(boolean all, List<Long> areas,
                                                   LocalDateTime from, LocalDateTime to,
                                                   String status, String keyword) {
        String sql = """
            SELECT dc.ma_dieu_chuyen AS maDieuChuyen,
                   dc.so_phieu AS soPhieu,
                   DATE_FORMAT(dc.tao_luc, '%d/%m/%Y %H:%i') AS taoLuc,
                   kvx.ten_khu_vuc AS khuVucXuat, chx.ten_cua_hang AS cuaHangXuat,
                   kx.ten_kho AS khoXuat, kkn.ten_khu_vuc AS khuVucNhan,
                   chn.ten_cua_hang AS cuaHangNhan, kn.ten_kho AS khoNhan,
                   tk.ten_dang_nhap AS nguoiTao, dc.trang_thai AS trangThai,
                   dc.ghi_chu AS ghiChu,
                   (SELECT COUNT(*) FROM ct_dieu_chuyen ct
                    WHERE ct.ma_dieu_chuyen=dc.ma_dieu_chuyen) AS soDongHang
            FROM phieu_dieu_chuyen dc
            JOIN kho kx ON dc.ma_kho_xuat=kx.ma_kho
            JOIN cua_hang chx ON kx.ma_cua_hang=chx.ma_cua_hang
            JOIN khu_vuc kvx ON chx.ma_khu_vuc=kvx.ma_khu_vuc
            JOIN kho kn ON dc.ma_kho_nhan=kn.ma_kho
            JOIN cua_hang chn ON kn.ma_cua_hang=chn.ma_cua_hang
            JOIN khu_vuc kkn ON chn.ma_khu_vuc=kkn.ma_khu_vuc
            JOIN tai_khoan tk ON dc.ma_yeu_cau_boi=tk.ma_tai_khoan
            WHERE dc.tao_luc >= :fromDate AND dc.tao_luc < :toDate
              AND (:trangThai = '' OR dc.trang_thai = :trangThai)
              AND (:keyword = '' OR dc.so_phieu LIKE CONCAT('%', :keyword, '%')
                   OR kx.ten_kho LIKE CONCAT('%', :keyword, '%')
                   OR kn.ten_kho LIKE CONCAT('%', :keyword, '%')
                   OR chx.ten_cua_hang LIKE CONCAT('%', :keyword, '%')
                   OR chn.ten_cua_hang LIKE CONCAT('%', :keyword, '%')
                   OR tk.ten_dang_nhap LIKE CONCAT('%', :keyword, '%'))
              AND (:xemToanChuoi = TRUE OR kvx.ma_khu_vuc IN (:maKhuVucList)
                   OR kkn.ma_khu_vuc IN (:maKhuVucList))
            ORDER BY dc.tao_luc DESC, dc.ma_dieu_chuyen DESC
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("fromDate", from)
                .addValue("toDate", to)
                .addValue("trangThai", status == null ? "" : status)
                .addValue("keyword", keyword == null ? "" : keyword.trim());
        return jdbc.queryForList(sql, params);
    }

    /** Trả về thông tin phiếu nếu phiếu thuộc phạm vi quản lý của tài khoản. */
    public Map<String, Object> getTransferDetailHeader(long transferId, boolean all, List<Long> areas) {
        String sql = """
            SELECT dc.ma_dieu_chuyen AS maDieuChuyen, dc.so_phieu AS soPhieu,
                   DATE_FORMAT(dc.tao_luc, '%d/%m/%Y %H:%i:%s') AS taoLuc,
                   DATE_FORMAT(dc.xuat_luc, '%d/%m/%Y %H:%i:%s') AS xuatLuc,
                   DATE_FORMAT(dc.nhan_luc, '%d/%m/%Y %H:%i:%s') AS nhanLuc,
                   kvx.ten_khu_vuc AS khuVucXuat, chx.ten_cua_hang AS cuaHangXuat,
                   kx.ma_kho_code AS maKhoXuat, kx.ten_kho AS khoXuat,
                   kkn.ten_khu_vuc AS khuVucNhan, chn.ten_cua_hang AS cuaHangNhan,
                   kn.ma_kho_code AS maKhoNhan, kn.ten_kho AS khoNhan,
                   yc.ten_dang_nhap AS nguoiTao,
                   COALESCE(duyet.ten_dang_nhap, '-') AS nguoiDuyet,
                   COALESCE(xuat.ten_dang_nhap, '-') AS nguoiXuat,
                   COALESCE(nhan.ten_dang_nhap, '-') AS nguoiNhan,
                   dc.trang_thai AS trangThai, dc.ghi_chu AS ghiChu
            FROM phieu_dieu_chuyen dc
            JOIN kho kx ON dc.ma_kho_xuat=kx.ma_kho
            JOIN cua_hang chx ON kx.ma_cua_hang=chx.ma_cua_hang
            JOIN khu_vuc kvx ON chx.ma_khu_vuc=kvx.ma_khu_vuc
            JOIN kho kn ON dc.ma_kho_nhan=kn.ma_kho
            JOIN cua_hang chn ON kn.ma_cua_hang=chn.ma_cua_hang
            JOIN khu_vuc kkn ON chn.ma_khu_vuc=kkn.ma_khu_vuc
            JOIN tai_khoan yc ON dc.ma_yeu_cau_boi=yc.ma_tai_khoan
            LEFT JOIN tai_khoan duyet ON dc.ma_duyet_boi=duyet.ma_tai_khoan
            LEFT JOIN tai_khoan xuat ON dc.ma_xuat_boi=xuat.ma_tai_khoan
            LEFT JOIN tai_khoan nhan ON dc.ma_nhan_boi=nhan.ma_tai_khoan
            WHERE dc.ma_dieu_chuyen=:transferId
              AND (:xemToanChuoi=TRUE OR kvx.ma_khu_vuc IN (:maKhuVucList)
                   OR kkn.ma_khu_vuc IN (:maKhuVucList))
            """;
        List<Map<String, Object>> rows = jdbc.queryForList(sql,
                scopeParams(all, areas).addValue("transferId", transferId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Chi tiết từng mặt hàng trong phiếu; chỉ gọi sau khi đã kiểm tra phạm vi phiếu. */
    public List<Map<String, Object>> getTransferDetailItems(long transferId) {
        String sql = """
            SELECT sp.ma_san_pham_code AS maSanPham, sp.ten_san_pham AS tenSanPham,
                   dv.ten_don_vi AS donVi, lh.ma_lo_code AS maLoHang,
                   DATE_FORMAT(lh.han_su_dung, '%d/%m/%Y') AS hanSuDung,
                   ct.so_luong_xuat AS soLuongXuat,
                   ct.so_luong_nhan AS soLuongNhan,
                   CASE WHEN ct.so_luong_nhan IS NULL THEN NULL
                        ELSE ct.so_luong_nhan - ct.so_luong_xuat END AS chenhLech,
                   ct.ly_do_chenh_lech AS lyDoChenhLech
            FROM ct_dieu_chuyen ct
            JOIN san_pham sp ON ct.ma_san_pham=sp.ma_san_pham
            JOIN don_vi_tinh dv ON sp.ma_don_vi=dv.ma_don_vi
            LEFT JOIN lo_hang lh ON ct.ma_lo_hang=lh.ma_lo_hang
            WHERE ct.ma_dieu_chuyen=:transferId
            ORDER BY sp.ten_san_pham, ct.ma_ct_dieu_chuyen
            """;
        return jdbc.queryForList(sql, new MapSqlParameterSource("transferId", transferId));
    }

    public List<Map<String, Object>> getPrices(boolean all, List<Long> areas) {
        String sql = """
            SELECT ls.ma_lich_su_gia AS maLichSuGia, sp.ma_san_pham_code AS maSanPham,
                   sp.ten_san_pham AS tenSanPham, ls.gia_cu AS giaCu,
                   ls.gia_moi AS giaMoi, DATE_FORMAT(ls.hieu_luc_tu, '%d/%m/%Y %H:%i') AS hieuLucTu,
                   ls.ly_do AS lyDo, ls.trang_thai AS trangThai,
                   tk.ten_dang_nhap AS nguoiTao,
                   COALESCE(duyet.ten_dang_nhap, '-') AS nguoiPheDuyet,
                   DATE_FORMAT(ls.tao_luc, '%d/%m/%Y %H:%i') AS taoLuc
            FROM lich_su_gia_ban ls
            JOIN san_pham sp ON ls.ma_san_pham=sp.ma_san_pham
            JOIN tai_khoan tk ON ls.tao_boi=tk.ma_tai_khoan
            LEFT JOIN tai_khoan duyet ON ls.phe_duyet_boi=duyet.ma_tai_khoan
            WHERE (:xemToanChuoi = TRUE OR EXISTS (
                SELECT 1 FROM ton_kho t JOIN kho k ON t.ma_kho=k.ma_kho
                JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
                WHERE t.ma_san_pham=sp.ma_san_pham AND ch.ma_khu_vuc IN (:maKhuVucList)))
            ORDER BY ls.tao_luc DESC
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }
    // Danh sách sản phẩm được phép đề xuất thay đổi giá
    public List<Map<String, Object>> getProductsForPrice(boolean all, List<Long> areas) {
        String sql = """
            SELECT sp.ma_san_pham AS maSanPham,
                   sp.ma_san_pham_code AS maSanPhamCode,
                   sp.ten_san_pham AS tenSanPham,
                   sp.gia_ban AS giaHienTai
            FROM san_pham sp
            WHERE sp.trang_thai = 'DANG_KINH_DOANH'
              AND (:xemToanChuoi = TRUE OR EXISTS (
                  SELECT 1
                  FROM ton_kho t
                  JOIN kho k ON t.ma_kho = k.ma_kho
                  JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                  WHERE t.ma_san_pham = sp.ma_san_pham
                    AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            ORDER BY sp.ten_san_pham
            """;

        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    // Lấy thông tin sản phẩm và giá hiện tại, đồng thời kiểm tra phạm vi quản lý
    public Map<String, Object> getProductForPrice(
            long productId, boolean all, List<Long> areas) {

        String sql = """
            SELECT sp.ma_san_pham AS maSanPham,
                   sp.ma_san_pham_code AS maSanPhamCode,
                   sp.ten_san_pham AS tenSanPham,
                   sp.gia_ban AS giaHienTai
            FROM san_pham sp
            WHERE sp.ma_san_pham = :productId
              AND sp.trang_thai = 'DANG_KINH_DOANH'
              AND (:xemToanChuoi = TRUE OR EXISTS (
                  SELECT 1
                  FROM ton_kho t
                  JOIN kho k ON t.ma_kho = k.ma_kho
                  JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                  WHERE t.ma_san_pham = sp.ma_san_pham
                    AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            """;

        List<Map<String, Object>> rows = jdbc.queryForList(
                sql,
                scopeParams(all, areas).addValue("productId", productId)
        );

        return rows.isEmpty() ? null : rows.get(0);
    }

    // Lấy mã tài khoản từ tên đăng nhập
    public Long getAccountId(String username) {
        String sql = """
            SELECT ma_tai_khoan
            FROM tai_khoan
            WHERE ten_dang_nhap = :username
            """;

        return jdbc.queryForObject(
                sql,
                new MapSqlParameterSource("username", username),
                Long.class
        );
    }

    // Kiểm tra sản phẩm đã có đề xuất chưa xử lý hoặc đã duyệt nhưng chưa đến hạn chưa
    public boolean hasOpenPriceProposal(long productId) {
        String sql = """
            SELECT COUNT(*)
            FROM lich_su_gia_ban ls
            JOIN san_pham sp ON ls.ma_san_pham = sp.ma_san_pham
            WHERE ls.ma_san_pham = :productId
              AND (
                  ls.trang_thai = 'CHO_DUYET'
                  OR (
                      ls.trang_thai = 'DA_DUYET'
                      AND (
                          ls.hieu_luc_tu > NOW()
                          OR sp.gia_ban = ls.gia_cu
                      )
                  )
              )
            """;

        Integer count = jdbc.queryForObject(
                sql,
                new MapSqlParameterSource("productId", productId),
                Integer.class
        );

        return count != null && count > 0;
    }

    // Tạo đề xuất thay đổi giá
    public int insertPriceProposal(
            long productId,
            BigDecimal oldPrice,
            BigDecimal newPrice,
            LocalDateTime effectiveAt,
            String reason,
            long creatorId) {

        String sql = """
            INSERT INTO lich_su_gia_ban (
                ma_san_pham,
                gia_cu,
                gia_moi,
                hieu_luc_tu,
                ly_do,
                tao_boi,
                trang_thai
            )
            VALUES (
                :productId,
                :oldPrice,
                :newPrice,
                :effectiveAt,
                :reason,
                :creatorId,
                'CHO_DUYET'
            )
            """;

        return jdbc.update(sql, new MapSqlParameterSource()
                .addValue("productId", productId)
                .addValue("oldPrice", oldPrice)
                .addValue("newPrice", newPrice)
                .addValue("effectiveAt", effectiveAt)
                .addValue("reason", reason)
                .addValue("creatorId", creatorId));
    }

    // Lấy đề xuất để xử lý, đồng thời kiểm tra sản phẩm thuộc phạm vi quản lý
    public Map<String, Object> getPriceProposalForAction(
            long proposalId, boolean all, List<Long> areas) {

        String sql = """
            SELECT ls.ma_lich_su_gia AS maLichSuGia,
                   ls.ma_san_pham AS maSanPham,
                   ls.gia_cu AS giaCu,
                   ls.gia_moi AS giaMoi,
                   ls.tao_boi AS nguoiTaoId,
                   ls.trang_thai AS trangThai
            FROM lich_su_gia_ban ls
            JOIN san_pham sp ON ls.ma_san_pham = sp.ma_san_pham
            WHERE ls.ma_lich_su_gia = :proposalId
              AND (:xemToanChuoi = TRUE OR EXISTS (
                  SELECT 1
                  FROM ton_kho t
                  JOIN kho k ON t.ma_kho = k.ma_kho
                  JOIN cua_hang ch ON k.ma_cua_hang = ch.ma_cua_hang
                  WHERE t.ma_san_pham = sp.ma_san_pham
                    AND ch.ma_khu_vuc IN (:maKhuVucList)
              ))
            FOR UPDATE
            """;

        List<Map<String, Object>> rows = jdbc.queryForList(
                sql,
                scopeParams(all, areas).addValue("proposalId", proposalId)
        );

        return rows.isEmpty() ? null : rows.get(0);
    }

    // Phê duyệt hoặc từ chối đề xuất đang chờ
    public int updatePriceProposalStatus(
            long proposalId, long approverId, String status) {

        String sql = """
            UPDATE lich_su_gia_ban
            SET trang_thai = :status,
                phe_duyet_boi = :approverId
            WHERE ma_lich_su_gia = :proposalId
              AND trang_thai = 'CHO_DUYET'
            """;

        return jdbc.update(sql, new MapSqlParameterSource()
                .addValue("proposalId", proposalId)
                .addValue("approverId", approverId)
                .addValue("status", status));
    }

    // Áp dụng giá đã duyệt khi đến thời gian hiệu lực.
    // Chỉ cập nhật nếu giá hiện tại vẫn bằng giá cũ để tránh áp dụng lặp.
    public int applyDueApprovedPrices() {
        String sql = """
            SELECT ls.ma_san_pham AS maSanPham,
                   ls.gia_cu AS giaCu,
                   ls.gia_moi AS giaMoi
            FROM lich_su_gia_ban ls
            JOIN san_pham sp ON ls.ma_san_pham = sp.ma_san_pham
            WHERE ls.trang_thai = 'DA_DUYET'
              AND ls.hieu_luc_tu <= NOW()
              AND sp.gia_ban = ls.gia_cu
            ORDER BY ls.hieu_luc_tu, ls.ma_lich_su_gia
            """;

        List<Map<String, Object>> duePrices = jdbc.queryForList(
                sql, new MapSqlParameterSource()
        );

        String updateSql = """
            UPDATE san_pham
            SET gia_ban = :newPrice
            WHERE ma_san_pham = :productId
              AND gia_ban = :oldPrice
            """;

        int updated = 0;

        for (Map<String, Object> item : duePrices) {
            updated += jdbc.update(updateSql, new MapSqlParameterSource()
                    .addValue("productId", item.get("maSanPham"))
                    .addValue("oldPrice", item.get("giaCu"))
                    .addValue("newPrice", item.get("giaMoi")));
        }

        return updated;
    }
    public List<Map<String, Object>> getPromotions(boolean all, List<Long> areas) {
        String sql = """
            SELECT km.ma_khuyen_mai_code AS maKhuyenMai, km.ten_khuyen_mai AS tenKhuyenMai,
                   km.loai_giam AS loaiGiam, km.gia_tri_giam AS giaTriGiam,
                   km.don_toi_thieu AS donToiThieu, km.ngan_sach AS nganSach,
                   DATE_FORMAT(km.bat_dau, '%d/%m/%Y %H:%i') AS batDau,
                   DATE_FORMAT(km.ket_thuc, '%d/%m/%Y %H:%i') AS ketThuc,
                   km.trang_thai AS trangThai, tk.ten_dang_nhap AS nguoiTao,
                   COALESCE(COUNT(DISTINCT ks.ma_san_pham),0) AS soSanPham
            FROM chuong_trinh_khuyen_mai km
            JOIN tai_khoan tk ON km.nguoi_tao=tk.ma_tai_khoan
            LEFT JOIN km_san_pham ks ON km.ma_khuyen_mai=ks.ma_khuyen_mai
            WHERE (:xemToanChuoi = TRUE OR EXISTS (
                SELECT 1 FROM km_san_pham ksp JOIN ton_kho t ON ksp.ma_san_pham=t.ma_san_pham
                JOIN kho k ON t.ma_kho=k.ma_kho JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
                WHERE ksp.ma_khuyen_mai=km.ma_khuyen_mai AND ch.ma_khu_vuc IN (:maKhuVucList)))
            GROUP BY km.ma_khuyen_mai, km.ma_khuyen_mai_code, km.ten_khuyen_mai,
                     km.loai_giam, km.gia_tri_giam, km.don_toi_thieu, km.ngan_sach,
                     km.bat_dau, km.ket_thuc, km.trang_thai, tk.ten_dang_nhap
            ORDER BY km.bat_dau DESC
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getPurchaseRequests(boolean all, List<Long> areas) {
        String sql = """
            SELECT dn.so_de_nghi AS soDeNghi, DATE_FORMAT(dn.ngay_de_nghi, '%d/%m/%Y %H:%i') AS ngayDeNghi,
                   kv.ten_khu_vuc AS tenKhuVuc, ch.ten_cua_hang AS tenCuaHang,
                   k.ten_kho AS tenKho, tk.ten_dang_nhap AS nguoiDeNghi,
                   dn.trang_thai AS trangThai, dn.ly_do AS lyDo,
                   COUNT(ct.ma_ct_de_nghi) AS soDongHang,
                   COALESCE(SUM(ct.so_luong_de_nghi),0) AS tongSoLuong
            FROM de_nghi_nhap_hang dn
            JOIN kho k ON dn.ma_kho=k.ma_kho
            JOIN cua_hang ch ON k.ma_cua_hang=ch.ma_cua_hang
            JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            JOIN tai_khoan tk ON dn.ma_nguoi_de_nghi=tk.ma_tai_khoan
            LEFT JOIN ct_de_nghi_nhap ct ON dn.ma_de_nghi=ct.ma_de_nghi
            WHERE (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            GROUP BY dn.ma_de_nghi, dn.so_de_nghi, dn.ngay_de_nghi, kv.ten_khu_vuc,
                     ch.ten_cua_hang, k.ten_kho, tk.ten_dang_nhap, dn.trang_thai, dn.ly_do
            ORDER BY dn.ngay_de_nghi DESC
            """;
        return jdbc.queryForList(sql, scopeParams(all, areas));
    }

    public List<Map<String, Object>> getOperations(boolean all, List<Long> areas,
                                                    LocalDateTime from, LocalDateTime to) {
        String sql = """
            SELECT DATE_FORMAT(nk.tao_luc, '%d/%m/%Y %H:%i:%s') AS taoLuc, COALESCE(tk.ten_dang_nhap,'Hệ thống') AS taiKhoan,
                   nk.hanh_dong AS hanhDong, nk.doi_tuong AS doiTuong,
                   nk.ma_doi_tuong AS maDoiTuong, nk.dia_chi_ip AS diaChiIp,
                   ch.ten_cua_hang AS tenCuaHang, kv.ten_khu_vuc AS tenKhuVuc
            FROM nhat_ky_hoat_dong nk
            LEFT JOIN tai_khoan tk ON nk.ma_tai_khoan=tk.ma_tai_khoan
            LEFT JOIN nhan_vien nv ON tk.ma_nhan_vien=nv.ma_nhan_vien
            LEFT JOIN cua_hang ch ON nv.ma_cua_hang=ch.ma_cua_hang
            LEFT JOIN khu_vuc kv ON ch.ma_khu_vuc=kv.ma_khu_vuc
            WHERE nk.tao_luc >= :fromDate AND nk.tao_luc < :toDate
              AND (:xemToanChuoi = TRUE OR kv.ma_khu_vuc IN (:maKhuVucList))
            ORDER BY nk.tao_luc DESC LIMIT 500
            """;
        MapSqlParameterSource params = scopeParams(all, areas)
                .addValue("fromDate", from).addValue("toDate", to);
        return jdbc.queryForList(sql, params);
    }
}
