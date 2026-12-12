package org.example.websitetechworld.Services.ClientServices.HoaDonClientServices;

import org.example.websitetechworld.Dto.Request.AdminRequest.HoaDonAdminRequest.ThanhToanAdminRequest;
import org.example.websitetechworld.Dto.Request.ClientRequest.HoaDon.RequestThanhToanTongHop;
import org.example.websitetechworld.Dto.Response.AdminResponse.AdminResponseHoaDon.*;
import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.HoaDonAndChiTietHoaDonClientResponse;
import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.MyOrderClientResponse;
import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.MyReviewClientResponse;
import org.example.websitetechworld.Entity.*;
import org.example.websitetechworld.Enum.GiaoHang.TrangThaiGiaoHang;
import org.example.websitetechworld.Enum.HoaDon.HanhDongLichSuHoaDon;
import org.example.websitetechworld.Enum.HoaDon.LoaiHoaDon;
import org.example.websitetechworld.Enum.HoaDon.TenHinhThuc;
import org.example.websitetechworld.Enum.Imei.TrangThaiImei;
import org.example.websitetechworld.Mapper.Client.MyOrderClientMapper;
import org.example.websitetechworld.Repository.*;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.HoaDon.HoaDonAdminService;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.Imei.HoaDonChiTiet_ImeiAdminServices;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.ImeiDaBan.ImeiDaBanAdminServices;
import org.example.websitetechworld.Services.AdminServices.HoaDonAdminServices.SanPham.HoaDonChiTiet_SanPhamAdminServices;
import org.example.websitetechworld.Services.ClientServices.GioHangClientService.GioHangClientService;
import org.example.websitetechworld.Services.CommonSerivces.EmailCommonService.EmailServicces;
import org.example.websitetechworld.Services.CommonSerivces.ThanhToanCommonServices.ThanhToanFactory;
import org.example.websitetechworld.Services.CommonSerivces.ThanhToanCommonServices.ThanhToanStrategy;
import org.example.websitetechworld.util.BatchUtils;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
public class MyOrderClientServices {
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final KhachHangGiamGiaRepository khachHangGiamGiaRepository;
    private final ImeiDaBanRepository imeiDaBanRepository;
    private final LichSuHoaDonRepository lichSuHoaDonRepository;
    private final HoaDonAdminService hoaDonAdminService;
    MyOrderClientMapper myOrderClientMapper = new MyOrderClientMapper();
    private final HoaDonRepository hoaDonRepository;
    private final ThanhToanFactory thanhToanFactory;
    private final HoaDonChiTiet_ImeiAdminServices hoaDonChiTiet_ImeiAdminServices;
    private final HoaDonChiTiet_SanPhamAdminServices hoaDonChiTiet_sanPhamAdminServices;
    private final KhachHangRepository khachHangRepository;
    private final ChiTietHoaDonClientServices chiTietHoaDonClientServices;
    private final GioHangClientService gioHangClientService;
    private final DanhGiaSanPhamRepository danhGiaSanPhamRepository;
    private final EmailServicces emailServicces;
    private final HinhAnhRepository hinhAnhRepository;


    public MyOrderClientServices(HoaDonRepository hoaDonRepository, ThanhToanFactory thanhToanFactory, HoaDonChiTiet_ImeiAdminServices hoaDonChiTietImeiAdminServices, HoaDonChiTiet_SanPhamAdminServices hoaDonChiTietSanPhamAdminServices, KhachHangRepository khachHangRepository, ChiTietHoaDonClientServices chiTietHoaDonClientServices, ImeiDaBanAdminServices imeiDaBanAdminServices, GioHangClientService gioHangClientService, EmailServicces emailServicces, DanhGiaSanPhamRepository danhGiaSanPhamRepository, ChiTietHoaDonRepository chiTietHoaDonRepository, KhachHangGiamGiaRepository khachHangGiamGiaRepository, ImeiDaBanRepository imeiDaBanRepository, LichSuHoaDonRepository lichSuHoaDonRepository, HoaDonAdminService hoaDonAdminService, HinhAnhRepository hinhAnhRepository) {
        this.hoaDonRepository = hoaDonRepository;
        this.thanhToanFactory = thanhToanFactory;
        hoaDonChiTiet_ImeiAdminServices = hoaDonChiTietImeiAdminServices;
        hoaDonChiTiet_sanPhamAdminServices = hoaDonChiTietSanPhamAdminServices;
        this.khachHangRepository = khachHangRepository;
        this.chiTietHoaDonClientServices = chiTietHoaDonClientServices;
        this.gioHangClientService = gioHangClientService;
        this.danhGiaSanPhamRepository = danhGiaSanPhamRepository;
        this.emailServicces = emailServicces;
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.khachHangGiamGiaRepository = khachHangGiamGiaRepository;
        this.imeiDaBanRepository = imeiDaBanRepository;
        this.lichSuHoaDonRepository = lichSuHoaDonRepository;
        this.hoaDonAdminService = hoaDonAdminService;
        this.hinhAnhRepository = hinhAnhRepository;
    }


