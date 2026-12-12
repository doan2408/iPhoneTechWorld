-- ========================================================================================
-- DỰ ÁN WEBSITE BÁN ĐIỆN THOẠI TECHWORLD
-- KỊCH BẢN THỰC HÀNH QUẢN TRỊ CSDL ORACLE (ORACLE DBA LAB GUIDE)
-- CHUẨN XÁC THEO CSDL THỰC TẾ: SCHEMA TECHWORLD, TABLESPACE TECHWORLD_DATA
-- Container: oracle | PDB: freepdb1 | Database: Oracle 23ai Free
-- ========================================================================================

-- ########################################################################################
-- MỤC 2: CHỨNG MINH USER & TABLESPACE MỚI HOÀN TOÀN (2.5 ĐIỂM)
-- Đảm bảo: Khởi tạo Tablespace mới, User mới, trỏ Default Tablespace và kiểm tra 100% dữ liệu
-- ########################################################################################

-- ========================================================================================
-- PHẦN 2.1: THAO TÁC THỰC TẾ: ĐỨNG Ở ĐÂU, CHUYỂN VÙNG VÀ TẠO TABLESPACE
-- ========================================================================================

-- CÁCH 1: VÀO TOÀN QUYỀN (SYSDBA) - Quản trị, tạo Tablespace, User, Backup:
-- Chạy từ PowerShell: docker exec -it oracle sqlplus / as sysdba

-- CÁCH 2: VÀO THẲNG QUẢN TRỊ PDB FREEPDB1 BẰNG SYSTEM (Không qua sảnh mẹ):
-- Chạy từ PowerShell: docker exec -it oracle sqlplus SYSTEM/123456@freepdb1

-- CÁCH 3: VÀO THẲNG USER DỰ ÁN TECHWORLD (1 LỆNH DUY NHẤT) - Thao tác bảng, test query:
-- Chạy từ PowerShell: docker exec -it oracle sqlplus techworld/123456@freepdb1

-- 0. Kiểm tra phiên làm việc hiện tại đang đứng ở Container nào (CDB$ROOT hay FREEPDB1) và là User nào:
SHOW USER;      -- Hiển thị tài khoản đang đăng nhập (SYS, SYSTEM, TECHWORLD...)
SHOW CON_NAME;  -- Hiển thị Container đang đứng (CDB$ROOT hay FREEPDB1)
-- Hoặc: SELECT SYS_CONTEXT('USERENV', 'CON_NAME') FROM dual;

-- Chuyển phiên làm việc vào Pluggable Database FREEPDB1 (BẮT BUỘC TRƯỚC KHI TẠO TABLESPACE & USER):
ALTER SESSION SET CONTAINER = FREEPDB1;

-- SAU KHI ĐÃ Ở FREEPDB1, CHỌN USER TECHWORLD ĐỂ THAO TÁC BẢNG:
-- Cách A: Đổi tài khoản sang TECHWORLD: CONN TECHWORLD/123456@freepdb1
-- Cách B: Giữ quyền SYS nhưng mượn góc nhìn TECHWORLD: ALTER SESSION SET CURRENT_SCHEMA = TECHWORLD;

-- CÁC LỆNH XỬ LÝ KHI VÀO NHẦM (LOG OUT / ĐỔI TÀI KHOẢN):
-- 1. Thoát hẳn khỏi SQL*Plus về lại Windows PowerShell: exit; (hoặc quit;)
-- 2. Đổi tài khoản ngay trong SQL*Plus mà không cần thoát ra:
--    CONN / AS SYSDBA                     -- Về lại SYSDBA ở CDB$ROOT
--    CONN SYSTEM/123456@freepdb1    -- Vào thẳng SYSTEM ở FREEPDB1
--    CONN TECHWORLD/123456@freepdb1 -- Chuyển sang đóng vai user TECHWORLD
-- 3. Quay lại tầng mẹ CDB$ROOT từ PDB: ALTER SESSION SET CONTAINER = CDB$ROOT;
-- 4. Xử lý khi bị reset pass SYSTEM sau khi máy reboot:
--    ALTER USER SYSTEM IDENTIFIED BY "123456" CONTAINER = ALL;
--    Đổi pass cho TECHWORLD (Đứng trong FREEPDB1, không có CONTAINER = ALL):
--    ALTER SESSION SET CONTAINER = FREEPDB1;
--    ALTER USER TECHWORLD IDENTIFIED BY "123456";

