package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.ui.components.ModernTableHelper;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.PageHeroBanner;
import com.pasobi.keuangan.ui.components.SummaryCard;
import com.pasobi.keuangan.util.CurrencyFormatter;
import com.pasobi.keuangan.util.ExcelExporter;
import com.pasobi.keuangan.util.PdfExporter;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Laporan Keuangan & Cetak Export Excel (.xlsx) IKM Ondel-Ondel Pasobi.
 */
public class LaporanPanel extends JPanel {

    private final KeuanganService service;

    private final PageHeroBanner heroBanner;
    private final JCheckBox chkSemuaPeriode = new JCheckBox("Tampilkan Semua Periode", true);
    private final JTextField txtDari = ThemeColors.createTextField();
    private final JTextField txtSampai = ThemeColors.createTextField();

    private final SummaryCard cardMasuk = new SummaryCard("Pemasukan Periode", "Rp 0", "Total Pemasukan",
            ThemeColors.SUCCESS, NavIcon.Type.MASUK);
    private final SummaryCard cardKeluar = new SummaryCard("Total Pengeluaran", "Rp 0", "Ops + Bahan + Produksi",
            ThemeColors.DANGER, NavIcon.Type.KELUAR);
    private final SummaryCard cardLaba = new SummaryCard("Keuntungan Bersih", "Rp 0", "Laba / Rugi",
            new Color(15, 118, 110), NavIcon.Type.TREND);
    private final SummaryCard cardMargin = new SummaryCard("Margin Laba", "0.0%", "Persentase Profit",
            ThemeColors.ACCENT_GOLD, NavIcon.Type.LAPORAN);

    private final DefaultTableModel modelLabaRugi;
    private final DefaultTableModel modelPemasukan;
    private final DefaultTableModel modelPengeluaran;
    private final DefaultTableModel modelBahan;
    private final DefaultTableModel modelProduksi;

