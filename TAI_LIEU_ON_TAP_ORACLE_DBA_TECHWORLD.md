# SỔ TAY TÁC CHIẾN ORACLE DBA: THỰC HÀNH TỪ SỐ 0
## DỰ ÁN TECHWORLD (TẬP TRUNG MỤC 2 & MỤC 4 - DẠNG SƠ ĐỒ TƯ DUY)

> **Thông số kết nối mặc định của dự án:**
> - **Container Docker:** `oracle` | **Database Engine:** Oracle Database 23ai Free
> - **Database Mẹ (CDB):** `FREE` (Tầng quản trị gốc: `CDB$ROOT`)
> - **Database Con (PDB):** `FREEPDB1` (Cơ sở dữ liệu của dự án)
> - **Tài khoản quản trị:** `SYSTEM` / `123456@freepdb1` (hoặc `SYS AS SYSDBA`)
> - **Tài khoản ứng dụng:** `TECHWORLD` / `123456@freepdb1`
> - **Kho lưu trữ riêng:** `TECHWORLD_DATA` (Tệp: `techworld_data01.dbf`)

---

## BẢN ĐỒ TỔNG THỂ 6 CHẶNG TÁC CHIẾN

```mermaid
flowchart TD
    C0["CHẶNG 0: ĐĂNG NHẬP VÀ ĐỊNH VỊ CHỖ ĐỨNG"] --> C1["CHẶNG 1 (MỤC 2): TẠO TABLESPACE & USER MỚI (2.5đ)"]
    C1 --> C2["CHẶNG 2 (MỤC 4.1): QUẢN TRỊ INSTANCE (1.25đ)"]
    C2 --> C3["CHẶNG 3 (MỤC 4.2): QUẢN TRỊ TABLESPACE & DATAFILE (1.25đ)"]
    C3 --> C4["CHẶNG 4 (MỤC 4.3): USER, PROFILE, ROLE & PHÂN QUYỀN (1.25đ)"]
    C4 --> C5["CHẶNG 5 (MỤC 4.4): BACKUP & RESTORE SCHEMA (1.25đ)"]
    C5 --> C6["CHẶNG 6: BỘ 5 CÂU HỎI VÀNG VẤN ĐÁP"]
```

---

## CHẶNG 0: ĐĂNG NHẬP & ĐỊNH VỊ CHỖ ĐỨNG (TỪ SỐ 0)

### 1. Sơ đồ 3 cách đăng nhập vào Oracle:

```mermaid
graph TD
    Start["Từ Windows PowerShell"] --> Choice{"Mục đích làm gì?"}
    
    Choice -- "1. Toàn quyền hệ thống (Tạo TS, User, Instance)" --> OptA["CÁCH 1: VÀO SYSDBA (Qua CDB$ROOT)"]
    OptA --> A1["docker exec -it oracle sqlplus / as sysdba"]
    A1 --> A2["Đáp tại: CDB$ROOT (Sảnh mẹ)"]
    A2 --> A3["ALTER SESSION SET CONTAINER = FREEPDB1;"]
    A3 --> A4["Đã ở FREEPDB1!<br/>👉 Chọn user TECHWORLD: CONN TECHWORLD/123456@freepdb1<br/>👉 Hoặc: ALTER SESSION SET CURRENT_SCHEMA = TECHWORLD;"]

    Choice -- "2. Quản trị trong riêng PDB (Không qua sảnh mẹ)" --> OptB["CÁCH 2: VÀO THẲNG PDB BẰNG SYSTEM"]
    OptB --> B1["docker exec -it oracle sqlplus SYSTEM/123456@freepdb1"]
    B1 --> B2["Đáp thẳng vào FREEPDB1 với quyền DBA PDB!"]

    Choice -- "3. Vào thẳng làm việc với bảng dữ liệu" --> OptC["CÁCH 3: VÀO THẲNG USER TECHWORLD"]
    OptC --> C1["docker exec -it oracle sqlplus techworld/123456@freepdb1"]
    C1 --> C2["Đáp thẳng vào FREEPDB1 với user TECHWORLD!"]
```

---

### 2. Các câu lệnh thao tác chi tiết:

#### 👉 CÁCH 1: VÀO TOÀN QUYỀN (SYSDBA)
*(Dùng cho Mục 2 & Mục 4: Quản trị, tạo Tablespace, User, Backup/Restore)*

* **Bước 0.1 (Vào máy chủ với quyền cao nhất):**
  ```powershell
  docker exec -it oracle sqlplus / as sysdba
  ```
* **Bước 0.2 (Kiểm tra vị trí):**
  ```sql
  SHOW CON_NAME;
  -- Kết quả: CDB$ROOT (Đang ở sảnh mẹ)
  ```
