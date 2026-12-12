package org.example.websitetechworld.Repository;

import org.example.websitetechworld.Entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Native query da duoc chuyen tu T-SQL (SQL Server) sang Oracle.
 *
 * Luu y khi sua cac cau query trong file nay:
 *  - Oracle tra ve ten cot VIET HOA. Frontend doc key snake_case chu thuong,
 *    nen moi cot trong cac query tra ve Map<String,Object> deu phai co alias
 *    dat trong dau nhay kep, vi du: AS "tong_doanh_thu".
 *  - TOP n  ->  FETCH FIRST n ROWS ONLY (dat sau ORDER BY).
 *  - ISNULL -> NVL, GETDATE() -> SYSDATE, FORMAT(d,'yyyy-MM') -> TO_CHAR(d,'YYYY-MM').
 */
@Repository
public interface ThongKeRepository extends JpaRepository<HoaDon, Integer> {

    @Query(value = """
            SELECT NVL(SUM(tong_tien), 0)
            FROM hoa_don
            WHERE ngay_thanh_toan >= TO_DATE(:startDate, 'YYYY-MM-DD')
              AND ngay_thanh_toan <  TO_DATE(:endDate, 'YYYY-MM-DD') + 1
              AND trang_thai_thanh_toan = 'COMPLETED'
            """, nativeQuery = true)
    BigDecimal doanhThuTheoKhoang(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM hoa_don
            WHERE ngay_thanh_toan >= TO_DATE(:startDate, 'YYYY-MM-DD')
              AND ngay_thanh_toan <  TO_DATE(:endDate, 'YYYY-MM-DD') + 1
              AND trang_thai_thanh_toan = 'COMPLETED'
            """, nativeQuery = true)
    Integer soDonHangTheoKhoang(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    @Query(value = """
            SELECT NVL(SUM(cthd.so_luong), 0)
            FROM chi_tiet_hoa_don cthd
            JOIN hoa_don hd ON cthd.id_hoa_don = hd.id_hoa_don
            WHERE hd.ngay_thanh_toan >= TO_DATE(:startDate, 'YYYY-MM-DD')
              AND hd.ngay_thanh_toan <  TO_DATE(:endDate, 'YYYY-MM-DD') + 1
              AND hd.trang_thai_thanh_toan = 'COMPLETED'
            """, nativeQuery = true)
    Integer soSanPhamTheoKhoang(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    @Query(value = "SELECT COUNT(*) FROM khach_hang", nativeQuery = true)
    Integer tongSoKhachHang();

    @Query(value = """
            SELECT
                sp.ten_san_pham        AS "ten_san_pham",
                SUM(cthd.so_luong)     AS "tong_so_luong_ban"
            FROM chi_tiet_hoa_don cthd
            JOIN hoa_don hd ON cthd.id_hoa_don = hd.id_hoa_don
            JOIN san_pham_chi_tiet spct ON cthd.id_san_pham_chi_tiet = spct.id_san_pham_chi_tiet
            JOIN san_pham sp ON spct.id_san_pham = sp.id_san_pham
            WHERE hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY sp.ma_san_pham, sp.ten_san_pham
            ORDER BY SUM(cthd.so_luong) DESC
            FETCH FIRST 3 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> sanPhamBanChay();

    @Query(value = """
            SELECT
                sp.ten_san_pham                      AS "ten_san_pham",
                SUM(cthd.so_luong)                   AS "tong_so_luong_ban",
                SUM(cthd.so_luong * cthd.don_gia)    AS "tong_doanh_thu"
            FROM chi_tiet_hoa_don cthd
            JOIN hoa_don hd ON cthd.id_hoa_don = hd.id_hoa_don
            JOIN san_pham_chi_tiet spct ON cthd.id_san_pham_chi_tiet = spct.id_san_pham_chi_tiet
            JOIN san_pham sp ON spct.id_san_pham = sp.id_san_pham
            WHERE hd.ngay_tao_hoa_don >= :startDate
              AND hd.ngay_tao_hoa_don <  :endDate + 1
              AND hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY sp.ma_san_pham, sp.ten_san_pham
            ORDER BY SUM(cthd.so_luong) DESC
            FETCH FIRST 3 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> sanPhamBanChayTheoNgay(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query(value = """
            SELECT
                hd.ma_hoa_don               AS "ma_hoa_don",
                kh.ten_khach_hang           AS "ten_khach_hang",
                hd.ngay_tao_hoa_don         AS "ngay_tao_hoa_don",
                hd.tong_tien                AS "tong_tien",
                hd.trang_thai_thanh_toan    AS "trang_thai_thanh_toan"
            FROM hoa_don hd
            LEFT JOIN khach_hang kh ON hd.id_khach_hang = kh.id_khach_hang
            ORDER BY hd.ngay_tao_hoa_don DESC
            FETCH FIRST 5 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> donHangMoiNhat();

    /** Doanh thu tung ngay trong thang hien tai (ngay khong co don van tra ve 0). */
    @Query(value = """
            WITH ngay AS (
                SELECT TRUNC(SYSDATE, 'MM') + (LEVEL - 1) start_date
                FROM dual
                CONNECT BY LEVEL <= TO_NUMBER(TO_CHAR(LAST_DAY(SYSDATE), 'DD'))
            )
            SELECT
                n.start_date                AS "start_date",
                NVL(SUM(hd.tong_tien), 0)   AS "tong_doanh_thu"
            FROM ngay n
            LEFT JOIN hoa_don hd
                   ON TRUNC(hd.ngay_tao_hoa_don) = n.start_date
                  AND hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY n.start_date
            ORDER BY n.start_date
            """, nativeQuery = true)
    List<Map<String, Object>> thongKeDoanhThuTheoNgay();

    /** Doanh thu tung thang tu thang 1 den thang hien tai. */
    @Query(value = """
            WITH thang AS (
                SELECT ADD_MONTHS(TRUNC(SYSDATE, 'YYYY'), LEVEL - 1) dau_thang
                FROM dual
                CONNECT BY LEVEL <= TO_NUMBER(TO_CHAR(SYSDATE, 'MM'))
            )
            SELECT
                TO_CHAR(t.dau_thang, 'YYYY-MM')   AS "thang",
                NVL(SUM(hd.tong_tien), 0)         AS "tong_doanh_thu"
            FROM thang t
            LEFT JOIN hoa_don hd
                   ON TRUNC(hd.ngay_tao_hoa_don, 'MM') = t.dau_thang
                  AND hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY TO_CHAR(t.dau_thang, 'YYYY-MM')
            ORDER BY 1
            """, nativeQuery = true)
    List<Map<String, Object>> thongKeDoanhThuTheoThang();

    /** So don bi huy / tra / that bai tung thang tu thang 1 den thang hien tai. */
    @Query(value = """
            WITH thang AS (
                SELECT ADD_MONTHS(TRUNC(SYSDATE, 'YYYY'), LEVEL - 1) dau_thang
                FROM dual
                CONNECT BY LEVEL <= TO_NUMBER(TO_CHAR(SYSDATE, 'MM'))
            )
            SELECT
                TO_CHAR(t.dau_thang, 'YYYY-MM')   AS "thang",
                COUNT(hd.id_hoa_don)              AS "so_don_bi_huy"
            FROM thang t
            LEFT JOIN hoa_don hd
                   ON TRUNC(hd.ngay_tao_hoa_don, 'MM') = t.dau_thang
                  AND hd.trang_thai_don_hang IN ('CANCELLED', 'RETURNS', 'FAILED')
            GROUP BY TO_CHAR(t.dau_thang, 'YYYY-MM')
            ORDER BY 1
            """, nativeQuery = true)
    List<Map<String, Object>> thongKeDonHuyTheoThang();

    @Query(value = """
            SELECT
                kh.ma_khach_hang        AS "ma_khach_hang",
                kh.ten_khach_hang       AS "ten_khach_hang",
                COUNT(hd.ma_hoa_don)    AS "so_lan_mua",
                SUM(hd.tong_tien)       AS "tong_doanh_thu"
            FROM hoa_don hd
            JOIN khach_hang kh ON hd.id_khach_hang = kh.id_khach_hang
            WHERE hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY kh.ma_khach_hang, kh.ten_khach_hang
            ORDER BY SUM(hd.tong_tien) DESC
            """, nativeQuery = true)
    List<Map<String, Object>> thongKeTheoKhachHang();

    @Query(value = """
            SELECT
                kh.ma_khach_hang    AS "ma_khach_hang",
                kh.ten_khach_hang   AS "ten_khach_hang",
                SUM(hd.tong_tien)   AS "tong_doanh_thu"
            FROM hoa_don hd
            JOIN khach_hang kh ON hd.id_khach_hang = kh.id_khach_hang
            WHERE hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY kh.ma_khach_hang, kh.ten_khach_hang
            ORDER BY SUM(hd.tong_tien) DESC
            FETCH FIRST 5 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> topKhachHangMuaNhieu();

    @Query(value = """
            SELECT
                kh.ma_khach_hang        AS "ma_khach_hang",
                kh.ten_khach_hang       AS "ten_khach_hang",
                COUNT(hd.ma_hoa_don)    AS "so_lan_mua",
                SUM(hd.tong_tien)       AS "tong_doanh_thu"
            FROM hoa_don hd
            JOIN khach_hang kh ON hd.id_khach_hang = kh.id_khach_hang
            WHERE hd.trang_thai_thanh_toan = 'COMPLETED'
            GROUP BY kh.ma_khach_hang, kh.ten_khach_hang
            ORDER BY COUNT(hd.ma_hoa_don) DESC
            FETCH FIRST 5 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> khachHangTrungThanh();

    @Query(value = """
            SELECT
                kh.ma_khach_hang    AS "ma_khach_hang",
                kh.ten_khach_hang   AS "ten_khach_hang",
                vd.diem_kha_dung    AS "tong_diem"
            FROM khach_hang kh
            JOIN vi_diem vd ON kh.id_khach_hang = vd.id_khach_hang
            WHERE vd.diem_kha_dung >= 1000
            ORDER BY vd.diem_kha_dung DESC
            """, nativeQuery = true)
    List<Map<String, Object>> khachHangHangCao();

    @Query(value = """
            SELECT COUNT(DISTINCT sp.id_san_pham)
            FROM chi_tiet_hoa_don cthd
            JOIN san_pham_chi_tiet spct ON cthd.id_san_pham_chi_tiet = spct.id_san_pham_chi_tiet
            JOIN san_pham sp ON spct.id_san_pham = sp.id_san_pham
            JOIN hoa_don hd ON cthd.id_hoa_don = hd.id_hoa_don
            WHERE hd.ngay_tao_hoa_don >= ?1 AND hd.ngay_tao_hoa_don < ?2
              AND hd.trang_thai_thanh_toan = 'COMPLETED'
            """, nativeQuery = true)
    long countSanPhamBanChay(Date startDate, Date endDate);

    @Query(value = """
            SELECT
                sp.ma_san_pham          AS "ma_san_pham",
                sp.ten_san_pham         AS "ten_san_pham",
                SUM(spct.so_luong)      AS "so_luong_ton_kho"
            FROM san_pham sp
            JOIN san_pham_chi_tiet spct ON sp.id_san_pham = spct.id_san_pham
            GROUP BY sp.ma_san_pham, sp.ten_san_pham
            HAVING SUM(spct.so_luong) >= 40
            ORDER BY SUM(spct.so_luong) DESC
            FETCH FIRST 5 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> sanPhamTonKhoNhieu();

    @Query(value = """
            SELECT
                sp.ma_san_pham          AS "ma_san_pham",
                sp.ten_san_pham         AS "ten_san_pham",
                SUM(spct.so_luong)      AS "tong_so_luong"
            FROM san_pham sp
            JOIN san_pham_chi_tiet spct ON sp.id_san_pham = spct.id_san_pham
            GROUP BY sp.ma_san_pham, sp.ten_san_pham
            HAVING SUM(spct.so_luong) <= 10
            ORDER BY SUM(spct.so_luong) ASC
            FETCH FIRST 5 ROWS ONLY
            """, nativeQuery = true)
    List<Map<String, Object>> sanPhamSapHetHang();

    @Query(value = "SELECT COUNT(*) FROM hoa_don", nativeQuery = true)
    Integer tongSoDonHang();

    @Query(value = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai_thanh_toan = 'PENDING'", nativeQuery = true)
    Integer donHangChuaXuLy();

    @Query(value = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai_thanh_toan = 'PAID'", nativeQuery = true)
    Integer donHangDaThanhToan();

    @Query(value = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai_don_hang = 'CANCELLED'", nativeQuery = true)
    Integer donHangBiHuy();

    @Query(value = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai_thanh_toan = 'REFUNDED'", nativeQuery = true)
    Integer donHangDaHoanTien();

    @Query(value = "SELECT COUNT(*) FROM hoa_don WHERE trang_thai_thanh_toan = 'COMPLETED'", nativeQuery = true)
    Integer donHangDaHoanTat();
}
