<script lang="ts" setup>
import { ref, onMounted, computed } from "vue";
import { useRouter, useRoute } from "vue-router";
import LoginService from "@/Service/LoginService/Login.js";
import { CartService } from "@/Service/ClientService/GioHang/CartService";
import store from "@/Service/LoginService/Store.js";

const isLoggedIn = ref<boolean>(false);
const router = useRouter();
const route = useRoute();
const searchQuery = ref("");
const isScrolled = ref(false);

onMounted(async () => {
  const storedLoginStatus = localStorage.getItem("isLoggedIn");
  if (storedLoginStatus === "true") {
    try {
      await LoginService.getCurrentUser();
      isLoggedIn.value = true;
    } catch (err) {
      isLoggedIn.value = false;
      localStorage.removeItem("isLoggedIn");
    }
  } else {
    isLoggedIn.value = false;
  }

  window.addEventListener("scroll", () => {
    isScrolled.value = window.scrollY > 10;
  });
});

const handleLogout = async () => {
  try {
    await LoginService.logout();
    isLoggedIn.value = false;
    store.commit("clearUser");
    router.push("/login");
  } catch (err) {
    console.error("Lỗi đăng xuất:", err);
  }
};

const isLoginPage = computed(() => route.path === '/login');

const getLoginLink = computed(() => {
  if (isLoginPage.value) return null;
  return `/login?redirect=${encodeURIComponent(route.fullPath)}`;
});

const goToLogin = () => {
  if (getLoginLink.value) {
    router.push(getLoginLink.value);
  }
};

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push(`/?q=${encodeURIComponent(searchQuery.value.trim())}`);
  }
};

const categories = [
  { label: "iPhone", path: "/?loai=1" },
  { label: "Samsung", path: "/?loai=2" },
  { label: "Laptop", path: "/?loai=3" },
  { label: "iPad", path: "/?loai=4" },
  { label: "Phụ kiện", path: "/?loai=5" },
  { label: "Đồng hồ", path: "/?loai=6" },
];

const userInfo = computed(() => store.state.user);
</script>

<template>
  <header :class="['site-header', { scrolled: isScrolled }]">
    <!-- Top Bar: Logo | Search | Actions -->
    <div class="header-top">
      <div class="header-container">
        <!-- Logo -->
        <div class="header-logo">
          <router-link to="/" class="logo-link">
            <span class="logo-text">TechWorld</span>
          </router-link>
        </div>

        <!-- Search Bar -->
        <div class="header-search">
          <div class="search-wrapper">
            <i class="fa fa-search search-icon"></i>
            <input
              v-model="searchQuery"
              type="text"
              class="search-input"
              placeholder="Tìm kiếm iPhone, Samsung, Laptop..."
              @keydown.enter="handleSearch"
            />
          </div>
        </div>

        <!-- Right Actions -->
        <div class="header-actions">
          <!-- Order Tracking -->
          <router-link to="/order-tracking-search" class="action-btn">
            <i class="fa fa-file-alt"></i>
            <span class="action-label">Tra cứu đơn</span>
          </router-link>

          <!-- Live Stream -->
          <router-link to="/viewer" class="action-btn">
            <i class="fa-solid fa-circle-dot live-dot"></i>
            <span class="action-label">Live</span>
          </router-link>

          <!-- Cart -->
          <router-link to="/shopping-cart" class="action-btn cart-btn">
            <div class="cart-icon-wrap">
              <i class="fa fa-shopping-cart"></i>
              <span v-if="CartService.cartCount" class="cart-badge">{{ CartService.cartCount }}</span>
            </div>
            <span class="action-label">Giỏ hàng</span>
          </router-link>

          <!-- User -->
          <div class="action-btn user-btn" v-if="!isLoggedIn" @click="goToLogin">
            <i class="fa fa-user"></i>
            <span class="action-label">Đăng nhập</span>
          </div>
          <div class="action-btn user-btn user-logged" v-else>
            <i class="fa fa-user-circle"></i>
            <span class="action-label">{{ userInfo?.fullName?.split(' ').pop() || 'Tài khoản' }}</span>
            <!-- Dropdown -->
            <div class="user-dropdown">
              <div class="user-dropdown-inner">
                <router-link to="/client/profile"><i class="fa fa-id-card"></i> Tài khoản</router-link>
                <router-link to="/client/orders"><i class="fa fa-box"></i> Đơn hàng</router-link>
                <a href="#" @click.prevent="handleLogout" class="logout-link"><i class="fa fa-sign-out-alt"></i> Đăng xuất</a>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Bottom Bar: Category Navigation -->
    <div class="header-nav">
      <div class="header-container">
        <nav class="category-nav">
          <router-link
            v-for="cat in categories"
            :key="cat.label"
            :to="cat.path"
            class="cat-link"
          >
            {{ cat.label }}
          </router-link>
          <router-link to="/compare-page" class="cat-link">So sánh</router-link>
        </nav>
      </div>
    </div>
  </header>