* **Bước 0.3 (Chuyển vào PDB con của dự án):**
  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;
  ```
* **Bước 0.4 (Xác nhận đã vào đúng nơi):**
  ```sql
  SHOW CON_NAME;
  -- Kết quả: FREEPDB1 (Sẵn sàng tạo Tablespace và User!)
  ```

* **Bước 0.5 (Từ FREEPDB1, chọn User TECHWORLD để thao tác bảng):**
  Sau khi đã ở `FREEPDB1` với quyền Admin, bạn có **2 cách** để chọn User `TECHWORLD` thao tác:
  - **Cách A (Đổi tài khoản sang TECHWORLD):**
    ```sql
    CONN TECHWORLD/123456@freepdb1
    SHOW USER;
    -- Kết quả: USER is "TECHWORLD" (Bắt đầu SELECT, INSERT bảng của dự án)
    ```
  - **Cách B (Tuyệt chiêu DBA - Đứng ở quyền SYS nhưng mượn góc nhìn của TECHWORLD):**
    ```sql
    ALTER SESSION SET CURRENT_SCHEMA = TECHWORLD;
    -- Bạn vẫn giữ trọn quyền Admin tối cao, nhưng gõ:
    -- SELECT * FROM SAN_PHAM; (tự động trỏ thẳng vào bảng của TECHWORLD mà không cần gõ TECHWORLD.SAN_PHAM)
    ```

---

#### 👉 CÁCH 2: VÀO THẲNG QUẢN TRỊ PDB FREEPDB1 BẰNG TÀI KHOẢN SYSTEM
*(Vào thẳng PDB con ngay từ đầu, không qua tầng mẹ CDB$ROOT, không cần gõ ALTER SESSION)*

* **Lệnh chạy từ PowerShell:**
  ```powershell
  docker exec -it oracle sqlplus SYSTEM/123456@freepdb1
  ```
* **Kiểm tra vị trí (Đáp thẳng vào PDB con):**
  ```sql
  SHOW CON_NAME;
  -- Kết quả: FREEPDB1
  SHOW USER;
  -- Kết quả: USER is "SYSTEM" (Admin của PDB)
  ```
* Từ đây muốn chuyển sang user `TECHWORLD` để thao tác dữ liệu:
  ```sql
  CONN TECHWORLD/123456@freepdb1
  ```

---

#### 👉 CÁCH 3: VÀO THẲNG DỰ ÁN TECHWORLD (1 LỆNH DUY NHẤT)
*(Chỉ dùng SAU KHI ĐÃ TẠO USER ở Chặng 1 bên dưới. Dùng khi cần thao tác dữ liệu, test bảng SAN_PHAM, HOA_DON... mà không cần quyền Admin)*

> ⚠️ **LƯU Ý CỰC KỲ QUAN TRỌNG:**
> Khi máy **mới tinh chưa cấu hình gì**, tài khoản `TECHWORLD` chưa tồn tại nên bạn **KHÔNG THỂ** dùng Cách 2 này được ngay (Oracle sẽ báo lỗi sai tài khoản ORA-01017). 
> 👉 Bạn **BẮT BUỘC phải dùng CÁCH 1 (SYSDBA)** trước để vào tạo Tablespace và tạo User `TECHWORLD` ở **CHẶNG 1**. Sau khi tạo xong rồi thì từ đó về sau mới dùng Cách 2 này để vào thẳng!

* **Vào thẳng bằng 1 câu lệnh duy nhất:**
  ```powershell
  docker exec -it oracle sqlplus techworld/123456@freepdb1
  ```
* *(Tùy chọn: Nếu không muốn lộ mật khẩu trên màn hình)*:
  ```powershell
  docker exec -it oracle sqlplus techworld@freepdb1
  -- Oracle hỏi: Enter password: -> Nhập 123456 rồi Enter
  ```
* **Kiểm tra xác nhận (Đã ở sẵn bên trong, không cần gõ ALTER SESSION):**
  ```sql
  SHOW USER;
  -- Kết quả: USER is "TECHWORLD"

  SHOW CON_NAME;
  -- Kết quả: FREEPDB1 (Đang ở đúng database của dự án!)
  ```

---

> **💡 Cứu sinh khi vào nhầm:**
> - Thoát ra ngoài PowerShell: `exit;`
> - Đổi sang User của dự án: `CONN TECHWORLD/123456@freepdb1`
> - Đổi về quyền Admin cao nhất: `CONN / AS SYSDBA`
> - Kiểm tra tài khoản hiện tại: `SHOW USER;`

---

### 3. Xử lý sự cố: Quên mật khẩu hoặc bị reset mật khẩu khi khởi động lại máy

> ❓ **Tại sao sau khi khởi động máy, đăng nhập `system/123456` lại bị lỗi ORA-01017?**
> - Container Docker Oracle có biến môi trường mặc định là `ORACLE_PWD=Oracle123456`.
> - Mỗi khi máy tính hoặc Docker restart, Docker tự động khôi phục pass của tài khoản hệ thống (`SYSTEM`, `SYS`) về lại **`Oracle123456`**.
> - Còn tài khoản **`TECHWORLD`** là tài khoản dự án của bạn, **luôn giữ mật khẩu `123456` vĩnh viễn**, không bao giờ bị đổi!

#### 👉 Tuyệt chiêu xử lý khi quên pass hoặc bị reset pass khi đi thi (Lấy lại trong 10 giây):
1. **Vào bằng quyền SYSDBA (Dùng OS Authentication, không bao giờ hỏi mật khẩu):**
   ```powershell
   docker exec -it oracle sqlplus / as sysdba
   ```
2. **Đổi mật khẩu cho `SYSTEM` (Common User - Bắt buộc có `CONTAINER = ALL`):**
   ```sql
   ALTER USER SYSTEM IDENTIFIED BY "123456" CONTAINER = ALL;
   ```
   *(Mệnh đề `CONTAINER = ALL` nghĩa là đồng bộ mật khẩu mới của ông SYSTEM này trên cả sảnh mẹ CDB$ROOT lẫn phòng con FREEPDB1)*.
3. **Đổi mật khẩu cho `TECHWORLD` (Local User - Tuyệt đối KHÔNG DÙNG `CONTAINER = ALL`):**
   ```sql
   ALTER SESSION SET CONTAINER = FREEPDB1;
   ALTER USER TECHWORLD IDENTIFIED BY "123456";
   ```

#### 📊 Bảng so sánh để đi thi không bị nhầm lẫn:

| Loại User | Tên User trong bài | Câu lệnh đổi mật khẩu |
| :--- | :--- | :--- |
| **Common User (Hệ thống chung)** | `SYSTEM`, `SYS` | `ALTER USER SYSTEM IDENTIFIED BY "123456" CONTAINER = ALL;`<br>*(Bắt buộc có `CONTAINER = ALL`)* |
| **Local User (Dự án / Nhân viên)** | `TECHWORLD`, `NV_BAN_HANG_01` | `ALTER USER TECHWORLD IDENTIFIED BY "123456";`<br>*(Đứng ở `FREEPDB1`, **tuyệt đối không có** `CONTAINER = ALL`)* |

---

## CHẶNG 1 (MỤC 2 - 2.5 ĐIỂM): TẠO TABLESPACE & USER MỚI

### 1. Sơ đồ trình tự bắt buộc (Tablespace trước -> User sau):

```mermaid
flowchart LR
    A["1. TẠO TABLESPACE<br/>TECHWORLD_DATA"] --> B["2. TẠO TEMP TABLESPACE<br/>TECHWORLD_TEMP"]
    B --> C["3. TẠO USER TECHWORLD<br/>Trỏ vào 2 Tablespace trên"]
    C --> D["4. CẤP QUYỀN<br/>CONNECT, RESOURCE..."]
    D --> E["5. CHỨNG MINH CHO THẦY<br/>Select kiểm tra 100% dữ liệu"]
