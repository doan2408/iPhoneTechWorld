package org.example.websitetechworld.Controller.GuestController;

import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Dto.Response.AdminResponse.BannerAdminResponse.BannerAdminResponse;
import org.example.websitetechworld.Entity.Banner;
import org.example.websitetechworld.Services.AdminServices.BannerAdminService.BannerAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public Banner Controller - không cần xác thực
 * Dùng cho trang chủ (guest + client) để hiển thị banner
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/banner")
public class BannerPublicController {

    private final BannerAdminService bannerAdminService;

    // GET /public/banner/main — Banner chính đang active
    @GetMapping("/main")
    public ResponseEntity<List<BannerAdminResponse>> getMainBanners() {
        return ResponseEntity.ok(bannerAdminService.getActiveBannersByType(Banner.BannerType.MAIN));
    }

    // GET /public/banner/sub — Banner phụ đang active
    @GetMapping("/sub")
    public ResponseEntity<List<BannerAdminResponse>> getSubBanners() {
        return ResponseEntity.ok(bannerAdminService.getActiveBannersByType(Banner.BannerType.SUB));
    }
}
