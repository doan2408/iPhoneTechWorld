<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  getAllBanners,
  createBanner,
  updateBanner,
  deleteBanner,
  toggleBannerActive,
  reorderBanners,
} from "@/Service/Adminservice/Banner/BannerAdminService";
import type { Banner, BannerRequest } from "@/Service/Adminservice/Banner/BannerAdminService";
import { Plus, Delete, Edit, Refresh, Picture, ArrowUp, ArrowDown } from "@element-plus/icons-vue";

// === STATE ===
const allBanners = ref<Banner[]>([]);
const loading = ref(false);
const showDialog = ref(false);
const editingBanner = ref<Banner | null>(null);
const dialogLoading = ref(false);
const previewSlide = ref(0); // active slide index in preview

const bannerForm = ref<BannerRequest>({
  imageUrl: "",
  title: "",
  subtitle: "",
  badge: "",
  linkUrl: "",
  displayOrder: 1,
  active: true,
  bannerType: "MAIN",
});

// Computed
const mainBanners = computed(() =>
  allBanners.value.filter((b) => b.bannerType === "MAIN").sort((a, b) => a.displayOrder - b.displayOrder)
);
const subBanners = computed(() =>
  allBanners.value.filter((b) => b.bannerType === "SUB").sort((a, b) => a.displayOrder - b.displayOrder)
);
const activeMains = computed(() => mainBanners.value.filter((b) => b.active));
const activeSubs = computed(() => subBanners.value.filter((b) => b.active));

// Auto-rotate preview
let previewTimer: ReturnType<typeof setInterval>;
const startPreviewTimer = () => {
  clearInterval(previewTimer);
  if (activeMains.value.length > 1) {
    previewTimer = setInterval(() => {
      previewSlide.value = (previewSlide.value + 1) % activeMains.value.length;
    }, 3000);
  }
};

onMounted(() => { loadData(); });

const loadData = async () => {
  loading.value = true;
  try {
    allBanners.value = await getAllBanners();
    previewSlide.value = 0;
    startPreviewTimer();
  } catch {
    ElMessage.error("Không thể tải danh sách banner!");
  } finally {
    loading.value = false;
  }
};

const currentPreviewBanner = computed(() =>
  activeMains.value[previewSlide.value] ?? mainBanners.value[0] ?? null
);

// === DIALOG ===
const openAdd = (type: "MAIN" | "SUB") => {
  editingBanner.value = null;
  bannerForm.value = {
    imageUrl: "", title: "", subtitle: "", badge: "", linkUrl: "",
    displayOrder: (type === "MAIN" ? mainBanners.value.length : subBanners.value.length) + 1,
    active: true, bannerType: type,
  };
  showDialog.value = true;
};

const openEdit = (banner: Banner) => {
  editingBanner.value = banner;
  bannerForm.value = { ...banner, imageUrl: banner.imageUrl };
  showDialog.value = true;
};

const saveForm = async () => {
  if (!bannerForm.value.imageUrl || !bannerForm.value.title) {
    ElMessage.warning("Vui lòng nhập đủ URL ảnh và tiêu đề!");
    return;
  }
  dialogLoading.value = true;
  try {
    if (editingBanner.value) {
      await updateBanner(editingBanner.value.id, bannerForm.value);
      ElMessage.success("Đã cập nhật banner thành công!");
    } else {
      await createBanner(bannerForm.value);
      ElMessage.success("Đã thêm banner mới!");
    }
    await loadData();
    showDialog.value = false;
  } catch { ElMessage.error("Lỗi khi lưu banner!"); }
  finally { dialogLoading.value = false; }
};

// === ACTIONS ===
const handleToggle = async (banner: Banner) => {
  try {
    await toggleBannerActive(banner.id);
    await loadData();
  } catch { ElMessage.error("Lỗi khi thay đổi trạng thái!"); }
};

