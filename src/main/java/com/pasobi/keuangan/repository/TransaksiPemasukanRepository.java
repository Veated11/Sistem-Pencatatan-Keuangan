package com.pasobi.keuangan.repository;

import com.pasobi.keuangan.model.TransaksiPemasukan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransaksiPemasukanRepository extends JpaRepository<TransaksiPemasukan, String> {
    List<TransaksiPemasukan> findAllByOrderByTanggalDesc();

    @Query("SELECT p FROM TransaksiPemasukan p WHERE (:start IS NULL OR p.tanggal >= :start) AND (:end IS NULL OR p.tanggal <= :end) ORDER BY p.tanggal DESC")
    List<TransaksiPemasukan> findByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);
}