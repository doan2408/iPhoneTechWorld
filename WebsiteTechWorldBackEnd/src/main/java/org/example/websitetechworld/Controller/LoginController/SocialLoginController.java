package org.example.websitetechworld.Controller.LoginController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.websitetechworld.Entity.KhachHang;
import org.example.websitetechworld.Enum.KhachHang.TrangThaiKhachHang;
import org.example.websitetechworld.Repository.KhachHangRepository;
import org.example.websitetechworld.Services.LoginServices.CustomUserDetails;
import org.example.websitetechworld.Repository.TokenService;
import org.example.websitetechworld.Repository.UserTokenService;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Social Login Controller
 *
 * Flow:
 *  1. Frontend dùng Google One Tap SDK → lấy credential (idToken JWT)
 *  2. Frontend dùng Facebook JS SDK → lấy accessToken + userId
 *  3. POST lên đây → verify với Google/Facebook API
 *  4. Tìm / tạo KhachHang → trả JWT nội bộ
 *
 * Endpoints (tất cả trong /api/auth/** → đã permitAll):
 *   POST /api/auth/social/google    body: { "idToken": "..." }
 *   POST /api/auth/social/facebook  body: { "accessToken": "...", "userId": "..." }
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/social")
public class SocialLoginController {

    private final TokenService tokenService;
    private final UserTokenService userTokenService;
    private final KhachHangRepository khachHangRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    // ─────────────────────────────────────────────────────────────
    //  GOOGLE SIGN-IN
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/google")
    @Transactional
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String idToken = body.get("idToken");
        if (idToken == null || idToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "idToken không hợp lệ"));
        }

        try {
            // Verify id_token với Google tokeninfo endpoint (đơn giản, không cần client secret)
            String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken;
            RestTemplate rest = new RestTemplate();
            ResponseEntity<String> googleRes = rest.getForEntity(url, String.class);

            if (!googleRes.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Google token không hợp lệ"));
            }

            JsonNode info = objectMapper.readTree(googleRes.getBody());

            // Kiểm tra các field bắt buộc
            if (!info.has("sub") || !info.has("email")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Không lấy được thông tin từ Google"));
            }

            String googleId = info.get("sub").asText();
            String email    = info.get("email").asText();
            String name     = info.has("name") ? info.get("name").asText() : email.split("@")[0];

            return processOAuthUser(email, name, googleId, "google");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Lỗi xác thực Google: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  FACEBOOK SIGN-IN
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/facebook")
    @Transactional
    public ResponseEntity<?> loginWithFacebook(@RequestBody Map<String, String> body) {
        String accessToken = body.get("accessToken");
        String userId      = body.get("userId");

        if (accessToken == null || userId == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "accessToken và userId không được để trống"));
        }

        try {
            // Verify với Facebook Graph API
            String url = "https://graph.facebook.com/" + userId
                    + "?fields=id,name,email&access_token=" + accessToken;
            RestTemplate rest = new RestTemplate();
            ResponseEntity<String> fbRes = rest.getForEntity(url, String.class);

            if (!fbRes.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Facebook token không hợp lệ"));
            }

            JsonNode info = objectMapper.readTree(fbRes.getBody());

            // Verify userId khớp
            if (!info.has("id") || !fbRes.getBody().contains("\"id\":\"" + userId + "\"")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "userId không khớp với access token"));
            }

            String fbId  = info.get("id").asText();
            String name  = info.has("name") ? info.get("name").asText() : "Facebook User";
            // Facebook email chỉ có khi user cấp quyền email
            String email = info.has("email")
                    ? info.get("email").asText()
                    : fbId + "@facebook.local";

            return processOAuthUser(email, name, fbId, "facebook");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Lỗi xác thực Facebook: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  COMMON: Tìm hoặc tạo KhachHang → trả JWT
    // ─────────────────────────────────────────────────────────────
    private ResponseEntity<?> processOAuthUser(String email, String fullName, String socialId, String provider) {
        KhachHang account;

        // 1. Tìm theo socialId trước (tránh duplicate khi user đổi email)
        Optional<KhachHang> bySocialId = khachHangRepository.findBySocialId(socialId);
        if (bySocialId.isPresent()) {
            account = bySocialId.get();
        } else {
            // 2. Tìm theo email
            Optional<KhachHang> byEmail = khachHangRepository.findByEmail(email);
            if (byEmail.isPresent()) {
                // Link social ID vào tài khoản đã có
                account = byEmail.get();
                account.setSocialProvider(provider);
                account.setSocialId(socialId);
                khachHangRepository.save(account);
            } else {
                // 3. Tạo tài khoản mới
                account = createSocialAccount(email, fullName, socialId, provider);
            }
        }

        // Kiểm tra trạng thái
        if (account.getTrangThai() == null || !account.getTrangThai().equals(TrangThaiKhachHang.ACTIVE.name())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Tài khoản đã bị vô hiệu hóa"));
        }

        // Tạo JWT nội bộ
        CustomUserDetails userDetails = new CustomUserDetails(account);
        String accessToken  = tokenService.generateAccessToken(userDetails);
        String refreshToken = tokenService.generateRefreshToken(userDetails);
        userTokenService.saveTokens(userDetails, accessToken, refreshToken);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "message", "Đăng nhập " + provider + " thành công!",
                "roles", roles,
                "id", userDetails.getId(),
                "fullName", Optional.ofNullable(userDetails.getFullName()).orElse(""),
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "accessTokenExpiresAt", LocalDateTime.now().plusHours(2),
                "refreshTokenExpiresAt", LocalDateTime.now().plusDays(7)
        ));
    }

    // ─────────────────────────────────────────────────────────────
    //  Tạo tài khoản KhachHang mới từ social info
    // ─────────────────────────────────────────────────────────────
    private KhachHang createSocialAccount(String email, String fullName, String socialId, String provider) {
        // Sinh username từ email, tránh trùng
        String base = email.split("@")[0].replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        if (base.isEmpty()) base = "user";
        String username = base;
        int suffix = 1;
        while (khachHangRepository.existsByTaiKhoan(username)) {
            username = base + suffix++;
        }

        KhachHang kh = new KhachHang();
        kh.setTaiKhoan(username);
        kh.setEmail(email);
        kh.setTenKhachHang(fullName);
        // Password random — user không có mật khẩu trực tiếp, chỉ login bằng social
        kh.setMatKhau(passwordEncoder.encode(UUID.randomUUID().toString()));
        kh.setTrangThai(TrangThaiKhachHang.ACTIVE);
        kh.setSocialProvider(provider);
        kh.setSocialId(socialId);

        return khachHangRepository.save(kh);
    }
}
