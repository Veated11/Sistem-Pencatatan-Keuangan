package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.BiayaProduksi;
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
 * Halaman Pencatatan Biaya Produksi IKM Ondel-Ondel Pasobi.
 */
public class BiayaProduksiPanel extends JPanel {

    private final KeuanganService service;
    private final Runnable onDataChanged;

    private final JTextField txtId = ThemeColors.createTextField();
    private final JTextField txtTanggal = ThemeColors.createTextField();
    private final JComboBox<String> cbJenisBiaya = ThemeColors.createComboBox(new String[]{
            "Upah Pengrajin Rangka", "Jahit Kostum & Aksesoris", "Pengecatan & Finishing",
            "Pembuatan Topeng / Wajah", "Kemasan & Pengemasan", "Tenaga Harian Lepas"
    });
    private final JTextField txtJumlahUnit = ThemeColors.createTextField();
    private final JTextField txtTotalBiaya = ThemeColors.createTextField();
    private final JTextField txtBiayaPerUnit = ThemeColors.createTextField();
    private final JTextField txtPenanggungJawab = ThemeColors.createTextField();
    private final JTextField txtCatatan = ThemeColors.createTextField();
    private final JTextField txtSearch = ThemeColors.createTextField();
    private final JComboBox<String> cbFilterJenis = ThemeColors.createComboBox(new String[]{
            "Semua Jenis Biaya", "Upah Pengrajin Rangka", "Jahit Kostum & Aksesoris", "Pengecatan & Finishing",
            "Pembuatan Topeng / Wajah", "Kemasan & Pengemasan", "Tenaga Harian Lepas"
    });
    private final JLabel lblModeBadge = new JLabel("Tambah Biaya Baru");
    private final JButton btnSimpan = ThemeColors.createPrimaryButton("Simpan Biaya Produksi");
    private final JButton btnUbah = ThemeColors.createSecondaryButton("Simpan Perubahan");
    private final JButton btnHapus = ThemeColors.createDangerButton("Hapus");
    private final JButton btnReset = ThemeColors.createSecondaryButton("Reset");

    private final PageHeroBanner heroBanner = new PageHeroBanner(
            "TRANSAKSI & OPERASIONAL  ·  MANUFAKTUR & HPP",
            "Pencatatan Biaya Produksi & Pengrajin",
            "Kelola upah pengrajin rangka, penjahitan kostum, finishing, dan kalkulasi biaya produksi per unit",
            ThemeColors.INFO,
            NavIcon.Type.PRODUKSI
    );
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblTotalProduksi = new JLabel("Rp 0");

