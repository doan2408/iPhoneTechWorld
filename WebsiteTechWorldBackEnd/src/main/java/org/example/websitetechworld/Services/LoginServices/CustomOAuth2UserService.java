package org.example.websitetechworld.Services.LoginServices;

import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Entity.KhachHang;
import org.example.websitetechworld.Enum.KhachHang.TrangThaiKhachHang;
import org.example.websitetechworld.Repository.KhachHangRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final KhachHangRepository khachHangRepo;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        System.out.println("📥 Bắt đầu CustomOAuth2UserService.loadUser");

        OAuth2User oAuth2User;
        try {
            oAuth2User = super.loadUser(userRequest);
            System.out.println("✅ T: " + oAuth2User.getAttributes());
        } catch (OAuth2AuthenticationException ex) {
            System.out.println("❌ OAuth2AuthenticationException: " + ex.getError().getDescription());
            throw ex;
        } catch (Exception e) {
            System.out.println("❌ Lỗi không xác định khi load user: " + e.getMessage());
            throw new OAuth2AuthenticationException("Lỗi khi gọi super.loadUser()");
        }

        //sau khi load thành công
        String provider = userRequest.getClientRegistration().getRegistrationId(); // google hoặc facebook
        String socialId = oAuth2User.getName(); // ID mạng xã hội
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        System.out.println("🔍 OAuth2 Provider: " + provider);
        System.out.println("👤 Name: " + name);
        System.out.println("📧 Email: " + email);
        System.out.println("🆔 Social ID: " + socialId);

        Optional<KhachHang> existingUser = khachHangRepo.findBySocialId(socialId);

        if (existingUser.isEmpty()) {
            // Nếu chưa có -> tạo mới
            KhachHang newUser = new KhachHang();
            newUser.setTenKhachHang(name);
            newUser.setEmail(email);
            newUser.setSocialId(socialId);
            newUser.setProvider(provider);
            newUser.setTrangThai(TrangThaiKhachHang.ACTIVE);
            newUser.setTaiKhoan(email); // hoặc sinh 1 username từ email
            khachHangRepo.save(newUser);
        }

        return oAuth2User;
    }
}
