<template>
  <div class="profile-page">
    <div class="profile-layout">

      <!-- ── Sidebar nav ── -->
      <aside class="profile-sidebar">
        <div class="sidebar-avatar">
          <div class="avatar-circle">
            {{ (userDetail.tenKhachHang || userDetail.taiKhoan || 'U').charAt(0).toUpperCase() }}
          </div>
          <div class="sidebar-name">{{ userDetail.tenKhachHang || userDetail.taiKhoan || 'Người dùng' }}</div>
          <div class="sidebar-email">{{ userDetail.email || '' }}</div>
        </div>
        <nav class="sidebar-menu">
          <router-link to="/client/profile" class="smenu-item active">
            <i class="fa fa-user"></i> Thông tin cá nhân
          </router-link>
          <router-link to="/client/addresses" class="smenu-item">
            <i class="fa fa-map-marker-alt"></i> Địa chỉ
          </router-link>
          <router-link to="/client/my-order" class="smenu-item">
            <i class="fa fa-box"></i> Đơn hàng
          </router-link>
          <router-link to="/client/favorites-page" class="smenu-item">
            <i class="fa fa-heart"></i> Yêu thích
          </router-link>
          <router-link to="/client/phieu-giam-gia" class="smenu-item">
            <i class="fa fa-tag"></i> Voucher
          </router-link>
          <router-link to="/client/doiDiem" class="smenu-item">
            <i class="fa fa-star"></i> Điểm thưởng
          </router-link>
        </nav>
      </aside>

      <!-- ── Main Content ── -->
      <main class="profile-main">
        <div v-if="isLoading" class="loading-state">
          <div class="loading-spinner"></div>
          <span>Đang tải...</span>
        </div>

        <!-- View mode -->
        <div v-if="!isEditing" class="info-card">
          <div class="card-header">
            <h1 class="card-title">Thông Tin Cá Nhân</h1>
            <button class="btn-edit" @click="toggleEditMode">
              <i class="fa fa-pen"></i> Chỉnh sửa
            </button>
          </div>

          <div class="info-grid">
            <div class="info-field">
              <span class="field-label"><i class="fa fa-user-circle"></i> Tài khoản</span>
              <span class="field-value">{{ userDetail.taiKhoan || '—' }}</span>
            </div>
            <div class="info-field">
              <span class="field-label"><i class="fa fa-id-card"></i> Họ và tên</span>
              <span class="field-value accent">{{ userDetail.tenKhachHang || 'Chưa cập nhật' }}</span>
            </div>
            <div class="info-field">
              <span class="field-label"><i class="fa fa-envelope"></i> Email</span>
              <span class="field-value">{{ userDetail.email || 'Chưa cập nhật' }}</span>
            </div>
            <div class="info-field">
              <span class="field-label"><i class="fa fa-phone"></i> Số điện thoại</span>
              <span class="field-value" :class="{ muted: !userDetail.sdt }">
                {{ userDetail.sdt || 'Chưa cập nhật' }}
              </span>
            </div>
            <div class="info-field">
              <span class="field-label"><i class="fa fa-birthday-cake"></i> Ngày sinh</span>
              <span class="field-value" :class="{ muted: !userDetail.ngaySinh }">
                {{ userDetail.ngaySinh || 'Chưa cập nhật' }}
              </span>
            </div>
            <div class="info-field">
              <span class="field-label"><i class="fa fa-venus-mars"></i> Giới tính</span>
              <span class="field-value">{{ userDetail.gioiTinh === true ? 'Nam' : 'Nữ' }}</span>
            </div>
          </div>
        </div>

        <!-- Edit mode -->
        <div v-if="isEditing" class="info-card">
          <div class="card-header">
            <h1 class="card-title">Chỉnh Sửa Thông Tin</h1>
            <button class="btn-cancel" @click="toggleEditMode">
              <i class="fa fa-times"></i> Hủy
            </button>
          </div>

          <div class="edit-form">
            <div class="form-row">
              <div class="form-group">
                <label class="flabel">Họ và tên</label>
                <div class="error-msg" v-if="errors.tenKhachHang">{{ errors.tenKhachHang }}</div>
                <input v-model="form.tenKhachHang" placeholder="Nhập họ và tên" class="finput" />
              </div>
              <div class="form-group">
                <label class="flabel">Email</label>
                <div class="error-msg" v-if="errors.email">{{ errors.email }}</div>
                <input v-model="form.email" type="email" placeholder="Nhập email" class="finput" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="flabel">Số điện thoại</label>
                <div class="error-msg" v-if="errors.sdt">{{ errors.sdt }}</div>
                <input v-model="form.sdt" placeholder="Nhập số điện thoại" class="finput" />
              </div>
              <div class="form-group">
                <label class="flabel">Ngày sinh</label>
                <div class="error-msg" v-if="errors.ngaySinh">{{ errors.ngaySinh }}</div>
                <input v-model="form.ngaySinh" type="date" class="finput" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="flabel">Giới tính</label>
                <select v-model="form.gioiTinh" class="finput">
                  <option value="" disabled>Chọn giới tính</option>
                  <option value="true">Nam</option>
                  <option value="false">Nữ</option>
                </select>
              </div>
              <div class="form-group">
                <label class="flabel">Mật khẩu</label>
                <el-button type="primary" plain @click="openPwdDialog" class="pwd-btn">
                  <i class="fa fa-lock"></i> Cập nhật mật khẩu
                </el-button>
              </div>
            </div>

            <div class="form-actions">
              <button class="btn-save" @click="saveProfile" :disabled="isLoading">
                <i class="fa fa-check"></i> Lưu thay đổi
              </button>
              <button class="btn-cancel-sm" @click="toggleEditMode">Hủy</button>
            </div>
          </div>
        </div>
      </main>
    </div>

    <!-- Modal đổi mật khẩu -->
    <el-dialog v-model="showPwdDialog" title="Cập nhật mật khẩu" width="420px" border-radius="12px">
      <div class="pwd-form">
        <div class="form-group">
          <label class="flabel">Mật khẩu cũ</label>
          <el-input v-model="passwordForm.oldPwd" type="password" show-password placeholder="Nhập mật khẩu cũ" />
        </div>
        <div class="form-group" style="margin-top: 16px">
          <label class="flabel">Mật khẩu mới</label>
          <el-input v-model="passwordForm.newPwd" type="password" show-password placeholder="Nhập mật khẩu mới" />
        </div>
      </div>
      <template #footer>
        <el-button @click="showPwdDialog = false">Hủy</el-button>
        <el-button type="primary" @click="confirmPasswordChange">Xác nhận</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { detailClient, updateInfor } from "@/Service/ClientService/TaiKhoan/ClientServices";
