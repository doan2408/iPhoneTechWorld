package org.example.websitetechworld.Config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Entity.KhachHang;
import org.example.websitetechworld.Enum.KhachHang.TrangThaiKhachHang;
import org.example.websitetechworld.Repository.KhachHangRepository;
import org.example.websitetechworld.Repository.TokenService;
import org.example.websitetechworld.Repository.UserTokenService;
import org.example.websitetechworld.Services.LoginServices.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final UserTokenService userTokenService;
    private final TokenService tokenService;
    private final KhachHangRepository khachHangRepo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        System.out.println("🔥 onAuthenticationSuccess được gọi!");

        if (!(authentication.getPrincipal() instanceof OAuth2User)) {
            System.out.println("⚠️ Principal không phải OAuth2User → không xử lý được.");
            response.sendRedirect("http://localhost:5173/oauth2/failure");
            return;
        }

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        System.out.println("🎯 OAuth2User nhận được: " + oAuth2User.getAttributes());
        String email = oAuth2User.getAttribute("email");
        String provider = authentication.getAuthorities().toString().contains("facebook") ? "facebook" : "google";

        // Tìm hoặc tạo user (ở đây ví dụ là Khách hàng)
        KhachHang kh = khachHangRepo.findByEmail(email).orElseGet(() -> {
            KhachHang newKh = new KhachHang();
            newKh.setEmail(email);
            newKh.setTaiKhoan(email);
            newKh.setTenKhachHang(oAuth2User.getAttribute("name"));
            newKh.setSocialId(oAuth2User.getName());
            newKh.setProvider(provider);
            newKh.setTrangThai(TrangThaiKhachHang.ACTIVE);
            khachHangRepo.save(newKh);
            return newKh;
        });

        // Tạo token
        CustomUserDetails userDetails = new CustomUserDetails(kh);
        String accessToken = tokenService.generateAccessToken(userDetails);
        String refreshToken = tokenService.generateRefreshToken(userDetails);

        userTokenService.saveTokens(userDetails, accessToken, refreshToken);

        // Redirect về frontend kèm token
        String redirectUrl = "http://localhost:5173/oauth2/success"
                + "?accessToken=" + accessToken
                + "&refreshToken=" + refreshToken;

        System.out.println("OAuth2 login thành công, email: " + email);
        System.out.println("Access token: " + accessToken);
        System.out.println("Redirecting to: " + redirectUrl);

        response.sendRedirect(redirectUrl);
    }

}