    public LaporanPanel(KeuanganService service) {
        this.service = service;

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        JButton btnExportExcel = ThemeColors.createSuccessButton(
                "Export Excel (.xlsx)",
                new NavIcon(NavIcon.Type.EXCEL, 16, Color.WHITE)
        );
        btnExportExcel.setPreferredSize(new Dimension(185, 38));
        btnExportExcel.addActionListener(e -> handleExportExcel());

        JButton btnExportPdf = ThemeColors.createDangerButton("Export PDF");
        btnExportPdf.setPreferredSize(new Dimension(130, 38));
        btnExportPdf.addActionListener(e -> handleExportPdf());

        JPanel exportBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        exportBox.setOpaque(false);
        exportBox.add(btnExportPdf);
        exportBox.add(btnExportExcel);

        heroBanner = new PageHeroBanner(
                "PELAPORAN & TATA KELOLA  ·  DOKUMEN RESMI",
                "Pusat Laporan Keuangan & Ekspor Dokumen",
                "Rekapitulasi laba rugi siap unduh ke Microsoft Excel (.xlsx) 5 Sheet dan PDF resmi",
                ThemeColors.ACCENT_GOLD,
                NavIcon.Type.LAPORAN,
                exportBox,
                "Unduh dokumen laporan resmi sesuai periode filter:"
        );

        // Top Filter Bar Card
        JPanel filterCard = ThemeColors.createAccentedCardPanel(ThemeColors.ACCENT_GOLD);
        filterCard.setLayout(new BorderLayout(12, 0));
        filterCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        filterLeft.setOpaque(false);

        chkSemuaPeriode.setOpaque(false);
        chkSemuaPeriode.setFont(ThemeColors.FONT_BODY_BOLD);
        chkSemuaPeriode.setForeground(ThemeColors.TEXT_PRIMARY);
        txtDari.setPreferredSize(new Dimension(118, 34));
        txtSampai.setPreferredSize(new Dimension(118, 34));
        txtDari.setText(CurrencyFormatter.formatDateInput(LocalDate.now().withDayOfMonth(1)));
        txtSampai.setText(CurrencyFormatter.formatDateInput(LocalDate.now()));
        txtDari.setEnabled(false);
        txtSampai.setEnabled(false);

        JButton btnTerapkan = ThemeColors.createSecondaryButton("Terapkan Filter");
        chkSemuaPeriode.addActionListener(e -> {
            boolean custom = !chkSemuaPeriode.isSelected();
            txtDari.setEnabled(custom);
            txtSampai.setEnabled(custom);
            if (!custom) {
                refreshData();
            }
        });
        btnTerapkan.addActionListener(e -> refreshData());

        filterLeft.add(chkSemuaPeriode);
        filterLeft.add(ThemeColors.createFieldLabel("Dari:"));
        filterLeft.add(txtDari);
        filterLeft.add(ThemeColors.createFieldLabel("Sampai:"));
        filterLeft.add(txtSampai);
        filterLeft.add(btnTerapkan);

        JLabel filterHint = new JLabel("Format tanggal: yyyy-MM-dd");
        filterHint.setFont(ThemeColors.FONT_CAPTION);
        filterHint.setForeground(ThemeColors.TEXT_MUTED);

        filterCard.add(filterLeft, BorderLayout.CENTER);
        filterCard.add(filterHint, BorderLayout.EAST);

        // KPI Summary Row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));
        kpiGrid.setPreferredSize(new Dimension(0, 136));
        kpiGrid.add(cardMasuk);
        kpiGrid.add(cardKeluar);
        kpiGrid.add(cardLaba);
        kpiGrid.add(cardMargin);

        // Tabbed Preview
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(ThemeColors.FONT_BODY_BOLD);
        tabs.setBackground(Color.WHITE);

        modelLabaRugi = nonEditableModel("Komponen Keuangan", "Jumlah Transaksi", "Total Nominal", "Keterangan");
        modelPemasukan = nonEditableModel("ID", "Tanggal", "Produk / Kategori", "Pelanggan", "Qty", "Nominal", "Metode", "Keterangan");
        modelPengeluaran = nonEditableModel("ID", "Tanggal", "Kategori", "Penerima", "Nominal", "Metode", "Keterangan");
        modelBahan = nonEditableModel("ID", "Tanggal", "Nama Bahan", "Supplier", "Qty", "Satuan", "Harga Satuan", "Total Harga", "Keterangan");
        modelProduksi = nonEditableModel("ID", "Tanggal", "Jenis Biaya", "Unit", "Total Biaya", "Biaya / Unit", "PJ", "Catatan");

        tabs.addTab("Ringkasan Laba Rugi", wrapTable(modelLabaRugi, false, -1, 1, 2));
        tabs.addTab("Detail Pemasukan", wrapTable(modelPemasukan, true, 6, 4, 5));
        tabs.addTab("Detail Pengeluaran", wrapTable(modelPengeluaran, true, 5, 4));
        tabs.addTab("Detail Bahan Baku", wrapTable(modelBahan, true, -1, 4, 6, 7));
        tabs.addTab("Detail Biaya Produksi", wrapTable(modelProduksi, true, -1, 3, 4, 5));

        JPanel tabCard = ThemeColors.createCardPanel();
        tabCard.setLayout(new BorderLayout(0, 10));
        tabCard.setPreferredSize(new Dimension(0, 390));
        JLabel lblPrev = ThemeColors.createSectionTitle("Pratinjau Dokumen Laporan (Siap Cetak ke Excel 5 Sheet & PDF)");
        tabCard.add(lblPrev, BorderLayout.NORTH);
        tabCard.add(tabs, BorderLayout.CENTER);

        add(ThemeColors.wrapScrollablePage(heroBanner, filterCard, kpiGrid, tabCard), BorderLayout.CENTER);

        refreshData();
    }

    private DefaultTableModel nonEditableModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JScrollPane wrapTable(DefaultTableModel model, boolean hasIdBadge, int paymentCol, int... rightCols) {
        JTable table = new JTable(model);
        ModernTableHelper.styleTable(table, rightCols);
        if (hasIdBadge) {
            ModernTableHelper.applyIdCodeRenderer(table, 0);
        }
        if (paymentCol >= 0) {
            ModernTableHelper.applyPaymentBadgeRenderer(table, paymentCol);
        }
        JScrollPane sp = new JScrollPane(table);
        ThemeColors.styleScrollPane(sp);
        return sp;
    }

