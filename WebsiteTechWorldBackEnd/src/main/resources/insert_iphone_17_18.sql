-- ============================================================
-- Thêm dữ liệu iPhone 17 và iPhone 18 Series
-- Schema: TECHWORLD (Oracle DB)
-- ============================================================

-- 1. CPU mới cho iPhone 17 & 18
INSERT INTO cpu (id_cpu, chip_xu_ly, hang_san_xuat, so_nhan, xung_nhip, cong_nghe_san_xuat, bo_nho_dem, tieu_thu_dien_nang, nam_ra_mat)
VALUES (16, N'Apple A19', N'Apple', N'6 nhân', N'3.80 GHz', N'3nm', N'10MB', N'14W', DATE '2025-09-01');

INSERT INTO cpu (id_cpu, chip_xu_ly, hang_san_xuat, so_nhan, xung_nhip, cong_nghe_san_xuat, bo_nho_dem, tieu_thu_dien_nang, nam_ra_mat)
VALUES (17, N'Apple A19 Pro', N'Apple', N'6 nhân', N'4.00 GHz', N'2nm', N'12MB', N'15W', DATE '2025-09-01');

INSERT INTO cpu (id_cpu, chip_xu_ly, hang_san_xuat, so_nhan, xung_nhip, cong_nghe_san_xuat, bo_nho_dem, tieu_thu_dien_nang, nam_ra_mat)
VALUES (18, N'Apple A20', N'Apple', N'6 nhân', N'4.20 GHz', N'2nm', N'12MB', N'14W', DATE '2026-09-01');

INSERT INTO cpu (id_cpu, chip_xu_ly, hang_san_xuat, so_nhan, xung_nhip, cong_nghe_san_xuat, bo_nho_dem, tieu_thu_dien_nang, nam_ra_mat)
VALUES (19, N'Apple A20 Pro', N'Apple', N'6 nhân', N'4.40 GHz', N'2nm', N'16MB', N'16W', DATE '2026-09-01');

-- 2. Hệ điều hành mới
INSERT INTO he_dieu_hanh (id_he_dieu_hanh, phien_ban, nha_phat_trien, giao_dien_nguoi_dung)
VALUES (16, N'iOS 20', N'Apple', N'iOS UI');

-- 3. Model Sản Phẩm iPhone 17 & 18 Series
-- iPhone 17 Series
INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (7, N'iPhone 17 Thường', 16, 1, 2, 2, 6, 1, 1, 2, DATE '2025-09-15', 'ACTIVE');

INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (8, N'iPhone 17 Pro', 17, 2, 2, 4, 6, 1, 3, 4, DATE '2025-09-15', 'ACTIVE');

INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (9, N'iPhone 17 Pro Max', 17, 5, 2, 4, 6, 1, 4, 4, DATE '2025-09-15', 'ACTIVE');

-- iPhone 18 Series
INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (10, N'iPhone 18 Thường', 18, 1, 2, 2, 16, 1, 1, 2, DATE '2026-09-18', 'ACTIVE');

INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (11, N'iPhone 18 Pro', 19, 2, 2, 4, 16, 1, 3, 4, DATE '2026-09-18', 'ACTIVE');

INSERT INTO model_san_pham (id_model_san_pham, ten_model, id_cpu, id_man_hinh, id_camera_truoc, id_pin, id_he_dieu_hanh, id_xuat_xu, id_loai, id_ram, nam_ra_mat, trang_thai)
VALUES (12, N'iPhone 18 Pro Max', 19, 5, 2, 4, 16, 1, 4, 5, DATE '2026-09-18', 'ACTIVE');

