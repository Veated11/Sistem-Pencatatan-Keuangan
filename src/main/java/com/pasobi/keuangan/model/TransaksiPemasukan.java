package com.pasobi.keuangan.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "transaksi_pemasukan")
public class TransaksiPemasukan {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(nullable = false, length = 100)
    private String kategori;

    @Column(name = "sumber_pelanggan", nullable = false, length = 150)
    private String sumberPelanggan;

    @Column(nullable = false)
    private int jumlah;

    @Column(nullable = false)
    private double nominal;

    @Column(name = "metode_pembayaran", nullable = false, length = 50)
    private String metodePembayaran;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    public TransaksiPemasukan() {
    }

    public TransaksiPemasukan(String id, LocalDate tanggal, String kategori, String sumberPelanggan,
                              int jumlah, double nominal, String metodePembayaran, String keterangan) {
        this.id = id;
        this.tanggal = tanggal;
        this.kategori = kategori;
        this.sumberPelanggan = sumberPelanggan;
        this.jumlah = jumlah;
        this.nominal = nominal;
        this.metodePembayaran = metodePembayaran;
        this.keterangan = keterangan;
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

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getSumberPelanggan() {
        return sumberPelanggan;
    }

    public void setSumberPelanggan(String sumberPelanggan) {
        this.sumberPelanggan = sumberPelanggan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getNominal() {
        return nominal;
    }

    public void setNominal(double nominal) {
        this.nominal = nominal;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
