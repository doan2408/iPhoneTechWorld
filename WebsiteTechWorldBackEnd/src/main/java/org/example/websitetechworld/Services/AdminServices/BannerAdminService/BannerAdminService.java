package org.example.websitetechworld.Services.AdminServices.BannerAdminService;

import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Dto.Request.AdminRequest.BannerAdminRequest.BannerAdminRequest;
import org.example.websitetechworld.Dto.Response.AdminResponse.BannerAdminResponse.BannerAdminResponse;
import org.example.websitetechworld.Entity.Banner;
import org.example.websitetechworld.Repository.BannerRepository;
import org.example.websitetechworld.exception.ResourceNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerAdminService {

    private final BannerRepository bannerRepository;
    private final ModelMapper modelMapper;

    private BannerAdminResponse convert(Banner banner) {
        return modelMapper.map(banner, BannerAdminResponse.class);
    }

    // Lấy tất cả banners (bao gồm cả ẩn)
    public List<BannerAdminResponse> getAllBanners() {
        return bannerRepository.findAllByOrderByBannerTypeAscDisplayOrderAsc()
                .stream().map(this::convert).toList();
    }

    // Lấy banners theo loại (chỉ active) - dùng cho frontend client
    public List<BannerAdminResponse> getActiveBannersByType(Banner.BannerType type) {
        return bannerRepository.findByBannerTypeAndActiveTrueOrderByDisplayOrderAsc(type)
                .stream().map(this::convert).toList();
    }

    // Lấy tất cả banners theo loại (kể cả ẩn) - dùng cho admin
    public List<BannerAdminResponse> getBannersByType(Banner.BannerType type) {
        return bannerRepository.findByBannerTypeOrderByDisplayOrderAsc(type)
                .stream().map(this::convert).toList();
    }

    // Chi tiết
    public BannerAdminResponse getById(Integer id) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner ID: " + id));
        return convert(banner);
    }

    // Tạo mới
    @Transactional
    public BannerAdminResponse create(BannerAdminRequest request) {
        Banner banner = new Banner();
        banner.setImageUrl(request.getImageUrl());
        banner.setTitle(request.getTitle());
        banner.setSubtitle(request.getSubtitle());
        banner.setBadge(request.getBadge());
        banner.setLinkUrl(request.getLinkUrl());
        banner.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 1);
        banner.setActive(request.getActive() != null ? request.getActive() : true);
        banner.setBannerType(request.getBannerType() != null ? request.getBannerType() : Banner.BannerType.MAIN);
        return convert(bannerRepository.save(banner));
    }

    // Cập nhật
    @Transactional
    public BannerAdminResponse update(Integer id, BannerAdminRequest request) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner ID: " + id));

        banner.setImageUrl(request.getImageUrl());
        banner.setTitle(request.getTitle());
        banner.setSubtitle(request.getSubtitle());
        banner.setBadge(request.getBadge());
        banner.setLinkUrl(request.getLinkUrl());
        if (request.getDisplayOrder() != null) banner.setDisplayOrder(request.getDisplayOrder());
        if (request.getActive() != null) banner.setActive(request.getActive());
        if (request.getBannerType() != null) banner.setBannerType(request.getBannerType());

        return convert(bannerRepository.save(banner));
    }

    // Bật/tắt hiển thị
    @Transactional
    public BannerAdminResponse toggleActive(Integer id) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner ID: " + id));
        banner.setActive(!banner.getActive());
        return convert(bannerRepository.save(banner));
    }

    // Xóa
    @Transactional
    public BannerAdminResponse delete(Integer id) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy banner ID: " + id));
        bannerRepository.deleteById(id);
        return convert(banner);
    }

    // Cập nhật thứ tự hàng loạt
    @Transactional
    public void reorder(List<Integer> orderedIds) {
        for (int i = 0; i < orderedIds.size(); i++) {
            int finalI = i;
            bannerRepository.findById(orderedIds.get(i)).ifPresent(banner -> {
                banner.setDisplayOrder(finalI + 1);
                bannerRepository.save(banner);
            });
        }
    }
}