const handleDelete = async (banner: Banner) => {
  try {
    await ElMessageBox.confirm(`Xóa banner "${banner.title}"?`, "Xóa banner",
      { type: "warning", confirmButtonText: "Xóa", cancelButtonText: "Hủy" });
    await deleteBanner(banner.id);
    await loadData();
    ElMessage.success("Đã xóa!");
  } catch {}
};

const moveUp = async (list: Banner[], index: number) => {
  if (index === 0) return;
  const ids = list.map(b => b.id);
  [ids[index - 1], ids[index]] = [ids[index], ids[index - 1]];
  await reorderBanners(ids); await loadData();
};
const moveDown = async (list: Banner[], index: number) => {
  if (index === list.length - 1) return;
  const ids = list.map(b => b.id);
  [ids[index], ids[index + 1]] = [ids[index + 1], ids[index]];
  await reorderBanners(ids); await loadData();
};

const setPreviewSlide = (i: number) => {
  previewSlide.value = i;
  clearInterval(previewTimer);
  startPreviewTimer();
};

// highlight indicator
const getHighlightClass = (banner: Banner, index: number) =>
  editingBanner.value?.id === banner.id ? 'highlight' : '';
</script>

<template>
  <div class="banner-admin" v-loading="loading">

    <!-- ======================================================
         PAGE HEADER
    ====================================================== -->
    <div class="page-header">
      <div class="header-left">
        <div class="header-icon"><el-icon><Picture /></el-icon></div>
        <div>
          <h1 class="page-title">Quản lý Banner</h1>
          <p class="page-subtitle">Chỉnh sửa hình ảnh quảng cáo · xem trước đúng bố cục trang chủ</p>
        </div>
      </div>
      <el-button @click="loadData" :icon="Refresh" plain>Làm mới</el-button>
    </div>

    <!-- ======================================================
         LIVE PREVIEW — đúng bố cục trang chủ
    ====================================================== -->
    <div class="section-label">
      <span class="label-dot main-dot"></span>
      Xem trước bố cục trang chủ
      <span class="label-sub">Bấm vào ô để chọn và chỉnh sửa</span>
    </div>

    <div class="preview-layout">
      <!-- Slider chính (bên trái) -->
      <div class="preview-main-slot" :class="{ empty: activeMains.length === 0 }">
        <div class="banner-slot-label main-label">
          📺 Slider chính ({{ activeMains.length }} banner)
        </div>

        <!-- Show slide -->
        <template v-if="currentPreviewBanner">
          <div
            class="preview-slide"
            :style="{ backgroundImage: `url(${currentPreviewBanner.imageUrl})` }"
            @click="openEdit(currentPreviewBanner)"
            title="Bấm để chỉnh sửa banner này"
          >
            <div class="preview-slide-overlay"></div>
            <div class="preview-slide-content">
              <span class="preview-badge" v-if="currentPreviewBanner.badge">
                {{ currentPreviewBanner.badge }}
              </span>
              <h3 class="preview-title">{{ currentPreviewBanner.title }}</h3>
              <p class="preview-sub">{{ currentPreviewBanner.subtitle }}</p>
            </div>
            <!-- Edit indicator -->
            <div class="edit-overlay-hint">✏️ Bấm để sửa</div>
          </div>

          <!-- Dot indicators -->
          <div class="preview-dots" v-if="activeMains.length > 1">
            <span
              v-for="(b, i) in activeMains"
              :key="b.id"
              class="dot"
              :class="{ active: i === previewSlide }"
              @click="setPreviewSlide(i)"
            ></span>
          </div>
        </template>

        <!-- Empty state -->
        <div v-else class="preview-empty" @click="openAdd('MAIN')">
          <el-icon size="36"><Picture /></el-icon>
          <p>Chưa có banner chính</p>
          <small>+ Thêm banner</small>
        </div>
      </div>

      <!-- Sub banners (bên phải) -->
      <div class="preview-sub-col">
        <!-- Sub 1 -->
        <div
          class="preview-sub-slot"
          :class="{ empty: !activeSubs[0], editing: editingBanner?.id === activeSubs[0]?.id }"
          @click="activeSubs[0] ? openEdit(activeSubs[0]) : openAdd('SUB')"
          :title="activeSubs[0] ? 'Bấm để sửa ảnh phụ 1' : 'Bấm để thêm ảnh phụ'"
        >
          <div class="banner-slot-label sub-label">🗂️ Ảnh phụ 1</div>
          <template v-if="activeSubs[0]">
            <div class="sub-bg" :style="{ backgroundImage: `url(${activeSubs[0].imageUrl})` }">
              <div class="sub-overlay-dark"></div>
              <div class="sub-content-preview">
                <span class="sub-badge-preview" v-if="activeSubs[0].badge">{{ activeSubs[0].badge }}</span>
                <h4>{{ activeSubs[0].title }}</h4>
              </div>
              <div class="edit-overlay-hint">✏️ Bấm để sửa</div>
            </div>
          </template>
          <div v-else class="preview-empty sub">
            <el-icon size="24"><Picture /></el-icon>
            <p>+ Thêm ảnh phụ</p>
          </div>
        </div>

        <!-- Sub 2 -->
        <div
          class="preview-sub-slot"
          :class="{ empty: !activeSubs[1], editing: editingBanner?.id === activeSubs[1]?.id }"
          @click="activeSubs[1] ? openEdit(activeSubs[1]) : openAdd('SUB')"
          :title="activeSubs[1] ? 'Bấm để sửa ảnh phụ 2' : 'Bấm để thêm ảnh phụ'"
        >
          <div class="banner-slot-label sub-label">🗂️ Ảnh phụ 2</div>
          <template v-if="activeSubs[1]">
            <div class="sub-bg" :style="{ backgroundImage: `url(${activeSubs[1].imageUrl})` }">
              <div class="sub-overlay-dark"></div>
              <div class="sub-content-preview">
                <span class="sub-badge-preview" v-if="activeSubs[1].badge">{{ activeSubs[1].badge }}</span>
                <h4>{{ activeSubs[1].title }}</h4>
              </div>
              <div class="edit-overlay-hint">✏️ Bấm để sửa</div>
            </div>
          </template>
          <div v-else class="preview-empty sub">
            <el-icon size="24"><Picture /></el-icon>
            <p>+ Thêm ảnh phụ</p>
          </div>
        </div>
      </div>
    </div>

    <!-- ======================================================
         BANNER MANAGEMENT LISTS
    ====================================================== -->
    <div class="manage-grid">

      <!-- === MAIN BANNERS LIST === -->
      <div class="manage-card">
        <div class="manage-header">
          <div class="manage-title">
            <span class="label-dot main-dot sm"></span>
            Banner chính
            <span class="count-chip">{{ mainBanners.length }}</span>
          </div>
          <el-button size="small" type="primary" :icon="Plus" @click="openAdd('MAIN')">Thêm</el-button>
        </div>

        <div class="banner-rows" v-if="mainBanners.length > 0">
          <div
            v-for="(b, i) in mainBanners"
            :key="b.id"
            class="banner-row"
            :class="{ inactive: !b.active, active_editing: editingBanner?.id === b.id }"
            @click="openEdit(b)"
          >
            <div class="row-thumb">
              <img :src="b.imageUrl" :alt="b.title" />
              <span class="row-index">#{{ i + 1 }}</span>
            </div>
            <div class="row-info">
              <span class="row-title">{{ b.title }}</span>
              <span class="row-sub">{{ b.subtitle || b.badge }}</span>
            </div>
            <div class="row-actions" @click.stop>
              <el-switch :model-value="b.active" @change="handleToggle(b)" size="small" />
              <el-button-group size="small">
                <el-button :icon="ArrowUp" :disabled="i === 0" @click="moveUp(mainBanners, i)" />
                <el-button :icon="ArrowDown" :disabled="i === mainBanners.length - 1" @click="moveDown(mainBanners, i)" />
              </el-button-group>
              <el-button :icon="Delete" type="danger" plain size="small" @click="handleDelete(b)" />
            </div>
          </div>
        </div>
        <div class="empty-rows" v-else>
          <el-icon size="32"><Picture /></el-icon>
          <p>Chưa có banner chính</p>
        </div>
      </div>

      <!-- === SUB BANNERS LIST === -->
      <div class="manage-card">
        <div class="manage-header">
          <div class="manage-title">
            <span class="label-dot sub-dot sm"></span>
            Ảnh phụ (bên phải)
            <span class="count-chip">{{ subBanners.length }}</span>
          </div>
          <el-button size="small" type="primary" :icon="Plus" @click="openAdd('SUB')">Thêm</el-button>
        </div>

        <div class="info-note">
          ℹ️ Chỉ 2 ảnh phụ đầu tiên được hiển thị trên trang chủ
        </div>

        <div class="banner-rows" v-if="subBanners.length > 0">
          <div
            v-for="(b, i) in subBanners"
            :key="b.id"
            class="banner-row"
            :class="{ inactive: !b.active, dimmed: i >= 2, active_editing: editingBanner?.id === b.id }"
            @click="openEdit(b)"
          >
            <div class="row-thumb">
              <img :src="b.imageUrl" :alt="b.title" />
              <span class="row-index">#{{ i + 1 }}</span>
              <span class="hidden-chip" v-if="i >= 2">Ẩn</span>
            </div>
            <div class="row-info">
              <span class="row-title">{{ b.title }}</span>
              <span class="row-sub">{{ b.badge }}</span>
            </div>
            <div class="row-actions" @click.stop>
              <el-switch :model-value="b.active" @change="handleToggle(b)" size="small" />
              <el-button-group size="small">
                <el-button :icon="ArrowUp" :disabled="i === 0" @click="moveUp(subBanners, i)" />
                <el-button :icon="ArrowDown" :disabled="i === subBanners.length - 1" @click="moveDown(subBanners, i)" />
              </el-button-group>
              <el-button :icon="Delete" type="danger" plain size="small" @click="handleDelete(b)" />
            </div>
          </div>
        </div>
        <div class="empty-rows" v-else>
          <el-icon size="32"><Picture /></el-icon>
          <p>Chưa có ảnh phụ</p>
        </div>
      </div>
    </div>

    <!-- ======================================================
         EDIT / ADD DIALOG
    ====================================================== -->
    <el-dialog
      v-model="showDialog"
      :title="editingBanner ? `Chỉnh sửa: ${editingBanner.title}` : (bannerForm.bannerType === 'MAIN' ? '+ Thêm Banner Chính' : '+ Thêm Ảnh Phụ')"
      width="620px"
    >
      <el-form label-position="top">
        <el-form-item label="URL Hình ảnh *">
          <el-input v-model="bannerForm.imageUrl" placeholder="https://... hoặc /img/banner/..." clearable />
          <div v-if="bannerForm.imageUrl" class="img-preview-box">
            <img :src="bannerForm.imageUrl" class="img-preview" />
          </div>
        </el-form-item>

        <div class="form-row-2">
          <el-form-item label="Tiêu đề *" style="flex:1">
            <el-input v-model="bannerForm.title" placeholder="iPhone 15 Pro Max" />
          </el-form-item>
          <el-form-item label="Badge / Nhãn" style="flex:1">
            <el-input v-model="bannerForm.badge" placeholder="Giảm 5 Triệu" />
          </el-form-item>
        </div>

        <el-form-item label="Mô tả phụ" v-if="bannerForm.bannerType === 'MAIN'">
          <el-input v-model="bannerForm.subtitle" placeholder="Titan Tự Nhiên - Giao Ngay" />
        </el-form-item>

        <el-form-item label="Link khi click" v-if="bannerForm.bannerType === 'MAIN'">
          <el-input v-model="bannerForm.linkUrl" placeholder="/detail/123 hoặc /category/iphone" />
        </el-form-item>

        <el-form-item label="Trạng thái">
          <el-switch v-model="bannerForm.active" active-text="Hiện" inactive-text="Ẩn" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showDialog = false">Hủy</el-button>
        <el-button type="primary" @click="saveForm" :loading="dialogLoading">
          {{ editingBanner ? 'Cập nhật' : 'Thêm mới' }}
        </el-button>
      </template>
    </el-dialog>

  </div>
