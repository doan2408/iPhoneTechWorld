package org.example.websitetechworld.Dto.Response.AdminResponse.BannerAdminResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.websitetechworld.Entity.Banner;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BannerAdminResponse {

    private Integer id;
    private String imageUrl;
    private String title;
    private String subtitle;
    private String badge;
    private String linkUrl;
    private Integer displayOrder;
    private Boolean active;
    private Banner.BannerType bannerType;
}