-- 4. Liên kết Model - Camera Sau (model_camera_sau)
-- iPhone 17 Thường
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (7, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (7, 5, 0);

-- iPhone 17 Pro
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (8, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (8, 5, 0);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (8, 6, 0);

-- iPhone 17 Pro Max
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (9, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (9, 5, 0);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (9, 6, 0);

-- iPhone 18 Thường
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (10, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (10, 5, 0);

-- iPhone 18 Pro
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (11, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (11, 5, 0);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (11, 6, 0);

-- iPhone 18 Pro Max
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (12, 4, 1);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (12, 5, 0);
INSERT INTO model_camera_sau (id_model_san_pham, id_camera_sau, is_chinh) VALUES (12, 6, 0);

-- 5. Sản Phẩm (san_pham)
INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (7, N'iPhone 17 Thường', N'Apple', 'ACTIVE', 7);

INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (8, N'iPhone 17 Pro', N'Apple', 'ACTIVE', 8);

INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (9, N'iPhone 17 Pro Max', N'Apple', 'ACTIVE', 9);

INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (10, N'iPhone 18 Thường', N'Apple', 'ACTIVE', 10);

INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (11, N'iPhone 18 Pro', N'Apple', 'ACTIVE', 11);

INSERT INTO san_pham (id_san_pham, ten_san_pham, thuong_hieu, trang_thai, id_model_san_pham)
VALUES (12, N'iPhone 18 Pro Max', N'Apple', 'ACTIVE', 12);

-- 6. Nhà cung cấp sản phẩm (nha_cung_cap_sp)
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (7, 1, 7);
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (8, 1, 8);
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (9, 1, 9);
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (10, 1, 10);
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (11, 1, 11);
INSERT INTO nha_cung_cap_sp (id_nha_cung_cap_sp, id_nha_cung_cap, id_san_pham) VALUES (12, 1, 12);

-- 7. Sản Phẩm Chi Tiết (Biến thể màu sắc & dung lượng)
-- iPhone 17 Thường (SP 7)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (29, 7, 1, 1, 20, 22990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (30, 7, 2, 1, 20, 22990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (31, 7, 4, 2, 15, 25990000);

-- iPhone 17 Pro (SP 8)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (32, 8, 6, 2, 15, 28990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (33, 8, 7, 2, 15, 28990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (34, 8, 6, 3, 10, 32990000);

-- iPhone 17 Pro Max (SP 9)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (35, 9, 6, 2, 20, 34990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (36, 9, 3, 3, 15, 38990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (37, 9, 7, 4, 10, 44990000);

-- iPhone 18 Thường (SP 10)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (38, 10, 1, 2, 25, 24990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (39, 10, 2, 2, 25, 24990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (40, 10, 4, 3, 15, 28990000);

-- iPhone 18 Pro (SP 11)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (41, 11, 6, 2, 20, 31990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (42, 11, 7, 3, 15, 36990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (43, 11, 3, 4, 10, 42990000);

-- iPhone 18 Pro Max (SP 12)
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (44, 12, 6, 2, 20, 37990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (45, 12, 7, 3, 15, 42990000);
INSERT INTO san_pham_chi_tiet (id_san_pham_chi_tiet, id_san_pham, id_mau, id_rom, so_luong, gia_ban)
VALUES (46, 12, 3, 4, 15, 48990000);

-- 8. Hình Ảnh Sản Phẩm (hinh_anh)
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (29, 29, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562841/iemqzr3nxhwi0vdvywcd.webp', 'iemqzr3nxhwi0vdvywcd');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (30, 30, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562744/xq9bxvzytcm8dwbkqnpk.webp', 'xq9bxvzytcm8dwbkqnpk');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (31, 31, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562704/imsnuvtjwjpfkqhszkxn.webp', 'imsnuvtjwjpfkqhszkxn');

INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (32, 32, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562653/yesdc6rszdhxgbhxhbnh.webp', 'yesdc6rszdhxgbhxhbnh');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (33, 33, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562629/ddoxprv7d6cvfltwqgxw.webp', 'ddoxprv7d6cvfltwqgxw');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (34, 34, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753802104/ievxl7iehsy3d5cbhkdw.webp', 'ievxl7iehsy3d5cbhkdw');

INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (35, 35, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753802102/c0166slcdkfkxszvwujn.webp', 'c0166slcdkfkxszvwujn');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (36, 36, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753800593/bqvwkuqlwuc2slzrkzug.webp', 'bqvwkuqlwuc2slzrkzug');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (37, 37, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562841/iemqzr3nxhwi0vdvywcd.webp', 'iemqzr3nxhwi0vdvywcd');

INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (38, 38, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562744/xq9bxvzytcm8dwbkqnpk.webp', 'xq9bxvzytcm8dwbkqnpk');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (39, 39, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562704/imsnuvtjwjpfkqhszkxn.webp', 'imsnuvtjwjpfkqhszkxn');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (40, 40, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562653/yesdc6rszdhxgbhxhbnh.webp', 'yesdc6rszdhxgbhxhbnh');

INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (41, 41, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562629/ddoxprv7d6cvfltwqgxw.webp', 'ddoxprv7d6cvfltwqgxw');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (42, 42, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753802104/ievxl7iehsy3d5cbhkdw.webp', 'ievxl7iehsy3d5cbhkdw');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (43, 43, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753802102/c0166slcdkfkxszvwujn.webp', 'c0166slcdkfkxszvwujn');

INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (44, 44, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1753800593/bqvwkuqlwuc2slzrkzug.webp', 'bqvwkuqlwuc2slzrkzug');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (45, 45, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562841/iemqzr3nxhwi0vdvywcd.webp', 'iemqzr3nxhwi0vdvywcd');
INSERT INTO hinh_anh (id_hinh_anh, id_san_pham_chi_tiet, url, image_public_id)
VALUES (46, 46, 'https://res.cloudinary.com/dzs764s5c/image/upload/v1751562744/xq9bxvzytcm8dwbkqnpk.webp', 'xq9bxvzytcm8dwbkqnpk');

-- 9. IMEI có sẵn (AVAILABLE) cho các biến thể mới
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (205, 29, '352742201001205', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (206, 29, '352742201001206', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (207, 30, '352742201001207', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (208, 30, '352742201001208', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (209, 31, '352742201001209', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (210, 31, '352742201001210', 'AVAILABLE');

INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (211, 32, '352742201001211', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (212, 32, '352742201001212', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (213, 33, '352742201001213', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (214, 33, '352742201001214', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (215, 34, '352742201001215', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (216, 34, '352742201001216', 'AVAILABLE');

INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (217, 35, '352742201001217', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (218, 35, '352742201001218', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (219, 36, '352742201001219', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (220, 36, '352742201001220', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (221, 37, '352742201001221', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (222, 37, '352742201001222', 'AVAILABLE');

INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (223, 38, '352742201001223', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (224, 38, '352742201001224', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (225, 39, '352742201001225', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (226, 39, '352742201001226', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (227, 40, '352742201001227', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (228, 40, '352742201001228', 'AVAILABLE');

INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (229, 41, '352742201001229', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (230, 41, '352742201001230', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (231, 42, '352742201001231', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (232, 42, '352742201001232', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (233, 43, '352742201001233', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (234, 43, '352742201001234', 'AVAILABLE');

INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (235, 44, '352742201001235', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (236, 44, '352742201001236', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (237, 45, '352742201001237', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (238, 45, '352742201001238', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (239, 46, '352742201001239', 'AVAILABLE');
INSERT INTO imei (id_imei, id_san_pham_chi_tiet, so_imei, trang_thai_imei) VALUES (240, 46, '352742201001240', 'AVAILABLE');

COMMIT;
