package org.example.websitetechworld.Services.ClientServices.HoaDonClientServices;

import org.example.websitetechworld.Dto.Request.ClientRequest.HoaDon.RequestThanhToanTongHop;
import org.example.websitetechworld.Dto.Request.ClientRequest.SanPhamClientRequest.ChiTietSanPhamRequest;
import org.example.websitetechworld.Entity.ChiTietHoaDon;
import org.example.websitetechworld.Entity.HoaDon;
import org.example.websitetechworld.Entity.SanPhamChiTiet;
import org.example.websitetechworld.Repository.ChiTietHoaDonRepository;
import org.example.websitetechworld.Repository.SanPhamChiTietRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChiTietHoaDonClientServices {
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;

    public ChiTietHoaDonClientServices(ChiTietHoaDonRepository chiTietHoaDonRepository, SanPhamChiTietRepository sanPhamChiTietRepository) {
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
    }

    public List<ChiTietHoaDon> createInvoiceDetail(HoaDon hoaDon, RequestThanhToanTongHop requestThanhToanTongHop){
        List<ChiTietSanPhamRequest> sanPhamRequests = requestThanhToanTongHop.getSanPhamRequests();

        // ✅ Batch: thay N lần findById() bằng findAllById() + Map để O(1) lookup
        List<Integer> spctIds = sanPhamRequests.stream()
                .map(ChiTietSanPhamRequest::getIdSanPham)
                .distinct()
                .collect(Collectors.toList());

        Map<Integer, SanPhamChiTiet> spctMap = sanPhamChiTietRepository.findAllById(spctIds)
                .stream()
                .collect(Collectors.toMap(SanPhamChiTiet::getId, s -> s));

        List<ChiTietHoaDon> chiTietHoaDons = new ArrayList<>();
        for (ChiTietSanPhamRequest pr : sanPhamRequests) {
            SanPhamChiTiet sanPhamChiTiet = spctMap.get(pr.getIdSanPham());
            if (sanPhamChiTiet == null) {
                throw new IllegalArgumentException("Không tìm thấy sản phẩm có ID: " + pr.getIdSanPham());
            }

            ChiTietHoaDon chiTietHoaDon = new ChiTietHoaDon();
            chiTietHoaDon.setIdHoaDon(hoaDon);
            chiTietHoaDon.setTenSanPham(sanPhamChiTiet.getIdSanPham().getTenSanPham());
            chiTietHoaDon.setMoTa("Sản phẩm điện thoại chính hãng.");
            chiTietHoaDon.setIdSanPhamChiTiet(sanPhamChiTiet);
            chiTietHoaDon.setSoLuong(pr.getSoLuong());
            chiTietHoaDon.setDonGia(sanPhamChiTiet.getGiaBan());
            chiTietHoaDons.add(chiTietHoaDon);
        }

        // ✅ Dùng saveAll thay vì N lần save()
        chiTietHoaDonRepository.saveAll(chiTietHoaDons);
        return chiTietHoaDons;
    }
}
