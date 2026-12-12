<script lang="ts" setup>
import { ref, onMounted, computed } from "vue";
import { useRouter, useRoute } from "vue-router";
import LoginService from "@/Service/LoginService/Login";
import { useStore } from "vuex";
import { ElMessageBox } from "element-plus";

const store = useStore();
const router = useRouter();
const route = useRoute();
const isLoggedIn = ref<boolean>(false);
const user = ref<{ fullName: string; username?: string } | null>(null);

const isAdmin = computed(() => {
  const roles = store.state.roles;
  return (
    Array.isArray(roles) &&
    roles
      .map((role) => (typeof role === "string" ? role : role.authority))
      .includes("ROLE_ADMIN")
  );
});

const isStaff = computed(() => {
  const roles = store.state.roles;
  return (
    Array.isArray(roles) &&
    roles
      .map((role) => (typeof role === "string" ? role : role.authority))
      .includes("ROLE_STAFF")
  );
});

onMounted(async () => {
  try {
    const currentUser = await LoginService.getCurrentUser();
    store.commit("setUser", currentUser);
    store.commit("setRoles", currentUser.roles || []);
    user.value = { fullName: currentUser.fullName };
    isLoggedIn.value = true;
  } catch {
    isLoggedIn.value = false;
  }
});

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm("Bạn có chắc chắn muốn đăng xuất?", "Xác nhận", {
      confirmButtonText: "Đăng xuất",
      cancelButtonText: "Hủy",
      type: "warning",
    });
    await LoginService.logout();
    isLoggedIn.value = false;
    localStorage.removeItem("user");
    router.push("/login");
  } catch {}
};

// User avatar initials
const userInitials = computed(() => {
  if (!user.value?.fullName) return "A";
  const parts = user.value.fullName.trim().split(" ");
  return parts[parts.length - 1]?.charAt(0).toUpperCase() || "A";
});

// Submenu state
const openMenus = ref<Record<string, boolean>>({
  products: false,
  users: false,
  orders: false,
  deals: false,
  warranty: false,
});

const toggleMenu = (key: string) => {
  openMenus.value[key] = !openMenus.value[key];
};

// Check active route
const isActive = (path: string) => route.path.startsWith(path);
</script>

