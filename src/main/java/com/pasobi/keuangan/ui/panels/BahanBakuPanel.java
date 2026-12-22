package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.PembelianBahanBaku;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.ui.components.EmptyStateTableWrapper;
import com.pasobi.keuangan.ui.components.ModernTableHelper;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.PageHeroBanner;
import com.pasobi.keuangan.util.CurrencyFormatter;
import com.pasobi.keuangan.util.RupiahInputFormatter;
import com.pasobi.keuangan.util.StokHelper;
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
 * Halaman Pencatatan Pembelian Bahan Baku IKM Ondel-Ondel Pasobi.
 */
public class BahanBakuPanel extends JPanel {

    private final KeuanganService service;
    private final Runnable onDataChanged;

    private final JTextField txtId = ThemeColors.createTextField();
    private final JTextField txtTanggal = ThemeColors.createTextField();
    private final JTextField txtNamaBahan = ThemeColors.createTextField();
    private final JTextField txtSupplier = ThemeColors.createTextField();
    private final JTextField txtJumlah = ThemeColors.createTextField();
    private final JComboBox<String> cbSatuan = ThemeColors.createComboBox(new String[]{
            "Batang", "Meter", "Kg", "Kaleng", "Ikat", "Lembar", "Pcs", "Set"
    });
    private final JTextField txtHargaSatuan = ThemeColors.createTextField();
    private final JTextField txtTotalHarga = ThemeColors.createTextField();
    private final JTextField txtKeterangan = ThemeColors.createTextField();
    private final JTextField txtStokMinimum = ThemeColors.createTextField();
    private final JTextField txtSearch = ThemeColors.createTextField();
    private final JPanel stokBanner = new JPanel(new BorderLayout(10, 0));
    private final JLabel lblStokBanner = new JLabel();

    private final JLabel lblModeBadge = new JLabel("Tambah Pembelian Baru");
    private final JButton btnSimpan = ThemeColors.createPrimaryButton("Simpan Bahan Baku");
    private final JButton btnUbah = ThemeColors.createSecondaryButton("Simpan Perubahan");
    private final JButton btnHapus = ThemeColors.createDangerButton("Hapus");
    private final JButton btnReset = ThemeColors.createSecondaryButton("Reset");

    private final PageHeroBanner heroBanner = new PageHeroBanner(
            "TRANSAKSI & OPERASIONAL  ·  PENGADAAN MATERIAL",
            "Pembelian & Inventaris Bahan Baku",
            "Catat pengadaan material produksi kerajinan Ondel-Ondel dan pantau ambang batas stok minimum",
            ThemeColors.WARNING,
            NavIcon.Type.BAHAN
    );
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblTotalBahan = new JLabel("Rp 0");

