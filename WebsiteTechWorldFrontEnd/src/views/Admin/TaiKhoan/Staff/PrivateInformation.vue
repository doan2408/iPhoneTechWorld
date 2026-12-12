<template>
  <div class="profile-page">
    <!-- Loading skeleton -->
    <div v-if="isLoading && !userDetail.taiKhoan" class="skeleton-wrap">
      <el-skeleton animated>
        <template #template>
          <div class="skel-hero">
            <el-skeleton-item variant="circle" style="width:88px;height:88px" />
            <el-skeleton-item variant="text" style="width:200px;height:22px;margin-top:16px" />
            <el-skeleton-item variant="text" style="width:140px;height:14px;margin-top:8px" />
          </div>
          <el-skeleton-item variant="rect" style="width:100%;height:320px;border-radius:16px;margin-top:24px" />
        </template>
      </el-skeleton>
    </div>

    <!-- Main content -->
    <div v-else>
      <!-- Hero Header -->
      <div class="profile-hero">
        <div class="avatar-ring">
          <div class="avatar-circle">{{ userInitials }}</div>
          <div class="avatar-status"></div>
        </div>
        <div class="hero-text">
          <h1 class="hero-name">{{ userDetail.tenNhanVien || '—' }}</h1>
          <p class="hero-meta">
            <span class="hero-username">@{{ userDetail.taiKhoan }}</span>
            <span class="hero-dot">·</span>
            <span class="hero-role">{{ isAdmin ? 'Quản trị viên' : 'Nhân viên' }}</span>
          </p>
        </div>
        <button v-if="!isEditing" class="btn-edit-hero" @click="toggleEditMode">
          <i class="bi bi-pencil-square"></i> Chỉnh sửa
        </button>
      </div>

      <!-- Info / Edit Cards -->
      <div class="profile-grid">
        <!-- === VIEW MODE === -->
        <template v-if="!isEditing">
          <!-- Card: Tài khoản -->
          <div class="info-card">
            <div class="card-header">
              <div class="card-icon blue">👤</div>
              <span class="card-title">Thông tin tài khoản</span>
            </div>
            <div class="info-rows">
              <div class="info-row">
                <span class="info-label">Tài khoản</span>
                <span class="info-value mono">{{ userDetail.taiKhoan || '—' }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Họ và tên</span>
                <span class="info-value">{{ userDetail.tenNhanVien || '—' }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Email</span>
                <span class="info-value link">{{ userDetail.email || '—' }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Số điện thoại</span>
                <span class="info-value">{{ userDetail.sdt || '—' }}</span>
              </div>
            </div>
          </div>

          <!-- Card: Cá nhân -->
          <div class="info-card">
            <div class="card-header">
              <div class="card-icon purple">📋</div>
              <span class="card-title">Thông tin cá nhân</span>
            </div>
            <div class="info-rows">
              <div class="info-row">
                <span class="info-label">Địa chỉ</span>
                <span class="info-value">{{ userDetail.diaChi || '—' }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Ngày sinh</span>
                <span class="info-value">{{ formatDate(userDetail.namSinh) }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">Giới tính</span>
                <span class="info-value">
                  <span class="gender-tag" :class="userDetail.gioiTinh === true ? 'male' : 'female'">
                    {{ userDetail.gioiTinh === true ? '♂ Nam' : '♀ Nữ' }}
                  </span>
                </span>
              </div>
            </div>
          </div>

          <!-- Card: Bảo mật -->
          <div class="info-card security-card">
            <div class="card-header">
              <div class="card-icon green">🔒</div>
              <span class="card-title">Bảo mật</span>
            </div>
            <div class="security-rows">
              <div class="security-item">
                <div class="sec-left">
                  <span class="sec-icon">🔑</span>
                  <div>
                    <strong>Mật khẩu</strong>
                    <small>Cập nhật lần cuối: không rõ</small>
                  </div>
                </div>
                <span class="sec-badge safe">Bảo mật</span>
              </div>
              <div class="security-item">
                <div class="sec-left">
                  <span class="sec-icon">📧</span>
                  <div>
                    <strong>Email xác thực</strong>
                    <small>{{ userDetail.email || 'Chưa cập nhật' }}</small>
                  </div>
                </div>
                <span class="sec-badge ok">Đã xác thực</span>
              </div>
            </div>
          </div>
        </template>

        <!-- === EDIT MODE === -->
        <template v-if="isEditing">
          <div class="edit-card">
            <div class="card-header">
              <div class="card-icon blue">✏️</div>
              <span class="card-title">Chỉnh sửa thông tin</span>
            </div>

            <div class="edit-grid">
              <div class="field-group">
                <label class="field-label">Họ và Tên <span class="required">*</span></label>
                <div v-if="errors.tenNhanVien" class="field-error">{{ errors.tenNhanVien }}</div>
                <input
                  v-model="form.tenNhanVien"
                  placeholder="Nhập họ và tên đầy đủ"
                  class="field-input"
                  :class="{ error: errors.tenNhanVien }"
                />
              </div>

              <div class="field-group">
                <label class="field-label">Email <span class="required">*</span></label>
                <div v-if="errors.email" class="field-error">{{ errors.email }}</div>
                <input
                  v-model="form.email"
                  type="email"
                  placeholder="example@email.com"
                  class="field-input"
                  :class="{ error: errors.email }"
                />
              </div>

              <div class="field-group">
                <label class="field-label">Số điện thoại</label>
                <div v-if="errors.sdt" class="field-error">{{ errors.sdt }}</div>
                <input
                  v-model="form.sdt"
                  placeholder="09x xxx xxxx"
                  class="field-input"
                  :class="{ error: errors.sdt }"
                />
              </div>

              <div class="field-group">
                <label class="field-label">Địa chỉ</label>
                <div v-if="errors.diaChi" class="field-error">{{ errors.diaChi }}</div>
                <input
                  v-model="form.diaChi"
                  placeholder="Số nhà, đường, quận, thành phố"
                  class="field-input"
                  :class="{ error: errors.diaChi }"
                />
              </div>

              <div class="field-group">
                <label class="field-label">Ngày sinh</label>
                <div v-if="errors.namSinh" class="field-error">{{ errors.namSinh }}</div>
                <input
                  v-model="form.namSinh"
                  type="date"
                  class="field-input"
                />
              </div>

              <div class="field-group">
                <label class="field-label">Giới tính</label>
                <div class="gender-select">
                  <label class="gender-opt" :class="{ selected: form.gioiTinh === true || form.gioiTinh === 'true' }">
                    <input type="radio" v-model="form.gioiTinh" :value="true" />
                    <span>♂ Nam</span>
                  </label>
                  <label class="gender-opt" :class="{ selected: form.gioiTinh === false || form.gioiTinh === 'false' }">
                    <input type="radio" v-model="form.gioiTinh" :value="false" />
                    <span>♀ Nữ</span>
                  </label>
                </div>
              </div>
            </div>

            <div class="edit-actions">
              <button class="btn-cancel" @click="toggleEditMode" :disabled="isLoading">
                Hủy bỏ
              </button>
              <button class="btn-save" @click="saveProfile" :disabled="isLoading">
                <span v-if="isLoading">⟳ Đang lưu...</span>
                <span v-else>✓ Lưu thay đổi</span>
              </button>
            </div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { detailStaff, updateStaff } from "@/Service/Adminservice/TaiKhoan/NhanVienServices";
import { ElMessage, ElMessageBox } from "element-plus";
import { computed, ref, watch, onMounted } from "vue";
import { useStore } from "vuex";

const store = useStore();
const user = computed(() => store.getters.user || null);
const userDetail = ref({});
const isEditing = ref(false);
const isLoading = ref(false);
const errors = ref({});

const isAdmin = computed(() => {
  const roles = store.state.roles;
  return Array.isArray(roles) &&
    roles.map(r => (typeof r === 'string' ? r : r.authority)).includes('ROLE_ADMIN');
});

const userInitials = computed(() => {
  const name = userDetail.value?.tenNhanVien || '';
  if (!name) return 'U';
  const parts = name.trim().split(' ');
  return parts[parts.length - 1]?.charAt(0).toUpperCase() || 'U';
});

const form = ref({
  tenNhanVien: '',
  email: '',
  sdt: '',
  diaChi: '',
  namSinh: '',
  gioiTinh: true,
});

const formatDate = (date) => {
  if (!date) return '—';
  try {
    return new Date(date).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
  } catch { return date; }
};

const loadCurrentUserProfile = async () => {
  try {
    isLoading.value = true;
    errors.value = {};
    const idUser = user.value?.id;
    if (!idUser) throw new Error('Không tìm thấy ID người dùng');
    const response = await detailStaff(idUser);
    userDetail.value = { ...response };
    form.value = { ...response };
  } catch (err) {
    console.error('Error loading profile:', err);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  if (user.value?.id) loadCurrentUserProfile();
});

watch(() => isEditing.value, (newVal) => {
  if (newVal) form.value = { ...userDetail.value };
});

const toggleEditMode = () => {
  isEditing.value = !isEditing.value;
  errors.value = {};
  if (!isEditing.value) form.value = { ...userDetail.value };
};

const saveProfile = async () => {
  errors.value = {};
  try {
    await ElMessageBox.confirm(
      'Xác nhận lưu thay đổi thông tin cá nhân?',
      'Xác nhận',
      { confirmButtonText: 'Lưu', cancelButtonText: 'Hủy', type: 'info' }
    );
    isLoading.value = true;
    await updateStaff(user.value?.id, form.value);
    await loadCurrentUserProfile();
    ElMessage.success('Cập nhật thông tin thành công!');
    isEditing.value = false;
  } catch (err) {
    if (err === 'cancel' || err === 'close') return;
    if (Array.isArray(err)) {
      err.forEach(({ field, message }) => { errors.value[field] = message; });
    } else {
      ElMessage.error('Cập nhật thất bại, vui lòng thử lại!');
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
/* ===== BASE ===== */
.profile-page {
  max-width: 900px;
  margin: 0 auto;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", "Inter", sans-serif;
}

/* ===== SKELETON ===== */
.skeleton-wrap { padding: 20px; }
.skel-hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 0 24px;
}

/* ===== HERO HEADER ===== */
.profile-hero {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px 32px 28px;
  background: linear-gradient(135deg, #1d1d1f 0%, #2c2c2e 100%);
  border-radius: 20px;
  margin-bottom: 20px;
  position: relative;
  overflow: hidden;
}

.profile-hero::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -60px;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(0, 113, 227, 0.25) 0%, transparent 70%);
  pointer-events: none;
}

.avatar-ring {
  position: relative;
  flex-shrink: 0;
}

.avatar-circle {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #0071e3, #5ac8fa);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 700;
  color: white;
  box-shadow: 0 0 0 4px rgba(0, 113, 227, 0.3);
  letter-spacing: -1px;
}

.avatar-status {
  position: absolute;
  bottom: 4px;
  right: 4px;
  width: 14px;
  height: 14px;
  background: #30d158;
  border: 2.5px solid #1d1d1f;
  border-radius: 50%;
}

.hero-text { flex: 1; min-width: 0; }

.hero-name {
  font-size: 22px;
  font-weight: 700;
  color: #f5f5f7;
  margin: 0 0 6px;
  letter-spacing: -0.5px;
}

.hero-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
}

.hero-username {
  font-size: 13.5px;
  color: rgba(255, 255, 255, 0.45);
  font-family: 'SF Mono', 'Fira Code', monospace;
}

.hero-dot { color: rgba(255, 255, 255, 0.2); }

.hero-role {
  font-size: 12px;
  font-weight: 600;
  background: rgba(0, 113, 227, 0.25);
  color: #4db8ff;
  padding: 2px 10px;
  border-radius: 20px;
  border: 1px solid rgba(77, 184, 255, 0.2);
}

.btn-edit-hero {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: #f5f5f7;
  padding: 8px 18px;
  border-radius: 10px;
  font-size: 13.5px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 7px;
  transition: all 0.2s ease;
  white-space: nowrap;
  flex-shrink: 0;
}

.btn-edit-hero:hover {
  background: rgba(255, 255, 255, 0.16);
  border-color: rgba(255, 255, 255, 0.25);
}

/* ===== GRID ===== */
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* ===== INFO CARD ===== */
.info-card {
  background: white;
  border-radius: 16px;
  padding: 22px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.2s ease;
}

.info-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.10);
}

.security-card {
  grid-column: 1 / -1;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f5f5f7;
}

.card-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.card-icon.blue { background: #e8f4ff; }
.card-icon.purple { background: #f3eeff; }
.card-icon.green { background: #edfff4; }

.card-title {
  font-size: 14px;
  font-weight: 700;
  color: #1d1d1f;
  letter-spacing: -0.2px;
}

/* Info rows */
.info-rows { display: flex; flex-direction: column; gap: 12px; }

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f7;
}

.info-row:last-child { border-bottom: none; }

.info-label {
  font-size: 13px;
  color: #6e6e73;
  font-weight: 500;
  flex-shrink: 0;
}

.info-value {
  font-size: 13.5px;
  color: #1d1d1f;
  font-weight: 500;
  text-align: right;
  max-width: 60%;
  word-break: break-all;
}

.info-value.mono {
  font-family: 'SF Mono', 'Fira Code', monospace;
  font-size: 13px;
  background: #f5f5f7;
  padding: 2px 8px;
  border-radius: 6px;
  color: #3c3c43;
}

.info-value.link { color: #0071e3; }

.gender-tag {
  padding: 3px 10px;
  border-radius: 8px;
  font-size: 12.5px;
  font-weight: 600;
}

.gender-tag.male { background: #e8f4ff; color: #0071e3; }
.gender-tag.female { background: #ffeef8; color: #e8276a; }

/* Security rows */
.security-rows { display: flex; flex-direction: column; gap: 12px; }

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  background: #fafafa;
  border-radius: 10px;
  border: 1px solid #f0f0f5;
}

.sec-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sec-icon { font-size: 20px; }

.sec-left div {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.sec-left strong { font-size: 13.5px; color: #1d1d1f; font-weight: 600; }
.sec-left small { font-size: 12px; color: #6e6e73; }

.sec-badge {
  font-size: 11.5px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 8px;
}

.sec-badge.safe { background: #edfff4; color: #00a550; border: 1px solid rgba(0, 165, 80, 0.2); }
.sec-badge.ok { background: #e8f4ff; color: #0071e3; border: 1px solid rgba(0, 113, 227, 0.2); }

/* ===== EDIT CARD ===== */
.edit-card {
  grid-column: 1 / -1;
  background: white;
  border-radius: 16px;
  padding: 22px;
  border: 1px solid rgba(0, 113, 227, 0.2);
  box-shadow: 0 2px 20px rgba(0, 113, 227, 0.08);
}

.edit-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.field-group { display: flex; flex-direction: column; gap: 6px; }

.field-label {
  font-size: 12.5px;
  font-weight: 600;
  color: #3c3c43;
  letter-spacing: 0.1px;
}

.required { color: #ff3b30; margin-left: 2px; }

.field-input {
  padding: 10px 14px;
  border: 1.5px solid #e5e5e7;
  border-radius: 10px;
  font-size: 13.5px;
  color: #1d1d1f;
  background: #fafafa;
  transition: all 0.2s ease;
  outline: none;
  font-family: inherit;
}

.field-input:focus {
  border-color: #0071e3;
  background: white;
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.12);
}

.field-input.error { border-color: #ff3b30; background: #fff8f8; }

.field-error {
  font-size: 11.5px;
  color: #ff3b30;
  font-weight: 500;
}

/* Gender select */
.gender-select {
  display: flex;
  gap: 8px;
}

.gender-opt {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px;
  border: 1.5px solid #e5e5e7;
  border-radius: 10px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  color: #6e6e73;
  transition: all 0.18s ease;
  background: #fafafa;
}

.gender-opt input { display: none; }

.gender-opt.selected {
  border-color: #0071e3;
  background: #e8f4ff;
  color: #0071e3;
}

.gender-opt:hover { border-color: #aeaeb2; }

/* Buttons */
.edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f5;
}

.btn-cancel {
  padding: 10px 22px;
  border-radius: 10px;
  background: #f5f5f7;
  border: 1.5px solid #e5e5e7;
  color: #3c3c43;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-cancel:hover { background: #ebebf0; }

.btn-save {
  padding: 10px 24px;
  border-radius: 10px;
  background: #0071e3;
  border: none;
  color: white;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 113, 227, 0.35);
}

.btn-save:hover { background: #005bbf; box-shadow: 0 4px 12px rgba(0, 113, 227, 0.4); }
.btn-save:disabled, .btn-cancel:disabled { opacity: 0.6; cursor: not-allowed; }

/* ===== RESPONSIVE ===== */
@media (max-width: 768px) {
  .profile-grid { grid-template-columns: 1fr; }
  .edit-grid { grid-template-columns: 1fr; }
  .profile-hero { gap: 16px; }
  .hero-name { font-size: 18px; }
  .security-card, .edit-card { grid-column: 1; }
  .avatar-circle { width: 60px; height: 60px; font-size: 24px; }
  .btn-edit-hero { padding: 7px 14px; font-size: 13px; }
}
</style>
