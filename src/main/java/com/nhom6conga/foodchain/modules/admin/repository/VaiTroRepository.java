package com.nhom6conga.foodchain.modules.admin.repository;

import com.nhom6conga.foodchain.modules.admin.entity.VaiTro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VaiTroRepository extends JpaRepository<VaiTro, Long> {
    List<VaiTro> findByTrangThaiOrderByTenVaiTroAsc(String trangThai);

    boolean existsByMaVaiTroCode(String maVaiTroCode);

    java.util.Optional<VaiTro> findByMaVaiTroCodeAndTrangThai(String maVaiTroCode, String trangThai);

    @Query(value = """
            SELECT vt.ma_vai_tro AS maVaiTro,
                   vt.ma_vai_tro_code AS maVaiTroCode,
                   vt.ten_vai_tro AS tenVaiTro,
                   vt.mo_ta AS moTa,
                   vt.he_thong AS heThong,
                   vt.trang_thai AS trangThai,
                   COALESCE(
                       GROUP_CONCAT(q.ten_quyen ORDER BY q.ten_quyen SEPARATOR ', '),
                       'Chưa được gán quyền'
                   ) AS danhSachQuyen
            FROM vai_tro vt
            LEFT JOIN vai_tro_quyen vtq ON vtq.ma_vai_tro = vt.ma_vai_tro
            LEFT JOIN quyen q ON q.ma_quyen = vtq.ma_quyen
            GROUP BY vt.ma_vai_tro, vt.ma_vai_tro_code, vt.ten_vai_tro,
                     vt.mo_ta, vt.he_thong, vt.trang_thai
            ORDER BY vt.he_thong DESC, vt.ten_vai_tro ASC
            """, nativeQuery = true)
    List<VaiTroQuyenTongQuan> findRolePermissionOverview();
}