```

### 2. Bộ câu lệnh khởi tạo (Chạy từ quyền SYSDBA ở Bước 0.4):
```sql
-- Bước 2.1: Tạo Tablespace dữ liệu chính (Làm trước để có kho chứa):
CREATE TABLESPACE TECHWORLD_DATA 
DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
SIZE 100M AUTOEXTEND ON NEXT 10M MAXSIZE UNLIMITED;

-- Bước 2.2: Tạo Temporary Tablespace (Vùng tạm phục vụ ORDER BY / GROUP BY):
CREATE TEMPORARY TABLESPACE TECHWORLD_TEMP 
TEMPFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_temp01.dbf' 
SIZE 50M AUTOEXTEND ON NEXT 5M MAXSIZE UNLIMITED;

-- Bước 2.3: CHÍNH LÀ ĐÂY -> LỆNH TẠO USER TECHWORLD KHI CHƯA CÓ GÌ:
CREATE USER TECHWORLD IDENTIFIED BY "123456"
DEFAULT TABLESPACE TECHWORLD_DATA
TEMPORARY TABLESPACE TECHWORLD_TEMP
QUOTA UNLIMITED ON TECHWORLD_DATA;

-- Bước 2.4: Cấp quyền làm việc cho User (Đăng nhập, tạo bảng, view, sequence):
GRANT CONNECT, RESOURCE, CREATE VIEW, CREATE SEQUENCE TO TECHWORLD;
```
> **Giải thích lệnh tạo User ở Bước 2.3:**
> - `CREATE USER TECHWORLD IDENTIFIED BY "123456"`: Khởi tạo tài khoản `TECHWORLD` với mật khẩu là `123456`.
> - `DEFAULT TABLESPACE TECHWORLD_DATA`: Gán kho lưu trữ mặc định, mọi bảng tạo ra tự động chui vào `TECHWORLD_DATA`.
> - `TEMPORARY TABLESPACE TECHWORLD_TEMP`: Gán kho tạm khi sắp xếp dữ liệu.
> - `QUOTA UNLIMITED ON TECHWORLD_DATA`: Cấp hạn mức lưu trữ không giới hạn trên `TECHWORLD_DATA` (không có dòng này sẽ bị lỗi ORA-01536 khi insert).

### 3. Câu lệnh SELECT chứng minh cho Giảng viên (Ăn trọn 2.5đ):
```sql
-- 1. Chứng minh User đã trỏ Default Tablespace vào TECHWORLD_DATA:
SELECT username, default_tablespace, temporary_tablespace FROM dba_users WHERE username = 'TECHWORLD';

-- 2. Chứng minh 100% bảng (49 bảng) nằm trọn trong TECHWORLD_DATA (Không dùng USERS/SYSTEM):
SELECT tablespace_name, COUNT(*) AS so_luong_bang FROM dba_tables WHERE owner = 'TECHWORLD' GROUP BY tablespace_name;

-- 3. Chứng minh 100% Index (52 chỉ mục) nằm trong TECHWORLD_DATA:
SELECT tablespace_name, COUNT(*) AS so_luong_index FROM dba_indexes WHERE owner = 'TECHWORLD' GROUP BY tablespace_name;
```

> **💡 Vấn đáp: Vì sao không dùng tablespace `SYSTEM` hay `USERS` có sẵn?**
> - `SYSTEM` chứa metadata của Oracle. Dữ liệu phình to làm đầy `SYSTEM` sẽ khiến **toàn bộ database bị crash**.
> - Tách `TECHWORLD_DATA` riêng giúp **cách ly dự án**, không tranh chấp I/O và dễ backup/restore độc lập.

---

## CHẶNG 2 (MỤC 4.1 - 1.25 ĐIỂM): QUẢN TRỊ INSTANCE

```mermaid
flowchart TD
    subgraph Demo1["DEMO 1: CHẾ ĐỘ READ ONLY (Chỉ đọc)"]
        R1["Đóng & Mở READ ONLY:<br/>ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;<br/>ALTER PLUGGABLE DATABASE freepdb1 OPEN READ ONLY;"]
        R2["Chạy lệnh UPDATE bảng thật:<br/>UPDATE TECHWORLD.SAN_PHAM SET TEN_SAN_PHAM = 'Test' WHERE ID_SAN_PHAM = 1;"]
        R3["Chụp ảnh mã lỗi chứng minh:<br/>⚡ ORA-16000: open for read-only access"]
        R4["Mở lại bình thường:<br/>ALTER PLUGGABLE DATABASE freepdb1 CLOSE IMMEDIATE;<br/>ALTER PLUGGABLE DATABASE freepdb1 OPEN READ WRITE;"]
        R1 --> R2 --> R3 --> R4
    end

    subgraph Demo2["DEMO 2: RESTRICTED SESSION (Bảo trì)"]
        S1["Bật chế độ bảo trì:<br/>ALTER PLUGGABLE DATABASE freepdb1 OPEN RESTRICTED;"]
        S2["User thường login bị chặn ngay:<br/>⚡ ORA-01035: only available to RESTRICTED SESSION"]
        S3["Mở lại bình thường:<br/>ALTER PLUGGABLE DATABASE freepdb1 OPEN;"]
        S1 --> S2 --> S3
    end