<template>
  <aside class="admin-sidebar">
    <!-- Logo -->
    <div class="sidebar-top">
      <div class="logo-area">
        <div class="logo-icon">
          <img
            src="/src/components/images/LogoTechWorld-removebg-preview.png"
            alt="TechWorld"
            class="logo-img"
            onerror="this.style.display='none'; this.nextElementSibling.style.display='flex'"
          />
          <span class="logo-fallback" style="display: none">T</span>
        </div>
        <div class="logo-text">
          <span class="logo-name">TechWorld</span>
          <span class="logo-role">{{ isAdmin ? "Admin" : "Staff" }}</span>
        </div>
      </div>
    </div>

    <!-- User card -->
    <div class="user-card" v-if="isLoggedIn">
      <router-link to="/admin/staff/infor" class="user-link">
        <div class="user-avatar">{{ userInitials }}</div>
        <div class="user-info">
          <span class="user-name">{{ user?.fullName }}</span>
          <span class="user-tag">{{ isAdmin ? "Quản trị viên" : "Nhân viên" }}</span>
        </div>
        <i class="bi bi-chevron-right user-arrow"></i>
      </router-link>
    </div>

    <!-- Navigation -->
    <nav class="sidebar-nav">

      <!-- Dashboard / Thống kê -->
      <router-link to="/admin/statistical" class="nav-item" :class="{ active: isActive('/admin/statistical') }">
        <span class="nav-icon">📊</span>
        <span class="nav-label">Thống kê</span>
      </router-link>

      <!-- Bán hàng -->
      <router-link to="/admin/ban-hang" class="nav-item" :class="{ active: isActive('/admin/ban-hang') }">
        <span class="nav-icon">🛒</span>
        <span class="nav-label">Bán hàng</span>
      </router-link>

      <!-- Banner -->
      <router-link to="/admin/banner" class="nav-item" :class="{ active: isActive('/admin/banner') }">
        <span class="nav-icon">🖼️</span>
        <span class="nav-label">Quản lý Banner</span>
      </router-link>

      <!-- Section: Sản phẩm -->
      <div class="nav-section-label">Quản lý</div>

      <!-- Sản phẩm (Submenu) -->
      <div class="nav-group">
        <button
          class="nav-item nav-toggle"
          :class="{ active: isActive('/admin/products') || isActive('/admin/xuatXu') || isActive('/admin/rom') || isActive('/admin/ram') || isActive('/admin/pin') || isActive('/admin/mauSac') || isActive('/admin/loai') || openMenus.products }"
          @click="toggleMenu('products')"
        >
          <span class="nav-icon">📱</span>
          <span class="nav-label">Sản phẩm</span>
          <i class="nav-chevron bi" :class="openMenus.products ? 'bi-chevron-down' : 'bi-chevron-right'"></i>
        </button>
        <transition name="submenu-slide">
          <div v-show="openMenus.products" class="submenu">
            <router-link to="/admin/products" class="sub-item">Danh sách sản phẩm</router-link>
            <router-link to="/admin/xuatXu" class="sub-item">Xuất xứ</router-link>
            <router-link to="/admin/rom" class="sub-item">ROM</router-link>
            <router-link to="/admin/ram" class="sub-item">RAM</router-link>
            <router-link to="/admin/pin" class="sub-item">Pin</router-link>
            <router-link to="/admin/mauSac" class="sub-item">Màu sắc</router-link>
            <router-link to="/admin/nhaCungCap" class="sub-item">Nhà cung cấp</router-link>
            <router-link to="/admin/manHinh" class="sub-item">Màn hình</router-link>
            <router-link to="/admin/loai" class="sub-item">Loại sản phẩm</router-link>
            <router-link to="/admin/imei" class="sub-item">IMEI</router-link>
            <router-link to="/admin/heDieuHanh" class="sub-item">Hệ điều hành</router-link>
            <router-link to="/admin/cpu" class="sub-item">CPU</router-link>
            <router-link to="/admin/cameraTruoc" class="sub-item">Camera trước</router-link>
            <router-link to="/admin/cameraSau" class="sub-item">Camera sau</router-link>
          </div>
        </transition>
      </div>

      <!-- Người dùng (chỉ Admin) -->
      <div class="nav-group" v-if="isAdmin">
        <button
          class="nav-item nav-toggle"
          :class="{ active: isActive('/admin/staff') || isActive('/admin/client') || openMenus.users }"
          @click="toggleMenu('users')"
        >
          <span class="nav-icon">👥</span>
          <span class="nav-label">Người dùng</span>
          <i class="nav-chevron bi" :class="openMenus.users ? 'bi-chevron-down' : 'bi-chevron-right'"></i>
        </button>
        <transition name="submenu-slide">
          <div v-show="openMenus.users" class="submenu">
            <router-link to="/admin/staff" class="sub-item">Nhân viên</router-link>
            <router-link to="/admin/client" class="sub-item">Khách hàng</router-link>
          </div>
        </transition>
      </div>

      <!-- KH (chỉ Staff) -->
      <router-link v-if="isStaff && !isAdmin" to="/admin/client" class="nav-item" :class="{ active: isActive('/admin/client') }">
        <span class="nav-icon">👤</span>
        <span class="nav-label">Khách hàng</span>
      </router-link>

      <!-- Hóa đơn -->
      <div class="nav-group">
        <button
          class="nav-item nav-toggle"
          :class="{ active: isActive('/admin/bill') || isActive('/admin/handle') || openMenus.orders }"
          @click="toggleMenu('orders')"
        >
          <span class="nav-icon">🧾</span>
          <span class="nav-label">Hóa đơn</span>
          <i class="nav-chevron bi" :class="openMenus.orders ? 'bi-chevron-down' : 'bi-chevron-right'"></i>
        </button>
        <transition name="submenu-slide">
          <div v-show="openMenus.orders" class="submenu">
            <router-link to="/admin/bill" class="sub-item">Danh sách hóa đơn</router-link>
            <router-link to="/admin/handle" class="sub-item">Yêu cầu xử lý</router-link>
          </div>
        </transition>
      </div>

      <!-- Ưu đãi -->
      <div class="nav-group">
        <button
          class="nav-item nav-toggle"
          :class="{ active: isActive('/admin/promotions') || isActive('/admin/voucher') || openMenus.deals }"
          @click="toggleMenu('deals')"
        >
          <span class="nav-icon">🎁</span>
          <span class="nav-label">Ưu đãi</span>
          <i class="nav-chevron bi" :class="openMenus.deals ? 'bi-chevron-down' : 'bi-chevron-right'"></i>
        </button>
        <transition name="submenu-slide">
          <div v-show="openMenus.deals" class="submenu">
            <router-link to="/admin/promotions" class="sub-item">Khuyến mãi sản phẩm</router-link>
            <router-link to="/admin/voucher" class="sub-item">Phiếu giảm giá</router-link>
          </div>
        </transition>
      </div>

      <!-- Đánh giá -->
      <router-link to="/admin/danhGiaSanPham" class="nav-item" :class="{ active: isActive('/admin/danhGiaSanPham') }">
        <span class="nav-icon">⭐</span>
        <span class="nav-label">Đánh giá</span>
      </router-link>

      <!-- Bảo hành -->
      <div class="nav-group">
        <button
          class="nav-item nav-toggle"
          :class="{ active: isActive('/admin/warranty') || openMenus.warranty }"
          @click="toggleMenu('warranty')"
        >
          <span class="nav-icon">🔧</span>
          <span class="nav-label">Bảo hành</span>
          <i class="nav-chevron bi" :class="openMenus.warranty ? 'bi-chevron-down' : 'bi-chevron-right'"></i>
        </button>
        <transition name="submenu-slide">
          <div v-show="openMenus.warranty" class="submenu">
            <router-link to="/admin/warranty-type" class="sub-item">Loại bảo hành</router-link>
            <router-link to="/admin/warranty" class="sub-item">Quản lý bảo hành</router-link>
            <router-link to="/admin/warranty-request" class="sub-item">Yêu cầu bảo hành</router-link>
          </div>
        </transition>
      </div>

      <!-- Live Stream -->
      <a href="/admin/live-stream" target="_blank" class="nav-item">
        <span class="nav-icon">🔴</span>
        <span class="nav-label">Mở Live Stream</span>
        <i class="bi bi-box-arrow-up-right nav-external"></i>
      </a>

    </nav>

    <!-- Bottom -->
    <div class="sidebar-bottom">
      <div class="divider"></div>
      <button v-if="isLoggedIn" class="logout-btn" @click="handleLogout">
        <span class="logout-icon">
          <i class="bi bi-box-arrow-right"></i>
        </span>
        <span>Đăng xuất</span>
      </button>
      <router-link v-else to="/login" class="logout-btn login">
        <span class="logout-icon"><i class="bi bi-box-arrow-in-right"></i></span>
        <span>Đăng nhập</span>
      </router-link>
    </div>
  </aside>
