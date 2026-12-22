# Sistem Manajemen Keuangan — IKM Ondel-Ondel Pasobi (Front-End Java Swing)

Aplikasi desktop berbasis **Java Swing (Apache NetBeans)** untuk modul **2. Manajemen Keuangan** pada **IKM Ondel-Ondel Pasobi**.

## Fitur yang Tersedia
1. **Dashboard & Perhitungan Keuntungan** (`DashboardPanel`)
   - Ringkasan Total Pemasukan, Total Pengeluaran & Biaya, Keuntungan Bersih, dan Margin (%).
   - Grafik perbandingan arus keuangan (Java2D).
   - Rincian formula perhitungan laba rugi dan aktivitas transaksi terbaru.
2. **Pencatatan Pemasukan** (`PemasukanPanel`)
   - CRUD lengkap (Tambah, Ubah, Hapus, Reset, Pencarian) untuk penjualan Ondel-Ondel, sewa pentas, miniatur, topeng Betawi, dll.
3. **Pencatatan Pengeluaran** (`PengeluaranPanel`)
   - CRUD lengkap pengeluaran operasional (listrik/air, transportasi, sewa workshop, promosi, perawatan alat).
4. **Pencatatan Pembelian Bahan Baku** (`BahanBakuPanel`)
   - CRUD pembelian bahan baku (bambu, rotan, kain batik/satin, cat, ijuk, kembang kelapa) dengan kalkulasi otomatis `Total Harga = Qty × Harga Satuan`.
5. **Pencatatan Biaya Produksi** (`BiayaProduksiPanel`)
   - CRUD biaya produksi (upah pengrajin, jahit kostum, finishing) dengan kalkulasi otomatis `Biaya / Unit`.
6. **Laporan Keuangan & Cetak Excel (.xlsx)** (`LaporanPanel` & `ExcelExporter`)
   - Filter periode tanggal, pratinjau laporan multi-tab, dan **Export ke Microsoft Excel (.xlsx)** 5 sheet (Ringkasan Laba Rugi, Pemasukan, Pengeluaran Umum, Pembelian Bahan Baku, Biaya Produksi) tanpa library eksternal tambahan.

## Cara Membuka & Menjalankan di Apache NetBeans
1. Buka **Apache NetBeans**.
2. Pilih menu **File -> Open Project...**
3. Arahkan ke folder `KeuanganPasobi` lalu klik **Open Project**.
4. Klik tombol **Run Project** (ikon Play hijau atau tekan `F6`).

## Panduan Integrasi untuk Tim Back-End
Semua tampilan Front-End mengakses data melalui interface:
`src/main/java/com/pasobi/keuangan/service/KeuanganService.java`

Saat ini aplikasi memakai `MockKeuanganService` (data awal in-memory agar UI langsung bisa diuji/didemokan).
Untuk menghubungkan ke database (MySQL/PostgreSQL/SQLite):
1. Buat class baru, misalnya `JdbcKeuanganService implements KeuanganService`.
2. Ganti satu baris di `MainApp.java`:
   ```java
   KeuanganService service = new JdbcKeuanganService();
   ```
Seluruh kode UI di `ui/` tidak perlu diubah.