-- 1. Tạo Tablespace dữ liệu chính TECHWORLD_DATA (với datafile, size ban đầu và autoextend)
CREATE TABLESPACE TECHWORLD_DATA 
DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
SIZE 100M 
AUTOEXTEND ON NEXT 10M MAXSIZE UNLIMITED;

-- 2. Tạo Temporary Tablespace TECHWORLD_TEMP cho các thao tác SORT, ORDER BY, INDEX
CREATE TEMPORARY TABLESPACE TECHWORLD_TEMP 
TEMPFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_temp01.dbf' 
SIZE 50M 
AUTOEXTEND ON NEXT 5M MAXSIZE UNLIMITED;

-- 3. Tạo User TECHWORLD và TRỎ TRỰC TIẾP vào Tablespace vừa tạo kèm UNLIMITED QUOTA
CREATE USER TECHWORLD IDENTIFIED BY "123456"
DEFAULT TABLESPACE TECHWORLD_DATA
TEMPORARY TABLESPACE TECHWORLD_TEMP
QUOTA UNLIMITED ON TECHWORLD_DATA;

-- 4. Cấp các quyền kết nối và khởi tạo tài nguyên cơ bản cho User TECHWORLD
GRANT CONNECT, RESOURCE, CREATE VIEW, CREATE SEQUENCE, CREATE SYNONYM TO TECHWORLD;

-- 5. (Dự phòng) Lệnh đổi / trỏ lại Tablespace nếu User đã tồn tại trước đó:
-- ALTER USER TECHWORLD DEFAULT TABLESPACE TECHWORLD_DATA TEMPORARY TABLESPACE TECHWORLD_TEMP;
-- ALTER USER TECHWORLD QUOTA UNLIMITED ON TECHWORLD_DATA;

-- ========================================================================================
-- PHẦN 2.2: CÁC CÂU LỆNH SELECT TRUY VẤN CHỨNG MINH KẾT QUẢ CHO GIẢNG VIÊN
-- ========================================================================================

-- 1. Kiểm tra User TECHWORLD, Default Tablespace và Temporary Tablespace
SELECT username, default_tablespace, temporary_tablespace, account_status 
FROM dba_users 
WHERE username = 'TECHWORLD';

-- 2. Chứng minh 100% bảng của TECHWORLD nằm trọn vẹn trong TECHWORLD_DATA (49 bảng)
SELECT tablespace_name, COUNT(*) AS so_luong_bang
FROM dba_tables 
WHERE owner = 'TECHWORLD' 
GROUP BY tablespace_name;

-- 3. Chứng minh 100% Index của TECHWORLD nằm trong TECHWORLD_DATA (52 index)
SELECT tablespace_name, COUNT(*) AS so_luong_index
FROM dba_indexes 
WHERE owner = 'TECHWORLD' 
GROUP BY tablespace_name;

-- 4. Báo cáo tổng hợp Segment (Table, Index, LOB...) của TECHWORLD
SELECT tablespace_name, segment_type, COUNT(*) AS so_luong_segment, 
       ROUND(SUM(bytes)/1024/1024, 2) AS dung_luong_mb
FROM dba_segments 
WHERE owner = 'TECHWORLD' 
GROUP BY tablespace_name, segment_type
ORDER BY dung_luong_mb DESC;

-- 5. Kiểm tra Quota lưu trữ của user TECHWORLD
SELECT tablespace_name, bytes/1024/1024 AS da_dung_mb, 
       CASE WHEN max_bytes = -1 THEN 'UNLIMITED' ELSE TO_CHAR(max_bytes/1024/1024) END AS han_muc_quota
FROM dba_ts_quotas 
WHERE username = 'TECHWORLD';


-- ########################################################################################
-- MỤC 4.1: QUẢN TRỊ INSTANCE (STARTUP / SHUTDOWN / READ-ONLY / RESTRICTED) (1.25 ĐIỂM)
-- ########################################################################################

