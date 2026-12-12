package org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.SanPham;

import org.example.websitetechworld.Entity.ChiTietHoaDon;
import org.example.websitetechworld.Entity.SanPhamChiTiet;
import org.example.websitetechworld.Repository.SanPhamChiTietRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HoaDonChiTiet_SanPhamAdminServices {

    private final SanPhamChiTietRepository sanPhamChiTietRepository;

    public HoaDonChiTiet_SanPhamAdminServices(SanPhamChiTietRepository sanPhamChiTietRepository) {
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
    }

    public void updateSoLuongProdcut(List<ChiTietHoaDon> chiTietHoaDons){
        // ✅ Batch: thay N lần findById() bằng findAllById() + Map để O(1) lookup
        List<Integer> spctIds = chiTietHoaDons.stream()
                .map(ct -> ct.getIdSanPhamChiTiet().getId())
                .distinct()
                .collect(Collectors.toList());

        Map<Integer, SanPhamChiTiet> spctMap = sanPhamChiTietRepository.findAllById(spctIds)
                .stream()
                .collect(Collectors.toMap(SanPhamChiTiet::getId, s -> s));

        for (ChiTietHoaDon chiTietHoaDon : chiTietHoaDons) {
            SanPhamChiTiet sanPhamChiTiet = spctMap.get(chiTietHoaDon.getIdSanPhamChiTiet().getId());
            if (sanPhamChiTiet == null) {
                throw new IllegalArgumentException("San pham chi tiet nay khong ton tai");
            }
            sanPhamChiTiet.setSoLuong(sanPhamChiTiet.getSoLuong() - chiTietHoaDon.getSoLuong());
        }

        sanPhamChiTietRepository.saveAll(new ArrayList<>(spctMap.values()));
    }
}
