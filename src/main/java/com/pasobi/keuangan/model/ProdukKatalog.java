package com.pasobi.keuangan.model;

import java.util.List;
import java.util.Optional;

/**
 * Daftar produk Ondel-Ondel Pasobi beserta harga satuan (eceran) dan harga grosir.
 * Dipakai form Pemasukan agar harga terisi otomatis saat produk dipilih.
 * Untuk mengubah harga atau menambah produk, cukup edit daftar {@link #PRODUK} di bawah.
 */
public final class ProdukKatalog {

    /** Jenis harga yang bisa dipilih saat mencatat penjualan. */
    public enum JenisHarga {
        SATUAN("Satuan"),
        GROSIR("Grosir");

        private final String label;

        JenisHarga(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** Satu produk dalam katalog. */
    public record Produk(String nama, double hargaSatuan, double hargaGrosir) {
        public double harga(JenisHarga jenis) {
            return jenis == JenisHarga.GROSIR ? hargaGrosir : hargaSatuan;
        }
    }

    /** Kategori bebas untuk pemasukan di luar daftar produk (harga diisi manual). */
    public static final String LAINNYA = "Lainnya (isi harga manual)";

    public static final List<Produk> PRODUK = List.of(
            new Produk("Ondel-ondel Topeng 30 cm", 22_000, 18_000),
            new Produk("Ondel-ondel Sticker Besar 3D 30 cm", 17_000, 14_000),
            new Produk("Ondel-ondel Sticker Sedang 3D 25 cm", 15_000, 12_000),
            new Produk("Ondel-ondel Sticker Pasangan Kecil 3D 20 cm", 15_000, 12_000),
            new Produk("Ondel-ondel Topeng Tabung Mika 30 cm", 33_000, 28_000),
            new Produk("Ondel-ondel Botol Flanel 20 cm", 15_000, 12_000),
            new Produk("Ondel-ondel Botol Pasangan 20 cm", 15_000, 12_000),
            new Produk("Ondel-ondel Botol Mika Souvenir", 9_500, 8_000),
            new Produk("Ondel-ondel Botol Mika Tabung", 13_000, 10_000),
            new Produk("Bantal Ondel-ondel", 35_000, 25_000),
            new Produk("Ondel-ondel Kok", 11_000, 9_000)
    );

    private ProdukKatalog() {
    }

    public static Optional<Produk> cari(String nama) {
        if (nama == null) {
            return Optional.empty();
        }
        return PRODUK.stream().filter(p -> p.nama().equalsIgnoreCase(nama.trim())).findFirst();
    }
}