    public Page<MyOrderClientResponse> getOrderByUserLogin(
            Integer userLoginId,
            Integer pageNo,
            Integer pageSize,
            String keyword,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String trangThaiGiaoHang
    ) {
        try {
            // Lấy toàn bộ đơn hàng của user
            List<HoaDon> allHoaDon = hoaDonRepository.findByIdKhachHang_Id(userLoginId);

            if (allHoaDon == null || allHoaDon.isEmpty()) {
                return new PageImpl<>(new ArrayList<>(), PageRequest.of(pageNo, pageSize), 0);
            }

            // Filter theo trạng thái giao hàng
            List<HoaDon> filtered = new ArrayList<>(allHoaDon);
            if (trangThaiGiaoHang != null && !trangThaiGiaoHang.trim().isEmpty()) {
                String statusKeyword = trangThaiGiaoHang.toLowerCase().trim();

                if ("hoàn thành".equalsIgnoreCase(statusKeyword)) {
                    List<HoaDon> online = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() != null &&
                                    "DELIVERED".equalsIgnoreCase(h.getTrangThaiDonHang().name()))
                            .toList();

                    List<HoaDon> offline = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() == null &&
                                    h.getTrangThaiThanhToan() != null &&
                                    "COMPLETED".equalsIgnoreCase(h.getTrangThaiThanhToan().name()))
                            .toList();

                    filtered = new ArrayList<>();
                    filtered.addAll(online);
                    filtered.addAll(offline);

                } else if ("đã hủy".equalsIgnoreCase(statusKeyword)) {
                    List<HoaDon> online = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() != null &&
                                    "CANCELLED".equalsIgnoreCase(h.getTrangThaiDonHang().name()))
                            .toList();

                    List<HoaDon> offline = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() == null &&
                                    h.getTrangThaiThanhToan() != null &&
                                    "CANCELLED".equalsIgnoreCase(h.getTrangThaiThanhToan().name()))
                            .toList();