</template>

<style scoped>
.banner-admin {
  padding: 0;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", "Inter", sans-serif;
}

/* === PAGE HEADER === */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.header-left { display: flex; align-items: center; gap: 14px; }
.header-icon {
  width: 48px; height: 48px;
  background: linear-gradient(135deg, #0071e3, #00a1ff);
  border-radius: 13px;
  display: flex; align-items: center; justify-content: center;
  color: white; font-size: 20px;
  box-shadow: 0 4px 14px rgba(0,113,227,0.35);
  flex-shrink: 0;
}
.page-title { font-size: 22px; font-weight: 700; color: #1d1d1f; margin: 0 0 3px; letter-spacing: -0.4px; }
.page-subtitle { font-size: 13px; color: #6e6e73; margin: 0; }

/* === SECTION LABEL === */
.section-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #3c3c43;
  margin-bottom: 10px;
  letter-spacing: 0.1px;
}
.label-sub { font-size: 11.5px; font-weight: 400; color: #aeaeb2; margin-left: 4px; }
.label-dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; flex-shrink: 0; }
.label-dot.main-dot { background: #0071e3; }
.label-dot.sub-dot { background: #ff9f0a; }
.label-dot.sm { width: 7px; height: 7px; }

/* =========================================================
   LIVE PREVIEW — mirrors homepage layout exactly
========================================================= */
.preview-layout {
  display: grid;
  grid-template-columns: 2.2fr 1fr;
  gap: 12px;
  height: 340px;
  margin-bottom: 24px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0,0,0,0.12);
}

/* Main slot */
.preview-main-slot {
  position: relative;
  background: #2c2c2e;
  border-radius: 16px 0 0 16px;
  overflow: hidden;
  cursor: pointer;
}

.preview-sub-col {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.preview-sub-slot {
  flex: 1;
  position: relative;
  background: #3a3a3c;
  border-radius: 0;
  overflow: hidden;
  cursor: pointer;
  transition: outline 0.2s ease;
}

.preview-sub-slot:first-child { border-radius: 0 16px 0 0; }
.preview-sub-slot:last-child  { border-radius: 0 0 16px 0; }

.preview-sub-slot.editing {
  outline: 3px solid #0071e3;
  outline-offset: -3px;
}

/* Slot labels */
.banner-slot-label {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 10;
  font-size: 10.5px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 5px;
  backdrop-filter: blur(8px);
  pointer-events: none;
}
.main-label {
  background: rgba(0, 113, 227, 0.85);
  color: white;
}
.sub-label {
  background: rgba(255, 159, 10, 0.85);
  color: white;
}

/* Slide */
.preview-slide {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 28px 32px;
}

.preview-slide-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(0,0,0,0.75) 0%, rgba(0,0,0,0.2) 60%, transparent 100%);
}

.preview-slide-content {
  position: relative;
  z-index: 2;
  color: white;
}

.preview-badge {
  display: inline-block;
  background: #d70018;
  color: white;
  font-size: 10px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 8px;
  text-transform: uppercase;
}

.preview-title {
  font-size: 24px;
  font-weight: 800;
  margin: 0 0 6px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.5);
  line-height: 1.2;
  letter-spacing: -0.5px;
}

.preview-sub {
  font-size: 13px;
  margin: 0;
  opacity: 0.85;
}

/* Dot indicators */
.preview-dots {
  position: absolute;
  bottom: 12px;
  right: 16px;
  display: flex;
  gap: 5px;
  z-index: 10;
}
.dot {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: all 0.2s ease;
}
.dot.active { background: white; transform: scale(1.3); }

/* Sub bg */
.sub-bg {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 14px;
}

.sub-overlay-dark {
  position: absolute;
  inset: 0;
  background: linear-gradient(0deg, rgba(0,0,0,0.7) 0%, transparent 100%);
}

.sub-content-preview {
  position: relative;
  z-index: 2;
  color: white;
}

.sub-badge-preview {
  display: inline-block;
  background: #ffd700;
  color: #000;
  font-size: 9px;
  font-weight: 800;
  padding: 2px 6px;
  border-radius: 3px;
  margin-bottom: 4px;
}

.sub-content-preview h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 700;
  text-shadow: 0 1px 4px rgba(0,0,0,0.5);
}