-- A. Chế độ READ ONLY (Chỉ đọc) - Thử nghiệm thao tác ghi DML trên bảng thực tế SAN_PHAM
-- 1. Đóng PDB và mở ở chế độ READ ONLY:
ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;
ALTER PLUGGABLE DATABASE freepdb1 OPEN READ ONLY;

-- 2. Kiểm tra trạng thái Open Mode của PDB:
SELECT name, open_mode, restricted FROM v$pdbs WHERE name = 'FREEPDB1';

-- 3. Thử thực hiện lệnh UPDATE trên bảng SAN_PHAM thực tế của dự án:
-- KẾT QUẢ MONG ĐỢI: ORA-16000: database or pluggable database open for read-only access
UPDATE TECHWORLD.SAN_PHAM 
SET TEN_SAN_PHAM = 'iPhone 16 Pro Max Test' 
WHERE ID_SAN_PHAM = 1;

-- 4. Mở lại PDB ở chế độ READ WRITE (Ghi bình thường) cho ứng dụng:
ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;
ALTER PLUGGABLE DATABASE freepdb1 OPEN READ WRITE;

-- B. Chế độ RESTRICTED SESSION (Bảo trì hệ thống)
-- 1. Bật chế độ hạn chế truy cập cho PDB:
ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;
ALTER PLUGGABLE DATABASE freepdb1 OPEN RESTRICTED;

-- 2. Kiểm tra cột RESTRICTED = YES
SELECT name, open_mode, restricted FROM v$pdbs WHERE name = 'FREEPDB1';
-- Lúc này, user thông thường (TECHWORLD) khi kết nối sẽ bị từ chối với mã lỗi:
-- ORA-01035: ORACLE only available to users with RESTRICTED SESSION privilege

-- 3. Trả về trạng thái hoạt động bình thường:
ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;
ALTER PLUGGABLE DATABASE freepdb1 OPEN;

-- C. Các giai đoạn khởi động CDB (STARTUP NOMOUNT -> MOUNT -> OPEN)
-- (Thực hiện từ SQL*Plus của user SYSDBA trên CDB$ROOT)
-- SHUTDOWN IMMEDIATE;
-- STARTUP NOMOUNT; -- Đọc SPFILE, cấp phát SGA, chạy Background Processes
-- ALTER DATABASE MOUNT; -- Đọc Controlfile, kiểm tra cấu trúc Datafile/Redo Log
-- ALTER DATABASE OPEN;  -- Mở Datafiles, người dùng bắt đầu truy cập được
-- ALTER PLUGGABLE DATABASE ALL OPEN;


-- ########################################################################################
-- MỤC 4.2: QUẢN TRỊ TABLESPACE & DATAFILE (1.25 ĐIỂM)
-- Đầy đủ 7 yêu cầu barem: Thêm, Sửa, Xoá TS, Di chuyển, Bật/Tắt Autoextend, Truy vấn, Khôi phục
-- ########################################################################################

-- 1. THÊM TABLESPACE MỚI:
CREATE TABLESPACE TECHWORLD_ARCHIVE 
DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive01.dbf' 
SIZE 20M AUTOEXTEND ON NEXT 5M MAXSIZE 100M;

-- 2. SỬA TABLESPACE (Đổi tên, Đổi trạng thái, Thay đổi kích thước):
-- 2.1. Đổi tên Tablespace (rồi đổi lại ban đầu):
ALTER TABLESPACE TECHWORLD_ARCHIVE RENAME TO TECHWORLD_OLD;
ALTER TABLESPACE TECHWORLD_OLD RENAME TO TECHWORLD_ARCHIVE;

-- 2.2. Đổi sang chế độ Chỉ đọc (Read Only):
ALTER TABLESPACE TECHWORLD_ARCHIVE READ ONLY;

-- 2.3. Đổi lại chế độ Đọc - Ghi bình thường:
ALTER TABLESPACE TECHWORLD_ARCHIVE READ WRITE;

-- 2.4. Sửa kích thước (Resize) Datafile lên 30MB:
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive01.dbf' RESIZE 30M;

-- 3. XOÁ RIÊNG DATAFILE VÀ XOÁ TABLESPACE:
-- 3.1. Thêm Datafile phụ techworld_archive02.dbf (10M) vào Tablespace TECHWORLD_ARCHIVE:
ALTER TABLESPACE TECHWORLD_ARCHIVE 
ADD DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive02.dbf' 
SIZE 10M AUTOEXTEND OFF;

