package org.example.websitetechworld.Repository;

import org.example.websitetechworld.Dto.Response.AdminResponse.AdminResponseHoaDon.TabHoaDonAdminResponse;
import org.example.websitetechworld.Entity.HoaDon;
import org.example.websitetechworld.Entity.LichSuHoaDon;
import org.example.websitetechworld.Enum.GiaoHang.TrangThaiGiaoHang;
import org.example.websitetechworld.Enum.HoaDon.TrangThaiThanhToan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LichSuHoaDonRepository extends JpaRepository<LichSuHoaDon,Integer> {
    Page<LichSuHoaDon> findByIdHoaDon_Id(Integer idHoaDon, Pageable pageable);

    @Query("SELECT ls FROM LichSuHoaDon ls WHERE ls.idHoaDon.id IN :hoaDonIds")
    List<LichSuHoaDon> findByIdHoaDon_IdIn(@Param("hoaDonIds") java.util.Collection<Integer> hoaDonIds);

    @Query("""
            SELECT new org.example.websitetechworld.Dto.Response.AdminResponse.AdminResponseHoaDon.TabHoaDonAdminResponse(
                hd.id
                , hd.maHoaDon
                , SUM (cthd.soLuong)
            ) FROM LichSuHoaDon lshd\s
			LEFT JOIN HoaDon hd\s
			ON lshd.idHoaDon.id = hd.id
			LEFT JOIN ChiTietHoaDon cthd ON cthd.idHoaDon.id = hd.id
			WHERE lshd.idNhanVien.id = :idNhanVien\s
                AND lshd.hanhDong = 'CREATE'
                AND hd.trangThaiThanhToan = 'PENDING'
                AND ( hd.isDelete != true or hd.isDelete is null )
			GROUP BY hd.id, hd.maHoaDon
""")
    List<TabHoaDonAdminResponse> findMaHoaDonPendingByNhanVien(@Param("idNhanVien") Integer idNhanVien);

    //count pending hoaDon created by 1 staff
    @Query("""
        select count(lshd) from LichSuHoaDon lshd
        join lshd.idNhanVien nv
        join lshd.idHoaDon hd
        where nv.id = ?1 and hd.trangThaiThanhToan = ?2 and ( hd.isDelete != true  or hd.isDelete is null )
        AND lshd.hanhDong = 'CREATE'
""")
    Integer countPendingHoaDonByNhanVien(Integer id, TrangThaiThanhToan trangThaiThanhToan);

    List<LichSuHoaDon> findByIdHoaDon(HoaDon idHoaDon);

    @Query("""
        SELECT lshd
        FROM LichSuHoaDon lshd
        WHERE lshd.idHoaDon.id = :idHoaDon
          AND lshd.hanhDong = 'COMPLETE'
          AND lshd.thoiGianThayDoi <= :twoDaysAgo
    """)
    LichSuHoaDon checkDateReturnProduct(@Param("idHoaDon") Integer idHoaDon,
                                        @Param("twoDaysAgo") LocalDate twoDaysAgo);
}
