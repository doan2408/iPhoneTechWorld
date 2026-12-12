<!--Start of Tawk.to Script-->
<script type="text/javascript">
var Tawk_API = Tawk_API || {},
  Tawk_LoadStart = new Date();
</script>
<!--End of Tawk.to Script-->

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import Banner from "@/components/Client/Banner.vue";
import CompareBar from "@/views/Client/Compare/CompareBar.vue";
import { useToast } from "vue-toastification";
import store from "@/Service/LoginService/Store.js";

// ─── Auth ─────────────────────────────────────────────────────
// Dùng localStorage làm fallback để tránh null khi store chưa fetch
const isLoggedIn = computed(() =>
  !!store.state.user || localStorage.getItem("isLoggedIn") === "true"
);

const route = useRoute();
const router = useRouter();

// ─── Services ─────────────────────────────────────────────────
// Product list: LUÔN dùng GuestService (/home) — không cần auth
// Ratings: chỉ dùng ClientService khi đã login
import {
  getAllSanPham,
  getLoai,
} from "@/Service/GuestService/ProductGuestService";

import { DanhGiaSanPhamClientService } from "@/Service/ClientService/DanhGiaSanPham/DanhGiaSanPhamClientService";

// ─── State ────────────────────────────────────────────────────
const showClearFilter = ref(false);
const filterKeyword = ref("");
const selectedLoai = ref("");
const priceRange = ref([0, 50000000]);
const currentPage = ref(1);
const pageSize = 16;
const totalProducts = ref(0);
const selectedSort = ref("");
const products = ref([]);
const categoryProducts = ref({});
const loaiOptions = ref([{ label: "Tất cả", value: "" }]);
const loadingCategories = ref(true);
const toast = useToast();
let debounceTimer = null;

const minPrice = 0;
const maxPrice = 50000000;

// Homepage mode vs filter mode
const isFiltering = computed(() =>
  !!(filterKeyword.value || selectedLoai.value ||
  priceRange.value[0] !== minPrice || priceRange.value[1] !== maxPrice)
);
const hasProduct = computed(() => products.value.length > 0);

const discountPct = (price) => {
  if (!price || price <= 0) return 6;
  const orig = Math.round(price * 1.06);
  return Math.round(((orig - price) / orig) * 100);
};
const formatPrice = (val) =>
  val ? new Intl.NumberFormat("vi-VN").format(val) + "₫" : "—";

// ─── Fetch product list ────────────────────────────────────────
const fetchProducts = async () => {
  try {
    const params = {
      page: currentPage.value - 1,
      tenSanPham: filterKeyword.value || null,
      idLoai: selectedLoai.value || null,
      giaMin: priceRange.value[0],
      giaMax: priceRange.value[1],
      sort: selectedSort.value || null,
    };
    const data = await getAllSanPham(params);
    if (!data) return;
    const rawList = data.content || data;

    // Ratings chỉ fetch khi đã login
    if (isLoggedIn.value) {
      products.value = await Promise.all(
        rawList.map(async (item) => {
          try {
            const avg = await DanhGiaSanPhamClientService.tinhDiemTrungBinhSanPham(item.id);
            return { ...item, averageRating: avg || 0 };
          } catch { return { ...item, averageRating: 0 }; }
        })
      );
    } else {
      products.value = rawList.map(item => ({ ...item, averageRating: 0 }));
    }

    totalProducts.value = data.totalElements || rawList.length;
    showClearFilter.value = isFiltering.value;
  } catch (error) {
    console.error("Lỗi load sản phẩm:", error);
  }
};

// ─── Fetch category sections (hompage mode) ───────────────────
const fetchCategoryProducts = async (categories) => {
  loadingCategories.value = true;
  const result = {};
  await Promise.allSettled(
    categories
      .filter(c => c.value !== "")
      .map(async (cat) => {
        try {
          const data = await getAllSanPham({ page: 0, size: 8, idLoai: cat.value });
          if (data) result[cat.value] = (data.content || data).slice(0, 5);
        } catch { result[cat.value] = []; }
      })
  );
  categoryProducts.value = result;
  loadingCategories.value = false;
};

