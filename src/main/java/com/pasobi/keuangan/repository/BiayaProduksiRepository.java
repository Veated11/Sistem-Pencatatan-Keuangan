package com.pasobi.keuangan.repository;

import com.pasobi.keuangan.model.BiayaProduksi;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BiayaProduksiRepository extends JpaRepository<BiayaProduksi, String> {
    List<BiayaProduksi> findAllByOrderByTanggalDesc();

    @Query("SELECT b FROM BiayaProduksi b WHERE (:start IS NULL OR b.tanggal >= :start) AND (:end IS NULL OR b.tanggal <= :end) ORDER BY b.tanggal DESC")
    List<BiayaProduksi> findByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);
}