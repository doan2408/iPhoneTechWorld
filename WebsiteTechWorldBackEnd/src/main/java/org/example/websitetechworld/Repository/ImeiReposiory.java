package org.example.websitetechworld.Repository;

import jakarta.validation.constraints.Size;
import org.example.websitetechworld.Entity.Imei;
import org.example.websitetechworld.Entity.SanPhamChiTiet;
import org.example.websitetechworld.Enum.Imei.TrangThaiImei;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ImeiReposiory extends JpaRepository<Imei, Integer> {
    @Query(value = "SELECT * FROM imei WHERE id_san_pham_chi_tiet = :idSpct AND trang_thai_imei = :trangThai ORDER BY id_imei FETCH FIRST :limit ROWS ONLY", nativeQuery = true)
    List<Imei> findTopByIdSanPhamChiTietAndTrangThaiImei(@Param("idSpct") Integer idSpct, @Param("trangThai") String trangThai, @Param("limit") int limit);

    Imei findBySoImei(String soImei);
    List<Imei> findAllBySoImeiIn(List<String> soImeis);
    List<Imei> findBySoImeiIn(List<String> soImeis);

    @Query("SELECT imei FROM Imei imei WHERE " +
            "LOWER(imei.soImei) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(imei.trangThaiImei) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Imei> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(i) FROM Imei i WHERE COALESCE(i.soImei, '') = COALESCE(:soImei, '')")
    Integer countSoImei(@Param("soImei") String soImei);

//    @Query("SELECT COUNT(i) FROM Imei i WHERE COALESCE(i.soImei2, '') = COALESCE(:soImei2, '')")
//    Integer countSoImei2(@Param("soImei2") String soImei2);

    @Transactional
    @Modifying
    @Query("DELETE FROM Imei imei WHERE imei.idSanPhamChiTiet = :sanPhamChiTiet")
    void deleteByIdSanPhamChiTiet(SanPhamChiTiet sanPhamChiTiet);

    @Modifying
    @Query("DELETE FROM Imei i WHERE i.idSanPhamChiTiet.id = :chiTietId")
    void deleteByIdSanPhamChiTietId(Integer chiTietId);


    boolean existsBySoImei(String soImei);

    @Query(value = """
    SELECT CASE WHEN COUNT(*) > 0 THEN 1 ELSE 0 END
    FROM imei
    WHERE so_imei = :soImei
      AND id_san_pham_chi_tiet <> :chiTietId
""", nativeQuery = true)
    Integer existsBySoImeiExceptChiTietId(@Param("soImei") String soImei,
                                          @Param("chiTietId") Integer chiTietId);


    Page<Imei> findByIdSanPhamChiTiet_IdAndTrangThaiImei(Integer idSanPhamChiTiet, TrangThaiImei trangThaiImei, Pageable pageable);

    List<Imei> findByIdSanPhamChiTiet_Id(Integer idSanPhamChiTiet);

    Optional<Imei> findBySoImeiAndIdSanPhamChiTiet_Id(String soImei, Integer idSanPhamChiTiet);

    int countByIdSanPhamChiTiet(SanPhamChiTiet chiTiet);

    @Query(value = "select count(m) from Imei m " +
            "join m.idSanPhamChiTiet spct " +
            "where m.trangThaiImei = :trangThaiImei and m.idSanPhamChiTiet.id = :idSpct")
    Integer soLuongImei(@Param("trangThaiImei") TrangThaiImei trangThaiImei, @Param("idSpct") Integer idSpct);

    int countByIdSanPhamChiTietIdAndTrangThaiImeiNot(Integer idSanPhamChiTiet, TrangThaiImei trangThaiImei);

    Page<Imei> findByIdSanPhamChiTiet_IdAndTrangThaiImeiAndSoImeiContainingIgnoreCase(Integer idSanPhamChiTietId, TrangThaiImei trangThaiImei, @Size(max = 70) String soImei, Pageable pageable);
}
