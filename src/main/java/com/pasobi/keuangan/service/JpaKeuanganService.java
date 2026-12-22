package com.pasobi.keuangan.service;

import com.pasobi.keuangan.model.*;
import com.pasobi.keuangan.repository.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Primary
@Transactional
public class JpaKeuanganService implements KeuanganService {

    private final TransaksiPemasukanRepository pemasukanRepo;
    private final TransaksiPengeluaranRepository pengeluaranRepo;
    private final PembelianBahanBakuRepository bahanBakuRepo;
    private final BiayaProduksiRepository produksiRepo;

    public JpaKeuanganService(TransaksiPemasukanRepository pemasukanRepo,
                              TransaksiPengeluaranRepository pengeluaranRepo,
                              PembelianBahanBakuRepository bahanBakuRepo,
                              BiayaProduksiRepository produksiRepo) {
        this.pemasukanRepo = pemasukanRepo;
        this.pengeluaranRepo = pengeluaranRepo;
        this.bahanBakuRepo = bahanBakuRepo;
        this.produksiRepo = produksiRepo;
    }

    private String generateNextId(String prefix, List<String> existingIds) {
        int maxNum = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix + "-")) {
                try {
                    int num = Integer.parseInt(id.substring(prefix.length() + 1));
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s-%03d", prefix, maxNum + 1);
    }

    // --- Pemasukan ---
    @Override
    @Transactional(readOnly = true)
    public List<TransaksiPemasukan> getAllPemasukan() {
        return pemasukanRepo.findAllByOrderByTanggalDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransaksiPemasukan> getPemasukanByPeriod(LocalDate start, LocalDate end) {
        return pemasukanRepo.findByPeriod(start, end);
    }

    @Override
    public TransaksiPemasukan addPemasukan(TransaksiPemasukan item) {
        if (item.getId() == null || item.getId().isBlank()) {
            List<String> ids = pemasukanRepo.findAll().stream().map(TransaksiPemasukan::getId).toList();
            item.setId(generateNextId("MSK", ids));
        }
        return pemasukanRepo.save(item);
    }

    @Override
    public void updatePemasukan(TransaksiPemasukan item) {
        if (item.getId() != null && pemasukanRepo.existsById(item.getId())) {
            pemasukanRepo.save(item);
        }
    }

    @Override
    public void deletePemasukan(String id) {
        if (pemasukanRepo.existsById(id)) {
            pemasukanRepo.deleteById(id);
        }
    }

    // --- Pengeluaran Operasional ---
    @Override
    @Transactional(readOnly = true)
    public List<TransaksiPengeluaran> getAllPengeluaran() {
        return pengeluaranRepo.findAllByOrderByTanggalDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransaksiPengeluaran> getPengeluaranByPeriod(LocalDate start, LocalDate end) {
        return pengeluaranRepo.findByPeriod(start, end);
    }

    @Override
    public TransaksiPengeluaran addPengeluaran(TransaksiPengeluaran item) {
        if (item.getId() == null || item.getId().isBlank()) {
            List<String> ids = pengeluaranRepo.findAll().stream().map(TransaksiPengeluaran::getId).toList();
            item.setId(generateNextId("KLR", ids));
        }
        return pengeluaranRepo.save(item);
    }

    @Override
    public void updatePengeluaran(TransaksiPengeluaran item) {
        if (item.getId() != null && pengeluaranRepo.existsById(item.getId())) {
            pengeluaranRepo.save(item);
        }
    }

    @Override
    public void deletePengeluaran(String id) {
        if (pengeluaranRepo.existsById(id)) {
            pengeluaranRepo.deleteById(id);
        }
    }

    // --- Pembelian Bahan Baku ---
    @Override
    @Transactional(readOnly = true)
    public List<PembelianBahanBaku> getAllBahanBaku() {
        return bahanBakuRepo.findAllByOrderByTanggalDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PembelianBahanBaku> getBahanBakuByPeriod(LocalDate start, LocalDate end) {
        return bahanBakuRepo.findByPeriod(start, end);
    }

    @Override
    public PembelianBahanBaku addBahanBaku(PembelianBahanBaku item) {
        if (item.getId() == null || item.getId().isBlank()) {
            List<String> ids = bahanBakuRepo.findAll().stream().map(PembelianBahanBaku::getId).toList();
            item.setId(generateNextId("BHN", ids));
        }
        item.recalculateTotal();
        return bahanBakuRepo.save(item);
    }

    @Override
    public void updateBahanBaku(PembelianBahanBaku item) {
        if (item.getId() != null && bahanBakuRepo.existsById(item.getId())) {
            item.recalculateTotal();
            bahanBakuRepo.save(item);
        }
    }

    @Override
    public void deleteBahanBaku(String id) {
        if (bahanBakuRepo.existsById(id)) {
            bahanBakuRepo.deleteById(id);
        }
    }

    // --- Biaya Produksi ---
    @Override
    @Transactional(readOnly = true)
    public List<BiayaProduksi> getAllBiayaProduksi() {
        return produksiRepo.findAllByOrderByTanggalDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BiayaProduksi> getBiayaProduksiByPeriod(LocalDate start, LocalDate end) {
        return produksiRepo.findByPeriod(start, end);
    }

    @Override
    public BiayaProduksi addBiayaProduksi(BiayaProduksi item) {
        if (item.getId() == null || item.getId().isBlank()) {
            List<String> ids = produksiRepo.findAll().stream().map(BiayaProduksi::getId).toList();
            item.setId(generateNextId("PRD", ids));
        }
        return produksiRepo.save(item);
    }

    @Override
    public void updateBiayaProduksi(BiayaProduksi item) {
        if (item.getId() != null && produksiRepo.existsById(item.getId())) {
            produksiRepo.save(item);
        }
    }

    @Override
    public void deleteBiayaProduksi(String id) {
        if (produksiRepo.existsById(id)) {
            produksiRepo.deleteById(id);
        }
    }

    // --- Ringkasan Keuangan ---
    @Override
    @Transactional(readOnly = true)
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