    public BiayaProduksiPanel(KeuanganService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        RupiahInputFormatter.attach(txtBiayaPerUnit);

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        // Form Card
        JPanel formCard = ThemeColors.createAccentedCardPanel(ThemeColors.INFO);
        formCard.setLayout(new BorderLayout(0, 14));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = ThemeColors.createSectionTitle("Catat Biaya Produksi");

        lblModeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblModeBadge.setOpaque(true);
        lblModeBadge.setBackground(ThemeColors.INFO_SOFT);
        lblModeBadge.setForeground(ThemeColors.INFO);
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
        txtTotalBiaya.setEditable(false);
        txtTotalBiaya.setBackground(ThemeColors.INFO_SOFT);
        txtTotalBiaya.setForeground(ThemeColors.TEXT_PRIMARY);
        txtTotalBiaya.setFont(ThemeColors.FONT_BODY_BOLD);

        addGridField(grid, g, 0, 0, "ID Produksi", txtId);
        addGridField(grid, g, 1, 0, "Tanggal (yyyy-MM-dd)", txtTanggal);
        addGridField(grid, g, 2, 0, "Jenis Biaya Produksi", cbJenisBiaya);
        addGridField(grid, g, 3, 0, "Penanggung Jawab / Pengrajin", txtPenanggungJawab);

        addGridField(grid, g, 0, 1, "Jumlah Unit Diproduksi", txtJumlahUnit);
        addGridField(grid, g, 1, 1, "Harga / Unit Produksi (Rp)", txtBiayaPerUnit);
        addGridField(grid, g, 2, 1, "Total Biaya Produksi (Otomatis)", txtTotalBiaya);

        g.gridwidth = 3;
        addGridField(grid, g, 0, 2, "Catatan Produksi (Opsional)", txtCatatan);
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
        JLabel lblList = ThemeColors.createSectionTitle("Riwayat Biaya Produksi");
        tableTop.add(lblList, BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setOpaque(false);
        cbFilterJenis.setPreferredSize(new Dimension(170, 34));
        JLabel lblCariIcon = new JLabel(new NavIcon(NavIcon.Type.SEARCH, 15, ThemeColors.TEXT_SECONDARY));
        txtSearch.setPreferredSize(new Dimension(160, 34));
        searchBox.add(cbFilterJenis);
        searchBox.add(lblCariIcon);
        searchBox.add(txtSearch);
        tableTop.add(searchBox, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Tanggal", "Jenis Biaya", "Unit", "Total Biaya", "Biaya / Unit", "Penanggung Jawab", "Catatan"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernTableHelper.styleTable(table, 3, 4, 5);
        ModernTableHelper.applyIdCodeRenderer(table, 0);
        JScrollPane scroll = new JScrollPane(table);
        ThemeColors.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 420));
        tableCard.add(EmptyStateTableWrapper.wrap(table, scroll, com.pasobi.keuangan.ui.components.NavIcon.Type.PRODUKSI,
                "Belum ada riwayat biaya produksi",
                "Catat biaya produksi pertama Anda melalui formulir di atas."), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("Total Biaya dihitung otomatis dari Jumlah Unit × Harga per Unit.");
        tip.setFont(ThemeColors.FONT_CAPTION);
        tip.setForeground(ThemeColors.TEXT_SECONDARY);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalBox.setOpaque(false);
        JLabel lblSumCap = new JLabel("Total Biaya Produksi:");
        lblSumCap.setFont(ThemeColors.FONT_BODY);
        lblSumCap.setForeground(ThemeColors.TEXT_SECONDARY);
        lblTotalProduksi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalProduksi.setForeground(ThemeColors.INFO);
        totalBox.add(lblSumCap);
        totalBox.add(lblTotalProduksi);

        footer.add(tip, BorderLayout.WEST);
        footer.add(totalBox, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(ThemeColors.wrapScrollablePage(heroBanner, formCard, tableCard), BorderLayout.CENTER);

        DocumentListener calcListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateLiveUnitCost(); }
            @Override public void removeUpdate(DocumentEvent e) { updateLiveUnitCost(); }
            @Override public void changedUpdate(DocumentEvent e) { updateLiveUnitCost(); }
        };
        txtJumlahUnit.getDocument().addDocumentListener(calcListener);
        txtBiayaPerUnit.getDocument().addDocumentListener(calcListener);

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
        cbFilterJenis.addActionListener(e -> refreshTable());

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

    private void updateLiveUnitCost() {
        try {
            int unit = Integer.parseInt(txtJumlahUnit.getText().trim());
            double hargaPerUnit = CurrencyFormatter.parseAmount(txtBiayaPerUnit.getText());
            if (unit > 0 && hargaPerUnit >= 0) {
                txtTotalBiaya.setText(CurrencyFormatter.formatRupiah(unit * hargaPerUnit));
            } else {
                txtTotalBiaya.setText("Rp 0");
            }
        } catch (Exception ex) {
            txtTotalBiaya.setText("Rp 0");
        }
    }

    private BiayaProduksi readForm(boolean requireId) {
        String id = txtId.getText().trim();
        if (requireId && id.isEmpty()) {
            throw new IllegalArgumentException("Pilih baris data pada tabel terlebih dahulu untuk diubah.");
        }
        LocalDate tanggal = CurrencyFormatter.parseDate(txtTanggal.getText());
        String jenis = (String) cbJenisBiaya.getSelectedItem();
        int unit;
        try {
            unit = Integer.parseInt(txtJumlahUnit.getText().trim());
            if (unit <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Jumlah unit produksi harus angka bulat lebih dari 0.");
        }
        double hargaPerUnit = CurrencyFormatter.parseAmount(txtBiayaPerUnit.getText());
        if (hargaPerUnit <= 0) {
            throw new IllegalArgumentException("Harga per unit produksi harus lebih dari 0.");
        }
        double totalBiaya = unit * hargaPerUnit;
        String pj = txtPenanggungJawab.getText().trim();
        if (pj.isEmpty()) {
            throw new IllegalArgumentException("Penanggung jawab / nama pengrajin wajib diisi.");
        }
        String catatan = txtCatatan.getText().trim();

        return new BiayaProduksi(id.isEmpty() ? null : id, tanggal, jenis, unit, totalBiaya, pj, catatan);
    }

    private void handleSave() {
        try {
            BiayaProduksi item = readForm(false);
            item.setId(null);
            service.addBiayaProduksi(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data biaya produksi berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            BiayaProduksi item = readForm(true);
            service.updateBiayaProduksi(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data biaya produksi berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
                "Yakin ingin menghapus data biaya produksi " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteBiayaProduksi(id);
            resetForm();
            refreshTable();
            onDataChanged.run();
        }
    }

    private void populateFormFromRow(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        service.getAllBiayaProduksi().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .ifPresent(p -> {
                    txtId.setText(p.getId());
                    txtTanggal.setText(CurrencyFormatter.formatDateInput(p.getTanggal()));
                    cbJenisBiaya.setSelectedItem(p.getJenisBiaya());
                    txtJumlahUnit.setText(String.valueOf(p.getJumlahUnit()));
                    txtBiayaPerUnit.setText(String.valueOf((long) p.getBiayaPerUnit()));
                    txtTotalBiaya.setText(CurrencyFormatter.formatRupiah(p.getTotalBiaya()));
                    txtPenanggungJawab.setText(p.getPenanggungJawab());
                    txtCatatan.setText(p.getCatatan());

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
        cbJenisBiaya.setSelectedIndex(0);
        txtJumlahUnit.setText("1");
        txtBiayaPerUnit.setText("");
        txtTotalBiaya.setText("Rp 0");
        txtPenanggungJawab.setText("");
        txtCatatan.setText("");
        table.clearSelection();

        lblModeBadge.setText("Tambah Biaya Baru");
        lblModeBadge.setBackground(ThemeColors.INFO_SOFT);
        lblModeBadge.setForeground(ThemeColors.INFO);
    }

    public final void refreshTable() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String filterJenis = (String) cbFilterJenis.getSelectedItem();
        List<BiayaProduksi> list = service.getAllBiayaProduksi();
        tableModel.setRowCount(0);
        double total = 0;
        for (BiayaProduksi p : list) {
            String hay = (p.getId() + " " + p.getJenisBiaya()
                    + " " + p.getPenanggungJawab() + " " + p.getCatatan()).toLowerCase();
            if (!keyword.isEmpty() && !hay.contains(keyword)) {
                continue;
            }
            if (filterJenis != null && !"Semua Jenis Biaya".equals(filterJenis) && !filterJenis.equals(p.getJenisBiaya())) {
                continue;
            }
            total += p.getTotalBiaya();
            tableModel.addRow(new Object[]{
                    p.getId(),
                    CurrencyFormatter.formatDate(p.getTanggal()),
                    p.getJenisBiaya(),
                    p.getJumlahUnit(),
                    CurrencyFormatter.formatRupiah(p.getTotalBiaya()),
                    CurrencyFormatter.formatRupiah(p.getBiayaPerUnit()),
                    p.getPenanggungJawab(),
                    p.getCatatan()
            });
        }
        lblTotalProduksi.setText(CurrencyFormatter.formatRupiah(total));
        heroBanner.updateStats(tableModel.getRowCount() + " Batch / Catatan", "Total: " + CurrencyFormatter.formatRupiah(total));
    }
}
