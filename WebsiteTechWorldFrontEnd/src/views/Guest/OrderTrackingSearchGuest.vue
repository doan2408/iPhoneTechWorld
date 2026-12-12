<template>
  <div class="track-page">
    <div class="track-wrap">

      <!-- Left decorative panel -->
      <div class="track-left">
        <div class="track-left-content">
          <div class="track-icon-big">📦</div>
          <h2>Theo dõi đơn hàng</h2>
          <p>Nhập mã vận đơn và số điện thoại để xem trạng thái đơn hàng của bạn theo thời gian thực.</p>
          <div class="track-steps">
            <div class="tstep"><span class="tstep-num">1</span><span>Nhập mã vận đơn</span></div>
            <div class="tstep"><span class="tstep-num">2</span><span>Xác thực số điện thoại</span></div>
            <div class="tstep"><span class="tstep-num">3</span><span>Xem trạng thái đơn hàng</span></div>
          </div>
        </div>
      </div>

      <!-- Right form panel -->
      <div class="track-right">
        <div class="track-form-card">
          <div class="tfc-header">
            <i class="fa fa-search-location tfc-icon"></i>
            <h1 class="tfc-title">Tra Cứu Đơn Hàng</h1>
            <p class="tfc-subtitle">Nhập thông tin bên dưới để tìm đơn hàng</p>
          </div>

          <form @submit.prevent="handleSubmit" class="tform">
            <div class="tform-group">
              <label class="tform-label">
                <i class="fa fa-barcode"></i> Mã Vận Đơn
              </label>
              <input
                type="text"
                v-model="trackingNumber"
                placeholder="Ví dụ: VD001"
                class="tform-input"
                required
              />
            </div>

            <div class="tform-group">
              <label class="tform-label">
                <i class="fa fa-phone"></i> Số Điện Thoại Người Nhận
              </label>
              <input
                type="text"
                v-model="sdt"
                placeholder="Ví dụ: 0987 654 321"
                class="tform-input"
                required
              />
            </div>

            <button type="submit" class="tform-submit" :disabled="isSearching">
              <span v-if="isSearching" class="btn-spinner"></span>
              <i v-else class="fa fa-search"></i>
              {{ isSearching ? 'Đang tìm...' : 'Theo Dõi Ngay' }}
            </button>
          </form>

          <p class="tfc-note">
            <i class="fa fa-info-circle"></i>
            Gặp khó khăn? Liên hệ <a href="tel:1800xxxx">1800 XXXX</a> để được hỗ trợ.
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import router from '@/router'
import { ref, watch } from 'vue'
import { findIdHoaDonByMVDAndSdtGuest } from '@/Service/ClientService/HoaDon/MyOrderClient'
import { useToast } from "vue-toastification"

const trackingNumber = ref('')
const sdt = ref('')
const isSearching = ref(false)
const toast = useToast()

const handleSubmit = async () => {
  isSearching.value = true
  try {
    const res = await findIdHoaDonByMVDAndSdtGuest(trackingNumber.value, sdt.value)
    const data = res.data
    if (data.length > 0) {
      toast.success('Tìm thấy đơn hàng!')
      router.push({ name: 'orderTrackingGuest', params: { id: data[0] } })
    } else {
      toast.error('Không tìm thấy đơn hàng')
    }
  } catch {
    toast.error('Đã xảy ra lỗi, vui lòng thử lại')
  } finally {
    isSearching.value = false
  }
}

watch(sdt, (v) => { sdt.value = v.replace(/\s+/g, '') })
</script>

<style scoped>
.track-page {
  min-height: calc(100vh - 98px);
  background: #f2f2f2;
  display: flex;
  align-items: center;
  padding: 40px 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', sans-serif;
}

.track-wrap {
  max-width: 960px;
  width: 100%;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.12);
  overflow: hidden;
  min-height: 520px;
}

/* ── Left Panel ── */
.track-left {
  background: linear-gradient(145deg, #1d1d1f 0%, #2c2c2e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 36px;
}

.track-left-content { color: #fff; text-align: center; }

.track-icon-big { font-size: 56px; margin-bottom: 20px; animation: float 3s ease-in-out infinite; }
@keyframes float { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-10px); } }

.track-left-content h2 { font-size: 24px; font-weight: 800; margin-bottom: 12px; color: #fff; }
.track-left-content p { font-size: 14px; color: rgba(255,255,255,0.6); line-height: 1.7; margin-bottom: 32px; }

.track-steps { display: flex; flex-direction: column; gap: 14px; text-align: left; }
.tstep {
  display: flex; align-items: center; gap: 12px;
  font-size: 13px; color: rgba(255,255,255,0.8);
}
.tstep-num {
  width: 28px; height: 28px; background: #e30019; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 800; color: #fff; flex-shrink: 0;
}

/* ── Right Panel ── */
.track-right {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
}

.track-form-card { width: 100%; max-width: 380px; }

.tfc-header { text-align: center; margin-bottom: 32px; }
.tfc-icon {
  font-size: 36px; color: #e30019; margin-bottom: 12px; display: block;
}
.tfc-title { font-size: 24px; font-weight: 800; color: #1d1d1f; margin: 0 0 8px; }
.tfc-subtitle { font-size: 14px; color: #888; margin: 0; }

.tform { display: flex; flex-direction: column; gap: 20px; }

.tform-group { display: flex; flex-direction: column; gap: 7px; }
.tform-label {
  font-size: 13px; font-weight: 700; color: #444;
  display: flex; align-items: center; gap: 6px;
}
.tform-label i { color: #e30019; }

.tform-input {
  padding: 13px 16px;
  border: 1.5px solid #e5e5e5;
  border-radius: 10px;
  font-size: 14px;
  color: #1d1d1f;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
  font-family: inherit;
  width: 100%;
  box-sizing: border-box;
}
.tform-input::placeholder { color: #bbb; }
.tform-input:focus {
  border-color: #e30019;
  box-shadow: 0 0 0 3px rgba(227,0,25,0.08);
}

.tform-submit {
  width: 100%;
  padding: 14px;
  background: #e30019;
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s;
  margin-top: 4px;
}
.tform-submit:hover:not(:disabled) { background: #c40015; transform: translateY(-1px); box-shadow: 0 6px 20px rgba(227,0,25,0.3); }
.tform-submit:disabled { background: #ccc; cursor: not-allowed; }

.btn-spinner {
  width: 16px; height: 16px;
  border: 2px solid rgba(255,255,255,0.4);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.tfc-note {
  text-align: center;
  font-size: 12px;
  color: #aaa;
  margin-top: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}
.tfc-note a { color: #e30019; text-decoration: none; font-weight: 600; }
.tfc-note a:hover { text-decoration: underline; }

@media (max-width: 700px) {
  .track-wrap { grid-template-columns: 1fr; }
  .track-left { padding: 32px 24px; }
  .track-right { padding: 32px 24px; }
}
</style>