import { ElMessage, ElMessageBox } from "element-plus";
import { computed, ref, watch, onMounted } from "vue";
import { useStore } from "vuex";

const store = useStore();
const user = computed(() => store.getters.user || null);
const userDetail = ref({});
const isEditing = ref(false);
const isLoading = ref(false);
const errors = ref({});
const showPwdDialog = ref(false);

const form = ref({ tenKhachHang: "", email: "", sdt: "", matKhau: "", ngaySinh: "", gioiTinh: "" });
const passwordForm = ref({ oldPwd: "", newPwd: "" });

const loadCurrentUserProfile = async () => {
  try {
    isLoading.value = true;
    errors.value = {};
    const idUser = user.value?.id;
    if (!idUser) throw new Error("Không tìm thấy ID người dùng");
    const response = await detailClient(idUser);
    delete response.matKhau;
    userDetail.value = { ...response };
    form.value = { ...userDetail.value };
  } catch (err) {
    errors.value = err.message || "Lỗi khi tải thông tin";
    console.error(err);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => { if (user.value?.id) loadCurrentUserProfile(); });
watch(() => isEditing.value, (v) => { if (v) form.value = { ...userDetail.value }; });

const toggleEditMode = () => {
  isEditing.value = !isEditing.value;
  Object.keys(errors.value).forEach((k) => delete errors.value[k]);
  if (!isEditing.value) form.value = { ...userDetail.value };
};

const saveProfile = async () => {
  Object.keys(errors.value).forEach((k) => delete errors.value[k]);
  try {
    await ElMessageBox.confirm("Bạn có chắc muốn cập nhật thông tin?", "Xác nhận", {
      confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning",
    }).catch(() => { throw "cancel"; });
    isLoading.value = true;
    const idUser = user.value?.id;
    if (!form.value.matKhau) delete form.value.matKhau;
    delete form.value.hangKhachHang;
    await updateInfor(idUser, form.value);
    await loadCurrentUserProfile();
    ElMessage.success("Cập nhật thành công!");
    isEditing.value = false;
  } catch (err) {
    if (err === "cancel") return;
    if (Array.isArray(err)) err.forEach(({ field, message }) => { errors.value[field] = message; });
    else ElMessage.error("Cập nhật thất bại");
  } finally { isLoading.value = false; }
};

const openPwdDialog = () => { passwordForm.value = { oldPwd: "", newPwd: "" }; showPwdDialog.value = true; };
const confirmPasswordChange = async () => {
  if (!passwordForm.value.oldPwd || !passwordForm.value.newPwd) {
    ElMessage.warning("Vui lòng nhập đủ mật khẩu cũ và mới!"); return;
  }
  try {
    await ElMessageBox.confirm("Xác nhận đổi mật khẩu?", "Xác nhận", {
      confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning",
    }).catch(() => { throw "cancel"; });
    isLoading.value = true;
    const idUser = user.value?.id;
    const payload = { ...form.value, matKhau: passwordForm.value.newPwd, matKhauCu: passwordForm.value.oldPwd };
    delete payload.hangKhachHang;
    await updateInfor(idUser, payload);
    await loadCurrentUserProfile();
    ElMessage.success("Đổi mật khẩu thành công!");
    showPwdDialog.value = false;
  } catch (err) {
    if (err === "cancel") return;
    ElMessage.error("Mật khẩu cũ không đúng");
  } finally { isLoading.value = false; }
};
</script>

<style scoped>
.profile-page {
  background: #f2f2f2;
  min-height: calc(100vh - 98px);
  padding: 32px 20px 60px;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', sans-serif;
}

.profile-layout {
  max-width: 1100px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 24px;
  align-items: start;
}

/* ── SIDEBAR ── */
.profile-sidebar {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.07);
  overflow: hidden;
  position: sticky;
  top: 120px;
}