</template>

<style scoped>
/* ============================================================
   APPLE-STYLE ADMIN SIDEBAR
   ============================================================ */
.admin-sidebar {
  width: 260px;
  height: 100vh;
  background: #1c1c1e;
  color: #f5f5f7;
  position: fixed;
  top: 0;
  left: 0;
  display: flex;
  flex-direction: column;
  padding: 0;
  box-shadow: 1px 0 0 rgba(255, 255, 255, 0.06);
  overflow-y: auto;
  overflow-x: hidden;
  z-index: 100;
  scrollbar-width: thin;
  scrollbar-color: rgba(255, 255, 255, 0.1) transparent;
}

.admin-sidebar::-webkit-scrollbar { width: 4px; }
.admin-sidebar::-webkit-scrollbar-track { background: transparent; }
.admin-sidebar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.12);
  border-radius: 2px;
}

/* --- Logo --- */
.sidebar-top {
  padding: 20px 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  position: sticky;
  top: 0;
  z-index: 10;
  background: #1c1c1e;
  flex-shrink: 0;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.logo-img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.logo-fallback {
  font-size: 18px;
  font-weight: 800;
  color: #0071e3;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.logo-text {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.logo-name {
  font-size: 16px;
  font-weight: 700;
  color: #f5f5f7;
  letter-spacing: -0.3px;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", sans-serif;
}

.logo-role {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

/* --- User Card --- */
.user-card {
  margin: 12px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  overflow: hidden;
  transition: background 0.2s ease;
}

.user-card:hover { background: rgba(255, 255, 255, 0.08); }

.user-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  text-decoration: none;
  color: inherit;
}

.user-avatar {
  width: 34px;
  height: 34px;
  background: linear-gradient(135deg, #0071e3, #00a1ff);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  color: white;
  flex-shrink: 0;
}

.user-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #f5f5f7;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-tag {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
}

.user-arrow {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.25);
}

