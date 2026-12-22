package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.BiayaProduksi;
import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.model.TransaksiPemasukan;
import com.pasobi.keuangan.model.TransaksiPengeluaran;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.ui.components.EmptyStateTableWrapper;
import com.pasobi.keuangan.ui.components.ModernTableHelper;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.PageHeroBanner;
import com.pasobi.keuangan.ui.components.ProfitChartPanel;
import com.pasobi.keuangan.ui.components.SummaryCard;
import com.pasobi.keuangan.ui.components.TrendChartPanel;
import com.pasobi.keuangan.util.CurrencyFormatter;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Dashboard Eksekutif & Ringkasan Keuntungan IKM Ondel-Ondel Pasobi
 * bergaya portal web perusahaan modern.
 */
public class DashboardPanel extends JPanel {

    private final KeuanganService service;
    private final Consumer<String> navigator;

    private final PageHeroBanner heroBanner;
    private final JComboBox<String> cbPeriode;
    private final SummaryCard cardPemasukan;
    private final SummaryCard cardPengeluaranTotal;
    private final SummaryCard cardKeuntungan;
    private final SummaryCard cardMargin;

    private final ProfitChartPanel chartPanel;
    private final TrendChartPanel trendChartPanel = new TrendChartPanel();
    private final RatioBar ratioBar = new RatioBar();
    private final JLabel lblValMasuk = new JLabel();
    private final JLabel lblValOperasional = new JLabel();
    private final JLabel lblValBahan = new JLabel();
    private final JLabel lblValProduksi = new JLabel();
    private final JLabel lblValLabaBersih = new JLabel();

    private final DefaultTableModel recentTableModel;
    private final JScrollPane dashboardScroll;
    private JPanel responsiveMiddleGrid;
    private JPanel responsiveKpiGrid;
    private boolean narrowLayout;