.sidebar-avatar {
  background: linear-gradient(135deg, #1d1d1f 0%, #3a3a3c 100%);
  padding: 28px 20px;
  text-align: center;
  color: #fff;
}

.avatar-circle {
  width: 70px; height: 70px;
  background: #e30019;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; font-weight: 800; color: #fff;
  margin: 0 auto 12px;
  box-shadow: 0 4px 14px rgba(227, 0, 25, 0.4);
}

.sidebar-name { font-size: 16px; font-weight: 700; margin-bottom: 4px; }
.sidebar-email { font-size: 12px; color: rgba(255,255,255,0.6); word-break: break-all; }

.sidebar-menu { padding: 10px 0; }
.smenu-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 20px; font-size: 14px; font-weight: 500;
  color: #444; text-decoration: none; transition: all 0.15s;
  border-left: 3px solid transparent;
}
.smenu-item i { width: 16px; color: #aaa; }
.smenu-item:hover { background: #f9f9f9; color: #e30019; }
.smenu-item:hover i { color: #e30019; }
.smenu-item.active { background: #fff0f0; color: #e30019; border-left-color: #e30019; font-weight: 700; }
.smenu-item.active i { color: #e30019; }

/* ── MAIN ── */
.profile-main { display: flex; flex-direction: column; gap: 20px; }

.info-card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.07);
  overflow: hidden;
}

.card-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 22px 28px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #fafafa 0%, #fff 100%);
}

.card-title { font-size: 20px; font-weight: 800; color: #1d1d1f; margin: 0; }

.btn-edit {
  background: #e30019; color: #fff; border: none; border-radius: 8px;
  padding: 8px 18px; font-size: 13px; font-weight: 600; cursor: pointer;
  display: flex; align-items: center; gap: 6px; transition: all 0.2s;
}
.btn-edit:hover { background: #c40015; transform: translateY(-1px); }

.btn-cancel {
  background: transparent; color: #888; border: 1px solid #e0e0e0; border-radius: 8px;
  padding: 8px 16px; font-size: 13px; font-weight: 600; cursor: pointer;
  display: flex; align-items: center; gap: 6px; transition: all 0.2s;
}
.btn-cancel:hover { background: #f5f5f5; color: #333; }

/* Info fields */
.info-grid {
  padding: 24px 28px;
  display: grid; grid-template-columns: 1fr 1fr; gap: 0;
}

.info-field {
  display: flex; flex-direction: column; gap: 4px;
  padding: 16px 0; border-bottom: 1px solid #f5f5f5;
}
.info-field:nth-child(even) { padding-left: 24px; border-left: 1px solid #f5f5f5; }

.field-label { font-size: 12px; font-weight: 600; color: #aaa; text-transform: uppercase; letter-spacing: 0.05em; display: flex; align-items: center; gap: 5px; }
.field-label i { color: #ccc; }
.field-value { font-size: 15px; font-weight: 600; color: #1d1d1f; margin-top: 2px; }
.field-value.accent { color: #e30019; }
.field-value.muted { color: #bbb; font-weight: 400; font-style: italic; }

/* Edit form */
.edit-form { padding: 28px; display: flex; flex-direction: column; gap: 20px; }

.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }

.form-group { display: flex; flex-direction: column; gap: 6px; }
.flabel { font-size: 13px; font-weight: 700; color: #444; }
.finput {
  padding: 11px 14px; border: 1.5px solid #e5e5e5; border-radius: 9px;
  font-size: 14px; color: #1d1d1f; outline: none; transition: border-color 0.2s;
  font-family: inherit; width: 100%; box-sizing: border-box;
}
.finput:focus { border-color: #e30019; box-shadow: 0 0 0 3px rgba(227,0,25,0.08); }
.error-msg { font-size: 12px; color: #e30019; font-weight: 500; }
.pwd-btn { width: 100%; }

.form-actions {
  display: flex; align-items: center; gap: 12px; margin-top: 8px;
  padding-top: 20px; border-top: 1px solid #f0f0f0;
}

.btn-save {
  background: #e30019; color: #fff; border: none; border-radius: 9px;
  padding: 12px 28px; font-size: 14px; font-weight: 700; cursor: pointer;
  display: flex; align-items: center; gap: 7px; transition: all 0.2s;
}
.btn-save:hover { background: #c40015; transform: translateY(-1px); }
.btn-save:disabled { background: #ccc; cursor: not-allowed; transform: none; }

.btn-cancel-sm {
  background: none; border: 1.5px solid #e0e0e0; color: #666; border-radius: 9px;
  padding: 12px 20px; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s;
}
.btn-cancel-sm:hover { background: #f5f5f5; color: #333; }

.pwd-form { padding: 8px 0; }

/* Loading */
.loading-state {
  display: flex; align-items: center; gap: 10px; justify-content: center;
  padding: 40px; background: #fff; border-radius: 14px; color: #888;
}
.loading-spinner {
  width: 20px; height: 20px; border: 2px solid #f0f0f0; border-top-color: #e30019;
  border-radius: 50%; animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* Responsive */
@media (max-width: 900px) {
  .profile-layout { grid-template-columns: 1fr; }
  .profile-sidebar { position: static; }
  .form-row { grid-template-columns: 1fr; }
  .info-grid { grid-template-columns: 1fr; }
  .info-field:nth-child(even) { padding-left: 0; border-left: none; }
}
</style>
