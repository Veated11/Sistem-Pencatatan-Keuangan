package com.pasobi.keuangan.util;

import com.pasobi.keuangan.model.PembelianBahanBaku;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menghitung ringkasan stok per bahan baku dari seluruh riwayat pembelian.
 * Asumsi: aplikasi ini belum mencatat pemakaian/konsumsi bahan baku di produksi,
 * sehingga "stok saat ini" dihitung sebagai akumulasi jumlah pembelian per nama bahan.
 * Ambang batas minimum memakai nilai "Stok Minimum" terbaru yang pernah diisi untuk bahan itu.
 */
public final class StokHelper {

    private StokHelper() {
    }

    public static final class StokBahan {
        public final String namaBahan;
        public final String satuan;
        public final double totalStok;
        public final double stokMinimum;

        StokBahan(String namaBahan, String satuan, double totalStok, double stokMinimum) {
            this.namaBahan = namaBahan;
            this.satuan = satuan;
            this.totalStok = totalStok;
            this.stokMinimum = stokMinimum;
        }

        public boolean isMenipis() {
            return stokMinimum > 0 && totalStok < stokMinimum;
        }
    }

    public static List<StokBahan> hitungStok(List<PembelianBahanBaku> list) {
        Map<String, double[]> totals = new LinkedHashMap<>(); // [totalStok]
        Map<String, String> satuanMap = new LinkedHashMap<>();
        Map<String, double[]> minimumByTanggal = new LinkedHashMap<>(); // tracks latest threshold set

        for (PembelianBahanBaku b : list) {
            String key = b.getNamaBahan() == null ? "" : b.getNamaBahan().trim();
            if (key.isEmpty()) {
                continue;
            }
            totals.computeIfAbsent(key, k -> new double[]{0})[0] += b.getJumlah();
            satuanMap.putIfAbsent(key, b.getSatuan());
            if (b.getStokMinimum() > 0) {
                minimumByTanggal.put(key, new double[]{b.getStokMinimum()});
            }
        }

        List<StokBahan> result = new ArrayList<>();
        for (String nama : totals.keySet()) {
            double total = totals.get(nama)[0];
            double minimum = minimumByTanggal.containsKey(nama) ? minimumByTanggal.get(nama)[0] : 0;
            result.add(new StokBahan(nama, satuanMap.getOrDefault(nama, ""), total, minimum));
        }
        return result;
    }

    public static List<StokBahan> hitungStokMenipis(List<PembelianBahanBaku> list) {
        List<StokBahan> result = new ArrayList<>();
        for (StokBahan s : hitungStok(list)) {
            if (s.isMenipis()) {
                result.add(s);
            }
        }
        return result;
    }
}