```

### 3 Giai đoạn Khởi động CDB (Lý thuyết vấn đáp):
*(Thực hiện tại `CDB$ROOT` với quyền `SYSDBA`)*:
```sql
SHUTDOWN IMMEDIATE;   -- Tắt an toàn CSDL
STARTUP NOMOUNT;      -- 1. Nạp SPFILE, cấp phát RAM (SGA), chạy tiến trình nền
ALTER DATABASE MOUNT; -- 2. Đọc Controlfile, kiểm tra Datafile và Redo Log
ALTER DATABASE OPEN;  -- 3. Mở toàn bộ Datafile cho người dùng truy cập
```

---

## CHẶNG 3 (MỤC 4.2 - 1.25 ĐIỂM): QUẢN TRỊ TABLESPACE & DATAFILE
*(Bám sát 100% 7 yêu cầu barem: Thêm, Sửa, Xóa TS, Di chuyển, Bật/Tắt Autoextend, Truy vấn thông tin, Khôi phục Datafile bị mất)*

```mermaid
flowchart TD
    T1["1. THÊM TABLESPACE<br/>CREATE TABLESPACE TECHWORLD_ARCHIVE..."] --> T2["2. SỬA TABLESPACE<br/>RENAME TO, READ ONLY, RESIZE..."]
    T2 --> T3["3. XOÁ TABLESPACE<br/>DROP TABLESPACE ... INCLUDING CONTENTS AND DATAFILES;"]
    T3 --> T4["4. DI CHUYỂN DATAFILE ONLINE<br/>ALTER DATABASE MOVE DATAFILE..."]
    T4 --> T5["5. BẬT / TẮT AUTOEXTEND<br/>AUTOEXTEND ON / AUTOEXTEND OFF"]
    T5 --> T6["6. TRUY VẤN THÔNG TIN TS & DATAFILE<br/>DBA_TABLESPACES, DBA_DATA_FILES, DBA_FREE_SPACE"]
    T6 --> T7["7. KHÔI PHỤC DATAFILE BỊ MẤT (RMAN)<br/>RESTORE & RECOVER DATAFILE"]
```

---

### 1. Thêm Tablespace mới:
```sql
CREATE TABLESPACE TECHWORLD_ARCHIVE 
DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive01.dbf' 
SIZE 20M AUTOEXTEND ON NEXT 5M MAXSIZE 100M;
```

### 2. Sửa Tablespace (Đổi tên, Đổi trạng thái, Thay đổi kích thước):
```sql
-- 2.1. Đổi tên Tablespace (rồi đổi lại ban đầu):
ALTER TABLESPACE TECHWORLD_ARCHIVE RENAME TO TECHWORLD_OLD;
ALTER TABLESPACE TECHWORLD_OLD RENAME TO TECHWORLD_ARCHIVE;

-- 2.2. Đổi sang chế độ Chỉ đọc (Read Only):
ALTER TABLESPACE TECHWORLD_ARCHIVE READ ONLY;

-- 2.3. Đổi lại chế độ Đọc - Ghi bình thường:
ALTER TABLESPACE TECHWORLD_ARCHIVE READ WRITE;

-- 2.4. Sửa kích thước (Resize) Datafile lên 30MB:
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive01.dbf' RESIZE 30M;
```

### 3. Xóa Tablespace & Xóa riêng 1 Datafile:

```mermaid
flowchart TD
    subgraph Danger["⚠️ 2 BẪY KHI ĐI THI CẦN NHỚ"]
        D1["Bẫy 1: Dùng nhầm user TECHWORLD<br/>👉 Bị lỗi ORA-01031: insufficient privileges<br/>(Bắt buộc chuyển sang SYSTEM/SYSDBA)"]
        D2["Bẫy 2: Cố xóa file techworld_data01.dbf<br/>👉 TECHWORLD_DATA là Bigfile Tablespace (chỉ 1 file duy nhất chứa 49 bảng)<br/>Oracle cấm xóa file đầu tiên!"]
    end
    subgraph Solution["👉 CÁCH LÀM CHUẨN ĐỂ LẤY ĐIỂM"]
        S1["Tạo Smallfile TS: TECHWORLD_ARCHIVE"] --> S2["ADD thêm Datafile phụ: techworld_archive02.dbf"]
        S2 --> S3["DROP riêng Datafile phụ đó!"]
    end
```

> ⚠️ **LƯU Ý QUAN TRỌNG VỀ QUYỀN HẠN (Tránh lỗi ORA-01031 khi đi thi):** 
> - Nếu bạn đang đứng ở user **`techworld`** mà chạy `ALTER TABLESPACE ... DROP DATAFILE`, Oracle sẽ lập tức báo lỗi: **`ORA-01031: insufficient privileges`**.
> - Lý do: `techworld` chỉ là user ứng dụng (lưu đơn hàng, sản phẩm), **không có quyền DBA** để can thiệp ổ đĩa vật lý của máy chủ.
> - 👉 **BẮT BUỘC** chuyển sang quyền Admin trước khi làm:
>   `CONN SYSTEM/123456@freepdb1` (hoặc `CONN / AS SYSDBA` rồi `ALTER SESSION SET CONTAINER = FREEPDB1;`).

> 🛑 **CẢNH BÁO NGUY HIỂM KHI XEM TAB FILES TRONG DOCKER DESKTOP:**
> - Tuyệt đối **KHÔNG ĐƯỢC XÓA** các file hệ thống: `system01.dbf`, `sysaux01.dbf`, `undotbs01.dbf` (Xóa sẽ làm sập toàn bộ Oracle Database).
> - File `techworld_temp01.dbf` và `temp01.dbf` là **TEMPFILE** (file tạm), thuộc Temporary Tablespace chứ không phải Datafile thông thường.
> - File `techworld_data01.dbf` là kho chứa duy nhất của 49 bảng dự án, Oracle cấm xóa (`ORA-03263`).
> 
> 🎯 **KHẨU QUYẾT ĐI THI KHÔNG BAO GIỜ BỊ NHẦM:**
> 1. Đụng đến hạ tầng/ổ đĩa/Tablespace/Datafile/Backup 👉 Dùng **`SYSTEM`** hoặc **`SYSDBA`**.
> 2. Đụng đến bảng biểu bán hàng (`SAN_PHAM`, `HOA_DON`, xem dữ liệu) 👉 Dùng **`TECHWORLD`**.

#### 3.1. Demo trọn vẹn: Thêm Datafile phụ và Xóa riêng Datafile đó:
```sql
-- Bước 1: Thêm một datafile phụ (techworld_archive02.dbf - 10MB) vào Tablespace phụ:
ALTER TABLESPACE TECHWORLD_ARCHIVE 
ADD DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive02.dbf' 
SIZE 10M AUTOEXTEND OFF;