// ─── Fetch categories ─────────────────────────────────────────
const fetchLoai = async () => {
  try {
    const data = await getLoai();
    loaiOptions.value = [
      { label: "Tất cả", value: "" },
      ...data.map((item) => ({ label: item.tenLoai, value: item.idLoai })),
    ];
    fetchCategoryProducts(loaiOptions.value); // fire-and-forget
  } catch (error) {
    console.error("Lỗi lấy loại:", error);
    loadingCategories.value = false;
  }
};

const debouncedFetchProducts = () => {
  if (debounceTimer) clearTimeout(debounceTimer);
  debounceTimer = setTimeout(() => { currentPage.value = 1; fetchProducts(); }, 500);
};

const clearFilters = () => {
  if (debounceTimer) clearTimeout(debounceTimer);
  filterKeyword.value = "";
  selectedLoai.value = "";
  priceRange.value = [minPrice, maxPrice];
  selectedSort.value = "";
  showClearFilter.value = false;
  currentPage.value = 1;
  // Also clear URL query
  router.push({ path: "/", query: {} });
  fetchProducts();
};

const selectCategory = (val) => {
  selectedLoai.value = val;
  currentPage.value = 1;
  // Update URL query param so it's shareable
  router.push({ path: "/", query: val ? { loai: val } : {} });
};

const quickPriceFilters = [
  { label: "Dưới 5tr", range: [0, 5000000] },
  { label: "5tr - 10tr", range: [5000000, 10000000] },
  { label: "10tr - 20tr", range: [10000000, 20000000] },
  { label: "20tr - 30tr", range: [20000000, 30000000] },
  { label: "Trên 30tr", range: [30000000, 50000000] },
];
const applyQuickPriceFilter = (range) => { priceRange.value = [...range]; };

// ─── Compare ─────────────────────────────────────────────────
const compareList = ref([]);
const addToCompare = (product) => {
  if (compareList.value.length >= 3) { toast.warning("Chỉ so sánh tối đa 3 sản phẩm"); return; }
  if (!compareList.value.find((p) => p.id === product.id)) { compareList.value.push(product); }
};
const isInCompareList = (product) => compareList.value.some((p) => p.id === product.id);
const removeCompare = (product) => { compareList.value = compareList.value.filter((p) => p.id !== product.id); };

// ─── Detail path: logged-in → /client/detail, guest → /detail ─
const detailPath = (id) => isLoggedIn.value ? `/client/detail/${id}` : `/detail/${id}`;

// ─── Tawk.to ──────────────────────────────────────────────────
const loadTawkTo = () => {
  if (!isLoggedIn.value) return;
  if (window.Tawk_API && window.Tawk_LoadStart) return;
  const s1 = document.createElement("script");
  s1.async = true;
  s1.src = "https://embed.tawk.to/68836581db7610192eeaacd6/1j10k90i5";
  s1.charset = "UTF-8";
  s1.setAttribute("crossorigin", "*");
  const s0 = document.getElementsByTagName("script")[0];
  s0.parentNode.insertBefore(s1, s0);
  window.Tawk_API = window.Tawk_API || {};
  window.Tawk_LoadStart = new Date();
};

// ─── Watchers ────────────────────────────────────────────────
watch(filterKeyword, () => { debouncedFetchProducts(); });
watch([selectedLoai, priceRange], () => { currentPage.value = 1; fetchProducts(); }, { deep: true });
watch(currentPage, () => { fetchProducts(); });

// Watch URL ?loai= query param (set by header nav links like /?loai=1)
watch(() => route.query.loai, (loai) => {
  const newVal = loai ? String(loai) : "";
  if (newVal !== selectedLoai.value) {
    selectedLoai.value = newVal;
    currentPage.value = 1;
    // fetchProducts() triggered by selectedLoai watcher
  }
}, { immediate: true });

onMounted(async () => {
  // Read URL query params on first load
  if (route.query.loai && !selectedLoai.value) {
    selectedLoai.value = String(route.query.loai);
  }
  if (route.query.q) {
    filterKeyword.value = String(route.query.q);
  }
  await fetchLoai();
  fetchProducts();
  loadTawkTo();
});
</script>

