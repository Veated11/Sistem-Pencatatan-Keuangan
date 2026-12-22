package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.TransaksiPengeluaran;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.ui.components.EmptyStateTableWrapper;
import com.pasobi.keuangan.ui.components.ModernTableHelper;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.PageHeroBanner;
import com.pasobi.keuangan.util.CurrencyFormatter;
import com.pasobi.keuangan.util.RupiahInputFormatter;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Pencatatan Pengeluaran Operasional IKM Ondel-Ondel Pasobi.
 */
public class PengeluaranPanel extends JPanel {

    private final KeuanganService service;
    private final Runnable onDataChanged;

    private static final String[] KATEGORI_PENGELUARAN = {
            "Kerangka & Penyangga Ondel-Ondel",
            "Kain, Baju Adat & Flanel",
            "Topeng Wajah, Cat & Vernis",
            "Ijuk, Mahkota & Kembang Kelapa",
            "Aksesoris, Ornamen & Perekat (Lem)",
            "Alat Bantu Kerja & Kerajinan",
            "Tabung Mika, Packing & Kemasan",
            "Transportasi, Bensin & Ekspedisi",
            "Promosi, Branding & Cetak Label",
            "Bazar, Pameran & Sewa Stand",
            "Biaya Admin Online & ATK Toko",
            "Perawatan & Perbaikan Ondel-Ondel"
    };

    private final JTextField txtId = ThemeColors.createTextField();
    private final JTextField txtTanggal = ThemeColors.createTextField();
    private final JComboBox<String> cbKategori = ThemeColors.createComboBox(KATEGORI_PENGELUARAN);
    private final JTextField txtPenerima = ThemeColors.createTextField();
    private final JTextField txtNominal = ThemeColors.createTextField();
    private final JComboBox<String> cbMetode = ThemeColors.createComboBox(new String[]{
            "Tunai", "Transfer Bank", "QRIS"
    });
    private final JTextField txtKeterangan = ThemeColors.createTextField();
    private final JTextField txtSearch = ThemeColors.createTextField();
    private final JComboBox<String> cbFilterKategori = ThemeColors.createComboBox( new String[]{
            "Semua Kategori",
            "Kerangka & Penyangga Ondel-Ondel",
            "Kain, Baju Adat & Flanel",
            "Topeng Wajah, Cat & Vernis",
            "Ijuk, Mahkota & Kembang Kelapa",
            "Aksesoris, Ornamen & Perekat (Lem)",
            "Alat Bantu Kerja & Kerajinan",
            "Tabung Mika, Packing & Kemasan",
            "Transportasi, Bensin & Ekspedisi",
            "Promosi, Branding & Cetak Label",
            "Bazar, Pameran & Sewa Stand",
            "Biaya Admin Online & ATK Toko",
            "Perawatan & Perbaikan Ondel-Ondel"
    });
    private final JLabel lblModeBadge = new JLabel("Tambah Transaksi Baru");
    private final JButton btnSimpan = ThemeColors.createPrimaryButton("Simpan Pengeluaran");
    private final JButton btnUbah = ThemeColors.createSecondaryButton("Simpan Perubahan");
    private final JButton btnHapus = ThemeColors.createDangerButton("Hapus");
    private final JButton btnReset = ThemeColors.createSecondaryButton("Reset");

    private final PageHeroBanner heroBanner = new PageHeroBanner(
            "TRANSAKSI & OPERASIONAL  ·  ARUS KAS KELUAR",
            "Pengeluaran Operasional Perusahaan",
            "Catat pengeluaran komponen Ondel-Ondel, perlengkapan packing, transportasi pengiriman, hingga bazar",
            ThemeColors.DANGER,
            NavIcon.Type.KELUAR
    );
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblTotalPengeluaran = new JLabel("Rp 0");

