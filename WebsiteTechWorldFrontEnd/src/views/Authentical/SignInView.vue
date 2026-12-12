<script setup>
import { ElMessage } from "element-plus";
import { onMounted, reactive, ref, watch } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useStore } from "vuex";
import { User, Lock, ArrowRight } from "@element-plus/icons-vue";
import { cartService } from '@/service/ClientService/GioHang/GioHangClientService';
import headerState from "@/components/Client/modules/headerState";
import axios from "axios";

const tai_khoan = ref("");
const mat_khau = ref("");
const errors = reactive({});
const isLoading = ref(false);
const isSocialLoading = ref(""); // 'google' | 'facebook' | ''
const router = useRouter();
const route = useRoute();
const store = useStore();
const emit = defineEmits(["switchToRegister"]);
const count = ref(0);

if (!store.hasModule('headerState')) {
  store.registerModule('headerState', headerState);
}

const guiLenHeader = () => {
  store.commit('headerState/setCartItemCount', count.value);
};

// ─── Login truyền thống ───────────────────────────────────────────
const handleLogin = async () => {
  if (!tai_khoan.value.trim() || !mat_khau.value.trim()) {
    ElMessage.error("Vui lòng nhập tài khoản và mật khẩu");
    return;
  }
  try {
    isLoading.value = true;
    await store.dispatch("login", {
      taiKhoan: tai_khoan.value,
      matKhau: mat_khau.value,
    });

    let redirectPath = route.query.redirect || getDefaultRedirect();
    if (!redirectPath || redirectPath === "/") {
      redirectPath = getDefaultRedirect();
    }
    if (store.getters.isCustomer) {
      if (redirectPath.startsWith("/?") || redirectPath === "/" || redirectPath === "/client/home") {
        redirectPath = redirectPath === "/client/home" ? "/" : redirectPath;
      } else if (!redirectPath.startsWith("/client")) {
        redirectPath = `/client${redirectPath}`;
      }
    } else if (!store.getters.isCustomer) {
      redirectPath = getDefaultRedirect();
    }

    router.push(redirectPath);
    const user = JSON.parse(localStorage.getItem("user"));
    try { count.value = await cartService.cartCount(user.id); } catch {}
    guiLenHeader();
    ElMessage.success("Đăng nhập thành công !");
  } catch (err) {
    if (Array.isArray(err)) {
      err.forEach(({ field, message }) => {
        if (field === "trang_thai") ElMessage.error(message);
        else errors[field] = message;
      });
    }
  } finally {
    isLoading.value = false;
  }
};

function getDefaultRedirect() {
  if (store.getters.isAdmin) return "/admin/ban-hang";
  if (store.getters.isStaff) return "/admin/ban-hang";
  if (store.getters.isCustomer) return "/client/home";
  return "/";
}

watch([tai_khoan, mat_khau], () => {
  delete errors.tai_khoan;
  delete errors.mat_khau;
  delete errors.server;
});

// ─── Social login helper ──────────────────────────────────────────
const handleSocialLoginResponse = async (data) => {
  // Lưu giống login thường
  store.commit("setRoles", data.roles);
  store.commit("setTokens", { accessToken: data.accessToken, refreshToken: data.refreshToken });
  store.commit("setLoggedIn", true);
  localStorage.setItem("isLoggedIn", "true");

  const userObj = {
    id: data.id,
    fullName: data.fullName,
    roles: data.roles
  };
  store.commit("setUser", userObj);
  localStorage.setItem("user", JSON.stringify(userObj));

  try { count.value = await cartService.cartCount(data.id); } catch {}
  guiLenHeader();
  ElMessage.success(data.message || "Đăng nhập thành công!");

  // Redirect giống hàm handleLogin
  let redirectPath = route.query.redirect || getDefaultRedirect();
  if (!redirectPath || redirectPath === "/") redirectPath = getDefaultRedirect();
  if (store.getters.isCustomer) {
    if (redirectPath.startsWith("/?") || redirectPath === "/" || redirectPath === "/client/home") {
      redirectPath = redirectPath === "/client/home" ? "/" : redirectPath;
    } else if (!redirectPath.startsWith("/client")) {
      redirectPath = `/client${redirectPath}`;
    }
  } else if (!store.getters.isCustomer) redirectPath = getDefaultRedirect();

  router.push(redirectPath);
};

