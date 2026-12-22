package com.pasobi.keuangan.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "pembelian_bahan_baku")
public class PembelianBahanBaku {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "nama_bahan", nullable = false, length = 150)
    private String namaBahan;

    @Column(nullable = false, length = 150)
    private String supplier;

    @Column(nullable = false)
    private double jumlah;

    @Column(nullable = false, length = 30)
    private String satuan;

    @Column(name = "harga_satuan", nullable = false)
    private double hargaSatuan;

    @Column(name = "total_harga", nullable = false)
    private double totalHarga;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    /** Ambang batas stok minimum untuk bahan ini (opsional, null/0 = tidak diatur). Dipakai untuk peringatan stok menipis.
     * Dibiarkan nullable (bukan primitive) karena kolom ini baru dan baris lama di database tidak memilikinya. */
    @Column(name = "stok_minimum")
    private Double stokMinimum;

    public PembelianBahanBaku() {
    }

    public PembelianBahanBaku(String id, LocalDate tanggal, String namaBahan, String supplier,
                              double jumlah, String satuan, double hargaSatuan, String keterangan) {
        this(id, tanggal, namaBahan, supplier, jumlah, satuan, hargaSatuan, keterangan, 0);
    }

    public PembelianBahanBaku(String id, LocalDate tanggal, String namaBahan, String supplier,
                              double jumlah, String satuan, double hargaSatuan, String keterangan,
                              double stokMinimum) {
        this.id = id;
        this.tanggal = tanggal;
        this.namaBahan = namaBahan;
        this.supplier = supplier;
        this.jumlah = jumlah;
        this.satuan = satuan;
        this.hargaSatuan = hargaSatuan;
        this.totalHarga = jumlah * hargaSatuan;
        this.keterangan = keterangan;
        this.stokMinimum = stokMinimum;
    }

    @PrePersist
    @PreUpdate
    
    public void recalculateTotal() {
        this.totalHarga = this.jumlah * this.hargaSatuan;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public double getJumlah() {
        return jumlah;
    }

    public void setJumlah(double jumlah) {
        this.jumlah = jumlah;
        recalculateTotal();
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
        recalculateTotal();
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public double getStokMinimum() {
        return stokMinimum != null ? stokMinimum : 0;
    }

    public void setStokMinimum(double stokMinimum) {
        this.stokMinimum = stokMinimum;
    }
}
