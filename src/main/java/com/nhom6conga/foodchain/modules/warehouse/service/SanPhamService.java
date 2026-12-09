
package com.nhom6conga.foodchain.modules.warehouse.service;

import com.nhom6conga.foodchain.modules.warehouse.entity.SanPham;
import com.nhom6conga.foodchain.modules.warehouse.repository.SanPhamRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SanPhamService {

    private final SanPhamRepository sanPhamRepository;

    public SanPhamService(SanPhamRepository sanPhamRepository) {
        this.sanPhamRepository = sanPhamRepository;
    }

    // Tra cứu sản phẩm bằng mã vạch
    public SanPham timSanPhamBangMaVach(String maVach) {

        if (maVach == null || maVach.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập mã vạch sản phẩm.");
        }

        String maVachDaChuanHoa = maVach.trim();

        Optional<SanPham> sanPham =
                sanPhamRepository.findByMaVach(maVachDaChuanHoa);

        return sanPham.orElseThrow(
                () -> new RuntimeException(
                        "Không tìm thấy sản phẩm có mã vạch: " + maVachDaChuanHoa
                )
        );
    }
}
