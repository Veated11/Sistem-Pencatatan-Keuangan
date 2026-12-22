package com.pasobi.keuangan.service;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import java.time.LocalDate;
import java.util.List;

/**
 * Kontrak layanan manajemen keuangan antara lapisan Front-End dan Back-End.
 * Tim Back-End cukup membuat implementasi interface ini (misalnya JdbcKeuanganService)
 * lalu menggantinya di MainApp tanpa mengubah kode UI.
 */
public interface KeuanganService {

    // --- Pemasukan ---
    List<TransaksiPemasukan> getAllPemasukan();
    List<TransaksiPemasukan> getPemasukanByPeriod(LocalDate start, LocalDate end);
    TransaksiPemasukan addPemasukan(TransaksiPemasukan item);
    void updatePemasukan(TransaksiPemasukan item);
    void deletePemasukan(String id);

    // --- Pengeluaran Operasional ---
    List<TransaksiPengeluaran> getAllPengeluaran();
    List<TransaksiPengeluaran> getPengeluaranByPeriod(LocalDate start, LocalDate end);
    TransaksiPengeluaran addPengeluaran(TransaksiPengeluaran item);
    void updatePengeluaran(TransaksiPengeluaran item);
    void deletePengeluaran(String id);

    // --- Pembelian Bahan Baku ---
    List<PembelianBahanBaku> getAllBahanBaku();
    List<PembelianBahanBaku> getBahanBakuByPeriod(LocalDate start, LocalDate end);
    PembelianBahanBaku addBahanBaku(PembelianBahanBaku item);
    void updateBahanBaku(PembelianBahanBaku item);
    void deleteBahanBaku(String id);

    // --- Biaya Produksi ---
    List<BiayaProduksi> getAllBiayaProduksi();
    List<BiayaProduksi> getBiayaProduksiByPeriod(LocalDate start, LocalDate end);
    BiayaProduksi addBiayaProduksi(BiayaProduksi item);
    void updateBiayaProduksi(BiayaProduksi item);
    void deleteBiayaProduksi(String id);

    // --- Perhitungan Keuntungan & Ringkasan ---
    RingkasanKeuangan hitungRingkasan(LocalDate start, LocalDate end);
}