-- 3.2. LỆNH XOÁ RIÊNG DATAFILE techworld_archive02.dbf:
ALTER TABLESPACE TECHWORLD_ARCHIVE 
DROP DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive02.dbf';

-- 3.3. Xoá hoàn toàn Tablespace phụ và toàn bộ tệp đĩa vật lý:
DROP TABLESPACE TECHWORLD_ARCHIVE INCLUDING CONTENTS AND DATAFILES;

-- 4. DI CHUYỂN VỊ TRÍ DATAFILE TRỰC TUYẾN (Online Move Datafile - Không làm gián đoạn web):
ALTER DATABASE MOVE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
TO '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01_relocated.dbf';

-- (Di chuyển ngược lại vị trí ban đầu):
ALTER DATABASE MOVE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01_relocated.dbf' 
TO '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf';

-- 5. BẬT / TẮT TỰ ĐỘNG MỞ RỘNG (AUTOEXTEND) CỦA 1 DATAFILE:
-- 5.1. BẬT tự động mở rộng (Mỗi lần nới 10MB, tối đa 2GB):
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
AUTOEXTEND ON NEXT 10M MAXSIZE 2G;

-- 5.2. TẮT tự động mở rộng:
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
AUTOEXTEND OFF;

-- 6. TRUY VẤN CÁC THÔNG TIN LIÊN QUAN ĐẾN TABLESPACE VÀ DATAFILE:
-- 6.1. Xem thông tin Tablespace (Trạng thái, Logging, Quản lý Extent):
SELECT tablespace_name, status, contents, logging, extent_management 
FROM dba_tablespaces 
WHERE tablespace_name LIKE '%TECHWORLD%';

-- 6.2. Xem thông tin Datafile (ID, Đường dẫn, Dung lượng MB, Autoextend):
SELECT file_id, file_name, bytes/1024/1024 AS dung_luong_mb, 
       autoextensible, maxbytes/1024/1024 AS max_mb 
FROM dba_data_files 
WHERE tablespace_name = 'TECHWORLD_DATA';

-- 6.3. Báo cáo dung lượng: Tổng MB, Đã dùng MB, Còn trống MB, % Sử dụng:
SELECT df.tablespace_name,
       ROUND(df.total_bytes / 1024 / 1024, 2) AS tong_mb,
       ROUND(NVL(fs.free_bytes, 0) / 1024 / 1024, 2) AS trong_mb,
       ROUND((df.total_bytes - NVL(fs.free_bytes, 0)) / 1024 / 1024, 2) AS da_dung_mb,
       ROUND((df.total_bytes - NVL(fs.free_bytes, 0)) / df.total_bytes * 100, 2) AS phan_tram_dung
FROM (SELECT tablespace_name, SUM(bytes) AS total_bytes FROM dba_data_files GROUP BY tablespace_name) df
LEFT JOIN (SELECT tablespace_name, SUM(bytes) AS free_bytes FROM dba_free_space GROUP BY tablespace_name) fs
ON df.tablespace_name = fs.tablespace_name
WHERE df.tablespace_name = 'TECHWORLD_DATA';

-- 7. KHÔI PHỤC DATAFILE BỊ MẤT (RMAN BACKUP & RECOVERY):
-- Bước 7.1 (Sao lưu): docker exec -it oracle rman target / -> BACKUP TABLESPACE freepdb1:TECHWORLD_DATA;
-- Bước 7.2 (Giả lập hỏng): ALTER PLUGGABLE DATABASE freepdb1 DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' OFFLINE;
-- Bước 7.3 (Khôi phục): RESTORE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf'; RECOVER DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf';
-- Bước 7.4 (Mở lại): ALTER PLUGGABLE DATABASE freepdb1 DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' ONLINE;


-- ########################################################################################
-- MỤC 4.3: QUẢN TRỊ NGƯỜI DÙNG, PHÂN QUYỀN, CHỨC DANH (1.25 ĐIỂM)
-- Đầy đủ: Tạo User, Khóa/Mở tài khoản, Đổi pass, Profile, Tạo Role chức danh, Phân quyền, Demo ủy quyền
-- ########################################################################################