/* --- Nav --- */
.sidebar-nav {
  flex: 1;
  padding: 8px 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-section-label {
  font-size: 10.5px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.3);
  text-transform: uppercase;
  letter-spacing: 1px;
  padding: 14px 8px 4px;
}

/* Nav Items */
.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border-radius: 10px;
  font-size: 13.5px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.65);
  text-decoration: none;
  background: transparent;
  border: none;
  cursor: pointer;
  width: 100%;
  text-align: left;
  transition: all 0.18s ease;
  position: relative;
  letter-spacing: -0.1px;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.07);
  color: #f5f5f7;
}

.nav-item.active {
  background: rgba(0, 113, 227, 0.2);
  color: #4db8ff;
}

.nav-item.active .nav-icon { filter: none; }

.nav-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
  flex-shrink: 0;
}

.nav-label { flex: 1; }

.nav-chevron {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.25);
  transition: transform 0.2s ease;
  margin-left: auto;
}

.nav-external {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.25);
  margin-left: auto;
}

.nav-badge {
  font-size: 9px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 6px;
  letter-spacing: 0.3px;
  text-transform: uppercase;
  margin-left: auto;
}

.nav-badge.new {
  background: rgba(0, 185, 107, 0.2);
  color: #00b96b;
}

/* Submenu */
.nav-group { display: flex; flex-direction: column; }

.submenu {
  padding: 4px 0 4px 32px;
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.sub-item {
  display: block;
  padding: 7px 12px;
  border-radius: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
  text-decoration: none;
  transition: all 0.18s ease;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sub-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.8);
}

.sub-item.router-link-exact-active {
  color: #4db8ff;
  background: rgba(0, 113, 227, 0.12);
  font-weight: 600;
}

/* Submenu transition */
.submenu-slide-enter-active,
.submenu-slide-leave-active {
  transition: all 0.25s ease;
  overflow: hidden;
}

.submenu-slide-enter-from,
.submenu-slide-leave-to {
  max-height: 0;
  opacity: 0;
}

.submenu-slide-enter-to,
.submenu-slide-leave-from {
  max-height: 600px;
  opacity: 1;
}

/* --- Bottom --- */
.sidebar-bottom {
  padding: 12px 12px 16px;
}

.divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.06);
  margin-bottom: 12px;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  background: rgba(255, 69, 58, 0.12);
  border: 1px solid rgba(255, 69, 58, 0.15);
  color: #ff453a;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  text-align: left;
}

.logout-btn.login {
  background: rgba(0, 113, 227, 0.12);
  border-color: rgba(0, 113, 227, 0.2);
  color: #4db8ff;
}

.logout-btn:hover {
  background: rgba(255, 69, 58, 0.2);
  border-color: rgba(255, 69, 58, 0.3);
}

.logout-btn.login:hover {
  background: rgba(0, 113, 227, 0.2);
}

.logout-icon {
  font-size: 16px;
  display: flex;
  align-items: center;
}

/* --- Responsive --- */
@media screen and (max-width: 768px) {
  .admin-sidebar { width: 220px; }
}

@media screen and (max-width: 480px) {
  .admin-sidebar {
    position: relative;
    width: 100%;
    height: auto;
  }
}
</style>