-- Bước 2: Kiểm tra thấy Tablespace đang có 2 datafile:
SELECT file_id, file_name, bytes/1024/1024 AS mb 
FROM dba_data_files 
WHERE tablespace_name = 'TECHWORLD_ARCHIVE';

-- Bước 3: CHÍNH LÀ ĐÂY -> LỆNH XÓA RIÊNG DATAFILE VỪA THÊM:
ALTER TABLESPACE TECHWORLD_ARCHIVE 
DROP DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_archive02.dbf';

-- Bước 4: Kiểm tra lại -> file phụ đã hoàn toàn bị xóa khỏi Tablespace:
SELECT file_id, file_name, bytes/1024/1024 AS mb 
FROM dba_data_files 
WHERE tablespace_name = 'TECHWORLD_ARCHIVE';
```

#### 3.2. Xóa hoàn toàn một Tablespace (Kèm sạch sẽ tệp đĩa vật lý .dbf):
```sql
DROP TABLESPACE TECHWORLD_ARCHIVE INCLUDING CONTENTS AND DATAFILES;
```

> 💡 **Vấn đáp đỉnh cao (Giảng viên hỏi): "Tại sao không xóa `techworld_data01.dbf` trong `TECHWORLD_DATA`?"**
> - **Trả lời:** `TECHWORLD_DATA` là **Bigfile Tablespace** (chỉ có duy nhất 1 datafile cực lớn tối đa 32TB chứa toàn bộ dữ liệu 49 bảng của dự án). Oracle quy định không thể xóa datafile đầu tiên/duy nhất của một tablespace vì sẽ làm sập toàn bộ cấu trúc bảng bên trong! Muốn quản lý nhiều datafile phải dùng **Smallfile Tablespace**.

### 4. Di chuyển vị trí Datafile trực tuyến (Online Move Datafile - Không làm gián đoạn Web):
```sql
ALTER DATABASE MOVE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
TO '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01_relocated.dbf';

-- (Di chuyển ngược lại vị trí ban đầu):
ALTER DATABASE MOVE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01_relocated.dbf' 
TO '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf';
```

### 5. Bật / Tắt tự động mở rộng (AUTOEXTEND) của 1 Datafile:
```sql
-- 5.1. BẬT tự động mở rộng (Mỗi lần tăng 10MB, tối đa 2GB):
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
AUTOEXTEND ON NEXT 10M MAXSIZE 2G;

-- 5.2. TẮT tự động mở rộng:
ALTER DATABASE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' 
AUTOEXTEND OFF;
```

### 6. Truy vấn các thông tin liên quan đến Tablespace và Datafile:
```sql
-- 6.1. Xem thông tin Tablespace (Trạng thái, Logging, Kiểu quản lý Extent):
SELECT tablespace_name, status, contents, logging, extent_management 
FROM dba_tablespaces 
WHERE tablespace_name LIKE '%TECHWORLD%';

-- 6.2. Xem thông tin chi tiết từng Datafile (ID file, Đường dẫn, Dung lượng MB, Autoextend):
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
```

### 7. Khôi phục Datafile bị mất bằng RMAN (Demo cứu dữ liệu):

```mermaid
sequenceDiagram
    autonumber
    actor DBA as Bạn (RMAN)
    participant Ora as Oracle Engine
    participant Backup as RMAN Backup Set
    DBA->>Ora: BACKUP TABLESPACE freepdb1:TECHWORLD_DATA;
    Note over Backup: Đã có bản sao lưu dự phòng an toàn
    Note over Ora: Giả lập sự cố: Datafile bị mất/lỗi -> ALTER DATABASE DATAFILE ... OFFLINE;
    DBA->>Ora: RESTORE DATAFILE 19; (Lấy lại file từ bản backup)
    DBA->>Ora: RECOVER DATAFILE 19; (Áp dụng Redo Log đồng bộ dữ liệu mới nhất)
    DBA->>Ora: ALTER PLUGGABLE DATABASE freepdb1 DATAFILE 19 ONLINE;
    Note over Ora: Datafile hoạt động lại 100% bình thường!
```

* **Bước 7.1: Mở RMAN và Sao lưu Tablespace `TECHWORLD_DATA` trước:**
  ```powershell
  docker exec -it oracle rman target /
  ```
  Tại dấu nhắc `RMAN>`, gõ:
  ```text
  BACKUP TABLESPACE freepdb1:TECHWORLD_DATA;
  ```
* **Bước 7.2: Giả lập sự cố Datafile bị hỏng/mất:**
  *(Tại SQL\*Plus)*:
  ```sql
  ALTER PLUGGABLE DATABASE freepdb1 DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' OFFLINE;
  ```
* **Bước 7.3: Khôi phục lại Datafile từ bản sao lưu RMAN:**
  *(Tại RMAN)*:
  ```text
  RESTORE DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf';
  RECOVER DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf';
  ```
* **Bước 7.4: Mở lại Datafile Online bình thường:**
  *(Tại SQL\*Plus)*:
  ```sql
  ALTER PLUGGABLE DATABASE freepdb1 DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/techworld_data01.dbf' ONLINE;
  ```

---

## CHẶNG 4 (MỤC 4.3 - 1.25 ĐIỂM): QUẢN TRỊ NGƯỜI DÙNG, CHỨC DANH (ROLE) & PHÂN QUYỀN 
*(Bám sát yêu cầu: Quản trị User, Khóa/Mở tài khoản, Tạo Role chức danh, Phân quyền trên bảng, Ủy quyền Cascade)*

```mermaid
flowchart TD
    U["1. QUẢN TRỊ USER<br/>CREATE USER, ALTER USER LOCK/UNLOCK, PROFILE"] --> R["2. CHỨC DANH (ROLE)<br/>CREATE ROLE ROLE_BAN_HANG, ROLE_KHO"]
    R --> G["3. PHÂN QUYỀN (PRIVILEGES)<br/>GRANT quyền trên bảng SAN_PHAM, HOA_DON vào Role"]
    G --> A["4. GÁN CHỨC DANH CHO USER<br/>GRANT ROLE_BAN_HANG TO NV_BAN_HANG;"]
    A --> D["5. HIỆU ỨNG ỦY QUYỀN (VẤN ĐÁP)<br/>WITH ADMIN OPTION vs WITH GRANT OPTION (Cascade)"]