-- 1. QUẢN TRỊ PROFILE BẢO MẬT:
CREATE PROFILE PROFILE_TECHWORLD_STAFF LIMIT
    FAILED_LOGIN_ATTEMPTS 3         -- Khóa tài khoản nếu nhập sai mật khẩu 3 lần
    PASSWORD_LOCK_TIME 1            -- Khóa trong 1 ngày (24 giờ)
    PASSWORD_LIFE_TIME 60           -- Đổi mật khẩu sau 60 ngày
    SESSIONS_PER_USER 5             -- Tối đa 5 phiên làm việc đồng thời
    IDLE_TIME 15;                   -- Tự động ngắt kết nối sau 15 phút không hoạt động

-- 2. QUẢN TRỊ NGƯỜI DÙNG (USER MANAGEMENT):
-- 2.1. Tạo User nhân viên bán hàng kèm Profile:
CREATE USER NV_BAN_HANG_01 IDENTIFIED BY "123456" PROFILE PROFILE_TECHWORLD_STAFF;

-- 2.2. Khóa tài khoản (Account Lock):
ALTER USER NV_BAN_HANG_01 ACCOUNT LOCK;

-- 2.3. Mở khóa tài khoản (Account Unlock):
ALTER USER NV_BAN_HANG_01 ACCOUNT UNLOCK;

-- 2.4. Đổi mật khẩu cho user:
ALTER USER NV_BAN_HANG_01 IDENTIFIED BY "NewPass123";

-- 3. QUẢN TRỊ CHỨC DANH (ROLE) & PHÂN QUYỀN TRÊN BẢNG THỰC TẾ:
CREATE ROLE ROLE_NHAN_VIEN_BAN_HANG;
CREATE ROLE ROLE_QUAN_LY_KHO;

-- Gán quyền cho Chức danh Bán hàng:
GRANT CREATE SESSION TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT ON TECHWORLD.SAN_PHAM TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT ON TECHWORLD.SAN_PHAM_CHI_TIET TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT, INSERT, UPDATE ON TECHWORLD.HOA_DON TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT, INSERT, UPDATE ON TECHWORLD.CHI_TIET_HOA_DON TO ROLE_NHAN_VIEN_BAN_HANG;

-- Gán quyền cho Chức danh Quản lý kho:
GRANT CREATE SESSION TO ROLE_QUAN_LY_KHO;
GRANT SELECT, INSERT, UPDATE, DELETE ON TECHWORLD.SAN_PHAM TO ROLE_QUAN_LY_KHO;
GRANT SELECT, INSERT, UPDATE, DELETE ON TECHWORLD.SAN_PHAM_CHI_TIET TO ROLE_QUAN_LY_KHO;
GRANT SELECT ON TECHWORLD.HOA_DON TO ROLE_QUAN_LY_KHO;

-- GÁN CHỨC DANH (ROLE) CHO USER CỤ THỂ:
GRANT ROLE_NHAN_VIEN_BAN_HANG TO NV_BAN_HANG_01;

-- 4. KỊCH BẢN DEMO ỦY QUYỀN (WITH ADMIN OPTION vs WITH GRANT OPTION)
-- * WITH ADMIN OPTION (Quyền hệ thống): Khi A bị REVOKE, B KHÔNG BỊ MẤT QUYỀN (Non-cascading).
-- * WITH GRANT OPTION (Quyền đối tượng): Khi A bị REVOKE, B BỊ MẤT QUYỀN THEO (Cascading).

CREATE USER NV_TRUONG_CA IDENTIFIED BY "123456" PROFILE PROFILE_TECHWORLD_STAFF;
GRANT CREATE SESSION TO NV_TRUONG_CA;

CREATE USER NV_THU_NGAN IDENTIFIED BY "123456" PROFILE PROFILE_TECHWORLD_STAFF;
GRANT CREATE SESSION TO NV_THU_NGAN;

-- A) Demo System Privilege với WITH ADMIN OPTION:
GRANT CREATE TABLE TO NV_TRUONG_CA WITH ADMIN OPTION;
-- Trưởng ca cấp tiếp quyền cho Thu ngân:
-- (NV_TRUONG_CA): GRANT CREATE TABLE TO NV_THU_NGAN;
-- Khi DBA thu hồi quyền từ Trưởng ca:
REVOKE CREATE TABLE FROM NV_TRUONG_CA;
-- => NV_THU_NGAN vẫn giữ nguyên quyền CREATE TABLE!