// ─── GOOGLE SIGN-IN ───────────────────────────────────────────────
const initGoogleSignIn = () => {
  if (!window.google?.accounts) return;
  window.google.accounts.id.initialize({
    client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
    callback: async (response) => {
      isSocialLoading.value = 'google';
      try {
        const res = await axios.post("http://localhost:8080/api/auth/social/google", {
          idToken: response.credential
        });
        await handleSocialLoginResponse(res.data);
      } catch (e) {
        ElMessage.error(e?.response?.data?.message || "Đăng nhập Google thất bại");
      } finally {
        isSocialLoading.value = '';
      }
    }
  });
  window.google.accounts.id.renderButton(
    document.getElementById('google-signin-btn'),
    { theme: 'outline', size: 'large', type: 'standard', shape: 'rectangular', width: 380 }
  );
};

// ─── FACEBOOK SIGN-IN ─────────────────────────────────────────────
const handleFacebookLogin = () => {
  if (!window.FB) { ElMessage.error("Facebook SDK chưa tải xong"); return; }
  isSocialLoading.value = 'facebook';
  window.FB.login(async (response) => {
    if (response.status === 'connected') {
      const { accessToken, userID } = response.authResponse;
      try {
        const res = await axios.post("http://localhost:8080/api/auth/social/facebook", {
          accessToken, userId: userID
        });
        await handleSocialLoginResponse(res.data);
      } catch (e) {
        ElMessage.error(e?.response?.data?.message || "Đăng nhập Facebook thất bại");
        isSocialLoading.value = '';
      }
    } else {
      ElMessage.warning("Bạn đã hủy đăng nhập Facebook");
      isSocialLoading.value = '';
    }
  }, { scope: 'email,public_profile' });
};

onMounted(() => {
  window.scrollTo({ top: 0, left: 0, behavior: "smooth" });

  // Load Google SDK
  const gScript = document.createElement('script');
  gScript.src = 'https://accounts.google.com/gsi/client';
  gScript.async = true;
  gScript.defer = true;
  gScript.onload = initGoogleSignIn;
  document.head.appendChild(gScript);

  // Load Facebook SDK
  window.fbAsyncInit = function() {
    window.FB.init({
      appId: import.meta.env.VITE_FACEBOOK_APP_ID,
      cookie: true,
      xfbml: true,
      version: 'v19.0'
    });
  };
  if (!document.getElementById('facebook-jssdk')) {
    const fbScript = document.createElement('script');
    fbScript.id = 'facebook-jssdk';
    fbScript.src = 'https://connect.facebook.net/vi_VN/sdk.js';
    fbScript.async = true;
    document.head.appendChild(fbScript);
  }
});
</script>