```

---

### 1. Quản trị Người dùng (Tạo, Đổi mật khẩu, Khóa/Mở khóa tài khoản):
```sql
-- 1.1. Tạo User nhân viên mới gán Profile bảo mật:
CREATE USER NV_BAN_HANG_01 IDENTIFIED BY "123456" 
PROFILE PROFILE_TECHWORLD_STAFF;

-- 1.2. Khóa tài khoản nhân viên (khi nghỉ việc hoặc nghi ngờ lộ pass):
ALTER USER NV_BAN_HANG_01 ACCOUNT LOCK;

-- 1.3. Mở khóa tài khoản:
ALTER USER NV_BAN_HANG_01 ACCOUNT UNLOCK;

-- 1.4. Đổi mật khẩu cho user:
ALTER USER NV_BAN_HANG_01 IDENTIFIED BY "NewPass123";

-- 1.5. Xóa user:
-- DROP USER NV_BAN_HANG_01 CASCADE;
```

### 2. Quản trị Profile bảo mật mật khẩu:
```sql
CREATE PROFILE PROFILE_TECHWORLD_STAFF LIMIT
    FAILED_LOGIN_ATTEMPTS 3         -- Nhập sai 3 lần => Khóa tài khoản
    PASSWORD_LOCK_TIME 1            -- Khóa trong 1 ngày (24h)
    IDLE_TIME 15;                   -- Treo máy 15 phút => Tự động ngắt phiên
```

### 3. Quản trị Chức danh (ROLE) & Phân quyền trên bảng thực tế:
```sql
-- 3.1. Tạo 2 Chức danh (Role) nghiệp vụ:
CREATE ROLE ROLE_NHAN_VIEN_BAN_HANG;
CREATE ROLE ROLE_QUAN_LY_KHO;

-- 3.2. Phân quyền trên bảng cho Chức danh Bán hàng:
GRANT CREATE SESSION TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT ON TECHWORLD.SAN_PHAM TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT ON TECHWORLD.SAN_PHAM_CHI_TIET TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT, INSERT, UPDATE ON TECHWORLD.HOA_DON TO ROLE_NHAN_VIEN_BAN_HANG;
GRANT SELECT, INSERT, UPDATE ON TECHWORLD.CHI_TIET_HOA_DON TO ROLE_NHAN_VIEN_BAN_HANG;

-- 3.3. Phân quyền trên bảng cho Chức danh Quản lý kho:
GRANT CREATE SESSION TO ROLE_QUAN_LY_KHO;
GRANT SELECT, INSERT, UPDATE, DELETE ON TECHWORLD.SAN_PHAM TO ROLE_QUAN_LY_KHO;
GRANT SELECT, INSERT, UPDATE, DELETE ON TECHWORLD.SAN_PHAM_CHI_TIET TO ROLE_QUAN_LY_KHO;
GRANT SELECT ON TECHWORLD.HOA_DON TO ROLE_QUAN_LY_KHO;

-- 3.4. Gán Chức danh (Role) cho Người dùng cụ thể:
GRANT ROLE_NHAN_VIEN_BAN_HANG TO NV_BAN_HANG_01;
```

### 4. Kịch bản Demo Ủy quyền & Thu hồi quyền (WITH ADMIN OPTION vs WITH GRANT OPTION):
* **Bản chất:**
  - `WITH ADMIN OPTION` (Dùng cho quyền hệ thống `CREATE TABLE`): Khi thu hồi **KHÔNG CASCADE** (người được cấp tiếp vẫn còn quyền).
  - `WITH GRANT OPTION` (Dùng cho quyền đối tượng bảng `SAN_PHAM`): Khi thu hồi **TỰ ĐỘNG CASCADE** (thu hồi dây chuyền toàn bộ cấp dưới).

```sql
-- Demo trên bảng SAN_PHAM thực tế:
GRANT SELECT ON TECHWORLD.SAN_PHAM TO NV_TRUONG_CA WITH GRANT OPTION;
-- Trưởng ca cấp tiếp quyền SELECT cho Thu ngân:
-- (NV_TRUONG_CA thực hiện): GRANT SELECT ON TECHWORLD.SAN_PHAM TO NV_THU_NGAN;

-- Khi DBA thu hồi quyền từ Trưởng ca:
REVOKE SELECT ON TECHWORLD.SAN_PHAM FROM NV_TRUONG_CA;
-- => NV_THU_NGAN tự động bị tước quyền theo (Cascaded)!
```

---

## CHẶNG 5 (MỤC 4.4 - 1.25 ĐIỂM): BACKUP & RESTORE SCHEMA (DATA PUMP)

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Bạn (PowerShell)
    participant DP as Oracle Data Pump
    participant File as File Backup (.dmp)
    Dev->>DP: expdp SYSTEM/123456@freepdb1 schemas=TECHWORLD directory=DP_TECHWORLD dumpfile=techworld.dmp
    DP->>File: Xuất toàn bộ 49 bảng của dự án ra file techworld.dmp (2.6MB)
    Note over File: Dữ liệu an toàn trên ổ đĩa
    Dev->>DP: impdp SYSTEM/123456@freepdb1 directory=DP_TECHWORLD dumpfile=techworld.dmp table_exists_action=REPLACE
    DP->>Dev: Khôi phục lại toàn bộ dữ liệu thành công!
```

