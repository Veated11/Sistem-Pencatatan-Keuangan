package com.pasobi.keuangan.model;

/**
 * Ringkasan perhitungan keuangan dan keuntungan bersih IKM Ondel-Ondel Pasobi.
 */
public class RingkasanKeuangan {
    private final double totalPemasukan;
    private final double totalPengeluaranOperasional;
    private final double totalPembelianBahanBaku;
    private final double totalBiayaProduksi;

    public RingkasanKeuangan(double totalPemasukan,
                             double totalPengeluaranOperasional,
                             double totalPembelianBahanBaku,
                             double totalBiayaProduksi) {
        this.totalPemasukan = totalPemasukan;
        this.totalPengeluaranOperasional = totalPengeluaranOperasional;
        this.totalPembelianBahanBaku = totalPembelianBahanBaku;
        this.totalBiayaProduksi = totalBiayaProduksi;
    }

    public double getTotalPemasukan() {
        return totalPemasukan;
    }

    public double getTotalPengeluaranOperasional() {
        return totalPengeluaranOperasional;
    }

    public double getTotalPembelianBahanBaku() {
        return totalPembelianBahanBaku;
    }

    public double getTotalBiayaProduksi() {
        return totalBiayaProduksi;
    }

    public double getTotalSemuaPengeluaran() {
        return totalPengeluaranOperasional + totalPembelianBahanBaku + totalBiayaProduksi;
    }

    public double getKeuntunganBersih() {
        return totalPemasukan - getTotalSemuaPengeluaran();
    }

    public double getMarginPersen() {
        if (totalPemasukan <= 0) {
            return 0;
        }
        return (getKeuntunganBersih() / totalPemasukan) * 100.0;
    }
}