<template>
  <div class="auth-wrapper">
    <div class="auth-visual">
      <div class="visual-content">
        <div class="logo-area">
          <span class="logo-icon">💠</span> TechWorld
        </div>
        <h1 class="visual-heading">
          Khám phá thế giới <br />
          <span class="highlight-text">Công Nghệ Đỉnh Cao</span>
        </h1>
        <p class="visual-desc">
          Đăng nhập để trải nghiệm mua sắm thiết bị công nghệ với ưu đãi tốt nhất dành riêng cho bạn.
        </p>
        
        <div class="circle c1"></div>
        <div class="circle c2"></div>
      </div>
      <div class="visual-overlay"></div>
    </div>

    <div class="auth-form-container">
      <div class="form-wrapper">
        <div class="form-header">
          <h2>Chào mừng trở lại! 👋</h2>
          <p>Vui lòng nhập thông tin để đăng nhập</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="input-group" :class="{ error: errors.tai_khoan }">
            <label>Tài khoản</label>
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <input
                v-model.trim="tai_khoan"
                type="text"
                placeholder="Nhập username của bạn"
                @input="tai_khoan = tai_khoan.replace(/\s/g, '')"
              />
            </div>
            <span v-if="errors.tai_khoan" class="error-msg">{{ errors.tai_khoan }}</span>
          </div>

          <div class="input-group" :class="{ error: errors.mat_khau }">
            <label>Mật khẩu</label>
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <input
                v-model.trim="mat_khau"
                type="password"
                placeholder="Nhập mật khẩu"
              />
            </div>
            <span v-if="errors.mat_khau" class="error-msg">{{ errors.mat_khau }}</span>
          </div>

          <div v-if="errors.server" class="server-error">
            {{ errors.server }}
          </div>

          <div class="form-actions">
            <router-link to="/forgot-password" class="forgot-link">Quên mật khẩu?</router-link>
          </div>

          <button type="submit" :disabled="isLoading" class="btn-submit">
            <span v-if="!isLoading">Đăng nhập ngay</span>
            <span v-else class="loader"></span>
            <el-icon v-if="!isLoading" class="btn-icon"><ArrowRight /></el-icon>
          </button>

          <div class="switch-auth">
            Chưa có tài khoản?
            <span @click="emit('switchToRegister')" class="register-link">Đăng ký ngay</span>
          </div>

          <!-- Social Divider -->
          <div class="social-divider">
            <span class="divider-line"></span>
            <span class="divider-text">hoặc tiếp tục với</span>
            <span class="divider-line"></span>
          </div>

          <!-- Google Sign-In Button (rendered by SDK) -->
          <div id="google-signin-btn" class="google-btn-wrap"></div>

          <!-- Facebook Sign-In Button -->
          <button
            type="button"
            class="btn-facebook"
            @click="handleFacebookLogin"
            :disabled="isSocialLoading !== ''"
          >
            <span v-if="isSocialLoading === 'facebook'" class="loader"></span>
            <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="#1877F2">
              <path d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/>
            </svg>
            <span v-if="isSocialLoading !== 'facebook'">Tiếp tục với Facebook</span>
            <span v-else>Đang đăng nhập...</span>
          </button>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap');

/* Social divider */
.social-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0.5rem 0;
}
.divider-line {
  flex: 1;
  height: 1px;
  background: rgba(255,255,255,0.12);
}
.divider-text {
  font-size: 0.8rem;
  color: #64748b;
  white-space: nowrap;
}

/* Google button wrapper */
.google-btn-wrap {
  display: flex;
  justify-content: center;
  min-height: 42px;
}

/* Facebook button */
.btn-facebook {
  width: 100%;
  background: #1877F2;
  color: white;
  padding: 0.75rem 1rem;
  border-radius: 12px;
  border: none;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  transition: all 0.25s ease;
  font-family: 'Plus Jakarta Sans', sans-serif;
}
.btn-facebook:hover:not(:disabled) {
  background: #0d65d8;
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(24,119,242,0.35);
}
.btn-facebook:disabled { opacity: 0.65; cursor: not-allowed; }

.auth-wrapper {
  display: flex;
  min-height: 100vh;
  width: 100vw;
  background-color: #0f172a; /* Màu nền tối chủ đạo */
  font-family: 'Plus Jakarta Sans', sans-serif;
  overflow: hidden;
}

/* --- PHẦN TRÁI (VISUAL) --- */
.auth-visual {
  flex: 1.2;
  position: relative;
  background-image: url("https://images.unsplash.com/photo-1550745165-9bc0b252726f?q=80&w=2070&auto=format&fit=crop");
  background-size: cover;
  background-position: center;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 6rem;
  overflow: hidden;
}

.visual-overlay {
  position: absolute;
  top: 0; left: 0; width: 100%; height: 100%;
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.9) 0%, rgba(30, 58, 138, 0.8) 100%);
  z-index: 1;
}

.visual-content {
  position: relative;
  z-index: 2;
  color: white;
  animation: fadeSlideRight 1s ease-out;
}

.logo-area {
  font-size: 1.5rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 3rem;
  color: #38bdf8;
}

.visual-heading {
  font-size: 3.5rem;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 1.5rem;
}