### 1. Chuẩn bị Directory trong Oracle:
```sql
CREATE OR REPLACE DIRECTORY DP_TECHWORLD AS '/opt/oracle/oradata';
GRANT READ, WRITE ON DIRECTORY DP_TECHWORLD TO TECHWORLD;
```

### 2. Lệnh Export (Chạy ngoài PowerShell):
```powershell
docker exec -i oracle expdp SYSTEM/123456@freepdb1 schemas=TECHWORLD directory=DP_TECHWORLD dumpfile=techworld_schema_backup.dmp logfile=expdp_techworld.log reuse_dumpfiles=YES
```

### 3. Lệnh Import khôi phục đè (Chạy ngoài PowerShell):
```powershell
docker exec -i oracle impdp SYSTEM/123456@freepdb1 directory=DP_TECHWORLD dumpfile=techworld_schema_backup.dmp logfile=impdp_techworld.log table_exists_action=REPLACE
```

---

## CHẶNG 6: BỘ 5 CÂU HỎI VÀNG VẤN ĐÁP

```text
❓ Câu 1: Tại sao trong chuỗi kết nối lại có @freepdb1?
👉 Trả lời: Vì Oracle chạy kiến trúc Multitenant. FREEPDB1 là Pluggable Database chứa schema của dự án. Không có @freepdb1 thì Oracle sẽ tìm ở tầng mẹ CDB$ROOT và báo lỗi không có user.

❓ Câu 2: Tại sao phải tạo Tablespace trước User?
👉 Trả lời: Tablespace là kho lưu trữ vật lý trên đĩa. Khi tạo User cần khai báo DEFAULT TABLESPACE, nếu kho chưa tồn tại thì không thể gán cho User được.

❓ Câu 3: Khác nhau giữa WITH ADMIN OPTION và WITH GRANT OPTION?
👉 Trả lời: WITH ADMIN OPTION dùng cho quyền hệ thống, khi REVOKE không bị cascade. WITH GRANT OPTION dùng cho quyền đối tượng (bảng), khi REVOKE sẽ tự động cascade tước quyền toàn bộ cấp dưới.

❓ Câu 4: Khi nào cần mở database ở chế độ READ ONLY?
👉 Trả lời: Khi cần kết xuất báo cáo tài chính hoặc sao lưu dữ liệu mà cần đảm bảo 100% không có giao dịch nào sửa đổi dữ liệu.

❓ Câu 5: Tại sao câu lệnh ORDER BY, GROUP BY lại cần Temporary Tablespace?
👉 Trả lời: Khi khối lượng dữ liệu sắp xếp vượt quá dung lượng bộ nhớ RAM (PGA Sort Area), Oracle buộc phải xả dữ liệu thừa xuống Temporary Tablespace trên đĩa để tiếp tục sắp xếp (Disk Sort).
```

---

## CHẶNG 7: SƠ ĐỒ CẤU TRÚC PHÂN CẤP ORACLE TỪ TO NHẤT ĐẾN NHỎ NHẤT
*(Cheat Sheet tuyệt đỉnh: Ai bao lấy ai - Nhìn là hiểu ngay để trả lời vấn đáp!)*

### 1. Sơ đồ tư duy toàn bộ cấu trúc lồng nhau của Oracle:

```mermaid
graph TD
    subgraph L1["1. CẤP TO NHẤT: MÁY CHỦ / CONTAINER DOCKER (Host OS: oracle)"]
        subgraph L2["2. ORACLE INSTANCE (Phần mềm đang chạy trên RAM)"]
            RAM["BỘ NHỚ RAM (SGA: Buffer Cache, Shared Pool, Redo Buffer)"]
            BP["CÁC TIẾN TRÌNH NỀN (PMON, SMON, DBWn, LGWR, CKPT)"]
        end
        
        subgraph L3["3. DATABASE MẸ: CDB$ROOT (CDB: FREE, CON_ID = 1 - Sảnh chính quản trị)"]
            CDict["Từ điển dữ liệu chung (Metadata hệ thống)"]
            CUser["Common Users (SYS, SYSTEM)"]
            
            subgraph Seed["PDB$SEED (CON_ID = 2 - Khuôn đúc mẫu rỗng, READ ONLY)"]
                SeedInfo["Dùng để nhân bản tạo PDB con mới"]
            end

            subgraph L4["4. DATABASE CON: FREEPDB1 (PDB, CON_ID = 3 - Dự án TechWorld)"]
                subgraph Users["TẦNG NGƯỜI DÙNG (USERS / SCHEMAS)"]
                    U_Owner["TECHWORLD (Chủ sở hữu 49 bảng)"]
                    U_Staff["NV_BAN_HANG_01 (Nhân viên được phân quyền)"]
                end
                
                subgraph Storage["TẦNG LƯU TRỮ LOGIC: TABLESPACE"]
                    TS_Data["TECHWORLD_DATA (Kho dữ liệu chính)"]
                    TS_Temp["TECHWORLD_TEMP (Kho tạm sắp xếp)"]
                end
                
                subgraph Physical["TẦNG TỆP TIN VẬT LÝ OS: DATAFILES (.dbf)"]
                    DF1["techworld_data01.dbf (Nằm trên ổ cứng)"]
                    DF2["techworld_temp01.dbf"]
                end
                
                subgraph Granular["TẦNG DỮ LIỆU BÊN TRONG DATAFILE"]
                    Seg["SEGMENT: Mỗi Bảng (SAN_PHAM) hay Index là 1 Segment"]
                    Ext["EXTENT: Tập hợp nhiều Data Block liền kề nhau"]
                    Blk["DATA BLOCK (8KB): Đơn vị I/O nhỏ nhất của Oracle (chứa các Row)"]
                    OSBlk["OS BLOCK (4KB): Đơn vị cung từ trên ổ cứng vật lý"]
                end
            end
        end
    end

    Storage --> Physical
    Physical --> Seg
    Seg --> Ext
    Ext --> Blk
    Blk --> OSBlk
```

