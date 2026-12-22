package com.pasobi.keuangan.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "biaya_produksi")
public class BiayaProduksi {

    @Id
    @Column(length = 20)
    private String id;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "jenis_biaya", nullable = false, length = 100)
    private String jenisBiaya;

    @Column(name = "jumlah_unit", nullable = false)
    private int jumlahUnit;

    @Column(name = "total_biaya", nullable = false)
    private double totalBiaya;

    @Column(name = "penanggung_jawab", nullable = false, length = 100)
    private String penanggungJawab;

    @Column(columnDefinition = "TEXT")
    private String catatan;

    public BiayaProduksi() {
    }

    public BiayaProduksi(String id, LocalDate tanggal, String jenisBiaya,
                         int jumlahUnit, double totalBiaya, String penanggungJawab, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jenisBiaya = jenisBiaya;
        this.jumlahUnit = jumlahUnit;
        this.totalBiaya = totalBiaya;
        this.penanggungJawab = penanggungJawab;
        this.catatan = catatan;
    }

    @Transient
    public double getBiayaPerUnit() {
        return jumlahUnit <= 0 ? 0 : totalBiaya / jumlahUnit;
    }

    public String getId() { 
        return id; }
    
    public void setId(String id) { 
        this.id = id; }
    
    public LocalDate getTanggal() { 
        return tanggal; }
    
    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal; }
    
    public String getJenisBiaya() {
        return jenisBiaya; }
    
    public void setJenisBiaya(String jenisBiaya) {
        this.jenisBiaya = jenisBiaya; }
    
    public int getJumlahUnit() { 
        return jumlahUnit; }
    
    public void setJumlahUnit(int jumlahUnit) { 
        this.jumlahUnit = jumlahUnit; }
    
    public double getTotalBiaya() { 
        return totalBiaya; }
    
    public void setTotalBiaya(double totalBiaya) { 
        this.totalBiaya = totalBiaya; }
    
    public String getPenanggungJawab() { 
        return penanggungJawab; }
    
    public void setPenanggungJawab(String penanggungJawab) {
        this.penanggungJawab = penanggungJawab; }
    
    public String getCatatan() {
        return catatan; }
    
    public void setCatatan(String catatan) {
        this.catatan = catatan; }
    
}