-- B) Demo Object Privilege với WITH GRANT OPTION trên bảng SAN_PHAM thực tế:
GRANT SELECT, UPDATE ON TECHWORLD.SAN_PHAM TO NV_TRUONG_CA WITH GRANT OPTION;
-- Trưởng ca cấp quyền truy vấn bảng SAN_PHAM cho Thu ngân:
-- (NV_TRUONG_CA): GRANT SELECT ON TECHWORLD.SAN_PHAM TO NV_THU_NGAN;
-- Khi DBA thu hồi quyền từ Trưởng ca:
REVOKE SELECT, UPDATE ON TECHWORLD.SAN_PHAM FROM NV_TRUONG_CA;
-- => Quyền SELECT trên TECHWORLD.SAN_PHAM của NV_THU_NGAN tự động bị THU HỒI theo (Cascaded)!

-- A) Demo System Privilege với WITH ADMIN OPTION:
GRANT CREATE TABLE TO NV_TRUONG_CA WITH ADMIN OPTION;
-- Trưởng ca cấp tiếp quyền cho Thu ngân:
-- (NV_TRUONG_CA thực hiện): GRANT CREATE TABLE TO NV_THU_NGAN;
-- Khi DBA thu hồi quyền từ Trưởng ca:
REVOKE CREATE TABLE FROM NV_TRUONG_CA;
-- => NV_THU_NGAN vẫn giữ nguyên quyền CREATE TABLE!

-- B) Demo Object Privilege với WITH GRANT OPTION trên bảng SAN_PHAM thực tế:
GRANT SELECT, UPDATE ON TECHWORLD.SAN_PHAM TO NV_TRUONG_CA WITH GRANT OPTION;
-- Trưởng ca cấp quyền truy vấn bảng SAN_PHAM cho Thu ngân:
-- (NV_TRUONG_CA thực hiện): GRANT SELECT ON TECHWORLD.SAN_PHAM TO NV_THU_NGAN;
-- Khi DBA thu hồi quyền từ Trưởng ca:
REVOKE SELECT, UPDATE ON TECHWORLD.SAN_PHAM FROM NV_TRUONG_CA;
-- => Quyền SELECT trên TECHWORLD.SAN_PHAM của NV_THU_NGAN tự động bị THU HỒI theo (Cascaded)!


-- ########################################################################################
-- MỤC 4.4: SAO LƯU & PHỤC HỒI LOGICAL (ORACLE DATA PUMP - EXPDP / IMPDP) (1.25 ĐIỂM)
-- ########################################################################################

-- 1. Tạo DIRECTORY trong Oracle trỏ tới thư mục sao lưu trong container
CREATE OR REPLACE DIRECTORY DP_TECHWORLD AS '/opt/oracle/oradata';
GRANT READ, WRITE ON DIRECTORY DP_TECHWORLD TO TECHWORLD;

-- 2. Kiểm tra DIRECTORY đã tạo
SELECT directory_name, directory_path FROM dba_directories WHERE directory_name = 'DP_TECHWORLD';

-- 3. Lệnh Export (Chạy trên Terminal / PowerShell):
-- docker exec -i oracle expdp SYSTEM/123456@freepdb1 schemas=TECHWORLD directory=DP_TECHWORLD dumpfile=techworld_schema_backup.dmp logfile=expdp_techworld.log reuse_dumpfiles=YES

-- 4. Lệnh Import khôi phục schema (Chạy trên Terminal / PowerShell):
-- docker exec -i oracle impdp SYSTEM/123456@freepdb1 directory=DP_TECHWORLD dumpfile=techworld_schema_backup.dmp logfile=impdp_techworld.log table_exists_action=REPLACE

-- 5. Lệnh Import nhân bản sang Schema dự phòng (TECHWORLD_BAK):
-- docker exec -i oracle impdp SYSTEM/123456@freepdb1 directory=DP_TECHWORLD dumpfile=techworld_schema_backup.dmp remap_schema=TECHWORLD:TECHWORLD_BAK logfile=impdp_clone.log