---

### 2. Bảng phân cấp 7 tầng (Quy tắc "Thằng nào bao thằng nào"):

| Cấp bậc | Tên thực thể | Bản chất là gì? | Ví dụ thực tế trong dự án |
| :---: | :--- | :--- | :--- |
| **Cấp 1 (To nhất)** | **Docker Container / OS** | Máy chủ vật lý hoặc máy ảo chứa phần mềm | Container Docker `oracle` |
| **Cấp 2** | **Oracle Instance** | Bộ nhớ RAM (SGA) + Tiến trình nền đang chạy | Quản lý việc đọc/ghi dữ liệu tạm thời |
| **Cấp 3** | **CDB$ROOT (Database Mẹ)** | Database Mẹ của cả hệ thống (CON_ID = 1, Sảnh chính) | `CDB$ROOT` (Instance `FREE`) |
| **Cấp 4** | **PDB (Pluggable Database)** | Database Con độc lập của dự án (CON_ID = 3) | **`FREEPDB1`** (kèm khuôn `PDB$SEED`) |
| **Cấp 5** | **Tablespace** | Kho lưu trữ mức logic (cái tủ đựng đồ) | **`TECHWORLD_DATA`**, `TECHWORLD_TEMP` |
| **Cấp 6** | **Datafile (`.dbf`)** | Tệp tin vật lý thực sự nằm trên ổ cứng hệ điều hành | `/opt/oracle/.../techworld_data01.dbf` |
| **Cấp 7 (Chi tiết)** | **Segment $\rightarrow$ Extent $\rightarrow$ Data Block** | • **Segment:** Một bảng dữ liệu (Bảng `SAN_PHAM`).<br>• **Extent:** Chuỗi các block cấp phát cùng lúc.<br>• **Data Block (8KB):** Đơn vị nhỏ nhất chứa từng dòng (Row) dữ liệu. | Dòng sản phẩm iPhone 16 Pro Max nằm trong 1 Data Block 8KB |

---

### 3. Phân biệt sống còn: Cấu trúc LOGIC vs Cấu trúc VẬT LÝ

Khi giảng viên hỏi: *"Trong Oracle, cái nào là cấu trúc Logic, cái nào là cấu trúc Vật lý?"*

* **CẤU TRÚC LOGIC (Những thứ chỉ nhìn thấy qua lệnh SQL, không thấy trên Windows Explorer):**
  - Schema / User (`TECHWORLD`)
  - Bảng (`SAN_PHAM`, `HOA_DON`)
  - Tablespace (`TECHWORLD_DATA`)
  - Segment, Extent, Oracle Data Block (8KB)
* **CẤU TRÚC VẬT LÝ (Những file thực sự sờ thấy được trên ổ cứng Linux/Windows):**
  - Datafiles (`.dbf`)
  - Control Files (`.ctl` - Tệp điều khiển trạng thái CSDL)
  - Redo Log Files (`.log` - Tệp nhật ký giao dịch phục hồi)
  - SPFILE / PFILE (Tệp thông số cấu hình khởi động)

👉 **Mối liên kết:** Một Tablespace (Logic) được cấu tạo từ một hoặc nhiều Datafiles (Vật lý). Mỗi khi bạn chèn 1 sản phẩm vào bảng `SAN_PHAM`, Oracle chuyển từ Data Block (Logic 8KB) ghi xuống Datafile `.dbf` trên ổ đĩa cứng (Vật lý)!

---

### 4. Giải mã: Thằng "CDB$ROOT" và "PDB$SEED" là ai?

```mermaid
graph TD
    subgraph CHA["CẤP CHA: TÊN LÀ CDB$ROOT (CON_ID = 1)"]
        RootDesc["- Là DATABASE MẸ bao trùm toàn bộ hệ thống<br/>- Nơi đầu tiên bạn đáp chân vào khi gõ 'sqlplus / as sysdba'<br/>- Nắm giữ toàn bộ RAM (SGA), Background Processes và não bộ Oracle<br/>- Nắm giữ quyền bật/tắt cả server (STARTUP, SHUTDOWN)"]
    end

    subgraph CON["CÁC CẤP CON NẰM BÊN TRONG CDB$ROOT"]
        Seed["PDB$SEED (CON_ID = 2)<br/>(Cái khuôn đúc rỗng của Oracle để nhân bản)"]
        PDB["FREEPDB1 (CON_ID = 3)<br/>(Căn hộ chứa dự án TechWorld của bạn!)"]
    end

    CHA --> Seed
    CHA --> PDB
```

* **`CDB$ROOT` (CON_ID = 1):**
  - Là **Database Mẹ (Sảnh chính của tòa nhà)**. Cả hệ quản trị Oracle chỉ có duy nhất 1 `CDB$ROOT`.
  - Không chứa bảng dữ liệu bán hàng. Nó chỉ quản lý tiến trình hệ thống, cấp phát RAM và quản lý các PDB con.
  - Khi gõ `docker exec -it oracle sqlplus / as sysdba`, bạn luôn đáp tại `CDB$ROOT` đầu tiên.
* **`PDB$SEED` (CON_ID = 2):**
  - Là **Khuôn đúc mẫu gốc (Seed)**, luôn ở trạng thái `READ ONLY`. Khi bạn ra lệnh tạo một PDB mới, Oracle sẽ lấy cái khuôn này ra copy.
* **`FREEPDB1` (CON_ID = 3):**
  - Là **Database Con thực sự (PDB của dự án)**, nơi chứa User `TECHWORLD`, Tablespace `TECHWORLD_DATA` và 49 bảng của website bán điện thoại!

👉 **Câu lệnh xem danh sách cả 3 thằng trong 1 nốt nhạc:**
```sql
SELECT con_id, name, open_mode FROM v$containers;
```
*(Kết quả ra đủ 3 dòng: CON_ID 1 là `CDB$ROOT`, CON_ID 2 là `PDB$SEED`, CON_ID 3 là `FREEPDB1`)*