    public DashboardPanel(KeuanganService service, Consumer<String> navigator) {
        this.service = service;
        this.navigator = navigator;

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        // --- Kontrol Filter & CTA untuk Hero Banner Korporat ---
        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBox.setOpaque(false);
        filterBox.add(ThemeColors.createFieldLabel("Periode:"));
        cbPeriode = ThemeColors.createComboBox(new String[]{
                "Semua Periode", "Bulan Ini", "30 Hari Terakhir", "7 Hari Terakhir"
        });
        cbPeriode.setPreferredSize(new Dimension(156, 36));
        cbPeriode.addActionListener(e -> refreshData());

        JButton btnCatatCepat = ThemeColors.createPrimaryButton("+ Catat Pemasukan");
        btnCatatCepat.addActionListener(e -> navigator.accept("PEMASUKAN"));

        filterBox.add(cbPeriode);
        filterBox.add(btnCatatCepat);

        heroBanner = new PageHeroBanner(
                "IKHTISAR EKSEKUTIF  ·  DIVISI KEUANGAN & PRODUKSI",
                "Pusat Kendali Keuangan Perusahaan",
                "Ringkasan kinerja arus kas, struktur biaya produksi, dan laba bersih IKM Ondel-Ondel Pasobi",
                ThemeColors.BRAND_PRIMARY,
                NavIcon.Type.DASHBOARD,
                filterBox,
                "Filter periode analisis & pencatatan cepat:"
        );

        // --- Konten Utama yang Dapat Digulir ---
        JPanel centerPanel = new ScrollableDashboardPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));

        heroBanner.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        centerPanel.add(heroBanner);
        centerPanel.add(Box.createVerticalStrut(16));

        // 1. KPI Cards Row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));
        kpiGrid.setPreferredSize(new Dimension(0, 136));
        responsiveKpiGrid = kpiGrid;

        cardPemasukan = new SummaryCard("Total Pemasukan", "Rp 0", "Uang masuk usaha",
                ThemeColors.SUCCESS, NavIcon.Type.MASUK);
        cardPengeluaranTotal = new SummaryCard("Total Pengeluaran", "Rp 0", "Ops + Bahan + Produksi",
                ThemeColors.DANGER, NavIcon.Type.KELUAR);
        cardKeuntungan = new SummaryCard("Keuntungan Bersih", "Rp 0", "Pemasukan dikurangi biaya",
                new Color(15, 118, 110), NavIcon.Type.TREND);
        cardMargin = new SummaryCard("Margin Keuntungan", "0.0%", "Persentase laba bersih",
                ThemeColors.ACCENT_GOLD, NavIcon.Type.LAPORAN);

        kpiGrid.add(cardPemasukan);
        kpiGrid.add(cardPengeluaranTotal);
        kpiGrid.add(cardKeuntungan);
        kpiGrid.add(cardMargin);

        centerPanel.add(kpiGrid);
        centerPanel.add(Box.createVerticalStrut(16));

        // 2. Chart + Breakdown Perhitungan Keuntungan Row
        JPanel middleGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        middleGrid.setOpaque(false);
        middleGrid.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        middleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 305));
        middleGrid.setPreferredSize(new Dimension(0, 305));
        responsiveMiddleGrid = middleGrid;

        // Kiri: Kartu Grafik Komparasi
        JPanel chartCard = ThemeColors.createCardPanel();
        chartCard.setLayout(new BorderLayout(0, 8));
        JPanel chartHead = new JPanel(new BorderLayout());
        chartHead.setOpaque(false);
        JLabel lblChartTitle = ThemeColors.createSectionTitle("Komparasi Arus Kas & Pos Biaya");
        JLabel lblChartSub = new JLabel("Perbandingan nilai pemasukan terhadap masing-masing komponen pengeluaran");
        lblChartSub.setFont(ThemeColors.FONT_CAPTION);
        lblChartSub.setForeground(ThemeColors.TEXT_SECONDARY);
        chartHead.add(lblChartTitle, BorderLayout.NORTH);
        chartHead.add(lblChartSub, BorderLayout.SOUTH);
        chartCard.add(chartHead, BorderLayout.NORTH);
        chartPanel = new ProfitChartPanel();
        chartCard.add(chartPanel, BorderLayout.CENTER);

        // Kanan: Kartu Rincian Formula Laba Bersih
        JPanel breakdownCard = ThemeColors.createCardPanel();
        breakdownCard.setLayout(new BorderLayout(0, 10));

        JPanel breakHead = new JPanel();
        breakHead.setOpaque(false);
        breakHead.setLayout(new BoxLayout(breakHead, BoxLayout.Y_AXIS));
        JLabel lblBreakTitle = ThemeColors.createSectionTitle("Struktur Perhitungan Laba Bersih");
        JLabel lblBreakSub = new JLabel("Kalkulasi otomatis berdasarkan seluruh transaksi yang tercatat di database");
        lblBreakSub.setFont(ThemeColors.FONT_CAPTION);
        lblBreakSub.setForeground(ThemeColors.TEXT_SECONDARY);
        lblBreakSub.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 8));
        breakHead.add(lblBreakTitle);
        breakHead.add(lblBreakSub);
        breakdownCard.add(breakHead, BorderLayout.NORTH);

        JPanel breakCenter = new JPanel(new BorderLayout(0, 10));
        breakCenter.setOpaque(false);

        JPanel rowsPanel = new JPanel(new GridBagLayout());
        rowsPanel.setOpaque(false);
        addFormulaRow(rowsPanel, 0, "(+) Total Pemasukan Usaha", lblValMasuk, ThemeColors.SUCCESS, false);
        addFormulaRow(rowsPanel, 1, "(-) Pengeluaran Operasional", lblValOperasional, ThemeColors.DANGER, false);
        addFormulaRow(rowsPanel, 2, "(-) Pembelian Bahan Baku", lblValBahan, ThemeColors.WARNING, false);
        addFormulaRow(rowsPanel, 3, "(-) Biaya Produksi", lblValProduksi, ThemeColors.INFO, false);

        GridBagConstraints sepGbc = new GridBagConstraints();
        sepGbc.gridx = 0;
        sepGbc.gridy = 4;
        sepGbc.gridwidth = 2;
        sepGbc.fill = GridBagConstraints.HORIZONTAL;
        sepGbc.insets = new Insets(6, 0, 6, 0);
        rowsPanel.add(new JSeparator(), sepGbc);

        addFormulaRow(rowsPanel, 5, "(=) Keuntungan / Laba Bersih", lblValLabaBersih, ThemeColors.TEXT_PRIMARY, true);

        breakCenter.add(rowsPanel, BorderLayout.CENTER);
        breakCenter.add(ratioBar, BorderLayout.SOUTH);
        breakdownCard.add(breakCenter, BorderLayout.CENTER);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickActions.setOpaque(false);
        JButton btnQuickKeluar = ThemeColors.createSecondaryButton("+ Pengeluaran");
        btnQuickKeluar.addActionListener(e -> navigator.accept("PENGELUARAN"));
        JButton btnQuickBahan = ThemeColors.createSecondaryButton("+ Bahan Baku");
        btnQuickBahan.addActionListener(e -> navigator.accept("BAHAN_BAKU"));
        JButton btnQuickExcel = ThemeColors.createDarkButton("Pusat Laporan");
        btnQuickExcel.addActionListener(e -> navigator.accept("LAPORAN"));
        quickActions.add(btnQuickKeluar);
        quickActions.add(btnQuickBahan);
        quickActions.add(btnQuickExcel);
        breakdownCard.add(quickActions, BorderLayout.SOUTH);

        middleGrid.add(chartCard);
        middleGrid.add(breakdownCard);
        centerPanel.add(middleGrid);
        centerPanel.add(Box.createVerticalStrut(16));

        // 2b. Monthly Trend Chart Card
        JPanel trendCard = ThemeColors.createCardPanel();
        trendCard.setLayout(new BorderLayout(0, 8));
        trendCard.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        trendCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 276));
        trendCard.setPreferredSize(new Dimension(0, 276));
        JPanel trendHead = new JPanel(new BorderLayout());
        trendHead.setOpaque(false);
        JLabel lblTrendTitle = ThemeColors.createSectionTitle("Tren Kinerja Bulanan (6 Bulan Terakhir)");
        JLabel lblTrendSub = new JLabel("Perbandingan tren uang masuk terhadap akumulasi biaya usaha per bulan");
        lblTrendSub.setFont(ThemeColors.FONT_CAPTION);
        lblTrendSub.setForeground(ThemeColors.TEXT_SECONDARY);
        trendHead.add(lblTrendTitle, BorderLayout.NORTH);
        trendHead.add(lblTrendSub, BorderLayout.SOUTH);
        trendCard.add(trendHead, BorderLayout.NORTH);
        trendCard.add(trendChartPanel, BorderLayout.CENTER);
        centerPanel.add(trendCard);
        centerPanel.add(Box.createVerticalStrut(16));

        // 3. Recent Activity Table Card
        JPanel recentCard = ThemeColors.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 12));
        recentCard.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        recentCard.setPreferredSize(new Dimension(0, 285));
        recentCard.setMinimumSize(new Dimension(0, 225));

        JPanel recentHead = new JPanel(new BorderLayout());
        recentHead.setOpaque(false);
        JLabel lblRecent = ThemeColors.createSectionTitle("Jurnal Aktivitas Transaksi Terbaru");
        JLabel lblRecentHint = new JLabel("12 catatan transaksi terbaru");
        lblRecentHint.setFont(ThemeColors.FONT_CAPTION);
        lblRecentHint.setForeground(ThemeColors.TEXT_SECONDARY);
        lblRecentHint.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 4));
        recentHead.add(lblRecent, BorderLayout.WEST);
        recentHead.add(lblRecentHint, BorderLayout.EAST);
        recentCard.add(recentHead, BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(
                new String[]{"Kode ID", "Tanggal", "Modul Transaksi", "Rincian Keterangan", "Nominal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentTableModel);
        ModernTableHelper.styleTable(recentTable, 4);
        ModernTableHelper.applyIdCodeRenderer(recentTable, 0);
        ModernTableHelper.applyModuleBadgeRenderer(recentTable, 2);
        ModernTableHelper.applySignedAmountRenderer(recentTable, 4);

        JScrollPane scroll = new JScrollPane(recentTable);
        ThemeColors.styleScrollPane(scroll);
        recentCard.add(EmptyStateTableWrapper.wrap(recentTable, scroll,
                NavIcon.Type.DASHBOARD,
                "Belum ada aktivitas transaksi tercatat",
                "Mulai catat pemasukan, pengeluaran, bahan baku, atau biaya produksi untuk melihat aktivitas terkini."), BorderLayout.CENTER);

        centerPanel.add(recentCard);

        dashboardScroll = new JScrollPane(centerPanel);
        dashboardScroll.setBorder(BorderFactory.createEmptyBorder());
        dashboardScroll.getViewport().setBackground(ThemeColors.BG_MAIN);
        dashboardScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ThemeColors.styleScrollBar(dashboardScroll.getVerticalScrollBar());
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(24);
        dashboardScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout(dashboardScroll.getViewport().getExtentSize().width);
            }
        });
        add(dashboardScroll, BorderLayout.CENTER);
        javax.swing.SwingUtilities.invokeLater(() ->
                updateResponsiveLayout(dashboardScroll.getViewport().getExtentSize().width));

        refreshData();
    }

    private void updateResponsiveLayout(int availableWidth) {
        boolean useNarrowLayout = availableWidth > 0 && availableWidth < 960;
        if (useNarrowLayout == narrowLayout) {
            return;
        }
        narrowLayout = useNarrowLayout;

        if (narrowLayout) {
            responsiveKpiGrid.setLayout(new GridLayout(2, 2, 12, 12));
            responsiveKpiGrid.setPreferredSize(new Dimension(0, 280));
            responsiveKpiGrid.setMinimumSize(new Dimension(0, 280));
            responsiveKpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

            responsiveMiddleGrid.setLayout(new GridLayout(2, 1, 0, 14));
            responsiveMiddleGrid.setPreferredSize(new Dimension(0, 620));
            responsiveMiddleGrid.setMinimumSize(new Dimension(0, 620));
            responsiveMiddleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 620));
        } else {
            responsiveKpiGrid.setLayout(new GridLayout(1, 4, 16, 0));
            responsiveKpiGrid.setPreferredSize(new Dimension(0, 136));
            responsiveKpiGrid.setMinimumSize(new Dimension(0, 136));
            responsiveKpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));

            responsiveMiddleGrid.setLayout(new GridLayout(1, 2, 16, 0));
            responsiveMiddleGrid.setPreferredSize(new Dimension(0, 305));
            responsiveMiddleGrid.setMinimumSize(new Dimension(0, 305));
            responsiveMiddleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 305));
        }
        responsiveKpiGrid.revalidate();
        responsiveMiddleGrid.revalidate();
        dashboardScroll.getViewport().revalidate();
        dashboardScroll.getViewport().repaint();
    }

    private static class ScrollableDashboardPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL
                    ? Math.max(24, visibleRect.height - 24)
                    : Math.max(24, visibleRect.width - 24);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public void scrollToTop() {
        dashboardScroll.getVerticalScrollBar().setValue(0);
    }

    private void addFormulaRow(JPanel panel, int row, String labelText, JLabel valueLabel, Color valColor, boolean bold) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(4, 2, 4, 4);

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(bold ? new Font("Segoe UI", Font.BOLD, 14) : ThemeColors.FONT_BODY);
        lbl.setForeground(bold ? ThemeColors.TEXT_PRIMARY : new Color(63, 63, 70));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 1, 10));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        valueLabel.setFont(bold ? new Font("Segoe UI", Font.BOLD, 15) : ThemeColors.FONT_BODY_BOLD);
        valueLabel.setForeground(valColor);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 1, 6));
        panel.add(valueLabel, gbc);
    }

    private void refreshTrendChart() {
        int monthsBack = 5;
        YearMonth currentMonth = YearMonth.from(LocalDate.now());
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MMM yy");

        List<TransaksiPemasukan> semuaPemasukan = service.getAllPemasukan();
        List<TransaksiPengeluaran> semuaPengeluaran = service.getAllPengeluaran();
        List<PembelianBahanBaku> semuaBahan = service.getAllBahanBaku();
        List<BiayaProduksi> semuaProduksi = service.getAllBiayaProduksi();

        List<TrendChartPanel.MonthPoint> points = new ArrayList<>();
        for (int i = monthsBack; i >= 0; i--) {
            YearMonth ym = currentMonth.minusMonths(i);
            double totalMasuk = semuaPemasukan.stream()
                    .filter(x -> YearMonth.from(x.getTanggal()).equals(ym))
                    .mapToDouble(TransaksiPemasukan::getNominal).sum();
            double totalKeluar = semuaPengeluaran.stream()
                    .filter(x -> YearMonth.from(x.getTanggal()).equals(ym))
                    .mapToDouble(TransaksiPengeluaran::getNominal).sum();
            totalKeluar += semuaBahan.stream()
                    .filter(x -> YearMonth.from(x.getTanggal()).equals(ym))
                    .mapToDouble(PembelianBahanBaku::getTotalHarga).sum();
            totalKeluar += semuaProduksi.stream()
                    .filter(x -> YearMonth.from(x.getTanggal()).equals(ym))
                    .mapToDouble(BiayaProduksi::getTotalBiaya).sum();
            points.add(new TrendChartPanel.MonthPoint(ym.format(labelFmt), totalMasuk, totalKeluar));
        }
        trendChartPanel.setData(points);
    }

    public final void refreshData() {
        LocalDate end = LocalDate.now();
        LocalDate start = null;
        String sel = (String) cbPeriode.getSelectedItem();
        if ("Bulan Ini".equals(sel)) {
            start = end.withDayOfMonth(1);
        } else if ("30 Hari Terakhir".equals(sel)) {
            start = end.minusDays(30);
        } else if ("7 Hari Terakhir".equals(sel)) {
            start = end.minusDays(7);
        } else {
            end = null;
        }

        List<TransaksiPemasukan> pemasukan = service.getPemasukanByPeriod(start, end);
        List<TransaksiPengeluaran> pengeluaran = service.getPengeluaranByPeriod(start, end);
        List<PembelianBahanBaku> bahan = service.getBahanBakuByPeriod(start, end);
        List<BiayaProduksi> produksi = service.getBiayaProduksiByPeriod(start, end);

        int totalCount = pemasukan.size() + pengeluaran.size() + bahan.size() + produksi.size();
        heroBanner.updateStats(totalCount + " Total Transaksi", null);

        RingkasanKeuangan r = service.hitungRingkasan(start, end);
        refreshTrendChart();
        cardPemasukan.updateData(
                CurrencyFormatter.formatRupiah(r.getTotalPemasukan()),
                pemasukan.size() + " transaksi masuk",
                ThemeColors.TEXT_PRIMARY
        );
        cardPengeluaranTotal.updateData(
                CurrencyFormatter.formatRupiah(r.getTotalSemuaPengeluaran()),
                (pengeluaran.size() + bahan.size() + produksi.size()) + " transaksi biaya",
                ThemeColors.TEXT_PRIMARY
        );

        double laba = r.getKeuntunganBersih();
        Color labaColor = laba >= 0 ? new Color(15, 118, 110) : ThemeColors.DANGER;
        cardKeuntungan.setAccentColor(labaColor);
        cardKeuntungan.updateData(
                CurrencyFormatter.formatRupiah(laba),
                laba >= 0 ? "Kondisi usaha laba / seimbang" : "Pengeluaran melebihi masuk",
                labaColor
        );

        cardMargin.updateData(
                String.format("%.1f%%", r.getMarginPersen()),
                laba >= 0 ? "Rasio profitabilitas usaha" : "Perlu pengendalian biaya",
                ThemeColors.TEXT_PRIMARY
        );

        lblValMasuk.setText(CurrencyFormatter.formatRupiah(r.getTotalPemasukan()));
        lblValOperasional.setText(CurrencyFormatter.formatRupiah(r.getTotalPengeluaranOperasional()));
        lblValBahan.setText(CurrencyFormatter.formatRupiah(r.getTotalPembelianBahanBaku()));
        lblValProduksi.setText(CurrencyFormatter.formatRupiah(r.getTotalBiayaProduksi()));
        lblValLabaBersih.setText(CurrencyFormatter.formatRupiah(laba));
        lblValLabaBersih.setForeground(labaColor);

        ratioBar.setRingkasan(r);
        chartPanel.setRingkasan(r);
        loadRecentTransactions(pemasukan, pengeluaran, bahan, produksi);
    }

    private void loadRecentTransactions(
            List<TransaksiPemasukan> pemasukan,
            List<TransaksiPengeluaran> pengeluaran,
            List<PembelianBahanBaku> bahan,
            List<BiayaProduksi> produksi) {
        List<ActivityRow> rows = new ArrayList<>();
        for (TransaksiPemasukan p : pemasukan) {
            rows.add(new ActivityRow(p.getId(), p.getTanggal(), "Pemasukan",
                    p.getKategori() + " · " + p.getSumberPelanggan(), p.getNominal(), true));
        }
        for (TransaksiPengeluaran p : pengeluaran) {
            rows.add(new ActivityRow(p.getId(), p.getTanggal(), "Pengeluaran",
                    p.getKategori() + " · " + p.getPenerima(), p.getNominal(), false));
        }
        for (PembelianBahanBaku b : bahan) {
            rows.add(new ActivityRow(b.getId(), b.getTanggal(), "Bahan Baku",
                    b.getNamaBahan() + " (" + CurrencyFormatter.formatPlainNumber(b.getJumlah()) + " " + b.getSatuan() + ")",
                    b.getTotalHarga(), false));
        }
        for (BiayaProduksi pr : produksi) {
            rows.add(new ActivityRow(pr.getId(), pr.getTanggal(), "Biaya Produksi",
                    pr.getJenisBiaya(), pr.getTotalBiaya(), false));
        }

        rows.sort(Comparator.comparing(ActivityRow::date).reversed());

        recentTableModel.setRowCount(0);
        int limit = Math.min(12, rows.size());
        for (int i = 0; i < limit; i++) {
            ActivityRow ar = rows.get(i);
            String nominalText = (ar.isIncome() ? "+ " : "- ") + CurrencyFormatter.formatRupiah(ar.nominal());
            recentTableModel.addRow(new Object[]{
                    ar.id(),
                    CurrencyFormatter.formatDate(ar.date()),
                    ar.modul(),
                    ar.deskripsi(),
                    nominalText
            });
        }
    }

    private record ActivityRow(String id, LocalDate date, String modul, String deskripsi, double nominal, boolean isIncome) {
    }

    /** Bilah proporsi komposisi biaya terhadap pemasukan agar cepat dipahami sekilas. */
    private static class RatioBar extends JPanel {
        private RingkasanKeuangan r = new RingkasanKeuangan(0, 0, 0, 0);

        RatioBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 10));
        }

        void setRingkasan(RingkasanKeuangan r) {
            this.r = r != null ? r : new RingkasanKeuangan(0, 0, 0, 0);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = 8;
            g2.setColor(new Color(236, 234, 228));
            g2.fillRoundRect(0, 0, w, h, 8, 8);

            double total = Math.max(r.getTotalPemasukan(), r.getTotalSemuaPengeluaran());
            if (total > 0) {
                int opsW = (int) Math.round((r.getTotalPengeluaranOperasional() / total) * w);
                int bahW = (int) Math.round((r.getTotalPembelianBahanBaku() / total) * w);
                int prdW = (int) Math.round((r.getTotalBiayaProduksi() / total) * w);
                int labaW = Math.max(0, w - opsW - bahW - prdW);

                int x = 0;
                g2.setClip(0, 0, w, h);
                if (opsW > 0) {
                    g2.setColor(new Color(225, 29, 72));
                    g2.fillRect(x, 0, opsW, h);
                    x += opsW;
                }
                if (bahW > 0) {
                    g2.setColor(new Color(217, 119, 6));
                    g2.fillRect(x, 0, bahW, h);
                    x += bahW;
                }
                if (prdW > 0) {
                    g2.setColor(new Color(59, 130, 246));
                    g2.fillRect(x, 0, prdW, h);
                    x += prdW;
                }
                if (r.getKeuntunganBersih() > 0 && labaW > 0) {
                    g2.setColor(new Color(22, 163, 74));
                    g2.fillRect(x, 0, labaW, h);
                }
                g2.setClip(null);
            }
            g2.dispose();
        }
    }
}