<template>
  <div class="page-home">
    <Banner />

    <!-- =============================================
         FPT SHOP - STYLE FILTER BAR (sticky)
         ============================================= -->
    <div class="filter-sticky">
      <div class="fbar">
        <div class="fsearch" :class="{ active: filterKeyword }">
          <i class="fa fa-search"></i>
          <input v-model="filterKeyword" type="text" placeholder="Tìm sản phẩm..." class="fsearch-input" />
          <button v-if="filterKeyword" @click="filterKeyword = ''" class="fsearch-clear">×</button>
        </div>

        <div class="fdivider"></div>

        <div class="fchips">
          <button
            v-for="opt in loaiOptions" :key="opt.value"
            :class="['fchip', { active: selectedLoai === opt.value }]"
            @click="selectCategory(opt.value)"
          >{{ opt.label }}</button>
        </div>

        <div class="fdivider"></div>

        <div class="fprice">
          <span class="flabel">Giá:</span>
          <button
            :class="['fpchip', { active: priceRange[0] === 0 && priceRange[1] === maxPrice }]"
            @click="priceRange = [0, maxPrice]"
          >Tất cả</button>
          <button
            v-for="pf in quickPriceFilters" :key="pf.label"
            :class="['fpchip', { active: priceRange[0] === pf.range[0] && priceRange[1] === pf.range[1] }]"
            @click="applyQuickPriceFilter(pf.range)"
          >{{ pf.label }}</button>
        </div>

        <div class="fsort">
          <select v-model="selectedSort" class="fsort-sel" @change="currentPage = 1; fetchProducts()">
            <option value="">Sắp xếp</option>
            <option value="giaAsc">Giá tăng dần</option>
            <option value="giaDesc">Giá giảm dần</option>
          </select>
        </div>

        <button v-if="showClearFilter" @click="clearFilters" class="fclear">
          <i class="fa fa-times"></i> Xóa lọc
        </button>
      </div>
    </div>

    <!-- =============================================
         HOMEPAGE: Category sections (Shopdunk style)
         ============================================= -->
    <div v-if="!isFiltering" class="home-sections">
      <div class="sections-wrap">

        <!-- Skeleton loading -->
        <template v-if="loadingCategories">
          <div class="skeleton-section" v-for="i in 3" :key="i">
            <div class="sk-title"></div>
            <div class="sk-cards"><div class="sk-card" v-for="j in 5" :key="j"></div></div>
          </div>
        </template>

        <template v-else>
          <template v-for="cat in loaiOptions.filter(c => c.value !== '')" :key="cat.value">
            <div class="cat-section" v-if="categoryProducts[cat.value]?.length">
              <div class="cat-header">
                <h2 class="cat-title">{{ cat.label }}</h2>
                <button class="cat-viewall" @click="selectCategory(cat.value)">
                  Xem tất cả <i class="fa fa-chevron-right"></i>
                </button>
              </div>

              <div class="cat-products">
                <router-link
                  v-for="sp in categoryProducts[cat.value]"
                  :key="sp.id"
                  :to="detailPath(sp.id)"
                  class="pcard"
                >
                  <div class="pcard-badges">
                    <span class="pbadge discount">-{{ discountPct(sp.giaBan) }}%</span>
                    <span class="pbadge installment">Trả góp 0%</span>
                  </div>
                  <div class="pcard-img-wrap">
                    <img :src="sp.hinhAnh || '/img/no-image.png'" :alt="sp.tenSanPham" class="pcard-img" loading="lazy" />
                  </div>
                  <div class="pcard-info">
                    <h3 class="pcard-name">{{ sp.tenSanPham }}</h3>
                    <div class="pcard-prices">
                      <span class="pcard-price">{{ formatPrice(sp.giaBan) }}</span>
                      <span class="pcard-orig">{{ formatPrice(Math.round(sp.giaBan * 1.06)) }}</span>
                    </div>
                    <div class="pcard-tags">
                      <span class="ptag">Chính hãng</span>
                      <span class="ptag">BH 12 tháng</span>
                    </div>
                  </div>
                  <div class="pcard-compare">
                    <button
                      class="compare-btn" :class="{ added: isInCompareList(sp) }"
                      @click.stop.prevent="addToCompare(sp)"
                    >
                      <i class="fa" :class="isInCompareList(sp) ? 'fa-check' : 'fa-plus'"></i>
                      {{ isInCompareList(sp) ? 'Đã so sánh' : 'So sánh' }}
                    </button>
                  </div>
                </router-link>
              </div>
            </div>
          </template>
        </template>
      </div>
    </div>

    <!-- =============================================
         FILTER MODE: grid
         ============================================= -->
    <div v-else class="filter-results">
      <div class="grid-wrap">
        <div class="grid-header">
          <h2 class="grid-title">
            {{ selectedLoai ? loaiOptions.find(o => o.value === selectedLoai)?.label || 'Sản phẩm' : 'Kết quả tìm kiếm' }}
            <span class="grid-count" v-if="totalProducts">({{ totalProducts }} sản phẩm)</span>
          </h2>
        </div>

        <div class="pgrid" v-show="hasProduct">
          <div v-for="sp in products" :key="sp.id" class="pcard-grid">
            <router-link :to="detailPath(sp.id)" class="pcard-grid-link">
              <div class="pcard-badges">
                <span class="pbadge discount">-{{ discountPct(sp.giaBan) }}%</span>
                <span class="pbadge installment">Trả góp 0%</span>
              </div>
              <div class="pcard-img-wrap">
                <img :src="sp.hinhAnh || '/img/no-image.png'" :alt="sp.tenSanPham" class="pcard-img" loading="lazy" />
              </div>
              <div class="pcard-info">
                <h3 class="pcard-name">{{ sp.tenSanPham }}</h3>
                <div class="pcard-rating" v-if="isLoggedIn && sp.averageRating">
                  <el-rate v-model="sp.averageRating" disabled allow-half size="small" />
                </div>
                <div class="pcard-prices">
                  <span class="pcard-price">{{ formatPrice(sp.giaBan) }}</span>
                  <span class="pcard-orig">{{ formatPrice(Math.round(sp.giaBan * 1.06)) }}</span>
                </div>
                <div class="pcard-tags">
                  <span class="ptag">Chính hãng</span>
                  <span class="ptag">BH 12 tháng</span>
                </div>
              </div>
            </router-link>

            <div class="pcard-action">
              <button
                class="compare-btn" :class="{ added: isInCompareList(sp) }"
                @click.stop.prevent="addToCompare(sp)"
              >
                <i class="fa" :class="isInCompareList(sp) ? 'fa-check' : 'fa-plus'"></i>
                {{ isInCompareList(sp) ? 'Đã so sánh' : 'So sánh' }}
              </button>
            </div>
          </div>
        </div>

        <div class="pagination-wrap" v-show="hasProduct && totalProducts > pageSize">
          <div class="pag-info">{{ (currentPage - 1) * pageSize + 1 }}–{{ Math.min(currentPage * pageSize, totalProducts) }} / {{ totalProducts }} sản phẩm</div>
          <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="totalProducts" layout="prev, pager, next" background />
        </div>

        <div v-show="!hasProduct" class="empty-state">
          <div class="empty-icon">🔍</div>
          <h3>Không tìm thấy sản phẩm</h3>
          <p>Thử điều chỉnh bộ lọc hoặc từ khóa khác</p>
          <button @click="clearFilters" class="empty-reset">Xóa bộ lọc</button>
        </div>
      </div>
    </div>
  </div>

  <CompareBar :compareList="compareList" @remove="removeCompare" />