    public BahanBakuPanel(KeuanganService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        RupiahInputFormatter.attach(txtHargaSatuan);

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        // Form Card
        JPanel formCard = ThemeColors.createAccentedCardPanel(ThemeColors.WARNING);
        formCard.setLayout(new BorderLayout(0, 14));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = ThemeColors.createSectionTitle("Catat Pembelian Bahan Baku");

        lblModeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblModeBadge.setOpaque(true);
        lblModeBadge.setBackground(ThemeColors.WARNING_SOFT);
        lblModeBadge.setForeground(ThemeColors.WARNING);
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
        txtTotalHarga.setEditable(false);
        txtTotalHarga.setBackground(ThemeColors.ACCENT_GOLD_SOFT);
        txtTotalHarga.setForeground(ThemeColors.TEXT_PRIMARY);
        txtTotalHarga.setFont(ThemeColors.FONT_BODY_BOLD);

        addGridField(grid, g, 0, 0, "ID Pembelian", txtId);
        addGridField(grid, g, 1, 0, "Tanggal (yyyy-MM-dd)", txtTanggal);
        addGridField(grid, g, 2, 0, "Nama Bahan Baku", txtNamaBahan);
        addGridField(grid, g, 3, 0, "Supplier / Toko", txtSupplier);

        addGridField(grid, g, 0, 1, "Jumlah (Qty)", txtJumlah);
        addGridField(grid, g, 1, 1, "Satuan", cbSatuan);
        addGridField(grid, g, 2, 1, "Harga Satuan (Rp)", txtHargaSatuan);
        addGridField(grid, g, 3, 1, "Total Harga (Otomatis)", txtTotalHarga);

        g.gridwidth = 3;
        addGridField(grid, g, 0, 2, "Keterangan (Opsional)", txtKeterangan);
        g.gridwidth = 1;
        addGridField(grid, g, 3, 2, "Stok Minimum (Opsional)", txtStokMinimum);
        txtStokMinimum.setToolTipText("Isi untuk mengaktifkan peringatan stok menipis bahan ini");

        formCard.add(grid, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnBar.setOpaque(false);
        btnBar.add(btnSimpan);
        btnBar.add(btnUbah);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);
        formCard.add(btnBar, BorderLayout.SOUTH);

        stokBanner.setOpaque(true);
        stokBanner.setBackground(ThemeColors.WARNING_SOFT);
        stokBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 230, 138)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lblBannerIcon = new JLabel(new NavIcon(NavIcon.Type.BAHAN, 18, ThemeColors.WARNING));
        lblStokBanner.setFont(ThemeColors.FONT_BODY_BOLD);
        lblStokBanner.setForeground(ThemeColors.WARNING);
        stokBanner.add(lblBannerIcon, BorderLayout.WEST);
        stokBanner.add(lblStokBanner, BorderLayout.CENTER);
        stokBanner.setVisible(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.add(stokBanner);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(formCard);

        // Table Card
        JPanel tableCard = ThemeColors.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        JLabel lblList = ThemeColors.createSectionTitle("Riwayat Pembelian Bahan Baku");
        tableTop.add(lblList, BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBox.setOpaque(false);
        JLabel lblCariIcon = new JLabel(new NavIcon(NavIcon.Type.SEARCH, 15, ThemeColors.TEXT_SECONDARY));
        txtSearch.setPreferredSize(new Dimension(190, 34));
        searchBox.add(lblCariIcon);
        searchBox.add(ThemeColors.createFieldLabel("Cari:"));
        searchBox.add(txtSearch);
        tableTop.add(searchBox, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Tanggal", "Nama Bahan", "Supplier", "Qty", "Satuan", "Harga Satuan", "Total Harga", "Keterangan"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernTableHelper.styleTable(table, 4, 6, 7);
        ModernTableHelper.applyIdCodeRenderer(table, 0);
        JScrollPane scroll = new JScrollPane(table);
        ThemeColors.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 420));
        tableCard.add(EmptyStateTableWrapper.wrap(table, scroll, com.pasobi.keuangan.ui.components.NavIcon.Type.BAHAN,
                "Belum ada riwayat pembelian bahan baku",
                "Catat pembelian bahan baku pertama Anda melalui formulir di atas."), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("Total harga dihitung otomatis dari Jumlah × Harga Satuan.");
        tip.setFont(ThemeColors.FONT_CAPTION);
        tip.setForeground(ThemeColors.TEXT_SECONDARY);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalBox.setOpaque(false);
        JLabel lblSumCap = new JLabel("Total Pembelian Bahan Baku:");
        lblSumCap.setFont(ThemeColors.FONT_BODY);
        lblSumCap.setForeground(ThemeColors.TEXT_SECONDARY);
        lblTotalBahan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalBahan.setForeground(ThemeColors.WARNING);
        totalBox.add(lblSumCap);
        totalBox.add(lblTotalBahan);

        footer.add(tip, BorderLayout.WEST);
        footer.add(totalBox, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(ThemeColors.wrapScrollablePage(heroBanner, topStack, tableCard), BorderLayout.CENTER);

        DocumentListener calcListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateLiveTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { updateLiveTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { updateLiveTotal(); }
        };
        txtJumlah.getDocument().addDocumentListener(calcListener);
        txtHargaSatuan.getDocument().addDocumentListener(calcListener);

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

    private void updateLiveTotal() {
        try {
            double qty = CurrencyFormatter.parseAmount(txtJumlah.getText());
            double harga = CurrencyFormatter.parseAmount(txtHargaSatuan.getText());
            txtTotalHarga.setText(CurrencyFormatter.formatRupiah(Math.max(0, qty * harga)));
        } catch (Exception ex) {
            txtTotalHarga.setText("Rp 0");
        }
    }

    private PembelianBahanBaku readForm(boolean requireId) {
        String id = txtId.getText().trim();
        if (requireId && id.isEmpty()) {
            throw new IllegalArgumentException("Pilih baris data pada tabel terlebih dahulu untuk diubah.");
        }
        LocalDate tanggal = CurrencyFormatter.parseDate(txtTanggal.getText());
        String namaBahan = txtNamaBahan.getText().trim();
        if (namaBahan.isEmpty()) {
            throw new IllegalArgumentException("Nama bahan baku wajib diisi.");
        }
        String supplier = txtSupplier.getText().trim();
        if (supplier.isEmpty()) {
            throw new IllegalArgumentException("Nama supplier / toko wajib diisi.");
        }
        double qty = CurrencyFormatter.parseAmount(txtJumlah.getText());
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah (Qty) harus lebih dari 0.");
        }
        String satuan = (String) cbSatuan.getSelectedItem();
        double hargaSatuan = CurrencyFormatter.parseAmount(txtHargaSatuan.getText());
        if (hargaSatuan <= 0) {
            throw new IllegalArgumentException("Harga satuan harus lebih dari 0.");
        }
        String ket = txtKeterangan.getText().trim();
        double stokMinimum = 0;
        String stokMinText = txtStokMinimum.getText().trim();
        if (!stokMinText.isEmpty()) {
            try {
                stokMinimum = CurrencyFormatter.parseAmount(stokMinText);
            } catch (IllegalArgumentException ignored) {
                stokMinimum = 0;
            }
        }

        return new PembelianBahanBaku(id.isEmpty() ? null : id, tanggal, namaBahan, supplier, qty, satuan, hargaSatuan, ket, stokMinimum);
    }

    private void handleSave() {
        try {
            PembelianBahanBaku item = readForm(false);
            item.setId(null);
            service.addBahanBaku(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pembelian bahan baku berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            PembelianBahanBaku item = readForm(true);
            service.updateBahanBaku(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pembelian bahan baku berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
                "Yakin ingin menghapus data pembelian bahan baku " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteBahanBaku(id);
            resetForm();
            refreshTable();
            onDataChanged.run();
        }
    }

    private void populateFormFromRow(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        service.getAllBahanBaku().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .ifPresent(b -> {
                    txtId.setText(b.getId());
                    txtTanggal.setText(CurrencyFormatter.formatDateInput(b.getTanggal()));
                    txtNamaBahan.setText(b.getNamaBahan());
                    txtSupplier.setText(b.getSupplier());
                    txtJumlah.setText(String.valueOf((long) b.getJumlah()));
                    cbSatuan.setSelectedItem(b.getSatuan());
                    txtHargaSatuan.setText(String.valueOf((long) b.getHargaSatuan()));
                    txtTotalHarga.setText(CurrencyFormatter.formatRupiah(b.getTotalHarga()));
                    txtKeterangan.setText(b.getKeterangan());
                    txtStokMinimum.setText(b.getStokMinimum() > 0
                            ? CurrencyFormatter.formatPlainNumber(b.getStokMinimum()) : "");

                    lblModeBadge.setText("Mengubah Data " + b.getId());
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
        txtNamaBahan.setText("");
        txtSupplier.setText("");
        txtJumlah.setText("1");
        cbSatuan.setSelectedIndex(0);
        txtHargaSatuan.setText("");
        txtTotalHarga.setText("Rp 0");
        txtKeterangan.setText("");
        txtStokMinimum.setText("");
        table.clearSelection();

        lblModeBadge.setText("Tambah Pembelian Baru");
        lblModeBadge.setBackground(ThemeColors.WARNING_SOFT);
        lblModeBadge.setForeground(ThemeColors.WARNING);
    }

    public final void refreshTable() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        List<PembelianBahanBaku> list = service.getAllBahanBaku();
        updateStokBanner(list);
        tableModel.setRowCount(0);
        double total = 0;
        for (PembelianBahanBaku b : list) {
            String hay = (b.getId() + " " + b.getNamaBahan() + " " + b.getSupplier() + " " + b.getKeterangan()).toLowerCase();
            if (!keyword.isEmpty() && !hay.contains(keyword)) {
                continue;
            }
            total += b.getTotalHarga();
            tableModel.addRow(new Object[]{
                    b.getId(),
                    CurrencyFormatter.formatDate(b.getTanggal()),
                    b.getNamaBahan(),
                    b.getSupplier(),
                    CurrencyFormatter.formatPlainNumber(b.getJumlah()),
                    b.getSatuan(),
                    CurrencyFormatter.formatRupiah(b.getHargaSatuan()),
                    CurrencyFormatter.formatRupiah(b.getTotalHarga()),
                    b.getKeterangan()
            });
        }
        lblTotalBahan.setText(CurrencyFormatter.formatRupiah(total));
        heroBanner.updateStats(tableModel.getRowCount() + " Pembelian", "Total: " + CurrencyFormatter.formatRupiah(total));
    }

    private void updateStokBanner(List<PembelianBahanBaku> list) {
        List<StokHelper.StokBahan> menipis = StokHelper.hitungStokMenipis(list);
        if (menipis.isEmpty()) {
            stokBanner.setVisible(false);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(menipis.size() == 1 ? "1 bahan baku stoknya menipis: " : menipis.size() + " bahan baku stoknya menipis: ");
        for (int i = 0; i < menipis.size(); i++) {
            StokHelper.StokBahan s = menipis.get(i);
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(s.namaBahan).append(" (").append(CurrencyFormatter.formatPlainNumber(s.totalStok))
                    .append(" ").append(s.satuan).append(" tersisa dari minimum ")
                    .append(CurrencyFormatter.formatPlainNumber(s.stokMinimum)).append(")");
        }
        lblStokBanner.setText("<html><div style='width:900px;'>" + sb + "</div></html>");
        stokBanner.setVisible(true);
    }
}
