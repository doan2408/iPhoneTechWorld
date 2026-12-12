<template>
  <div class="admin-layout">
    <AdminSidebar />
    <div class="admin-main">
      <!-- Top Header Bar -->
      <header class="admin-topbar">
        <div class="topbar-left">
          <div class="page-breadcrumb">
            <span class="breadcrumb-dot"></span>
            <span class="breadcrumb-text">{{ $route.meta?.Title || 'Dashboard' }}</span>
          </div>
        </div>
        <div class="topbar-right">
          <div class="topbar-time">
            {{ currentTime }}
          </div>
          <div class="topbar-pill">
            <span class="status-dot"></span>
            <span>Hệ thống hoạt động</span>
          </div>
        </div>
      </header>

      <!-- Page Content -->
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import AdminSidebar from '@/components/Admin/Sidebar.vue';
import { ref, onMounted, onBeforeUnmount } from 'vue';

const currentTime = ref('');

const updateTime = () => {
  const now = new Date();
  currentTime.value = now.toLocaleTimeString('vi-VN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  });
};

let timer: ReturnType<typeof setInterval>;

onMounted(() => {
  updateTime();
  timer = setInterval(updateTime, 1000);
});

onBeforeUnmount(() => {
  clearInterval(timer);
});
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f2f2f7;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", "Segoe UI", sans-serif;
}

.admin-main {
  flex: 1;
  margin-left: 260px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  min-width: 0;
}

/* === TOP BAR === */
.admin-topbar {
  height: 56px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  position: sticky;
  top: 0;
  z-index: 50;
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.04);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
}

.breadcrumb-dot {
  width: 8px;
  height: 8px;
  background: #0071e3;
  border-radius: 50%;
  display: inline-block;
}

.breadcrumb-text {
  font-size: 14px;
  font-weight: 600;
  color: #1d1d1f;
  letter-spacing: -0.2px;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar-time {
  font-size: 13px;
  font-weight: 600;
  color: #6e6e73;
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.5px;
}

.topbar-pill {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(0, 185, 107, 0.1);
  border: 1px solid rgba(0, 185, 107, 0.2);
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  color: #00b96b;
}

.status-dot {
  width: 7px;
  height: 7px;
  background: #00b96b;
  border-radius: 50%;
  animation: pulse-dot 2s ease-in-out infinite;
}

@keyframes pulse-dot {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(0.85); }
}

/* === CONTENT === */
.admin-content {
  flex: 1;
  padding: 28px;
  overflow-y: auto;
}

/* === RESPONSIVE === */
@media screen and (max-width: 768px) {
  .admin-main { margin-left: 220px; }
  .admin-content { padding: 20px; }
  .topbar-pill { display: none; }
}

@media screen and (max-width: 480px) {
  .admin-main { margin-left: 0; }
  .admin-layout { flex-direction: column; }
  .admin-content { padding: 16px; }
}
</style>
