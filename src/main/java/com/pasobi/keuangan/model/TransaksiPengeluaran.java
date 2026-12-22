package com.pasobi.keuangan.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "transaksi_pengeluaran")
public class TransaksiPengeluaran {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(nullable = false, length = 100)
    private String kategori;

    @Column(nullable = false, length = 150)
    private String penerima;

    @Column(nullable = false)
    private double nominal;

    @Column(name = "metode_pembayaran", nullable = false, length = 50)
    private String metodePembayaran;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    public TransaksiPengeluaran() {
    }

    public TransaksiPengeluaran(String id, LocalDate tanggal, String kategori, String penerima,
                                double nominal, String metodePembayaran, String keterangan) {
        this.id = id;
        this.tanggal = tanggal;
        this.kategori = kategori;
        this.penerima = penerima;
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

    public String getPenerima() {
        return penerima;
    }

    public void setPenerima(String penerima) {
        this.penerima = penerima;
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
