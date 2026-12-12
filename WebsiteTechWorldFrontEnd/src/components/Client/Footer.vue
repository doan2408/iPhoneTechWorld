<template>
  <footer class="site-footer">
    <div class="footer-main">
      <div class="footer-container">

        <!-- Col 1: Brand & Contact -->
        <div class="footer-col footer-brand">
          <div class="footer-logo">TechWorld</div>
          <p class="footer-desc">Hệ thống phân phối thiết bị công nghệ uy tín hàng đầu Việt Nam. Chính hãng — Bảo hành tốt — Giá tốt nhất.</p>
          <div class="contact-block">
            <div class="contact-item">
              <strong>Hotline mua hàng:</strong>
              <a href="tel:19001234" class="contact-phone">1900-1234</a>
            </div>
            <div class="contact-item">
              <strong>Email hỗ trợ:</strong>
              <a href="mailto:support@techworld.vn" class="contact-phone">support@techworld.vn</a>
            </div>
          </div>
          <!-- Social -->
          <div class="social-row">
            <a href="#" class="social-icon-btn" title="Facebook">
              <i class="fab fa-facebook-f"></i>
            </a>
            <a href="#" class="social-icon-btn" title="TikTok">
              <i class="fab fa-tiktok"></i>
            </a>
            <a href="#" class="social-icon-btn" title="YouTube">
              <i class="fab fa-youtube"></i>
            </a>
            <a href="#" class="social-icon-btn zalo-btn" title="Zalo">Zalo</a>
          </div>
        </div>

        <!-- Col 2: Products -->
        <div class="footer-col">
          <h4 class="footer-heading">Sản phẩm</h4>
          <ul class="footer-links">
            <li><a href="#">iPhone</a></li>
            <li><a href="#">Samsung</a></li>
            <li><a href="#">Laptop</a></li>
            <li><a href="#">iPad / Tablet</a></li>
            <li><a href="#">Đồng hồ thông minh</a></li>
            <li><a href="#">Phụ kiện</a></li>
          </ul>
        </div>

        <!-- Col 3: Support -->
        <div class="footer-col">
          <h4 class="footer-heading">Hỗ trợ</h4>
          <ul class="footer-links">
            <li><a href="#">Chính sách bảo hành</a></li>
            <li><a href="#">Hướng dẫn mua hàng</a></li>
            <li><a href="#">Chính sách đổi trả</a></li>
            <li><a href="#">Tra cứu đơn hàng</a></li>
            <li><a href="#">Phương thức thanh toán</a></li>
            <li><router-link to="/login">Đăng nhập</router-link></li>
          </ul>
        </div>

        <!-- Col 4: Location -->
        <div class="footer-col">
          <h4 class="footer-heading">Về chúng tôi</h4>
          <ul class="footer-links">
            <li><a href="#">Giới thiệu TechWorld</a></li>
            <li><a href="#">Tuyển dụng</a></li>
            <li><a href="#">Hệ thống cửa hàng</a></li>
            <li><a href="#">Tin tức công nghệ</a></li>
            <li><a href="#">Đánh giá chất lượng</a></li>
          </ul>
        </div>
      </div>
    </div>

    <!-- Bottom Bar -->
    <div class="footer-bottom">
      <div class="footer-container footer-bottom-content">
        <p>© {{ currentYear }} TechWorld. Tất cả quyền được bảo lưu.</p>
        <div class="footer-bottom-links">
          <a href="#">Điều khoản sử dụng</a>
          <span>|</span>
          <a href="#">Chính sách bảo mật</a>
          <span>|</span>
          <a href="#">Sitemap</a>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref } from 'vue'
const currentYear = new Date().getFullYear()
</script>

<style scoped>
/* ==============================
   SITE FOOTER - Shopdunk Dark Style
   ============================== */
.site-footer {
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", sans-serif;
}

/* ---- MAIN SECTION ---- */
.footer-main {
  background: #1d1d1f;
  padding: 60px 0 40px;
  border-top: 1px solid rgba(255,255,255,0.08);
}

.footer-container {
  max-width: 1320px;
  margin: 0 auto;
  padding: 0 20px;
}

/* Grid: 4 cột */
.footer-main .footer-container {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1fr;
  gap: 48px;
}

/* ---- COL 1 BRAND ---- */
.footer-logo {
  font-size: 24px;
  font-weight: 700;
  color: #f5f5f7;
  margin-bottom: 14px;
  letter-spacing: -0.5px;
}

.footer-desc {
  color: rgba(255,255,255,0.45);
  font-size: 13px;
  line-height: 1.7;
  margin-bottom: 24px;
}

.contact-block { margin-bottom: 24px; }

.contact-item {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
  color: rgba(255,255,255,0.55);
}

.contact-item strong { color: rgba(255,255,255,0.7); white-space: nowrap; }

.contact-phone {
  color: #0071e3;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.2s;
}

.contact-phone:hover { color: #0091ff; }

/* Social Icons */
.social-row { display: flex; gap: 10px; align-items: center; }

.social-icon-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.2);
  color: rgba(255,255,255,0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
}

.social-icon-btn:hover {
  border-color: rgba(255,255,255,0.5);
  color: #fff;
  background: rgba(255,255,255,0.1);
}

.zalo-btn { font-size: 11px; font-weight: 700; }

/* ---- COLS 2-4 ---- */
.footer-heading {
  font-size: 13px;
  font-weight: 600;
  color: #f5f5f7;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 20px;
}

.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.footer-links a {
  color: rgba(255,255,255,0.45);
  text-decoration: none;
  font-size: 13px;
  transition: color 0.2s;
  line-height: 1;
}

.footer-links a:hover { color: rgba(255,255,255,0.9); }

/* ---- BOTTOM BAR ---- */
.footer-bottom {
  background: #111;
  padding: 16px 0;
}

.footer-bottom-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.footer-bottom p {
  margin: 0;
  font-size: 12px;
  color: rgba(255,255,255,0.3);
}

.footer-bottom-links {
  display: flex;
  align-items: center;
  gap: 10px;
}

.footer-bottom-links a {
  font-size: 12px;
  color: rgba(255,255,255,0.3);
  text-decoration: none;
  transition: color 0.2s;
}

.footer-bottom-links a:hover { color: rgba(255,255,255,0.7); }

.footer-bottom-links span { color: rgba(255,255,255,0.15); font-size: 10px; }

/* Responsive */
@media (max-width: 1024px) {
  .footer-main .footer-container { grid-template-columns: 1fr 1fr; gap: 36px; }
}

@media (max-width: 600px) {
  .footer-main .footer-container { grid-template-columns: 1fr; gap: 32px; }
  .footer-main { padding: 40px 0 30px; }
  .footer-bottom-content { flex-direction: column; text-align: center; }
}
</style>