/* Edit hover overlay */
.edit-overlay-hint {
  position: absolute;
  inset: 0;
  background: rgba(0, 113, 227, 0.0);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: white;
  opacity: 0;
  transition: all 0.2s ease;
  z-index: 20;
  letter-spacing: 0.2px;
}

.preview-main-slot:hover .edit-overlay-hint,
.preview-sub-slot:hover .edit-overlay-hint {
  background: rgba(0, 113, 227, 0.45);
  opacity: 1;
  backdrop-filter: blur(2px);
}

/* Empty slots */
.preview-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: rgba(255,255,255,0.35);
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}
.preview-empty:hover { color: rgba(255,255,255,0.6); }
.preview-empty p { margin: 0; font-size: 14px; }
.preview-empty small { font-size: 12px; opacity: 0.7; }
.preview-empty.sub p { font-size: 12px; }

/* =========================================================
   MANAGEMENT LISTS
========================================================= */
.manage-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.manage-card {
  background: white;
  border-radius: 16px;
  padding: 18px;
  border: 1px solid rgba(0,0,0,0.07);
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}

.manage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f5f5f7;
}

.manage-title {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 13.5px;
  font-weight: 700;
  color: #1d1d1f;
}

.count-chip {
  background: #f5f5f7;
  color: #6e6e73;
  font-size: 11px;
  padding: 1px 7px;
  border-radius: 8px;
  font-weight: 500;
}

