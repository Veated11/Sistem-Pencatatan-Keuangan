package com.pasobi.keuangan.service;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementasi sementara (in-memory) dengan data awal realistis IKM Ondel-Ondel Pasobi
 * agar Front-End dapat langsung dijalankan, diuji, dan didemonstrasikan.
 */
public class MockKeuanganService implements KeuanganService {

    private final List<TransaksiPemasukan> pemasukanList = new ArrayList<>();
    private final List<TransaksiPengeluaran> pengeluaranList = new ArrayList<>();
    private final List<PembelianBahanBaku> bahanBakuList = new ArrayList<>();
    private final List<BiayaProduksi> biayaProduksiList = new ArrayList<>();

    private int seqMasuk = 1;
    private int seqKeluar = 1;
    private int seqBahan = 1;
    private int seqProduksi = 1;

    public MockKeuanganService() {
        restoreBackupData();
    }

    /** Memuat kembali transaksi dari workbook cadangan 2026-12-03 untuk pengujian. */
    private void restoreBackupData() {
        LocalDate tanggalBackup = LocalDate.of(2026, 12, 3);

        pemasukanList.add(new TransaksiPemasukan("MSK-002", tanggalBackup,
                "Produk 1 - Best Seller", "PT. Yamaha", 10, 250000,
                "Tunai", "Langganan"));
        pemasukanList.add(new TransaksiPemasukan("MSK-003", tanggalBackup,
                "Produk 1 - Best Seller", "UJI - Toko Demo", 2, 75000,
                "Tunai", "UJI transaksi pemasukan"));

        pengeluaranList.add(new TransaksiPengeluaran("KLR-001", tanggalBackup,
                "Transportasi & Kirim", "UJI - Vendor", 25000,
                "QRIS", "UJI pengeluaran"));

        bahanBakuList.add(new PembelianBahanBaku("BHN-001", tanggalBackup,
                "UJI - Kain", "UJI - Toko Bahan", 2, "Kg", 20000,
                "UJI pembelian bahan"));

        biayaProduksiList.add(new BiayaProduksi("PRD-001", tanggalBackup, "Tenaga Harian Lepas", 2, 140000,
                "UJI", "UJI biaya produksi"));

        // Lanjutkan nomor ID setelah ID tertinggi yang dipulihkan.
        seqMasuk = 4;
        seqKeluar = 2;
        seqBahan = 2;
        seqProduksi = 2;
    }

