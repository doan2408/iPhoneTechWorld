<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from "vue";
import { getActiveBannersByType } from "@/Service/Adminservice/Banner/BannerAdminService";
import type { Banner } from "@/Service/Adminservice/Banner/BannerAdminService";

const banners = ref<Banner[]>([]);
const subBanners = ref<Banner[]>([]);
const loading = ref(true);
const currentIndex = ref(0);
let autoPlayTimer: ReturnType<typeof setInterval> | null = null;

// Fallback banners — dùng ảnh sản phẩm Apple thật
const fallbackBanners: Banner[] = [
  {
    id: 1,
    imageUrl: "/iphone16_banner.png",
    title: "iPhone 16 Series",
    subtitle: "Chip A18 Pro thế hệ mới · Camera 48MP · Titan siêu bền",
    badge: "Mới nhất 2024",
    linkUrl: "/?loai=1",
    displayOrder: 1,
    active: true,
    bannerType: "MAIN",
  },
  {
    id: 2,
    imageUrl: "/macbook_banner.png",
    title: "MacBook Air M3",
    subtitle: "Siêu nhẹ 1.24kg · Chip M3 bá đạo · Pin 18 giờ",
    badge: "Ưu đãi HSSV",
    linkUrl: "/?loai=3",
    displayOrder: 2,
    active: true,
    bannerType: "MAIN",
  },
  {
    id: 3,
    imageUrl: "/iphone15_banner.png",
    title: "iPhone 15 Pro Max",
    subtitle: "Dynamic Island · Titan Tự Nhiên · Camera 5x Optical Zoom",
    badge: "Giảm 3 Triệu",
    linkUrl: "/?loai=1",
    displayOrder: 3,
    active: true,
    bannerType: "MAIN",
  },
  {
    id: 4,
    imageUrl: "https://www.apple.com/v/home/cm/images/heroes/iphone-family/hero_iphone_family__fuz5j2v5xx6y_large.jpg",
    title: "iPhone 17 Series",
    subtitle: "Thiết kế siêu mỏng · Chip A19 · Camera Periscope 5x",
    badge: "Sắp ra mắt",
    linkUrl: "/?loai=1",
    displayOrder: 4,
    active: true,
    bannerType: "MAIN",
  },
];

const fallbackSubBanners: Banner[] = [
  {
    id: 4,
    imageUrl: "https://images.unsplash.com/photo-1572569028738-411a56103324?q=80&w=600&auto=format&fit=crop",
    title: "Phụ Kiện Chính Hãng",
    badge: "GIẢM 50%",
    subtitle: "",
    linkUrl: "",
    displayOrder: 1,
    active: true,
    bannerType: "SUB",
  },
  {
    id: 5,
    imageUrl: "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?q=80&w=600&auto=format&fit=crop",
    title: "iPad Gen 10",
    badge: "MỚI VỀ",
    subtitle: "",
    linkUrl: "",
    displayOrder: 2,
    active: true,
    bannerType: "SUB",
  },
];

const loadBanners = async () => {
  loading.value = true;
  try {
    const [mainData, subData] = await Promise.all([
      getActiveBannersByType("MAIN"),
      getActiveBannersByType("SUB"),
    ]);
    banners.value = mainData.length > 0 ? mainData : fallbackBanners;
    subBanners.value = subData.length > 0 ? subData : fallbackSubBanners;
  } catch {
    banners.value = fallbackBanners;
    subBanners.value = fallbackSubBanners;
  } finally {
    loading.value = false;
    startAutoPlay();
  }
};

const goToSlide = (index: number) => {
  if (index === currentIndex.value) return;
  currentIndex.value = index;
};

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % banners.value.length;
};

const startAutoPlay = () => {
  if (autoPlayTimer) clearInterval(autoPlayTimer);
  autoPlayTimer = setInterval(nextSlide, 5500);
};

const stopAutoPlay = () => {
  if (autoPlayTimer) { clearInterval(autoPlayTimer); autoPlayTimer = null; }
};