    public PengeluaranPanel(KeuanganService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        RupiahInputFormatter.attach(txtNominal);

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        // Form Card
        JPanel formCard = ThemeColors.createAccentedCardPanel(ThemeColors.DANGER);
        formCard.setLayout(new BorderLayout(0, 14));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = ThemeColors.createSectionTitle("Catat Pengeluaran Operasional");

        lblModeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblModeBadge.setOpaque(true);
        lblModeBadge.setBackground(ThemeColors.DANGER_SOFT);
        lblModeBadge.setForeground(ThemeColors.DANGER);
        lblModeBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        formHead.add(formTitle, BorderLayout.WEST);
        formHead.add(lblModeBadge, BorderLayout.EAST);
        formCard.add(formHead, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtId.setEditable(false);
        txtId.setBackground(new Color(246, 245, 241));
        txtId.setForeground(ThemeColors.TEXT_SECONDARY);
        cbKategori.setMaximumRowCount(14);
        cbFilterKategori.setMaximumRowCount(14);

        addGridField(grid, g, 0, 0, "ID Transaksi", txtId);
        addGridField(grid, g, 1, 0, "Tanggal (yyyy-MM-dd)", txtTanggal);
        addGridField(grid, g, 2, 0, "Kategori Pengeluaran", cbKategori);
        addGridField(grid, g, 3, 0, "Penerima / Vendor", txtPenerima);

        addGridField(grid, g, 0, 1, "Nominal (Rp)", txtNominal);
        addGridField(grid, g, 1, 1, "Metode Pembayaran", cbMetode);

        g.gridwidth = 2;
        addGridField(grid, g, 2, 1, "Keterangan (Opsional)", txtKeterangan);
        g.gridwidth = 1;

        formCard.add(grid, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnBar.setOpaque(false);
        btnBar.add(btnSimpan);
        btnBar.add(btnUbah);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);
        formCard.add(btnBar, BorderLayout.SOUTH);

        // Table Card
        JPanel tableCard = ThemeColors.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        JLabel lblList = ThemeColors.createSectionTitle("Riwayat Pengeluaran Operasional");
        tableTop.add(lblList, BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setOpaque(false);
        cbFilterKategori.setPreferredSize(new Dimension(215, 34));
        JLabel lblCariIcon = new JLabel(new NavIcon(NavIcon.Type.SEARCH, 15, ThemeColors.TEXT_SECONDARY));
        txtSearch.setPreferredSize(new Dimension(170, 34));
        searchBox.add(cbFilterKategori);
        searchBox.add(lblCariIcon);
        searchBox.add(txtSearch);
        tableTop.add(searchBox, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Tanggal", "Kategori", "Penerima / Vendor", "Nominal", "Metode", "Keterangan"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernTableHelper.styleTable(table, 4);
        ModernTableHelper.applyIdCodeRenderer(table, 0);
        ModernTableHelper.applyPaymentBadgeRenderer(table, 5);
        JScrollPane scroll = new JScrollPane(table);
        ThemeColors.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 420));
        tableCard.add(EmptyStateTableWrapper.wrap(table, scroll, com.pasobi.keuangan.ui.components.NavIcon.Type.KELUAR,
                "Belum ada riwayat pengeluaran",
                "Catat pengeluaran operasional pertama Anda melalui formulir di atas."), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("Tip: Klik salah satu baris di tabel untuk mengedit atau menghapus data.");
        tip.setFont(ThemeColors.FONT_CAPTION);
        tip.setForeground(ThemeColors.TEXT_SECONDARY);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalBox.setOpaque(false);
        JLabel lblSumCap = new JLabel("Total Pengeluaran:");
        lblSumCap.setFont(ThemeColors.FONT_BODY);
        lblSumCap.setForeground(ThemeColors.TEXT_SECONDARY);
        lblTotalPengeluaran.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalPengeluaran.setForeground(ThemeColors.DANGER);
        totalBox.add(lblSumCap);
        totalBox.add(lblTotalPengeluaran);

        footer.add(tip, BorderLayout.WEST);
        footer.add(totalBox, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(ThemeColors.wrapScrollablePage(heroBanner, formCard, tableCard), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> handleSave());
        btnUbah.addActionListener(e -> handleUpdate());
        btnHapus.addActionListener(e -> handleDelete());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                populateFormFromRow(table.getSelectedRow());
            }
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        cbFilterKategori.addActionListener(e -> refreshTable());

        resetForm();
        refreshTable();
    }

    private void addGridField(JPanel panel, GridBagConstraints g, int col, int row, String label, java.awt.Component field) {
        JPanel cell = new JPanel();
        cell.setOpaque(false);
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
        JLabel lbl = ThemeColors.createFieldLabel(label);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        if (field instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(LEFT_ALIGNMENT);
        }
        cell.add(lbl);
        cell.add(Box.createVerticalStrut(5));
        cell.add(field);

        g.gridx = col;
        g.gridy = row;
        g.weightx = 0.25 * g.gridwidth;
        panel.add(cell, g);
    }

    private TransaksiPengeluaran readForm(boolean requireId) {
        String id = txtId.getText().trim();
        if (requireId && id.isEmpty()) {
            throw new IllegalArgumentException("Pilih baris data pada tabel terlebih dahulu untuk diubah.");
        }
        LocalDate tanggal = CurrencyFormatter.parseDate(txtTanggal.getText());
        String kategori = (String) cbKategori.getSelectedItem();
        String penerima = txtPenerima.getText().trim();
        if (penerima.isEmpty()) {
            throw new IllegalArgumentException("Penerima / vendor wajib diisi.");
        }
        double nominal = CurrencyFormatter.parseAmount(txtNominal.getText());
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal pengeluaran harus lebih dari 0.");
        }
        String metode = (String) cbMetode.getSelectedItem();
        String ket = txtKeterangan.getText().trim();

        return new TransaksiPengeluaran(id.isEmpty() ? null : id, tanggal, kategori, penerima, nominal, metode, ket);
    }

    private void handleSave() {
        try {
            TransaksiPengeluaran item = readForm(false);
            item.setId(null);
            service.addPengeluaran(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pengeluaran berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            TransaksiPengeluaran item = readForm(true);
            service.updatePengeluaran(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pengeluaran berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus pada tabel.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus transaksi pengeluaran " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deletePengeluaran(id);
            resetForm();
            refreshTable();
            onDataChanged.run();
        }
    }

    private void populateFormFromRow(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        service.getAllPengeluaran().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .ifPresent(p -> {
                    txtId.setText(p.getId());
                    txtTanggal.setText(CurrencyFormatter.formatDateInput(p.getTanggal()));
                    cbKategori.setSelectedItem(p.getKategori());
                    txtPenerima.setText(p.getPenerima());
                    txtNominal.setText(String.valueOf((long) p.getNominal()));
                    cbMetode.setSelectedItem(p.getMetodePembayaran());
                    txtKeterangan.setText(p.getKeterangan());

                    lblModeBadge.setText("Mengubah Data " + p.getId());
                    lblModeBadge.setBackground(ThemeColors.ACCENT_GOLD_SOFT);
                    lblModeBadge.setForeground(ThemeColors.ACCENT_GOLD);
                });
    }

    /** Sembunyikan tombol Hapus untuk peran Staff (hanya Admin yang boleh menghapus data). */
    public final void setCanDelete(boolean canDelete) {
        btnHapus.setVisible(canDelete);
    }

    public final void resetForm() {
        txtId.setText("");
        txtTanggal.setText(CurrencyFormatter.formatDateInput(LocalDate.now()));
        cbKategori.setSelectedIndex(0);
        txtPenerima.setText("");
        txtNominal.setText("");
        cbMetode.setSelectedIndex(0);
        txtKeterangan.setText("");
        table.clearSelection();

        lblModeBadge.setText("Tambah Transaksi Baru");
        lblModeBadge.setBackground(ThemeColors.DANGER_SOFT);
        lblModeBadge.setForeground(ThemeColors.DANGER);
    }

    public final void refreshTable() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String filterKategori = (String) cbFilterKategori.getSelectedItem();
        List<TransaksiPengeluaran> list = service.getAllPengeluaran();
        tableModel.setRowCount(0);
        double total = 0;
        for (TransaksiPengeluaran p : list) {
            String hay = (p.getId() + " " + p.getKategori() + " " + p.getPenerima() + " " + p.getKeterangan()).toLowerCase();
            if (!keyword.isEmpty() && !hay.contains(keyword)) {
                continue;
            }
            if (filterKategori != null && !"Semua Kategori".equals(filterKategori) && !filterKategori.equals(p.getKategori())) {
                continue;
            }
            total += p.getNominal();
            tableModel.addRow(new Object[]{
                    p.getId(),
                    CurrencyFormatter.formatDate(p.getTanggal()),
                    p.getKategori(),
                    p.getPenerima(),
                    CurrencyFormatter.formatRupiah(p.getNominal()),
                    p.getMetodePembayaran(),
                    p.getKeterangan()
            });
        }
        lblTotalPengeluaran.setText(CurrencyFormatter.formatRupiah(total));
        heroBanner.updateStats(tableModel.getRowCount() + " Catatan", "Total: " + CurrencyFormatter.formatRupiah(total));
    }
}