                    filtered = new ArrayList<>();
                    filtered.addAll(online);
                    filtered.addAll(offline);

                } else if ("chờ xử lý".equalsIgnoreCase(statusKeyword)) {
                    filtered = filtered.stream()
                            .filter(h -> ("PENDING".equalsIgnoreCase(
                                    h.getTrangThaiDonHang() != null ? h.getTrangThaiDonHang().name() : null))
                                    || ("PENDING".equalsIgnoreCase(
                                    h.getTrangThaiThanhToan() != null ? h.getTrangThaiThanhToan().name() : null)))
                            .toList();
                } else if ("chờ thanh toán".equalsIgnoreCase(statusKeyword)) {
                    filtered = filtered.stream()
                            .filter(h -> h.getTrangThaiThanhToan() != null &&
                                    "PENDING".equalsIgnoreCase(h.getTrangThaiThanhToan().name()))
                            .toList();
                } else if ("Chờ vận chuyển".equalsIgnoreCase(statusKeyword)) {
                    filtered = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() != null &&
                                    ("CONFIRM".equalsIgnoreCase(h.getTrangThaiDonHang().name()) ||
                                            "PACKED".equalsIgnoreCase(h.getTrangThaiDonHang().name())
                                    ))
                            .toList();
                } else if ("chờ giao hàng".equalsIgnoreCase(statusKeyword)) {
                    filtered = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() != null &&
                                    (
                                            "READYFORPICKUP".equalsIgnoreCase(h.getTrangThaiDonHang().name()) ||
                                                    "SHIPPING".equalsIgnoreCase(h.getTrangThaiDonHang().name())
                                    ))
                            .toList();
                } else if ("trả hàng/hoàn tiền".equalsIgnoreCase(statusKeyword)) {
                    filtered = filtered.stream()
                            .filter(h -> h.getTrangThaiDonHang() != null &&
                                    ("RETURNED".equalsIgnoreCase(h.getTrangThaiDonHang().name()) ||
                                            "FAILED".equalsIgnoreCase(h.getTrangThaiDonHang().name())))
                            .toList();
                } else {
                    // Fallback: tìm theo displayName
                    filtered = filtered.stream()
                            .filter(h -> {
                                if (h.getTrangThaiDonHang() != null &&
                                        h.getTrangThaiDonHang().getDisplayName() != null) {
                                    String onlineStatus = h.getTrangThaiDonHang().getDisplayName().toLowerCase();
                                    return onlineStatus.contains(statusKeyword);
                                } else if (h.getTrangThaiThanhToan() != null &&
                                        h.getTrangThaiThanhToan().getDisplayName() != null) {
                                    String offlineStatus = h.getTrangThaiThanhToan().getDisplayName().toLowerCase();
                                    return offlineStatus.contains(statusKeyword);
                                }
                                return false;
                            })
                            .toList();
                }
            }

            filtered = filtered.stream()
                    .filter(h -> minPrice == null || (h.getThanhTien() != null && h.getThanhTien().compareTo(minPrice) >= 0))
                    .filter(h -> maxPrice == null || (h.getThanhTien() != null && h.getThanhTien().compareTo(maxPrice) <= 0))
                    .filter(h -> startDate == null || (h.getNgayDatHang() != null && !h.getNgayDatHang().isBefore(startDate)))
                    .filter(h -> endDate == null || (h.getNgayDatHang() != null && !h.getNgayDatHang().isAfter(endDate)))
                    .filter(h -> {
                        if (keyword == null || keyword.isEmpty()) return true;
                        String keywordLower = keyword.toLowerCase();
                        if (keywordLower.startsWith("vd")) {
                            return h.getMaVanDon() != null &&
                                    !h.getMaVanDon().trim().isEmpty() &&
                                    h.getMaVanDon().toLowerCase().contains(keywordLower);
                        } else {
                            return h.getChiTietHoaDons() != null &&
                                    h.getChiTietHoaDons().stream()
                                            .anyMatch(ct -> ct != null &&
                                                    ct.getTenSanPham() != null &&
                                                    !ct.getTenSanPham().trim().isEmpty() &&
                                                    ct.getTenSanPham().toLowerCase().contains(keywordLower));
                        }
                    })
                    .toList();
            filtered = filtered.stream()
                    .sorted(Comparator.comparing(HoaDon::getId).reversed()).toList();

            // Phân trang thủ công
            int start = pageNo * pageSize;
            int end = Math.min(start + pageSize, filtered.size());
            List<HoaDon> pageContent = start <= end ? filtered.subList(start, end) : new ArrayList<>();

            List<Integer> pageHdIds = pageContent.stream().map(HoaDon::getId).toList();

            // 1. Batch fetch chi tiết hóa đơn
            Map<Integer, List<ChiTietHoaDon>> cthdByHdId = BatchUtils.batchFetchGrouped(
                    pageHdIds,
                    batch -> chiTietHoaDonRepository.findByIdHoaDon_IdInWithDetails(batch),
                    cthd -> cthd.getIdHoaDon() != null ? cthd.getIdHoaDon().getId() : null
            );

            // 2. Batch fetch lịch sử hóa đơn để lấy ngày nhận hàng
            Map<Integer, List<LichSuHoaDon>> lsByHdId = BatchUtils.batchFetchGrouped(
                    pageHdIds,
                    batch -> lichSuHoaDonRepository.findByIdHoaDon_IdIn(batch),
                    ls -> ls.getIdHoaDon() != null ? ls.getIdHoaDon().getId() : null
            );

            // 3. Batch fetch hình ảnh sản phẩm chi tiết
            List<Integer> spctIds = cthdByHdId.values().stream().flatMap(List::stream)
                    .map(ChiTietHoaDon::getIdSanPhamChiTiet)
                    .filter(Objects::nonNull)
                    .map(SanPhamChiTiet::getId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            Map<Integer, String> firstImgBySpctId = new HashMap<>();
            if (!spctIds.isEmpty()) {
                Map<Integer, List<HinhAnh>> imgsBySpct = BatchUtils.batchFetchGrouped(
                        spctIds,
                        batch -> hinhAnhRepository.findByIdSanPhamChiTiet_IdIn(batch),
                        ha -> ha.getIdSanPhamChiTiet() != null ? ha.getIdSanPhamChiTiet().getId() : null
                );
                imgsBySpct.forEach((spctId, imgs) -> {
                    if (!imgs.isEmpty()) {
                        firstImgBySpctId.put(spctId, imgs.getFirst().getUrl());
                    }
                });
            }

            // Map sang DTO không còn query N+1
            List<MyOrderClientResponse> content = pageContent.stream()
                    .map(order -> {
                        List<LichSuHoaDon> lsList = lsByHdId.getOrDefault(order.getId(), Collections.emptyList());
                        LocalDate ngayNhanHang = lsList.stream()
                                .filter(ls -> ls.getHanhDong() == HanhDongLichSuHoaDon.COMPLETE)
                                .findFirst()
                                .map(LichSuHoaDon::getThoiGianThayDoi)
                                .orElse(null);
                        List<ChiTietHoaDon> cthds = cthdByHdId.getOrDefault(order.getId(), Collections.emptyList());
                        return myOrderClientMapper.toMyOrderClientResponse(order, ngayNhanHang, cthds, firstImgBySpctId);
                    })
                    .toList();

            // Trả về Page với totalElements đúng
            return new PageImpl<>(content, PageRequest.of(pageNo, pageSize), filtered.size());

        } catch (Exception e) {
            return new PageImpl<>(new ArrayList<>(), PageRequest.of(pageNo, pageSize), 0);
        }
    }


    public Page<MyReviewClientResponse> getReview(Integer userLoginId, Integer pageNo, Integer pageSize) {
        // Khởi tạo phân trang
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "ngayThanhToan"));
        Page<HoaDon> lstHoaDon = hoaDonRepository.findByIdKhachHang_Id(userLoginId, pageable);

        // ✅ Batch: thay N×checkDaDanhGiaVaPhanHoi() bằng 1 query GROUP BY cho toàn bộ page
        List<Integer> hoaDonIds = lstHoaDon.stream().map(HoaDon::getId).collect(Collectors.toList());
        Map<Integer, boolean[]> reviewMap = new HashMap<>();
        if (!hoaDonIds.isEmpty()) {
            List<Object[]> batchResult = danhGiaSanPhamRepository.checkDaDanhGiaVaPhanHoiBatch(hoaDonIds, userLoginId);
            for (Object[] row : batchResult) {
                int hdId = ((Number) row[0]).intValue();
                boolean daDanhGia = row[1] != null && ((Number) row[1]).intValue() == 1;
                boolean coPhanHoi = row[2] != null && ((Number) row[2]).intValue() == 1;
                reviewMap.put(hdId, new boolean[]{daDanhGia, coPhanHoi});
            }
        }

        // Batch fetch chi tiết hóa đơn
        Map<Integer, List<ChiTietHoaDon>> cthdByHdId = BatchUtils.batchFetchGrouped(
                hoaDonIds,
                batch -> chiTietHoaDonRepository.findByIdHoaDon_IdInWithDetails(batch),
                cthd -> cthd.getIdHoaDon() != null ? cthd.getIdHoaDon().getId() : null
        );

        // Batch fetch lịch sử hóa đơn
        Map<Integer, List<LichSuHoaDon>> lsByHdId = BatchUtils.batchFetchGrouped(
                hoaDonIds,
                batch -> lichSuHoaDonRepository.findByIdHoaDon_IdIn(batch),
                ls -> ls.getIdHoaDon() != null ? ls.getIdHoaDon().getId() : null
        );

        // Batch fetch hình ảnh
        List<Integer> spctIds = cthdByHdId.values().stream().flatMap(List::stream)
                .map(ChiTietHoaDon::getIdSanPhamChiTiet)
                .filter(Objects::nonNull)
                .map(SanPhamChiTiet::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Integer, String> firstImgBySpctId = new HashMap<>();
        if (!spctIds.isEmpty()) {
            Map<Integer, List<HinhAnh>> imgsBySpct = BatchUtils.batchFetchGrouped(
                    spctIds,
                    batch -> hinhAnhRepository.findByIdSanPhamChiTiet_IdIn(batch),
                    ha -> ha.getIdSanPhamChiTiet() != null ? ha.getIdSanPhamChiTiet().getId() : null
            );
            imgsBySpct.forEach((spctId, imgs) -> {
                if (!imgs.isEmpty()) {
                    firstImgBySpctId.put(spctId, imgs.getFirst().getUrl());
                }
            });
        }

        List<MyReviewClientResponse> content = lstHoaDon
                .stream()
                .map(hoaDon -> {
                    List<LichSuHoaDon> lsList = lsByHdId.getOrDefault(hoaDon.getId(), Collections.emptyList());
                    LocalDate ngayNhanHang = lsList.stream()
                            .filter(ls -> ls.getHanhDong() == HanhDongLichSuHoaDon.COMPLETE)
                            .findFirst()
                            .map(LichSuHoaDon::getThoiGianThayDoi)
                            .orElse(null);
                    List<ChiTietHoaDon> cthds = cthdByHdId.getOrDefault(hoaDon.getId(), Collections.emptyList());
                    MyReviewClientResponse dto = myOrderClientMapper.toMyReviewClientResponse(hoaDon, ngayNhanHang, cthds, firstImgBySpctId);
                    boolean[] flags = reviewMap.get(hoaDon.getId());
                    if (flags != null) {
                        dto.setDaDanhGia(flags[0]);
                        dto.setCoPhanHoi(flags[1]);
                    } else {
                        dto.setDaDanhGia(false);
                        dto.setCoPhanHoi(false);
                    }
                    return dto;
                })
                .toList();

        return new PageImpl<>(content, pageable, lstHoaDon.getTotalElements());
    }

    public List<Integer> findIdHoaDonByMVDAndSdt(String sdt, String maVanDon) {
        return hoaDonRepository.findIdHoaDonByMVDAndSdt(maVanDon, sdt);
    }

    public HoaDonAdminResponse findById(Integer id) {
        return hoaDonRepository.findById(id).map(HoaDonAdminResponse::convertDto).orElseThrow(() -> new RuntimeException("Khong tim thay hoa don"));
    }

    public ThanhToanAdminResponse xuLyThanhToanClient(RequestThanhToanTongHop requestThanhToanTongHop, Integer idKhachHang) {
        KhachHang khachHang = khachHangRepository.findById(idKhachHang).orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại"));

        HoaDon hoaDon = new HoaDon();
        hoaDon = saveHoaDon(hoaDon, requestThanhToanTongHop, khachHang);
        hoaDonRepository.save(hoaDon);

        ThanhToanAdminRequest thanhToanAdminRequest = new ThanhToanAdminRequest();
        thanhToanAdminRequest.setHinhThucThanhToan(requestThanhToanTongHop.getHinhThucThanhToan());
        thanhToanAdminRequest.setSoTienKhachDua(requestThanhToanTongHop.getSoTienKhachDua());

        String hinhThucThanhToan = requestThanhToanTongHop.getHinhThucThanhToan().name();
        ThanhToanStrategy thanhToanStrategy = thanhToanFactory.getStrategy(hinhThucThanhToan);
        ThanhToanAdminResponse response = thanhToanStrategy.thanhToan(hoaDon, thanhToanAdminRequest);

        List<ChiTietHoaDon> danhSachChiTiet = chiTietHoaDonClientServices.createInvoiceDetail(hoaDon, requestThanhToanTongHop);

        if (TenHinhThuc.VNPAY.equals(requestThanhToanTongHop.getHinhThucThanhToan())) {
            hoaDonChiTiet_ImeiAdminServices.ganImeiChoHoaDon(danhSachChiTiet);
            hoaDonChiTiet_ImeiAdminServices.updateImeiStautusFromHoaDon(danhSachChiTiet, TrangThaiImei.RESERVED);
            hoaDonChiTiet_sanPhamAdminServices.updateSoLuongProdcut(danhSachChiTiet);
        } else {
            for (ChiTietHoaDon chiTietHoaDon : danhSachChiTiet) {
                gioHangClientService.xoaAllGioHang(chiTietHoaDon.getIdSanPhamChiTiet());
            }
        }

        sendMailFromInvoice(hoaDon);

        hoaDonAdminService.createLshd(hoaDon, HanhDongLichSuHoaDon.THANH_TOAN,"Hóa đơn đã được thanh toán");

        return response;
    }

    public ThanhToanAdminResponse xuLyThanhToanGuest(RequestThanhToanTongHop requestThanhToanTongHop) {

        HoaDon hoaDon = new HoaDon();
        hoaDon = saveHoaDon(hoaDon, requestThanhToanTongHop, null);
//        String maVanDon = generateMaVanDon(hoaDon.getId());
//        hoaDon.setMaVanDon(maVanDon);
        hoaDonRepository.save(hoaDon);

        ThanhToanAdminRequest thanhToanAdminRequest = new ThanhToanAdminRequest();
        thanhToanAdminRequest.setHinhThucThanhToan(requestThanhToanTongHop.getHinhThucThanhToan());
        thanhToanAdminRequest.setSoTienKhachDua(requestThanhToanTongHop.getSoTienKhachDua());

        String hinhThucThanhToan = requestThanhToanTongHop.getHinhThucThanhToan().name();
        ThanhToanStrategy thanhToanStrategy = thanhToanFactory.getStrategy(hinhThucThanhToan);
        ThanhToanAdminResponse response = thanhToanStrategy.thanhToan(hoaDon, thanhToanAdminRequest);

        List<ChiTietHoaDon> danhSachChiTiet = chiTietHoaDonClientServices.createInvoiceDetail(hoaDon, requestThanhToanTongHop);

        if (TenHinhThuc.VNPAY.equals(requestThanhToanTongHop.getHinhThucThanhToan())) {
            hoaDonChiTiet_ImeiAdminServices.ganImeiChoHoaDon(danhSachChiTiet);
            hoaDonChiTiet_ImeiAdminServices.updateImeiStautusFromHoaDon(danhSachChiTiet, TrangThaiImei.RESERVED);
            hoaDonChiTiet_sanPhamAdminServices.updateSoLuongProdcut(danhSachChiTiet);
        }

        hoaDonAdminService.createLshd(hoaDon, HanhDongLichSuHoaDon.THANH_TOAN,"Hóa đơn đã được thanh toán");

        return response;
    }

    private HoaDon saveHoaDon(HoaDon hoaDon, RequestThanhToanTongHop requestThanhToanTongHop, KhachHang khachHang) {
        if (khachHang != null) {
            hoaDon.setIdKhachHang(khachHang);
            hoaDon.setTenNguoiMua(khachHang.getTenKhachHang());
            hoaDon.setSdtNguoiMua(khachHang.getSdt());
        }
        if (requestThanhToanTongHop.getIdPhieuGiamGia() != null) {
            PhieuGiamGia phieuGiamGia = new PhieuGiamGia();
            phieuGiamGia.setId(requestThanhToanTongHop.getIdPhieuGiamGia());
            if (khachHang != null) {
                KhachHangGiamGia khgg = khachHangGiamGiaRepository.findByIdPhieuGiamGiaAndIdKhachHangAndIsUser(phieuGiamGia, khachHang, false);
                if (khgg != null) {
                    khgg.setIsUser(true);
                    khachHangGiamGiaRepository.save(khgg);
                }
            }
            hoaDon.setIdPhieuGiamGia(phieuGiamGia);
        }
        hoaDon.setIsShipping(true);
        hoaDon.setIsDelete(false);
        hoaDon.setPhiShip(requestThanhToanTongHop.getPhiShip());
        hoaDon.setShippingMethod(requestThanhToanTongHop.getShippingMethod());
        hoaDon.setNgayDatHang(LocalDateTime.now());
        hoaDon.setSdtNguoiNhan(requestThanhToanTongHop.getSdtNguoiNhan());
        hoaDon.setTenNguoiNhan(requestThanhToanTongHop.getTenNguoiNhan());
        hoaDon.setEmailNguoiNhan(requestThanhToanTongHop.getEmailNguoiNhan());
        hoaDon.setDiaChiGiaoHang(requestThanhToanTongHop.getDiaChiGiaoHang());
        if (requestThanhToanTongHop.getSoTienGiam() != null){
            hoaDon.setTongTien(requestThanhToanTongHop.getThanhTien().add(requestThanhToanTongHop.getSoTienGiam()).subtract(requestThanhToanTongHop.getPhiShip()));
        }else{
            hoaDon.setTongTien(requestThanhToanTongHop.getThanhTien().subtract(requestThanhToanTongHop.getPhiShip()));
        }
        hoaDon.setThanhTien(requestThanhToanTongHop.getThanhTien());
        hoaDon.setNgayTaoHoaDon(LocalDateTime.now());
        hoaDon.setLoaiHoaDon(LoaiHoaDon.ONLINE);
        hoaDon.setTrangThaiDonHang(TrangThaiGiaoHang.PENDING);
        if (requestThanhToanTongHop.getSoTienGiam() != null) {
            hoaDon.setSoTienGiam(requestThanhToanTongHop.getSoTienGiam());
        }
        return hoaDonRepository.save(hoaDon);
    }


    //cuong
    public List<HoaDonAndChiTietHoaDonClientResponse> getHoaDonAndChiTiet(Integer idHoaDon) {
        List<Object[]> rawData = hoaDonRepository.findHoaDonAndChiTiet(idHoaDon);

        return rawData.stream()
                .map(row -> new HoaDonAndChiTietHoaDonClientResponse(
                        ((Number) row[0]).intValue(),   // id_hoa_don
                        ((Number) row[1]).intValue(),   // id_chi_tiet_hoa_don
                        ((Number) row[2]).intValue()    // id_san_pham_chi_tiet
                ))
                .collect(Collectors.toList());
    }

    private String generateMaVanDon(Integer invoiceId) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder suffix = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            suffix.append(characters.charAt(random.nextInt(characters.length())));
        }
        return "VD" + invoiceId + "-" + suffix;
    }

    public void sendMailFromInvoice(HoaDon hoaDon) {
        String maHoaDon = null;
        if (hoaDon.getId() < 10) {
            maHoaDon = "HD00" + hoaDon.getId();
        } else if (hoaDon.getId() < 100) {
            maHoaDon = "HD0" + hoaDon.getId();
        } else {
            maHoaDon = "HD" + hoaDon.getId();
        }
        String subject = "Xác nhận đơn hàng #" + maHoaDon;

        String html = "<h2 style='color:#2c3e50;'>Cảm ơn bạn đã đặt hàng!</h2>"
                + "<p>Xin chào <b>" + hoaDon.getTenNguoiNhan() + "</b>,</p>"
                + "<p>Đơn hàng <b>" + maHoaDon + "</b> của bạn đã được xác nhận vào ngày "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".</p>"
                + "<p><i>Chúng tôi sẽ sớm liên hệ với bạn để giao hàng.</i></p>"
                + "<br><p>Trân trọng,</p><p>Đội ngũ bán hàng</p>";

        emailServicces.sendHtmlEmail(hoaDon.getEmailNguoiNhan(), subject, html);
    }

    public void sendMailByyMaVanDon(HoaDon hoaDon) {
        String maHoaDon = null;
        String subject = "Xác nhận đơn hàng #" + hoaDon.getMaVanDon();

        String html = "<h2 style='color:#2c3e50;'>Cảm ơn bạn đã đặt hàng!</h2>"
                + "<p>Xin chào <b>" + hoaDon.getTenNguoiNhan() + "</b>,</p>"
                + "<p>Đơn hàng <b>" + hoaDon.getMaHoaDon() + "</b> của bạn đã được xác nhận vào ngày "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ".</p>"
                + "<p><i>Chúng tôi sẽ sớm liên hệ với bạn để giao hàng.</i></p>"
                + "<br><p>Trân trọng,</p><p>Đội ngũ bán hàng</p>";

        emailServicces.sendHtmlEmail(hoaDon.getEmailNguoiNhan(), subject, html);
    }

    public List<Integer> getHoaDonChiTietIdsByMaHoaDon(String maHoaDon) {
        List<HoaDon> danhSachHoaDon = hoaDonRepository.findByMaHoaDon(maHoaDon);

        if (danhSachHoaDon.isEmpty()) {
            return Collections.emptyList();
        }
        HoaDon hoaDon = danhSachHoaDon.get(0);

        List<ChiTietHoaDon> danhSachHDCT = chiTietHoaDonRepository.findByIdHoaDon_Id(hoaDon.getId());

        return danhSachHDCT.stream()
                .map(ChiTietHoaDon::getId)
                .collect(Collectors.toList());
    }

    public void deleteHoaDonById(Integer id) {
        hoaDonRepository.deleteById(id);
    }

    public List<LichSuHoaDonAdminResponse> getLichSuHoaDon(Integer id) {

        HoaDon hoaDon = hoaDonRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn có id:" + id));

        return lichSuHoaDonRepository.findByIdHoaDon(hoaDon).stream()
                .sorted(Comparator.comparing(LichSuHoaDon::getId).reversed())
                .map(LichSuHoaDonAdminResponse::convertDto)
                .collect(Collectors.toList());
    }
}
