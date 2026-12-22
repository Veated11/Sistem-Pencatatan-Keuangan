package com.pasobi.keuangan.repository;

import com.pasobi.keuangan.model.TransaksiPengeluaran;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransaksiPengeluaranRepository extends JpaRepository<TransaksiPengeluaran, String> {
    List<TransaksiPengeluaran> findAllByOrderByTanggalDesc();

    @Query("SELECT p FROM TransaksiPengeluaran p WHERE (:start IS NULL OR p.tanggal >= :start) AND (:end IS NULL OR p.tanggal <= :end) ORDER BY p.tanggal DESC")
    List<TransaksiPengeluaran> findByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);
}