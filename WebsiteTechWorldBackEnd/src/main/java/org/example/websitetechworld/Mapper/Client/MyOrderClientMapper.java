package org.example.websitetechworld.Mapper.Client;

import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.MyOrderClientResponse;
import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.MyOrderProductClientResponse;
import org.example.websitetechworld.Dto.Response.ClientResponse.HoaDonClientResponse.MyReviewClientResponse;
import org.example.websitetechworld.Entity.ChiTietHoaDon;
import org.example.websitetechworld.Entity.HinhAnh;
import org.example.websitetechworld.Entity.HoaDon;
import org.example.websitetechworld.Enum.HoaDon.HanhDongLichSuHoaDon;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class MyOrderClientMapper {

    public MyOrderClientResponse toMyOrderClientResponse(HoaDon hoaDon){
        MyOrderClientResponse dto = new MyOrderClientResponse();
        dto.setIdHoaDon(hoaDon.getId());
        dto.setMaHoaDon(hoaDon.getMaHoaDon());
        dto.setMaVanDon(hoaDon.getMaVanDon());
        if (hoaDon.getTrangThaiDonHang() != null ){
            dto.setTrangThaiGiaoHang(hoaDon.getTrangThaiDonHang().getDisplayName());
        }
        if (hoaDon.getTrangThaiThanhToan() != null){
            dto.setTrangThaiThanhToan(hoaDon.getTrangThaiThanhToan().getDisplayName());
        }
        dto.setThanhTien(hoaDon.getThanhTien());
        dto.setNgayDatHang(hoaDon.getNgayDatHang());
        if (hoaDon.getLichSuHoaDons() != null) {
            hoaDon.getLichSuHoaDons().stream()
                    .filter(ls -> ls.getHanhDong() == HanhDongLichSuHoaDon.COMPLETE)
                    .findFirst()
                    .ifPresent(ls -> dto.setNgayNhanHang(ls.getThoiGianThayDoi()));
        }
        dto.setMyOrderClientResponseList(
                hoaDon.getChiTietHoaDons().stream().map(this::toMyOrderProductClientResponse)
                        .collect(Collectors.toList())
        );
        return dto;
    }

    public MyOrderClientResponse toMyOrderClientResponse(
            HoaDon hoaDon,
            LocalDate ngayNhanHang,
            List<ChiTietHoaDon> cthds,
            Map<Integer, String> firstImgBySpctId
    ) {
        MyOrderClientResponse dto = new MyOrderClientResponse();
        dto.setIdHoaDon(hoaDon.getId());
        dto.setMaHoaDon(hoaDon.getMaHoaDon());
        dto.setMaVanDon(hoaDon.getMaVanDon());
        if (hoaDon.getTrangThaiDonHang() != null ){
            dto.setTrangThaiGiaoHang(hoaDon.getTrangThaiDonHang().getDisplayName());
        }
        if (hoaDon.getTrangThaiThanhToan() != null){
            dto.setTrangThaiThanhToan(hoaDon.getTrangThaiThanhToan().getDisplayName());
        }
        dto.setThanhTien(hoaDon.getThanhTien());
        dto.setNgayDatHang(hoaDon.getNgayDatHang());
        dto.setNgayNhanHang(ngayNhanHang);

        List<MyOrderProductClientResponse> productList = (cthds != null ? cthds : Collections.<ChiTietHoaDon>emptyList())
                .stream().map(cthd -> toMyOrderProductClientResponse(cthd, firstImgBySpctId))
                .collect(Collectors.toList());
        dto.setMyOrderClientResponseList(productList);
        return dto;
    }

    public MyOrderProductClientResponse toMyOrderProductClientResponse(ChiTietHoaDon chiTietHoaDon){
        MyOrderProductClientResponse dto = new MyOrderProductClientResponse();
        if (chiTietHoaDon.getIdSanPhamChiTiet() != null) {
            dto.setIdSanPhamChiTiet(chiTietHoaDon.getIdSanPhamChiTiet().getId());
            Set<HinhAnh> hinhAnhs  = chiTietHoaDon.getIdSanPhamChiTiet().getHinhAnhs();
            if (hinhAnhs != null && !hinhAnhs.isEmpty()){
                HinhAnh hinhAnhDauTien = hinhAnhs.iterator().next();
                dto.setUrlImage(hinhAnhDauTien.getUrl());
            }
            if (chiTietHoaDon.getIdSanPhamChiTiet().getIdRom() != null) {
                dto.setDungLuongRom(chiTietHoaDon.getIdSanPhamChiTiet().getIdRom().getDungLuong());
            }
            if (chiTietHoaDon.getIdSanPhamChiTiet().getIdMau() != null) {
                dto.setColorName(chiTietHoaDon.getIdSanPhamChiTiet().getIdMau().getTenMau());
            }
        }
        dto.setTenSanPham(chiTietHoaDon.getTenSanPham());
        dto.setGiaSanPham(chiTietHoaDon.getDonGia());
        dto.setSoLuong(chiTietHoaDon.getSoLuong());
        return dto;
    }

    public MyOrderProductClientResponse toMyOrderProductClientResponse(
            ChiTietHoaDon chiTietHoaDon,
            Map<Integer, String> firstImgBySpctId
    ) {
        MyOrderProductClientResponse dto = new MyOrderProductClientResponse();
        if (chiTietHoaDon.getIdSanPhamChiTiet() != null) {
            dto.setIdSanPhamChiTiet(chiTietHoaDon.getIdSanPhamChiTiet().getId());
            if (chiTietHoaDon.getIdSanPhamChiTiet().getIdRom() != null) {
                dto.setDungLuongRom(chiTietHoaDon.getIdSanPhamChiTiet().getIdRom().getDungLuong());
            }
            if (chiTietHoaDon.getIdSanPhamChiTiet().getIdMau() != null) {
                dto.setColorName(chiTietHoaDon.getIdSanPhamChiTiet().getIdMau().getTenMau());
            }
            if (firstImgBySpctId != null) {
                dto.setUrlImage(firstImgBySpctId.get(chiTietHoaDon.getIdSanPhamChiTiet().getId()));
            }
        }
        dto.setTenSanPham(chiTietHoaDon.getTenSanPham());
        dto.setGiaSanPham(chiTietHoaDon.getDonGia());
        dto.setSoLuong(chiTietHoaDon.getSoLuong());
        return dto;
    }

    public MyReviewClientResponse toMyReviewClientResponse(HoaDon hoaDon){
        MyReviewClientResponse dto = new MyReviewClientResponse();
        dto.setIdHoaDon(hoaDon.getId());
        dto.setMaVanDon(hoaDon.getMaVanDon());
        if (hoaDon.getTrangThaiDonHang() != null ){
            dto.setTrangThaiGiaoHang(hoaDon.getTrangThaiDonHang().getDisplayName());
        }
        if (hoaDon.getTrangThaiThanhToan() != null){
            dto.setTrangThaiThanhToan(hoaDon.getTrangThaiThanhToan().getDisplayName());
        }
        dto.setThanhTien(hoaDon.getThanhTien());
        dto.setNgayThanhToan(hoaDon.getNgayThanhToan());
        if (hoaDon.getLichSuHoaDons() != null) {
            hoaDon.getLichSuHoaDons().stream()
                    .filter(ls -> ls.getHanhDong() == HanhDongLichSuHoaDon.COMPLETE)
                    .findFirst()
                    .ifPresent(ls -> dto.setNgayNhanhang(ls.getThoiGianThayDoi()));
        }
        dto.setMyOrderClientResponseList(
                hoaDon.getChiTietHoaDons().stream().map(this::toMyOrderProductClientResponse)
                        .collect(Collectors.toList())
        );
        return dto;
    }

    public MyReviewClientResponse toMyReviewClientResponse(
            HoaDon hoaDon,
            LocalDate ngayNhanHang,
            List<ChiTietHoaDon> cthds,
            Map<Integer, String> firstImgBySpctId
    ) {
        MyReviewClientResponse dto = new MyReviewClientResponse();
        dto.setIdHoaDon(hoaDon.getId());
        dto.setMaVanDon(hoaDon.getMaVanDon());
        if (hoaDon.getTrangThaiDonHang() != null ){
            dto.setTrangThaiGiaoHang(hoaDon.getTrangThaiDonHang().getDisplayName());
        }
        if (hoaDon.getTrangThaiThanhToan() != null){
            dto.setTrangThaiThanhToan(hoaDon.getTrangThaiThanhToan().getDisplayName());
        }
        dto.setThanhTien(hoaDon.getThanhTien());
        dto.setNgayThanhToan(hoaDon.getNgayThanhToan());
        dto.setNgayNhanhang(ngayNhanHang);

        List<MyOrderProductClientResponse> productList = (cthds != null ? cthds : Collections.<ChiTietHoaDon>emptyList())
                .stream().map(cthd -> toMyOrderProductClientResponse(cthd, firstImgBySpctId))
                .collect(Collectors.toList());
        dto.setMyOrderClientResponseList(productList);
        return dto;
    }

}