onMounted(() => { loadBanners(); });
onBeforeUnmount(() => { stopAutoPlay(); });

// Resolve image URL — handle both relative paths and full URLs
const resolveImg = (url: string | undefined) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;   // full URL — use as-is
  if (url.startsWith('/')) return url;       // root-relative (public/) — use as-is in Vite
  // Relative path without leading slash — prepend backend base
  const backend = import.meta.env.VITE_API_URL || 'http://localhost:8080';
  return `${backend}/${url}`;
};

// Handle broken image: hide img, show gradient background
const onImgError = (e: Event) => {
  const img = e.target as HTMLImageElement;
  const parent = img.closest('.slide-right') as HTMLElement | null;
  if (parent) parent.classList.add('no-image');
  img.style.display = 'none';
};


</script>

<template>
  <div class="banner-section">
    <div class="banner-container">

      <!-- Skeleton -->
      <div v-if="loading" class="banner-grid">
        <div class="sk-main"></div>
        <div class="sk-subs"><div class="sk-sub"></div><div class="sk-sub"></div></div>
      </div>

      <!-- Banner Real -->
      <div v-else class="banner-grid">

        <!-- ==========================================
             HERO SLIDER — Split Layout: Left text / Right product image
             ========================================== -->
        <div class="hero-slider" @mouseenter="stopAutoPlay" @mouseleave="startAutoPlay">

          <!-- Slides container -->
          <div class="slides-track">
            <div
              v-for="(item, idx) in banners"
              :key="item.id"
              class="slide"
              :class="{ active: idx === currentIndex }"
            >
              <!-- LEFT: Dark gradient side with text -->
              <div class="slide-left">
                <div class="slide-text" :class="{ 'anim': idx === currentIndex }">
                  <span class="badge" v-if="item.badge">{{ item.badge }}</span>
                  <h2 class="slide-title">{{ item.title }}</h2>
                  <p class="slide-sub">{{ item.subtitle }}</p>
                  <div class="slide-btns" v-if="item.linkUrl">
                    <router-link :to="item.linkUrl" class="btn-white">Mua ngay</router-link>
                    <router-link :to="item.linkUrl" class="btn-ghost">Tìm hiểu thêm ›</router-link>
                  </div>
                </div>
              </div>

              <!-- RIGHT: Product image — large and prominent -->
              <component
                :is="item.linkUrl ? 'router-link' : 'div'"
                :to="item.linkUrl || undefined"
                class="slide-right"
              >
                <img
                  :src="resolveImg(item.imageUrl)"
                  :alt="item.title"
                  class="slide-product-img"
                  draggable="false"
                  @error="onImgError"
                />

              </component>
            </div>
          </div>

          <!-- Dot indicators -->
          <div class="dots">
            <button
              v-for="(_, idx) in banners"
              :key="idx"
              class="dot"
              :class="{ active: idx === currentIndex }"
              @click="goToSlide(idx)"
              :aria-label="`Slide ${idx + 1}`"
            ></button>
          </div>

          <!-- Arrow nav -->
          <button class="arrow prev" @click="goToSlide((currentIndex - 1 + banners.length) % banners.length)">‹</button>
          <button class="arrow next" @click="nextSlide">›</button>
        </div>

        <!-- ==========================================
             SUB BANNERS — Right column
             ========================================== -->
        <div class="sub-banners">
          <component
            v-for="sub in subBanners.slice(0, 2)"
            :key="sub.id"
            :is="sub.linkUrl ? 'router-link' : 'div'"
            :to="sub.linkUrl || undefined"
            class="sub-card"
            :style="{ backgroundImage: `url(${sub.imageUrl})` }"
          >
            <div class="sub-overlay"></div>
            <div class="sub-info">
              <span class="sub-badge" v-if="sub.badge">{{ sub.badge }}</span>
              <h3 class="sub-name">{{ sub.title }}</h3>
              <span class="sub-cta">Xem ngay ›</span>
            </div>
          </component>
        </div>
      </div>

      <!-- Policy Bar -->
      <div class="policy-bar">
        <div class="policy-item"><span>🛡️</span><div><b>Bảo hành chính hãng</b><small>Lỗi 1 đổi 1 trong 30 ngày</small></div></div>
        <div class="policy-item"><span>🚚</span><div><b>Miễn phí vận chuyển</b><small>Giao hàng tận nơi toàn quốc</small></div></div>
        <div class="policy-item"><span>💳</span><div><b>Trả góp 0% lãi suất</b><small>Thủ tục đơn giản, nhanh chóng</small></div></div>
        <div class="policy-item"><span>🎁</span><div><b>Quà tặng hấp dẫn</b><small>Nhiều ưu đãi khi mua kèm</small></div></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ==================================================
   BANNER — Split screen: dark left + big product right
   ================================================== */