</template>

<style scoped>
.page-home {
  background: #f2f2f2;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', sans-serif;
}

/* ── FILTER BAR ── */
.filter-sticky {
  background: #fff;
  border-bottom: 1px solid #e5e5e5;
  position: sticky;
  top: 98px;
  z-index: 200;
  box-shadow: 0 2px 8px rgba(0,0,0,0.07);
}
.fbar {
  max-width: 1320px; margin: 0 auto; padding: 8px 20px;
  display: flex; align-items: center; gap: 10px; min-height: 54px;
  flex-wrap: nowrap; overflow-x: auto; scrollbar-width: none;
  -webkit-overflow-scrolling: touch; box-sizing: border-box;
}
.fbar::-webkit-scrollbar { display: none; }
.fbar::after { content: ''; display: block; width: 12px; flex-shrink: 0; }
.fdivider { width: 1px; height: 28px; background: #e5e5e5; flex-shrink: 0; }

.fsearch {
  display: flex; align-items: center; gap: 8px; background: #f5f5f5;
  border: 1px solid #e8e8e8; border-radius: 8px; padding: 7px 12px;
  min-width: 170px; transition: border-color 0.2s; flex-shrink: 0;
}
.fsearch.active, .fsearch:focus-within { border-color: #e30019; }
.fsearch i { color: #999; font-size: 13px; }
.fsearch-input { border: none; outline: none; background: transparent; font-size: 13px; color: #333; width: 100%; }
.fsearch-input::placeholder { color: #aaa; }
.fsearch-clear { background: none; border: none; color: #999; cursor: pointer; font-size: 16px; padding: 0; }

.fchips { display: flex; gap: 5px; flex-shrink: 0; }
.fchip {
  white-space: nowrap; background: #f5f5f5; border: 1px solid #e0e0e0; color: #333;
  border-radius: 20px; padding: 5px 14px; font-size: 13px; font-weight: 500; cursor: pointer; transition: all 0.15s;
}
.fchip:hover { border-color: #e30019; color: #e30019; }
.fchip.active { background: #e30019; color: #fff; border-color: #e30019; }

.fprice { display: flex; align-items: center; gap: 5px; flex-shrink: 0; }
.flabel { font-size: 12px; color: #666; font-weight: 600; white-space: nowrap; }
.fpchip {
  background: #f5f5f5; border: 1px solid #e0e0e0; color: #333; border-radius: 6px;
  padding: 4px 9px; font-size: 12px; cursor: pointer; white-space: nowrap; transition: all 0.15s;
}
.fpchip:hover { border-color: #e30019; color: #e30019; }
.fpchip.active { background: #fff0f1; border-color: #e30019; color: #e30019; font-weight: 600; }

.fsort { flex-shrink: 0; }
.fsort-sel {
  border: 1px solid #e0e0e0; border-radius: 6px; padding: 5px 10px;
  font-size: 12px; color: #333; background: #f5f5f5; outline: none; cursor: pointer;
}
.fsort-sel:focus { border-color: #e30019; }

.fclear {
  flex-shrink: 0; white-space: nowrap; background: #fff0f1; border: 1px solid #e30019; color: #e30019;
  border-radius: 6px; padding: 6px 12px; font-size: 12px; font-weight: 600; cursor: pointer;
  display: inline-flex; align-items: center; gap: 5px; transition: all 0.2s; margin-left: auto;
  line-height: 1.2; box-sizing: border-box;
}
.fclear:hover { background: #e30019; color: #fff; }

/* ── HOMEPAGE SECTIONS ── */
.home-sections { padding: 20px 0 40px; }
.sections-wrap { max-width: 1320px; margin: 0 auto; padding: 0 20px; display: flex; flex-direction: column; gap: 28px; }

.cat-section { background: #fff; border-radius: 12px; padding: 20px 24px 24px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.cat-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; padding-bottom: 14px; border-bottom: 2px solid #f0f0f0; }
.cat-title { font-size: 20px; font-weight: 800; color: #1d1d1f; margin: 0; position: relative; }
.cat-title::after { content: ''; position: absolute; bottom: -16px; left: 0; width: 40px; height: 3px; background: #e30019; border-radius: 2px; }
.cat-viewall {
  background: none; border: 1px solid #e30019; color: #e30019; font-size: 13px; font-weight: 600;
  padding: 6px 16px; border-radius: 20px; cursor: pointer; display: flex; align-items: center; gap: 5px; transition: all 0.2s;
}
.cat-viewall:hover { background: #e30019; color: #fff; }

.cat-products { display: grid; grid-template-columns: repeat(5, 1fr); gap: 14px; }

/* ── PRODUCT CARD ── */
.pcard {
  display: flex; flex-direction: column; background: #fff; border-radius: 10px;
  border: 1px solid #f0f0f0; overflow: hidden; text-decoration: none; color: inherit;
  transition: all 0.22s; position: relative;
}
.pcard:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); border-color: #ddd; }

.pcard-badges { position: absolute; top: 10px; left: 10px; display: flex; flex-direction: column; gap: 3px; z-index: 2; }
.pbadge { display: inline-block; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px; }
.pbadge.discount { background: #e30019; color: #fff; }
.pbadge.installment { background: #1877f2; color: #fff; }

.pcard-img-wrap {
  width: 100%; aspect-ratio: 1/1; display: flex; align-items: center; justify-content: center;
  background: #fafafa; padding: 16px; overflow: hidden;
}
.pcard-img { max-width: 100%; max-height: 100%; object-fit: contain; transition: transform 0.3s; }
.pcard:hover .pcard-img { transform: scale(1.07); }

.pcard-info { padding: 10px 12px 10px; display: flex; flex-direction: column; gap: 5px; flex: 1; }
.pcard-name {
  font-size: 13px; font-weight: 600; color: #1d1d1f; line-height: 1.4; margin: 0;
  display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.pcard-prices { display: flex; align-items: baseline; gap: 6px; }
.pcard-price { font-size: 16px; font-weight: 800; color: #e30019; }
.pcard-orig { font-size: 11px; color: #aaa; text-decoration: line-through; }
.pcard-rating { display: flex; }
.pcard-tags { display: flex; gap: 4px; flex-wrap: wrap; }
.ptag { background: #f5f5f5; color: #666; font-size: 10px; padding: 2px 6px; border-radius: 3px; }

.pcard-compare { padding: 8px 10px 10px; border-top: 1px solid #f5f5f5; }
.compare-btn {
  width: 100%; background: #f5f5f5; border: none; border-radius: 7px; padding: 7px 0;
  font-size: 12px; font-weight: 600; color: #555; cursor: pointer;
  display: flex; align-items: center; justify-content: center; gap: 5px; transition: all 0.2s;
}
.compare-btn:hover { background: #e30019; color: #fff; }
.compare-btn.added { background: #fff0f1; color: #e30019; }

/* ── FILTER GRID MODE ── */
.filter-results { padding: 20px 0 40px; }
.grid-wrap { max-width: 1320px; margin: 0 auto; padding: 0 20px; }
.grid-header { margin-bottom: 16px; }
.grid-title { font-size: 20px; font-weight: 700; color: #1d1d1f; margin: 0; }
.grid-count { font-size: 15px; font-weight: 400; color: #888; margin-left: 6px; }

.pgrid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; }

.pcard-grid {
  background: #fff; border-radius: 10px; border: 1px solid #f0f0f0; overflow: hidden;
  display: flex; flex-direction: column; transition: all 0.22s;
}
.pcard-grid:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
.pcard-grid-link {
  text-decoration: none; color: inherit; display: flex; flex-direction: column;
  flex: 1; padding: 14px; position: relative;
}
.pcard-action { padding: 8px 14px 14px; border-top: 1px solid #f5f5f5; }

/* Pagination */
.pagination-wrap { display: flex; justify-content: space-between; align-items: center; margin-top: 32px; flex-wrap: wrap; gap: 12px; }
.pag-info { font-size: 13px; color: #888; }

/* Empty */
.empty-state { text-align: center; padding: 80px 20px; background: #fff; border-radius: 12px; }
.empty-icon { font-size: 48px; margin-bottom: 14px; }
.empty-state h3 { font-size: 18px; font-weight: 700; color: #333; margin-bottom: 6px; }
.empty-state p { color: #888; font-size: 13px; margin-bottom: 20px; }
.empty-reset { background: #e30019; color: #fff; border: none; padding: 11px 26px; border-radius: 22px; font-size: 14px; font-weight: 600; cursor: pointer; }

/* Skeleton */
.skeleton-section { background: #fff; border-radius: 12px; padding: 20px 24px; }
.sk-title { width: 160px; height: 22px; background: #e8e8e8; border-radius: 6px; margin-bottom: 20px; animation: pulse 1.4s infinite; }
.sk-cards { display: grid; grid-template-columns: repeat(5, 1fr); gap: 14px; }
.sk-card { height: 200px; background: #e8e8e8; border-radius: 10px; animation: pulse 1.4s infinite; }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }

/* Responsive */
@media (max-width: 1200px) { .cat-products { grid-template-columns: repeat(4,1fr); } .pgrid { grid-template-columns: repeat(3,1fr); } }
@media (max-width: 992px) {
  .fbar { padding: 6px 14px; gap: 8px; }
  .fsearch { min-width: 130px; }
  .fclear { margin-left: 0; }
}
@media (max-width: 900px) { .cat-products { grid-template-columns: repeat(3,1fr); } .pgrid { grid-template-columns: repeat(2,1fr); } .sk-cards { grid-template-columns: repeat(3,1fr); } }
@media (max-width: 640px) { .cat-products { grid-template-columns: repeat(2,1fr); } .pgrid { grid-template-columns: repeat(2,1fr); gap: 10px; } .sk-cards { grid-template-columns: repeat(2,1fr); } }
</style>