</template>

<style scoped>
/* ==============================
   SITE HEADER - Shopdunk / Apple Style
   Dark header, 2 tầng chuyên nghiệp
   ============================== */

.site-header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  transition: background 0.3s ease;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", sans-serif;
}

/* ---- TOP BAR ---- */
.header-top {
  background: #1d1d1f;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}

.header-container {
  max-width: 1320px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  height: 56px;
}

/* Logo */
.header-logo { flex-shrink: 0; }

.logo-link { text-decoration: none; }

.logo-text {
  font-size: 22px;
  font-weight: 700;
  color: #f5f5f7;
  letter-spacing: -0.5px;
  font-family: 'SF Pro Display', -apple-system, sans-serif;
}

/* Search */
.header-search { flex: 1; max-width: 560px; }

.search-wrapper {
  display: flex;
  align-items: center;
  background: rgba(255,255,255,0.1);
  border-radius: 10px;
  padding: 8px 14px;
  gap: 10px;
  border: 1px solid rgba(255,255,255,0.08);
  transition: all 0.2s;
}

.search-wrapper:focus-within {
  background: rgba(255,255,255,0.15);
  border-color: rgba(255,255,255,0.2);
}

.search-icon { color: rgba(255,255,255,0.4); font-size: 13px; }

.search-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: #f5f5f7;
  font-size: 14px;
}

.search-input::placeholder { color: rgba(255,255,255,0.35); }

/* Actions */
.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  flex-shrink: 0;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  text-decoration: none;
  color: rgba(255,255,255,0.75);
  font-size: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.2s;
  white-space: nowrap;
  position: relative;
}

.action-btn i { font-size: 16px; }

.action-label { font-size: 11px; font-weight: 400; }

.action-btn:hover {
  background: rgba(255,255,255,0.1);
  color: #fff;
}

.live-dot { color: #ff453a; }

/* Cart Badge */
.cart-icon-wrap { position: relative; }

.cart-badge {
  position: absolute;
  top: -7px;
  right: -9px;
  background: #ff453a;
  color: white;
  font-size: 9px;
  font-weight: 700;
  min-width: 15px;
  height: 15px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 3px;
}

/* User Dropdown */
.user-logged { position: relative; }

.user-dropdown {
  display: none;
  position: absolute;
  top: 100%;       /* no gap — dropdown starts immediately below button */
  right: 0;
  padding-top: 8px; /* visual space via padding so hover connection is seamless */
  background: transparent;
  z-index: 999;
  min-width: 180px;
}

.user-dropdown::before {
  /* Invisible bridge filling the padding gap to prevent mouseout */
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 8px;
  background: transparent;
}

.user-dropdown-inner {
  background: #2c2c2e;
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0,0,0,0.4);
  min-width: 180px;
}

.user-logged:hover .user-dropdown { display: block; }

.user-dropdown-inner a {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  font-size: 13px;
  color: #f5f5f7;
  text-decoration: none;
  transition: background 0.15s;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}

.user-dropdown-inner a:hover { background: rgba(255,255,255,0.08); }
.user-dropdown-inner .logout-link { color: #ff453a; border-bottom: none; }

/* ---- BOTTOM NAV ---- */
.header-nav {
  background: #2c2c2e;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}

.header-nav .header-container {
  height: 42px;
}

.category-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  height: 100%;
}

.cat-link {
  text-decoration: none;
  color: rgba(255,255,255,0.7);
  font-size: 13px;
  font-weight: 500;
  padding: 6px 14px;
  border-radius: 6px;
  transition: all 0.2s;
  white-space: nowrap;
}

.cat-link:hover {
  color: #fff;
  background: rgba(255,255,255,0.1);
}

.cat-link.router-link-active {
  color: #fff;
  background: rgba(255,255,255,0.12);
}

/* Responsive */
@media (max-width: 768px) {
  .header-container { height: 50px; gap: 10px; }
  .action-label { display: none; }
  .action-btn { padding: 6px 8px; }
  .action-btn i { font-size: 18px; }
  .search-wrapper { padding: 7px 12px; }
  .logo-text { font-size: 18px; }
  .header-nav .header-container { height: auto; padding: 6px 20px; overflow-x: auto; }
  .category-nav { flex-wrap: nowrap; overflow-x: auto; padding-bottom: 4px; gap: 2px; }
}
</style>