.highlight-text {
  background: linear-gradient(to right, #38bdf8, #818cf8);
  -webkit-text-fill-color: transparent;
}

.visual-desc {
  font-size: 1.1rem;
  color: #cbd5e1;
  max-width: 500px;
  line-height: 1.6;
}

/* Hình tròn trang trí */
.circle {
  position: absolute;
  border-radius: 50%;
  z-index: 1;
  filter: blur(60px);
}
.c1 {
  width: 300px; height: 300px;
  background: rgba(56, 189, 248, 0.3);
  top: -50px; right: -50px;
  animation: float 6s infinite ease-in-out;
}
.c2 {
  width: 200px; height: 200px;
  background: rgba(129, 140, 248, 0.3);
  bottom: 50px; left: 50px;
  animation: float 8s infinite ease-in-out reverse;
}

/* --- PHẦN PHẢI (FORM) --- */
.auth-form-container {
  flex: 1;
  background: #0f172a;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  position: relative;
}

.form-wrapper {
  width: 100%;
  max-width: 440px;
  animation: fadeSlideUp 0.8s ease-out;
}

.form-header {
  margin-bottom: 2.5rem;
  text-align: center;
}

.form-header h2 {
  color: #fff;
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.form-header p {
  color: #94a3b8;
  font-size: 0.95rem;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

/* Input Styles */
.input-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.input-group label {
  color: #e2e8f0;
  font-size: 0.9rem;
  font-weight: 500;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-wrapper input {
  width: 100%;
  background: #1e293b;
  border: 1px solid #334155;
  padding: 1rem 1rem 1rem 2.8rem;
  border-radius: 12px;
  color: #fff;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.input-icon {
  position: absolute;
  left: 1rem;
  color: #94a3b8;
  font-size: 1.2rem;
  transition: all 0.3s ease;
}

.input-wrapper input:focus {
  outline: none;
  border-color: #38bdf8;
  box-shadow: 0 0 0 4px rgba(56, 189, 248, 0.1);
  background: #0f172a;
}

.input-wrapper input:focus + .input-icon {
  color: #38bdf8;
}

/* Error States */
.error input {
  border-color: #ef4444;
}
.error-msg {
  color: #ef4444;
  font-size: 0.85rem;
}
.server-error {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  padding: 0.8rem;
  border-radius: 8px;
  font-size: 0.9rem;
  text-align: center;
}

/* Actions */
.form-actions {
  display: flex;
  justify-content: flex-end;
}

.forgot-link {
  color: #38bdf8;
  font-size: 0.9rem;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s;
}

.forgot-link:hover {
  color: #7dd3fc;
  text-decoration: underline;
}

/* Button Submit */
.btn-submit {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  color: white;
  padding: 1rem;
  border-radius: 12px;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  transition: all 0.3s ease;
  margin-top: 0.5rem;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px -5px rgba(37, 99, 235, 0.4);
}

.btn-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Switch Auth */
.switch-auth {
  text-align: center;
  color: #94a3b8;
  font-size: 0.95rem;
  margin-top: 1rem;
}

.register-link {
  color: #38bdf8;
  font-weight: 600;
  cursor: pointer;
  margin-left: 5px;
  transition: 0.2s;
}

.register-link:hover {
  color: #7dd3fc;
  text-decoration: underline;
}

/* Loader */
.loader {
  width: 20px;
  height: 20px;
  border: 2px solid #fff;
  border-bottom-color: transparent;
  border-radius: 50%;
  animation: rotation 1s linear infinite;
}

/* Keyframes */
@keyframes rotation {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -20px); }
}

@keyframes fadeSlideRight {
  from { opacity: 0; transform: translateX(-30px); }
  to { opacity: 1; transform: translateX(0); }
}

@keyframes fadeSlideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive */
@media (max-width: 1024px) {
  .auth-visual {
    padding: 3rem;
  }
  .visual-heading {
    font-size: 2.5rem;
  }
}

@media (max-width: 768px) {
  .auth-wrapper {
    flex-direction: column;
  }
  .auth-visual {
    display: none; /* Ẩn phần ảnh trên mobile để tập trung login */
  }
  .auth-form-container {
    padding: 1.5rem;
  }
}
</style>