    private LocalDate[] getSelectedPeriod() {
        if (chkSemuaPeriode.isSelected()) {
            return new LocalDate[]{null, null};
        }
        LocalDate start = CurrencyFormatter.parseDate(txtDari.getText());
        LocalDate end = CurrencyFormatter.parseDate(txtSampai.getText());
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Tanggal 'Sampai' tidak boleh lebih kecil dari tanggal 'Dari'.");
        }
        return new LocalDate[]{start, end};
    }

    public final void refreshData() {
        try {
            LocalDate[] period = getSelectedPeriod();
            LocalDate start = period[0];
            LocalDate end = period[1];

            List<TransaksiPemasukan> pemasukan = service.getPemasukanByPeriod(start, end);
            List<TransaksiPengeluaran> pengeluaran = service.getPengeluaranByPeriod(start, end);
            List<PembelianBahanBaku> bahan = service.getBahanBakuByPeriod(start, end);
            List<BiayaProduksi> produksi = service.getBiayaProduksiByPeriod(start, end);
            RingkasanKeuangan r = service.hitungRingkasan(start, end);
            int totalData = pemasukan.size() + pengeluaran.size() + bahan.size() + produksi.size();
            heroBanner.updateStats(totalData + " Data Periode", null);

            cardMasuk.updateData(CurrencyFormatter.formatRupiah(r.getTotalPemasukan()),
                    pemasukan.size() + " transaksi", ThemeColors.TEXT_PRIMARY);
            cardKeluar.updateData(CurrencyFormatter.formatRupiah(r.getTotalSemuaPengeluaran()),
                    (pengeluaran.size() + bahan.size() + produksi.size()) + " transaksi biaya", ThemeColors.TEXT_PRIMARY);

            double laba = r.getKeuntunganBersih();
            Color labaColor = laba >= 0 ? new Color(15, 118, 110) : ThemeColors.DANGER;
            cardLaba.setAccentColor(labaColor);
            cardLaba.updateData(CurrencyFormatter.formatRupiah(laba),
                    laba >= 0 ? "Status: Laba Bersih" : "Status: Rugi", labaColor);
            cardMargin.updateData(String.format("%.2f%%", r.getMarginPersen()),
                    "Margin keuntungan", ThemeColors.TEXT_PRIMARY);

            // Isi tabel Laba Rugi
            modelLabaRugi.setRowCount(0);
            modelLabaRugi.addRow(new Object[]{"(+) Total Pemasukan", pemasukan.size(),
                    CurrencyFormatter.formatRupiah(r.getTotalPemasukan()), "Penjualan produk & pesanan Pasobi"});
            modelLabaRugi.addRow(new Object[]{"(-) Pengeluaran Operasional", pengeluaran.size(),
                    CurrencyFormatter.formatRupiah(r.getTotalPengeluaranOperasional()), "Kebutuhan Ondel-Ondel, packing, ekspedisi & promosi"});
            modelLabaRugi.addRow(new Object[]{"(-) Pembelian Bahan Baku", bahan.size(),
                    CurrencyFormatter.formatRupiah(r.getTotalPembelianBahanBaku()), "Bambu, kain, cat, ijuk, kembang kelapa"});
            modelLabaRugi.addRow(new Object[]{"(-) Biaya Produksi", produksi.size(),
                    CurrencyFormatter.formatRupiah(r.getTotalBiayaProduksi()), "Upah pengrajin, jahit, finishing"});
            modelLabaRugi.addRow(new Object[]{"TOTAL SELURUH PENGELUARAN & BIAYA",
                    pengeluaran.size() + bahan.size() + produksi.size(),
                    CurrencyFormatter.formatRupiah(r.getTotalSemuaPengeluaran()), "Akumulasi seluruh pos biaya"});
            modelLabaRugi.addRow(new Object[]{"(=) KEUNTUNGAN / LABA BERSIH", "-",
                    CurrencyFormatter.formatRupiah(laba),
                    String.format("Margin %.2f%% (%s)", r.getMarginPersen(), laba >= 0 ? "LABA" : "RUGI")});

            modelPemasukan.setRowCount(0);
            for (TransaksiPemasukan p : pemasukan) {
                modelPemasukan.addRow(new Object[]{
                        p.getId(), CurrencyFormatter.formatDate(p.getTanggal()), p.getKategori(),
                        p.getSumberPelanggan(), p.getJumlah(), CurrencyFormatter.formatRupiah(p.getNominal()),
                        p.getMetodePembayaran(), p.getKeterangan()
                });
            }

            modelPengeluaran.setRowCount(0);
            for (TransaksiPengeluaran p : pengeluaran) {
                modelPengeluaran.addRow(new Object[]{
                        p.getId(), CurrencyFormatter.formatDate(p.getTanggal()), p.getKategori(),
                        p.getPenerima(), CurrencyFormatter.formatRupiah(p.getNominal()),
                        p.getMetodePembayaran(), p.getKeterangan()
                });
            }

            modelBahan.setRowCount(0);
            for (PembelianBahanBaku b : bahan) {
                modelBahan.addRow(new Object[]{
                        b.getId(), CurrencyFormatter.formatDate(b.getTanggal()), b.getNamaBahan(),
                        b.getSupplier(), CurrencyFormatter.formatPlainNumber(b.getJumlah()), b.getSatuan(),
                        CurrencyFormatter.formatRupiah(b.getHargaSatuan()),
                        CurrencyFormatter.formatRupiah(b.getTotalHarga()), b.getKeterangan()
                });
            }

            modelProduksi.setRowCount(0);
            for (BiayaProduksi pr : produksi) {
                modelProduksi.addRow(new Object[]{
                        pr.getId(), CurrencyFormatter.formatDate(pr.getTanggal()),
                        pr.getJenisBiaya(), pr.getJumlahUnit(), CurrencyFormatter.formatRupiah(pr.getTotalBiaya()),
                        CurrencyFormatter.formatRupiah(pr.getBiayaPerUnit()), pr.getPenanggungJawab(), pr.getCatatan()
                });
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Filter Periode", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleExportExcel() {
        try {
            LocalDate[] period = getSelectedPeriod();
            LocalDate start = period[0];
            LocalDate end = period[1];

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan Laporan Keuangan Excel (.xlsx)");
            chooser.setFileFilter(new FileNameExtensionFilter("Microsoft Excel Workbook (*.xlsx)", "xlsx"));
            String defaultName = "Laporan_Keuangan_OndelOndel_Pasobi_" + LocalDate.now() + ".xlsx";
            chooser.setSelectedFile(new File(defaultName));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".xlsx")) {
                target = new File(target.getParentFile(), target.getName() + ".xlsx");
            }

            List<TransaksiPemasukan> pemasukan = service.getPemasukanByPeriod(start, end);
            List<TransaksiPengeluaran> pengeluaran = service.getPengeluaranByPeriod(start, end);
            List<PembelianBahanBaku> bahan = service.getBahanBakuByPeriod(start, end);
            List<BiayaProduksi> produksi = service.getBiayaProduksiByPeriod(start, end);
            RingkasanKeuangan ringkasan = service.hitungRingkasan(start, end);

            ExcelExporter.exportLaporanKeuangan(target, start, end, ringkasan,
                    pemasukan, pengeluaran, bahan, produksi);

            int openNow = JOptionPane.showConfirmDialog(this,
                    "Laporan Excel berhasil dibuat di:\n" + target.getAbsolutePath()
                            + "\n\nApakah Anda ingin membuka file Excel sekarang?",
                    "Export Excel Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(target);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengekspor Excel: " + ex.getMessage(),
                    "Error Export", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportPdf() {
        try {
            LocalDate[] period = getSelectedPeriod();
            LocalDate start = period[0];
            LocalDate end = period[1];

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan Laporan Keuangan PDF");
            chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
            String defaultName = "Laporan_Keuangan_OndelOndel_Pasobi_" + LocalDate.now() + ".pdf";
            chooser.setSelectedFile(new File(defaultName));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".pdf")) {
                target = new File(target.getParentFile(), target.getName() + ".pdf");
            }

            List<TransaksiPemasukan> pemasukan = service.getPemasukanByPeriod(start, end);
            List<TransaksiPengeluaran> pengeluaran = service.getPengeluaranByPeriod(start, end);
            List<PembelianBahanBaku> bahan = service.getBahanBakuByPeriod(start, end);
            List<BiayaProduksi> produksi = service.getBiayaProduksiByPeriod(start, end);
            RingkasanKeuangan ringkasan = service.hitungRingkasan(start, end);

            PdfExporter.exportLaporanKeuangan(target, start, end, ringkasan,
                    pemasukan, pengeluaran, bahan, produksi);

            int openNow = JOptionPane.showConfirmDialog(this,
                    "Laporan PDF berhasil dibuat di:\n" + target.getAbsolutePath()
                            + "\n\nApakah Anda ingin membuka file PDF sekarang?",
                    "Export PDF Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(target);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengekspor PDF: " + ex.getMessage(),
                    "Error Export", JOptionPane.ERROR_MESSAGE);
        }
    }
}