    private void seedInitialData() {
        LocalDate now = LocalDate.now();
        LocalDate mStart = now.withDayOfMonth(1);

        // Sample Pemasukan IKM Ondel-Ondel Pasobi
        addPemasukan(new TransaksiPemasukan(null, mStart.plusDays(1), "Penjualan Ondel-Ondel",
                "Sanggar Betawi Kemayoran", 2, 7500000, "Transfer Bank", "Sepasang Ondel-Ondel ukuran 2,2 meter"));
        addPemasukan(new TransaksiPemasukan(null, mStart.plusDays(4), "Sewa / Pentas",
                "Festival Kuliner Jakarta Timur", 1, 3200000, "QRIS", "Paket pentas arak-arakan 2 jam"));
        addPemasukan(new TransaksiPemasukan(null, mStart.plusDays(8), "Penjualan Miniatur & Souvenir",
                "Toko Oleh-Oleh Setu Babakan", 25, 2500000, "Tunai", "25 pcs miniatur Ondel-Ondel 30cm"));
        addPemasukan(new TransaksiPemasukan(null, mStart.plusDays(12), "Penjualan Topeng Betawi",
                "Ibu Ratna - Dekorasi Cafe", 6, 1800000, "Transfer Bank", "Topeng Ondel-Ondel fiberglass warna cerah"));

        // Sample Pengeluaran Operasional
        addPengeluaran(new TransaksiPengeluaran(null, mStart.plusDays(2), "Listrik & Air",
                "PLN & PDAM Workshop", 450000, "Transfer Bank", "Tagihan listrik bengkel produksi"));
        addPengeluaran(new TransaksiPengeluaran(null, mStart.plusDays(5), "Transportasi & Kirim",
                "Jasa Angkut Pickup", 600000, "Tunai", "Pengiriman sepasang Ondel-Ondel ke Kemayoran"));
        addPengeluaran(new TransaksiPengeluaran(null, mStart.plusDays(9), "Promosi & Pemasaran",
                "Cetak Banner & Iklan Sosial", 300000, "QRIS", "Promosi paket pentas dan souvenir"));

        // Sample Pembelian Bahan Baku
        addBahanBaku(new PembelianBahanBaku(null, mStart.plusDays(0), "Bambu Petung & Rotan Anyam",
                "UD Bambu Jaya Bekasi", 20, "Batang", 45000, "Bahan rangka badan Ondel-Ondel"));
        addBahanBaku(new PembelianBahanBaku(null, mStart.plusDays(1), "Kain Satin & Batik Betawi",
                "Toko Kain Tanah Abang", 18, "Meter", 65000, "Bahan baju & selendang Ondel-Ondel"));
        addBahanBaku(new PembelianBahanBaku(null, mStart.plusDays(3), "Cat Akrilik & Resin Wajah",
                "TB Warna Abadi", 8, "Kaleng", 95000, "Cat merah, putih, emas untuk topeng"));
        addBahanBaku(new PembelianBahanBaku(null, mStart.plusDays(6), "Ijuk & Kembang Kelapa",
                "Pengrajin Ijuk Depok", 12, "Ikat", 40000, "Rambut ijuk dan hiasan kembang kelapa"));

        // Sample Biaya Produksi
        addBiayaProduksi(new BiayaProduksi(null, mStart.plusDays(2), "Upah Pengrajin Rangka", 2, 1200000, "Bang Maman", "Anyaman rangka dan dudukan kepala"));
        addBiayaProduksi(new BiayaProduksi(null, mStart.plusDays(4), "Jahit Kostum & Aksesoris", 2, 750000, "Mpok Siti", "Jahit kebaya, pangsi, dan selempang"));
        addBiayaProduksi(new BiayaProduksi(null, mStart.plusDays(7), "Pengecatan & Finishing", 25, 850000, "Tim Pasobi", "Pengecatan detail wajah dan vernis"));
    }

    private boolean withinPeriod(LocalDate date, LocalDate start, LocalDate end) {
        if (date == null) {
            return false;
        }
        boolean afterStart = (start == null) || !date.isBefore(start);
        boolean beforeEnd = (end == null) || !date.isAfter(end);
        return afterStart && beforeEnd;
    }

