package org.example.websitetechworld.Dto.Request.AdminRequest.BannerAdminRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.websitetechworld.Entity.Banner;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BannerAdminRequest {

    @NotBlank(message = "URL hình ảnh không được để trống")
    @Size(max = 500, message = "URL hình ảnh không được vượt quá 500 ký tự")
    private String imageUrl;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 200, message = "Tiêu đề không được vượt quá 200 ký tự")
    private String title;

    @Size(max = 300, message = "Mô tả không được vượt quá 300 ký tự")
    private String subtitle;

    @Size(max = 100, message = "Badge không được vượt quá 100 ký tự")
    private String badge;

    @Size(max = 300, message = "Link không được vượt quá 300 ký tự")
    private String linkUrl;

    private Integer displayOrder;

    private Boolean active;

    private Banner.BannerType bannerType;
}