.banner-section { background: #f2f2f2; padding: 16px 0 0; }
.banner-container { max-width: 1320px; margin: 0 auto; padding: 0 20px; }

/* Grid */
.banner-grid { display: grid; grid-template-columns: 1fr 318px; gap: 14px; margin-bottom: 14px; }

/* Skeleton */
.sk-main { height: 420px; background: #ddd; border-radius: 16px; animation: pulse 1.4s infinite; }
.sk-subs { display: flex; flex-direction: column; gap: 14px; }
.sk-sub { flex: 1; background: #ddd; border-radius: 14px; animation: pulse 1.4s infinite; }
@keyframes pulse { 0%,100%{opacity:1}50%{opacity:.5} }

/* ---- HERO SLIDER ---- */
.hero-slider {
  border-radius: 16px;
  overflow: hidden;
  position: relative;
  height: 440px;
  background: #1a1a1a;
  box-shadow: 0 6px 24px rgba(0,0,0,0.18);
}

.slides-track { position: relative; width: 100%; height: 100%; }

/* Individual slide — hidden by default */
.slide {
  position: absolute;
  inset: 0;
  display: flex;
  opacity: 0;
  transition: opacity 0.6s ease;
  pointer-events: none;
}
.slide.active { opacity: 1; pointer-events: auto; }

/* LEFT side — dark bg with text */
.slide-left {
  width: 42%;
  flex-shrink: 0;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  align-items: center;
  padding: 36px 36px 56px;
  position: relative;
  z-index: 2;
}

/* Text content with animation */
.slide-text { color: #fff; }

.slide-text.anim .badge { animation: up 0.5s ease-out 0.05s both; }
.slide-text.anim .slide-title { animation: up 0.5s ease-out 0.15s both; }
.slide-text.anim .slide-sub { animation: up 0.5s ease-out 0.28s both; }
.slide-text.anim .slide-btns { animation: up 0.5s ease-out 0.42s both; }

@keyframes up {
  from { opacity: 0; transform: translateY(22px); }
  to { opacity: 1; transform: translateY(0); }
}

.badge {
  display: inline-block;
  background: #e30019;
  color: #fff;
  font-size: 11px;
  font-weight: 800;
  padding: 5px 14px;
  border-radius: 20px;
  margin-bottom: 16px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.slide-title {
  font-size: 38px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 12px;
  line-height: 1.15;
  letter-spacing: -0.5px;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', sans-serif;
}

.slide-sub {
  font-size: 14px;
  color: rgba(255,255,255,0.75);
  margin: 0 0 28px;
  line-height: 1.6;
}

.slide-btns { display: flex; gap: 12px; align-items: center; }

.btn-white {
  background: #fff;
  color: #1d1d1f;
  text-decoration: none;
  padding: 11px 26px;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 700;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}
.btn-white:hover { background: #e30019; color: #fff; transform: translateY(-1px); }

.btn-ghost {
  color: rgba(255,255,255,0.85);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-bottom: 1px solid rgba(255,255,255,0.4);
  padding-bottom: 2px;
  transition: all 0.2s;
}
.btn-ghost:hover { color: #fff; border-color: #fff; }

/* RIGHT side — product image large and prominent */
.slide-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f7;
  overflow: hidden;
  text-decoration: none;
}

.slide-product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: transform 0.6s ease;
  user-select: none;
}
.slide.active .slide-product-img { transform: scale(1.0); }
.slide-right:hover .slide-product-img { transform: scale(1.04); }

/* Fallback when image fails to load */
.slide-right.no-image {
  background: linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 40%, #16213e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}
.slide-right.no-image::after {
  content: '';
  width: 180px; height: 280px;
  background: linear-gradient(145deg, rgba(255,255,255,0.08) 0%, rgba(255,255,255,0.03) 100%);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.4), inset 0 1px 0 rgba(255,255,255,0.1);
  border: 1px solid rgba(255,255,255,0.08);
}

/* Dots */
.dots {
  position: absolute;
  bottom: 14px;
  left: 23%;
  display: flex;
  gap: 8px;
  z-index: 10;
}
.dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.45);
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  padding: 0;
}
.dot.active { width: 24px; border-radius: 4px; background: #fff; }

/* Arrows */
.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(0,0,0,0.35);
  border: 1px solid rgba(255,255,255,0.2);
  color: #fff;
  width: 40px; height: 40px;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(6px);
  transition: all 0.2s;
  opacity: 0;
}
.hero-slider:hover .arrow { opacity: 1; }
.arrow:hover { background: rgba(0,0,0,0.6); }
.prev { left: 12px; }
.next { right: 12px; }

/* ---- SUB BANNERS ---- */
.sub-banners { display: flex; flex-direction: column; gap: 14px; }

.sub-card {
  flex: 1;
  border-radius: 14px;
  overflow: hidden;
  background-size: cover;
  background-position: center;
  background-color: #222;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 18px;
  text-decoration: none;
  transition: transform 0.22s;
  box-shadow: 0 2px 12px rgba(0,0,0,0.15);
  min-height: 196px;
}
.sub-card:hover { transform: translateY(-3px); }

.sub-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(0deg, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0.05) 60%, transparent 100%);
}

.sub-info { position: relative; z-index: 2; color: #fff; }

.sub-badge {
  display: inline-block;
  background: #ffd60a;
  color: #000;
  font-size: 10px;
  font-weight: 800;
  padding: 3px 8px;
  border-radius: 4px;
  margin-bottom: 5px;
  text-transform: uppercase;
}

.sub-name { font-size: 18px; font-weight: 700; margin: 0 0 4px; }
.sub-cta { font-size: 12px; opacity: 0.75; }

/* ---- POLICY BAR ---- */
.policy-bar {
  background: #fff;
  border-radius: 12px;
  padding: 16px 24px;
  display: flex;
  justify-content: space-around;
  border: 1px solid #ebebeb;
  margin-bottom: 0;
}

.policy-item {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  padding: 4px 12px;
  border-right: 1px solid #eee;
  font-family: -apple-system, sans-serif;
}
.policy-item:last-child { border-right: none; }
.policy-item > span { font-size: 26px; flex-shrink: 0; }
.policy-item div { display: flex; flex-direction: column; }
.policy-item b { font-size: 13px; font-weight: 600; color: #1d1d1f; }
.policy-item small { font-size: 11px; color: #888; margin-top: 1px; }

/* ---- RESPONSIVE ---- */
@media (max-width: 1024px) {
  .banner-grid { grid-template-columns: 1fr; }
  .sub-banners { flex-direction: row; }
  .sub-card { min-height: 150px; }
}
@media (max-width: 768px) {
  .hero-slider { height: auto; }
  .slide { position: relative; flex-direction: column; }
  .slides-track { position: relative; }
  .slide-left { width: 100%; padding: 28px 24px; }
  .slide-right { min-height: 220px; }
  .slide-title { font-size: 24px; }
  .sub-banners { display: none; }
  .policy-bar { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
  .policy-item { border: none; }
}
</style>