.info-note {
  background: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 8px;
  padding: 7px 10px;
  font-size: 11.5px;
  color: #92400e;
  margin-bottom: 10px;
}

/* Banner rows */
.banner-rows { display: flex; flex-direction: column; gap: 8px; }

.banner-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 10px;
  border: 1.5px solid #f0f0f5;
  cursor: pointer;
  transition: all 0.18s ease;
  background: #fafafa;
}

.banner-row:hover {
  border-color: #0071e3;
  background: #f0f7ff;
}

.banner-row.inactive { opacity: 0.5; }

.banner-row.dimmed {
  opacity: 0.4;
  border-style: dashed;
}

.banner-row.active_editing {
  border-color: #0071e3;
  background: #e8f4ff;
  box-shadow: 0 0 0 3px rgba(0,113,227,0.12);
}

.row-thumb {
  width: 64px;
  height: 40px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
  background: #eee;
  position: relative;
}

.row-thumb img {
  width: 100%; height: 100%;
  object-fit: cover;
}

.row-index {
  position: absolute;
  top: 2px; left: 2px;
  background: rgba(0,0,0,0.6);
  color: white;
  font-size: 9px;
  font-weight: 700;
  padding: 1px 4px;
  border-radius: 3px;
}

.hidden-chip {
  position: absolute;
  bottom: 2px; right: 2px;
  background: rgba(255,59,48,0.85);
  color: white;
  font-size: 8px;
  font-weight: 700;
  padding: 1px 4px;
  border-radius: 3px;
}

.row-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.row-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d1d1f;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.row-sub {
  font-size: 11px;
  color: #6e6e73;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.row-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.empty-rows {
  text-align: center;
  padding: 28px 10px;
  color: #aeaeb2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.empty-rows p { margin: 0; font-size: 13px; }

/* === DIALOG STYLES === */
.img-preview-box {
  margin-top: 10px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e5e7;
}
.img-preview {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
}
.form-row-2 {
  display: flex;
  gap: 14px;
}

@media (max-width: 900px) {
  .preview-layout { grid-template-columns: 1fr; height: auto; }
  .preview-sub-col { flex-direction: row; }
  .manage-grid { grid-template-columns: 1fr; }
}
</style>
