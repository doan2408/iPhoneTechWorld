import axios from "axios";

const API_BASE = "http://localhost:8080/admin/banner";

export interface Banner {
  id: number;
  imageUrl: string;
  title: string;
  subtitle: string;
  badge: string;
  linkUrl: string;
  displayOrder: number;
  active: boolean;
  bannerType: "MAIN" | "SUB";
}

export interface BannerRequest {
  imageUrl: string;
  title: string;
  subtitle?: string;
  badge?: string;
  linkUrl?: string;
  displayOrder?: number;
  active?: boolean;
  bannerType?: "MAIN" | "SUB";
}

// === Lấy tất cả banners (admin - bao gồm cả ẩn) ===
export const getAllBanners = async (): Promise<Banner[]> => {
  const res = await axios.get<Banner[]>(API_BASE, { withCredentials: true });
  return res.data;
};

// === Lấy banners active theo loại (cho client frontend) - PUBLIC, không cần auth ===
export const getActiveBannersByType = async (type: "MAIN" | "SUB" = "MAIN"): Promise<Banner[]> => {
  const endpoint = type === "MAIN" ? "/public/banner/main" : "/public/banner/sub";
  const res = await axios.get<Banner[]>(`http://localhost:8080${endpoint}`);
  return res.data;
};

// === Lấy banners theo loại (admin) ===
export const getBannersByType = async (type: "MAIN" | "SUB" = "MAIN"): Promise<Banner[]> => {
  const res = await axios.get<Banner[]>(`${API_BASE}/by-type`, {
    params: { type },
    withCredentials: true,
  });
  return res.data;
};

// === Lấy chi tiết ===
export const getBannerById = async (id: number): Promise<Banner> => {
  const res = await axios.get<Banner>(`${API_BASE}/${id}`, { withCredentials: true });
  return res.data;
};

// === Tạo mới ===
export const createBanner = async (data: BannerRequest): Promise<Banner> => {
  const res = await axios.post<Banner>(API_BASE, data, { withCredentials: true });
  return res.data;
};

// === Cập nhật ===
export const updateBanner = async (id: number, data: BannerRequest): Promise<Banner> => {
  const res = await axios.put<Banner>(`${API_BASE}/${id}`, data, { withCredentials: true });
  return res.data;
};

// === Bật/tắt hiển thị ===
export const toggleBannerActive = async (id: number): Promise<Banner> => {
  const res = await axios.patch<Banner>(`${API_BASE}/${id}/toggle`, {}, { withCredentials: true });
  return res.data;
};

// === Cập nhật thứ tự hàng loạt ===
export const reorderBanners = async (orderedIds: number[]): Promise<void> => {
  await axios.patch(`${API_BASE}/reorder`, orderedIds, { withCredentials: true });
};

// === Xóa ===
export const deleteBanner = async (id: number): Promise<Banner> => {
  const res = await axios.delete<Banner>(`${API_BASE}/${id}`, { withCredentials: true });
  return res.data;
};
