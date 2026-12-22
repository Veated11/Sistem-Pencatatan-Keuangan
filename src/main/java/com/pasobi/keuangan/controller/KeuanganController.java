// KeuanganController.java
package com.pasobi.keuangan.controller;

import com.pasobi.keuangan.model.*;
import com.pasobi.keuangan.service.KeuanganService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class KeuanganController {

    private final KeuanganService service;

    public KeuanganController(KeuanganService service) {
        this.service = service;
    }

    // --- Ringkasan ---
    @GetMapping("/ringkasan")
    public RingkasanKeuangan getRingkasan(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.hitungRingkasan(start, end);
    }

    // --- Pemasukan ---
    @GetMapping("/pemasukan")
    public List<TransaksiPemasukan> getPemasukan(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return (start == null && end == null) ? service.getAllPemasukan() : service.getPemasukanByPeriod(start, end);
    }

    @PostMapping("/pemasukan")
    public TransaksiPemasukan addPemasukan(@RequestBody TransaksiPemasukan item) {
        return service.addPemasukan(item);
    }

    @PutMapping("/pemasukan/{id}")
    public ResponseEntity<Void> updatePemasukan(@PathVariable String id, @RequestBody TransaksiPemasukan item) {
        item.setId(id);
        service.updatePemasukan(item);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/pemasukan/{id}")
    public ResponseEntity<Void> deletePemasukan(@PathVariable String id) {
        service.deletePemasukan(id);
        return ResponseEntity.noContent().build();
    }

    // --- Pengeluaran ---
    @GetMapping("/pengeluaran")
    public List<TransaksiPengeluaran> getPengeluaran(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return (start == null && end == null) ? service.getAllPengeluaran() : service.getPengeluaranByPeriod(start, end);
    }

    @PostMapping("/pengeluaran")
    public TransaksiPengeluaran addPengeluaran(@RequestBody TransaksiPengeluaran item) {
        return service.addPengeluaran(item);
    }

    @PutMapping("/pengeluaran/{id}")
    public ResponseEntity<Void> updatePengeluaran(@PathVariable String id, @RequestBody TransaksiPengeluaran item) {
        item.setId(id);
        service.updatePengeluaran(item);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/pengeluaran/{id}")
    public ResponseEntity<Void> deletePengeluaran(@PathVariable String id) {
        service.deletePengeluaran(id);
        return ResponseEntity.noContent().build();
    }

    // --- Bahan Baku ---
    @GetMapping("/bahan-baku")
    public List<PembelianBahanBaku> getBahanBaku(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return (start == null && end == null) ? service.getAllBahanBaku() : service.getBahanBakuByPeriod(start, end);
    }

    @PostMapping("/bahan-baku")
    public PembelianBahanBaku addBahanBaku(@RequestBody PembelianBahanBaku item) {
        return service.addBahanBaku(item);
    }

    @PutMapping("/bahan-baku/{id}")
    public ResponseEntity<Void> updateBahanBaku(@PathVariable String id, @RequestBody PembelianBahanBaku item) {
        item.setId(id);
        service.updateBahanBaku(item);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/bahan-baku/{id}")
    public ResponseEntity<Void> deleteBahanBaku(@PathVariable String id) {
        service.deleteBahanBaku(id);
        return ResponseEntity.noContent().build();
    }

    // --- Biaya Produksi ---
    @GetMapping("/biaya-produksi")
    public List<BiayaProduksi> getBiayaProduksi(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return (start == null && end == null) ? service.getAllBiayaProduksi() : service.getBiayaProduksiByPeriod(start, end);
    }

    @PostMapping("/biaya-produksi")
    public BiayaProduksi addBiayaProduksi(@RequestBody BiayaProduksi item) {
        return service.addBiayaProduksi(item);
    }

    @PutMapping("/biaya-produksi/{id}")
    public ResponseEntity<Void> updateBiayaProduksi(@PathVariable String id, @RequestBody BiayaProduksi item) {
        item.setId(id);
        service.updateBiayaProduksi(item);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/biaya-produksi/{id}")
    public ResponseEntity<Void> deleteBiayaProduksi(@PathVariable String id) {
        service.deleteBiayaProduksi(id);
        return ResponseEntity.noContent().build();
    }
}