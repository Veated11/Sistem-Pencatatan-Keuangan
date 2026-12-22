package com.pasobi.keuangan.repository;

import com.pasobi.keuangan.model.PembelianBahanBaku;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PembelianBahanBakuRepository extends JpaRepository<PembelianBahanBaku, String> {
    List<PembelianBahanBaku> findAllByOrderByTanggalDesc();

    @Query("SELECT b FROM PembelianBahanBaku b WHERE (:start IS NULL OR b.tanggal >= :start) AND (:end IS NULL OR b.tanggal <= :end) ORDER BY b.tanggal DESC")
    List<PembelianBahanBaku> findByPeriod(@Param("start") LocalDate start, @Param("end") LocalDate end);
}