    // --- Pemasukan ---
    @Override
    public List<TransaksiPemasukan> getAllPemasukan() {
        return pemasukanList.stream()
                .sorted(Comparator.comparing(TransaksiPemasukan::getTanggal).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<TransaksiPemasukan> getPemasukanByPeriod(LocalDate start, LocalDate end) {
        return getAllPemasukan().stream()
                .filter(p -> withinPeriod(p.getTanggal(), start, end))
                .collect(Collectors.toList());
    }

    @Override
    public TransaksiPemasukan addPemasukan(TransaksiPemasukan item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(String.format("MSK-%03d", seqMasuk++));
        }
        pemasukanList.add(item);
        return item;
    }

    @Override
    public void updatePemasukan(TransaksiPemasukan item) {
        for (int i = 0; i < pemasukanList.size(); i++) {
            if (pemasukanList.get(i).getId().equals(item.getId())) {
                pemasukanList.set(i, item);
                return;
            }
        }
    }

    @Override
    public void deletePemasukan(String id) {
        pemasukanList.removeIf(p -> p.getId().equals(id));
    }

    // --- Pengeluaran ---
    @Override
    public List<TransaksiPengeluaran> getAllPengeluaran() {
        return pengeluaranList.stream()
                .sorted(Comparator.comparing(TransaksiPengeluaran::getTanggal).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<TransaksiPengeluaran> getPengeluaranByPeriod(LocalDate start, LocalDate end) {
        return getAllPengeluaran().stream()
                .filter(p -> withinPeriod(p.getTanggal(), start, end))
                .collect(Collectors.toList());
    }

    @Override
    public TransaksiPengeluaran addPengeluaran(TransaksiPengeluaran item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(String.format("KLR-%03d", seqKeluar++));
        }
        pengeluaranList.add(item);
        return item;
    }

    @Override
    public void updatePengeluaran(TransaksiPengeluaran item) {
        for (int i = 0; i < pengeluaranList.size(); i++) {
            if (pengeluaranList.get(i).getId().equals(item.getId())) {
                pengeluaranList.set(i, item);
                return;
            }
        }
    }

    @Override
    public void deletePengeluaran(String id) {
        pengeluaranList.removeIf(p -> p.getId().equals(id));
    }

    // --- Bahan Baku ---
    @Override
    public List<PembelianBahanBaku> getAllBahanBaku() {
        return bahanBakuList.stream()
                .sorted(Comparator.comparing(PembelianBahanBaku::getTanggal).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<PembelianBahanBaku> getBahanBakuByPeriod(LocalDate start, LocalDate end) {
        return getAllBahanBaku().stream()
                .filter(b -> withinPeriod(b.getTanggal(), start, end))
                .collect(Collectors.toList());
    }

    @Override
    public PembelianBahanBaku addBahanBaku(PembelianBahanBaku item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(String.format("BHN-%03d", seqBahan++));
        }
        item.recalculateTotal();
        bahanBakuList.add(item);
        return item;
    }

    @Override
    public void updateBahanBaku(PembelianBahanBaku item) {
        item.recalculateTotal();
        for (int i = 0; i < bahanBakuList.size(); i++) {
            if (bahanBakuList.get(i).getId().equals(item.getId())) {
                bahanBakuList.set(i, item);
                return;
            }
        }
    }

    @Override
    public void deleteBahanBaku(String id) {
        bahanBakuList.removeIf(b -> b.getId().equals(id));
    }

    // --- Biaya Produksi ---
    @Override
    public List<BiayaProduksi> getAllBiayaProduksi() {
        return biayaProduksiList.stream()
                .sorted(Comparator.comparing(BiayaProduksi::getTanggal).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<BiayaProduksi> getBiayaProduksiByPeriod(LocalDate start, LocalDate end) {
        return getAllBiayaProduksi().stream()
                .filter(b -> withinPeriod(b.getTanggal(), start, end))
                .collect(Collectors.toList());
    }

    @Override
    public BiayaProduksi addBiayaProduksi(BiayaProduksi item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(String.format("PRD-%03d", seqProduksi++));
        }
        biayaProduksiList.add(item);
        return item;
    }

    @Override
    public void updateBiayaProduksi(BiayaProduksi item) {
        for (int i = 0; i < biayaProduksiList.size(); i++) {
            if (biayaProduksiList.get(i).getId().equals(item.getId())) {
                biayaProduksiList.set(i, item);
                return;
            }
        }
    }

    @Override
    public void deleteBiayaProduksi(String id) {
        biayaProduksiList.removeIf(b -> b.getId().equals(id));
    }

    // --- Perhitungan Keuntungan ---
    @Override
    public RingkasanKeuangan hitungRingkasan(LocalDate start, LocalDate end) {
        double totalMasuk = getPemasukanByPeriod(start, end).stream()
                .mapToDouble(TransaksiPemasukan::getNominal).sum();
        double totalKeluar = getPengeluaranByPeriod(start, end).stream()
                .mapToDouble(TransaksiPengeluaran::getNominal).sum();
        double totalBahan = getBahanBakuByPeriod(start, end).stream()
                .mapToDouble(PembelianBahanBaku::getTotalHarga).sum();
        double totalProd = getBiayaProduksiByPeriod(start, end).stream()
                .mapToDouble(BiayaProduksi::getTotalBiaya).sum();

        return new RingkasanKeuangan(totalMasuk, totalKeluar, totalBahan, totalProd);
    }
}
