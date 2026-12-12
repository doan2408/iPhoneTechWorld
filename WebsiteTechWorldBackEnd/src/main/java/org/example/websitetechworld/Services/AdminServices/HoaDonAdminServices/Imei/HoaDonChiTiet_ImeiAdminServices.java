package org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.Imei;

import org.example.websitetechworld.Dto.Response.AdminResponse.AdminResponseHoaDon.ViewImeiAdminResponse;
import org.example.websitetechworld.Entity.ChiTietHoaDon;
import org.example.websitetechworld.Entity.HoaDon;
import org.example.websitetechworld.Entity.Imei;
import org.example.websitetechworld.Entity.ImeiDaBan;
import org.example.websitetechworld.Enum.Imei.TrangThaiImei;
import org.example.websitetechworld.Repository.ImeiDaBanRepository;
import org.example.websitetechworld.Repository.ImeiReposiory;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.ImeiDaBan.ImeiDaBanAdminServices;
import org.example.websitetechworld.Services.CommonSerivces.EmailCommonService.EmailServicces;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HoaDonChiTiet_ImeiAdminServices {
    private final ImeiDaBanRepository imeiDaBanRepository;
    private final ImeiReposiory imeiReposiory;
    private final ImeiDaBanAdminServices imeiDaBanAdminServices;
    private final EmailServicces emailServicces;

    public HoaDonChiTiet_ImeiAdminServices(ImeiDaBanRepository imeiDaBanRepository, ImeiReposiory imeiReposiory, ImeiDaBanAdminServices imeiDaBanAdminServices, EmailServicces emailServicces) {
        this.imeiDaBanRepository = imeiDaBanRepository;
        this.imeiReposiory = imeiReposiory;
        this.imeiDaBanAdminServices = imeiDaBanAdminServices;
        this.emailServicces = emailServicces;
    }

    public void giamSoLuong(ChiTietHoaDon chiTietHoaDon, int soLuongCanGiam) {
        List<ImeiDaBan> imeiDaBans = imeiDaBanRepository.findByIdHoaDonChiTiet_Id(chiTietHoaDon.getId());
        List<ImeiDaBan> imeiCanGiam = imeiDaBans.subList(0, soLuongCanGiam);

        imeiDaBanRepository.deleteAll(imeiCanGiam);

        // ✅ Batch: thay N lần findBySoImei() + save() bằng 1 query IN + saveAll()
        List<String> soImeis = imeiCanGiam.stream().map(ImeiDaBan::getSoImei).collect(Collectors.toList());
        List<Imei> imeis = imeiReposiory.findBySoImeiIn(soImeis);
        imeis.forEach(imei -> imei.setTrangThaiImei(TrangThaiImei.AVAILABLE));
        imeiReposiory.saveAll(imeis);
    }
    public void ganImeiChoHoaDon(List<ChiTietHoaDon> chiTietHoaDons) {
        List<ImeiDaBan> imeiDaBansToSave = new ArrayList<>();
        for (ChiTietHoaDon chiTiet : chiTietHoaDons) {
            Integer idSpct = chiTiet.getIdSanPhamChiTiet().getId();
            int soLuong = chiTiet.getSoLuong();

            List<Imei> imeis = imeiReposiory.findTopByIdSanPhamChiTietAndTrangThaiImei(
                    idSpct,
                    TrangThaiImei.AVAILABLE.name(),
                    soLuong
            );

            if (imeis.size() < soLuong) {
                sendMailHetHang(chiTiet.getIdHoaDon());
                throw new IllegalStateException("Không đủ IMEI cho sản phẩm chi tiết tên sản phẩm: " + chiTiet.getIdSanPhamChiTiet().getIdSanPham().getTenSanPham());
            }

            List<ImeiDaBan> imeiDaBanList = imeiDaBanAdminServices.generateImeiDaBan(
                    chiTiet,
                    imeis,
                    TrangThaiImei.RESERVED
            );

            imeiDaBansToSave.addAll(imeiDaBanList);
        }
        imeiDaBanRepository.saveAll(imeiDaBansToSave);
    }

    public void sendMailHetHang(HoaDon hoaDon) {
        String subject = "Xác nhận đơn hàng #" + hoaDon.getMaHoaDon();

        String html = "<h2 style='color:#e74c3c;'>Thông báo về tình trạng đơn hàng của bạn</h2>"
                + "<p>Xin chào <b>" + hoaDon.getTenNguoiNhan() + "</b>,</p>"
                + "<p>Rất tiếc, trong đơn hàng <b>" + hoaDon.getMaHoaDon() + "</b> có một số sản phẩm đã <b>hết hàng</b> tại thời điểm xử lý.</p>"
                + "<p>Vui lòng chọn một trong các phương án sau:</p>"
                + "<ul>"
                + "  <li>Chờ hàng về (chúng tôi sẽ thông báo khi có lại).</li>"
                + "  <li>Đổi sang sản phẩm khác tương đương.</li>"
                + "  <li>Hủy sản phẩm này khỏi đơn hàng.</li>"
                + "</ul>"
                + "<p><i>Chúng tôi thành thật xin lỗi vì sự bất tiện này và rất mong bạn thông cảm.</i></p>"
                + "<br><p>Trân trọng,</p><p>Đội ngũ bán hàng</p>";

        emailServicces.sendHtmlEmail(hoaDon.getEmailNguoiNhan(), subject, html);
    }

    public void tangSoLuong(ChiTietHoaDon chiTietHoaDon, int soLuongCanThem) {
        List<Imei> imeisAvailable = imeiReposiory.findTopByIdSanPhamChiTietAndTrangThaiImei(
                chiTietHoaDon.getIdSanPhamChiTiet().getId(), "AVAILABLE", soLuongCanThem
        );

        if (imeisAvailable.size() < soLuongCanThem) {
            throw new IllegalArgumentException("Không đủ IMEI có sẵn: cần " + soLuongCanThem + ", có " + imeisAvailable.size());
        }

        changeStatusImei(imeisAvailable,TrangThaiImei.RESERVED);

        List<ImeiDaBan> imeiDaBans = imeiDaBanAdminServices.generateImeiDaBan(chiTietHoaDon, imeisAvailable,TrangThaiImei.RESERVED);
        imeiDaBanRepository.saveAll(imeiDaBans);
    }
    @Transactional
    public void giamSoLuong(ChiTietHoaDon chiTietHoaDon, List<String> imeisCanGiam) {
        if (imeisCanGiam == null || imeisCanGiam.isEmpty()) {
            return;
        }
        List<ImeiDaBan> imeiDaBansToDelete = imeiDaBanRepository.findByIdHoaDonChiTiet_IdAndSoImeiIn(chiTietHoaDon.getId(), imeisCanGiam);
        if (!imeiDaBansToDelete.isEmpty()) {
            imeiDaBanRepository.deleteAll(imeiDaBansToDelete);
        } else {
            System.out.println("Không tìm thấy ImeiDaBan để xóa cho HDCT ID: " + chiTietHoaDon.getId() + " và IMEI: " + imeisCanGiam);
        }

        // ✅ Batch: thay N lần findBySoImei() + save() bằng 1 query IN + saveAll()
        List<Imei> imeis = imeiReposiory.findBySoImeiIn(imeisCanGiam);
        imeis.forEach(imei -> imei.setTrangThaiImei(TrangThaiImei.AVAILABLE));
        if (!imeis.isEmpty()) {
            imeiReposiory.saveAll(imeis);
        }
    }

    //Doi trang thai imei
    public void changeStatusImei(List<Imei> imeis,TrangThaiImei trangThaiImei) {
        imeis.forEach(imei -> imei.setTrangThaiImei(trangThaiImei));
        imeiReposiory.saveAll(imeis);
    }

    public void updateImeiStautusFromHoaDon(List<ChiTietHoaDon> chiTietHoaDons, TrangThaiImei trangThaiImei){
        // ✅ Batch: 1 query lấy tất cả ImeiDaBan theo nhiều chiTietHoaDon IDs
        List<Integer> hdctIds = chiTietHoaDons.stream()
                .map(ChiTietHoaDon::getId).collect(Collectors.toList());
        List<ImeiDaBan> allImeiDaBans = imeiDaBanRepository.findByIdHoaDonChiTiet_IdIn(hdctIds);

        // Group by hdct để validate số lượng
        Map<Integer, List<ImeiDaBan>> imeiByHdct = allImeiDaBans.stream()
                .collect(Collectors.groupingBy(ib -> ib.getIdHoaDonChiTiet().getId()));

        for (ChiTietHoaDon chiTietHoaDon : chiTietHoaDons) {
            List<ImeiDaBan> imeiDaBans = imeiByHdct.getOrDefault(chiTietHoaDon.getId(), List.of());
            if (imeiDaBans.size() < chiTietHoaDon.getSoLuong()) {
                throw new IllegalArgumentException("Không đủ IMEI cho chi tiết hóa đơn: " + chiTietHoaDon.getId());
            }
            for (ImeiDaBan imeiDaBan : imeiDaBans) {
                if (imeiDaBan.getTrangThai() != TrangThaiImei.RESERVED) {
                    throw new IllegalArgumentException("IMEI không ở trạng thái đặt trước: " + imeiDaBan.getSoImei());
                }
                imeiDaBan.setTrangThai(trangThaiImei);
            }
        }

        // ✅ Batch: 1 query lấy tất cả Imei theo soImei IN
        List<String> soImeis = allImeiDaBans.stream()
                .map(ImeiDaBan::getSoImei).collect(Collectors.toList());
        List<Imei> imeiList = imeiReposiory.findBySoImeiIn(soImeis);
        if (imeiList.size() != soImeis.size()) {
            throw new IllegalArgumentException("Một số IMEI không tồn tại trong hệ thống");
        }

        imeiDaBanRepository.saveAll(allImeiDaBans);
        changeStatusImei(imeiList, trangThaiImei);
    }

    public void updateImeiHoanTien(List<ChiTietHoaDon> chiTietHoaDons, TrangThaiImei trangThaiImei, TrangThaiImei trangThaiHoanTien){
        // ✅ Batch: 1 query lấy tất cả ImeiDaBan theo nhiều chiTietHoaDon IDs
        List<Integer> hdctIds = chiTietHoaDons.stream()
                .map(ChiTietHoaDon::getId).collect(Collectors.toList());
        List<ImeiDaBan> allImeiDaBans = imeiDaBanRepository.findByIdHoaDonChiTiet_IdIn(hdctIds);

        Map<Integer, List<ImeiDaBan>> imeiByHdct = allImeiDaBans.stream()
                .collect(Collectors.groupingBy(ib -> ib.getIdHoaDonChiTiet().getId()));

        for (ChiTietHoaDon chiTietHoaDon : chiTietHoaDons) {
            List<ImeiDaBan> imeiDaBans = imeiByHdct.getOrDefault(chiTietHoaDon.getId(), List.of());
            if (imeiDaBans.size() < chiTietHoaDon.getSoLuong()) {
                throw new IllegalArgumentException("Không đủ IMEI cho chi tiết hóa đơn: " + chiTietHoaDon.getId());
            }
            for (ImeiDaBan imeiDaBan : imeiDaBans) {
                if (imeiDaBan.getTrangThai() != TrangThaiImei.RESERVED) {
                    throw new IllegalArgumentException("IMEI không ở trạng thái đặt trước: " + imeiDaBan.getSoImei());
                }
                imeiDaBan.setTrangThai(trangThaiHoanTien);
            }
        }

        // ✅ Batch: 1 query lấy tất cả Imei theo soImei IN
        List<String> soImeis = allImeiDaBans.stream()
                .map(ImeiDaBan::getSoImei).collect(Collectors.toList());
        List<Imei> imeiList = imeiReposiory.findBySoImeiIn(soImeis);

        imeiDaBanRepository.saveAll(allImeiDaBans);
        changeStatusImei(imeiList, trangThaiImei);
    }

    public Page<ViewImeiAdminResponse> getAvailableImeisByProductId(Integer productId, Pageable pageable, String search) {
        Page<Imei> imeiEntitiesPage = imeiReposiory.findByIdSanPhamChiTiet_IdAndTrangThaiImeiAndSoImeiContainingIgnoreCase(productId, TrangThaiImei.AVAILABLE, search, pageable);
        List<ViewImeiAdminResponse> imeiDtos = imeiEntitiesPage.getContent().stream()
                .map(this::mapToImeiResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(imeiDtos, pageable, imeiEntitiesPage.getTotalElements());
    }

    private ViewImeiAdminResponse mapToImeiResponse(Imei imei) {
        ViewImeiAdminResponse dto = new ViewImeiAdminResponse();
        dto.setId(imei.getId());
        dto.setImei(imei.getSoImei());
        dto.setTrangThaiImei(imei.getTrangThaiImei().getDisplayName());
        return dto;
    }



}
