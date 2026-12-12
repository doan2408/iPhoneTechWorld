package org.example.websitetechworld.Controller.AdminController.BannerAdminController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Dto.Request.AdminRequest.BannerAdminRequest.BannerAdminRequest;
import org.example.websitetechworld.Dto.Response.AdminResponse.BannerAdminResponse.BannerAdminResponse;
import org.example.websitetechworld.Entity.Banner;
import org.example.websitetechworld.Services.AdminServices.BannerAdminService.BannerAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/banner")
@Validated
public class BannerAdminController {

    private final BannerAdminService bannerAdminService;

    // GET /admin/banner — Tất cả banners (cho admin)
    @GetMapping
    public ResponseEntity<List<BannerAdminResponse>> getAllBanners() {
        return ResponseEntity.ok(bannerAdminService.getAllBanners());
    }

    // GET /admin/banner/active?type=MAIN — Các banners active theo loại (cho frontend)
    @GetMapping("/active")
    public ResponseEntity<List<BannerAdminResponse>> getActiveBanners(
            @RequestParam(defaultValue = "MAIN") Banner.BannerType type) {
        return ResponseEntity.ok(bannerAdminService.getActiveBannersByType(type));
    }

    // GET /admin/banner/by-type?type=MAIN — Tất cả banners theo loại (cho admin)
    @GetMapping("/by-type")
    public ResponseEntity<List<BannerAdminResponse>> getBannersByType(
            @RequestParam(defaultValue = "MAIN") Banner.BannerType type) {
        return ResponseEntity.ok(bannerAdminService.getBannersByType(type));
    }

    // GET /admin/banner/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BannerAdminResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(bannerAdminService.getById(id));
    }

    // POST /admin/banner
    @PostMapping
    public ResponseEntity<BannerAdminResponse> create(
            @Valid @RequestBody BannerAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bannerAdminService.create(request));
    }

    // PUT /admin/banner/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BannerAdminResponse> update(
            @PathVariable Integer id,
            @Valid @RequestBody BannerAdminRequest request) {
        return ResponseEntity.ok(bannerAdminService.update(id, request));
    }

    // PATCH /admin/banner/{id}/toggle — Bật/tắt hiển thị
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<BannerAdminResponse> toggleActive(@PathVariable Integer id) {
        return ResponseEntity.ok(bannerAdminService.toggleActive(id));
    }

    // PATCH /admin/banner/reorder — Cập nhật thứ tự
    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@RequestBody List<Integer> orderedIds) {
        bannerAdminService.reorder(orderedIds);
        return ResponseEntity.ok().build();
    }

    // DELETE /admin/banner/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<BannerAdminResponse> delete(@PathVariable Integer id) {
        return ResponseEntity.ok(bannerAdminService.delete(id));
    }
}
