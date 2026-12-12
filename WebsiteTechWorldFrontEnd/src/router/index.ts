import { createRouter, createWebHistory } from "vue-router";
import adminRoutes from "./modules/admin/admin";
import staffRoutes from "./modules/staff/staff";
import DefaultLayout from "@/layouts/DefaultLayout.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      component: DefaultLayout,
      children: [
        // ─── Public / Guest routes ───────────────────────────────
        { path: "", component: () => import("@/views/Guest/Home.vue"), meta: { title: "Trang Chủ" } },
        { path: "detail/:id", component: () => import("@/views/Guest/DetailProductGuest.vue"), meta: { title: "Chi tiết sản phẩm" } },
        { path: "shopping-cart", name: "shoppingCart", component: () => import("@/views/Client/ShoppingCart.vue"), meta: { title: "Giỏ hàng" } },
        { path: "login", component: () => import("@/views/Authentical/LoginView.vue"), meta: { title: "Đăng nhập" } },
        { path: "category", component: () => import("@/views/Client/Category.vue"), meta: { title: "Danh mục" } },
        { path: "forgot-password", component: () => import("@/views/Authentical/ForgotView.vue"), meta: { title: "Quên mật khẩu" } },
        { path: "verify-code", component: () => import("@/views/Authentical/VerifyCode.vue"), meta: { title: "Xác thực" } },
        { path: "reset-password", component: () => import("@/views/Authentical/ResetPassword.vue"), meta: { title: "Đặt lại mật khẩu" } },
        { path: "verify-register", name: "verifyRegister", component: () => import("@/views/Authentical/VerifyRegister.vue"), meta: { title: "Xác nhận đăng ký" } },

        // Checkout / Orders (guest)
        { path: "checkout-form", name: "clientDatHang", component: () => import("@/views/Guest/CheckOutForm/CheckoutFormGuest.vue"), meta: { title: "Đặt hàng" } },
        { path: "order-succes", name: "successClient", component: () => import("@/views/Guest/OrderSuccesGuest.vue"), meta: { title: "Đặt hàng thành công" } },
        { path: "order-tracking-search", name: "orderTrackingSearch", component: () => import("@/views/Guest/OrderTrackingSearchGuest.vue"), meta: { title: "Tra cứu đơn hàng" } },
        { path: "order-tracking/:id", name: "orderTrackingGuest", component: () => import("@/views/Guest/OrderTrackingGuest.vue"), meta: { title: "Tra cứu đơn hàng" } },

        // Compare, Viewer
        { path: "compare-page", name: "comparePage", component: () => import("@/views/Client/Compare/CompareProduct.vue"), meta: { title: "So sánh sản phẩm" } },
        { path: "viewer", name: "viewerPage", component: () => import("@/views/Client/Viewer/Viewer.vue"), meta: { title: "Xem live stream" } },

        // ─── Customer routes (requiresAuth) ─────────────────────
        // Redirect /client/home & /client → / to avoid broken links / blank screen
        { path: "client/home", redirect: "/" },
        { path: "client", redirect: "/" },

        // Product detail (client version — with cart + reviews)
        { path: "client/detail/:id", component: () => import("@/views/Client/DetailProduct.vue"), meta: { title: "Chi tiết sản phẩm", requiresAuth: true } },
        { path: "client/shopping-cart", name: "shoppingCardClient", component: () => import("@/views/Client/ShoppingCart.vue"), meta: { title: "Giỏ hàng", requiresAuth: true } },
        { path: "client/category", component: () => import("@/views/Client/Category.vue"), meta: { title: "Danh mục", requiresAuth: true } },

        // Account / Profile
        { path: "client/profile", component: () => import("@/views/Client/TaiKhoanClient/PrivateInfor.vue"), meta: { title: "Thông tin cá nhân", requiresAuth: true } },
        { path: "client/addresses", component: () => import("@/views/Client/TaiKhoanClient/AddressesClient.vue"), meta: { title: "Địa chỉ", requiresAuth: true } },
        { path: "client/lichSuDiem", component: () => import("@/views/Client/TaiKhoanClient/LichSuDiem.vue"), meta: { title: "Lịch sử điểm", requiresAuth: true } },
        { path: "client/doiDiem", component: () => import("@/views/Client/TaiKhoanClient/DoiDiem.vue"), meta: { title: "Quy đổi điểm", requiresAuth: true } },
        { path: "client/khoangHang", component: () => import("@/views/Client/TaiKhoanClient/KhoangHang.vue"), meta: { title: "Mức hạng", requiresAuth: true } },
        { path: "client/phieu-giam-gia", component: () => import("@/views/Client/TaiKhoanClient/PhieuGiamGia.vue"), meta: { title: "Voucher của bạn", requiresAuth: true } },
        { path: "client/favorites-page", name: "favoritesPage", component: () => import("@/views/Client/FavoritesPage/PageFavorites.vue"), meta: { title: "Sản phẩm yêu thích", requiresAuth: true } },
        { path: "client/danh-gia", component: () => import("@/views/Client/DanhGiaClient/DanhGiaClient.vue"), meta: { title: "Đánh giá", requiresAuth: true } },

        // Orders (client)
        { path: "client/my-order", name: "myorder", component: () => import("@/views/Client/HoaDonClient/MyOrder.vue"), meta: { title: "Đơn hàng của tôi", requiresAuth: true } },
        { path: "client/orders", component: () => import("@/views/Client/HoaDonClient/MyOrder.vue"), meta: { title: "Đơn hàng", requiresAuth: true } },
        { path: "client/order-tracking-search", component: () => import("@/views/Client/HoaDonClient/OrderTrackingSearch.vue"), meta: { title: "Tra cứu đơn hàng", requiresAuth: true } },
        { path: "client/order-tracking/:id", name: "orderTracking", component: () => import("@/views/Client/HoaDonClient/OrderTracking.vue"), meta: { title: "Tra cứu đơn hàng", requiresAuth: true } },
        { path: "client/checkout-form", name: "checkoutForm", component: () => import("@/views/Client/HoaDonClient/CheckoutForm.vue"), meta: { title: "Đặt hàng", requiresAuth: true } },
        { path: "client/order-succes", name: "ordersucces", component: () => import("@/views/Client/HoaDonClient/OrderSucces.vue"), meta: { title: "Đặt hàng thành công", requiresAuth: true } },
        { path: "client/viewer", component: () => import("@/views/Client/Viewer/Viewer.vue"), meta: { title: "Xem live stream", requiresAuth: true } },
      ],
    },

    ...adminRoutes,
    ...staffRoutes,
    { path: "/:pathMatch(.*)*", redirect: "/" },
  ],
});

// ─── Navigation Guard ─────────────────────────────────────────
router.beforeEach(async (to, from, next) => {
  const store = (await import("@/Service/LoginService/Store")).default;

  if (to.meta.requiresAuth) {
    await store.dispatch("fetchCurrentUser");
    if (!store.state.user) {
      return next(`/login?redirect=${encodeURIComponent(to.fullPath)}`);
    }
    if (to.meta.requiresAdmin && !store.getters.isAdmin) {
      return next("/");
    }
    if (to.meta.requiresStaff && !store.getters.isStaff) {
      return next("/");
    }
    next();
  } else {
    next();
  }
});

router.afterEach((to) => {
  const defaultTitle = "TechWorld";
  if (typeof window !== "undefined" && document) {
    document.title = (to.meta?.title as string) || defaultTitle;
  }
});

export default router;
