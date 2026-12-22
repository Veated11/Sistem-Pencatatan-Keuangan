package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.ProdukKatalog;
import com.pasobi.keuangan.model.ProdukKatalog.JenisHarga;
import com.pasobi.keuangan.model.ProdukKatalog.Produk;
import com.pasobi.keuangan.model.TransaksiPemasukan;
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
import javax.swing.DefaultComboBoxModel;
import javax.swing.JList;
import javax.swing.DefaultListCellRenderer;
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
 * Halaman Pencatatan Pemasukan IKM Ondel-Ondel Pasobi.
 */
public class PemasukanPanel extends JPanel {

    private final KeuanganService service;
    private final Runnable onDataChanged;

    private final JTextField txtId = ThemeColors.createTextField();
    private final JTextField txtTanggal = ThemeColors.createTextField();
    private final JComboBox<String> cbKategori = ThemeColors.createComboBox(buildKategoriItems());
    private final DefaultComboBoxModel<String> jenisHargaModel = new DefaultComboBoxModel<>();
    private final JComboBox<String> cbJenisHarga = new JComboBox<>(jenisHargaModel);
    private final JTextField txtHarga = ThemeColors.createTextField();
    /** Penanda agar pengisian otomatis tidak menimpa data lama saat form diisi dari tabel. */
    private boolean sedangMengisiForm;
    private final JTextField txtPelanggan = ThemeColors.createTextField();
    private final JTextField txtJumlah = ThemeColors.createTextField();
    private final JTextField txtNominal = ThemeColors.createTextField();
    private final JComboBox<String> cbMetode = ThemeColors.createComboBox(new String[]{
            "Tunai", "Transfer Bank", "QRIS"
    });
    private final JTextField txtKeterangan = ThemeColors.createTextField();
    private final JTextField txtSearch = ThemeColors.createTextField();
    private final JComboBox<String> cbFilterProduk = ThemeColors.createComboBox(buildFilterKategoriItems());

    private final JLabel lblModeBadge = new JLabel("Tambah Transaksi Baru");
    private final JButton btnSimpan = ThemeColors.createPrimaryButton("Simpan Pemasukan");
    private final JButton btnUbah = ThemeColors.createSecondaryButton("Simpan Perubahan");
    private final JButton btnHapus = ThemeColors.createDangerButton("Hapus");
    private final JButton btnReset = ThemeColors.createSecondaryButton("Reset");

    private final PageHeroBanner heroBanner = new PageHeroBanner(
            "TRANSAKSI & OPERASIONAL  ·  ARUS KAS MASUK",
            "Pencatatan Pemasukan & Penjualan",
            "Kelola transaksi penjualan produk Ondel-Ondel, sewa pentas, dan penerimaan kas usaha",
            ThemeColors.SUCCESS,
            NavIcon.Type.MASUK
    );
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblTotalPemasukan = new JLabel("Rp 0");

    public PemasukanPanel(KeuanganService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        // Form Card
        JPanel formCard = ThemeColors.createAccentedCardPanel(ThemeColors.SUCCESS);
        formCard.setLayout(new BorderLayout(0, 14));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = ThemeColors.createSectionTitle("Catat Pemasukan");

        lblModeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblModeBadge.setOpaque(true);
        lblModeBadge.setBackground(ThemeColors.SUCCESS_SOFT);
        lblModeBadge.setForeground(ThemeColors.SUCCESS);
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
        txtId.setToolTipText("Terisi otomatis saat data dipilih atau disimpan");

        cbKategori.setMaximumRowCount(14);
        cbKategori.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                   boolean isSelected, boolean cellHasFocus) {
                JLabel c = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                if (value != null) {
                    c.setToolTipText(value.toString());
                }
                return c;
            }
        });
        cbJenisHarga.setFont(ThemeColors.FONT_BODY);
        cbJenisHarga.setForeground(ThemeColors.TEXT_PRIMARY);
        cbJenisHarga.setBackground(Color.WHITE);
        cbJenisHarga.setPreferredSize(new Dimension(180, 36));
        cbJenisHarga.setToolTipText("Pilih harga satuan (eceran) atau harga grosir");

        RupiahInputFormatter.attach(txtHarga);
        txtNominal.setEditable(false);
        txtNominal.setBackground(ThemeColors.ACCENT_GOLD_SOFT);
        txtNominal.setFont(ThemeColors.FONT_BODY_BOLD);
        txtNominal.setToolTipText("Dihitung otomatis: Jumlah × Harga per pcs");

        cbKategori.addActionListener(e -> onProdukChanged());
        cbJenisHarga.addActionListener(e -> onJenisHargaChanged());
        DocumentListener hitungUlang = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungTotal(); }
        };
        txtJumlah.getDocument().addDocumentListener(hitungUlang);
        txtHarga.getDocument().addDocumentListener(hitungUlang);

        addGridField(grid, g, 0, 0, 1, "ID Transaksi", txtId);
        addGridField(grid, g, 1, 0, 1, "Tanggal (yyyy-MM-dd)", txtTanggal);
        addGridField(grid, g, 2, 0, 2, "Produk / Kategori Pemasukan", cbKategori);

        addGridField(grid, g, 0, 1, 1, "Jenis Harga", cbJenisHarga);
        addGridField(grid, g, 1, 1, 1, "Harga per pcs (Rp)", txtHarga);
        addGridField(grid, g, 2, 1, 1, "Jumlah (Qty)", txtJumlah);
        addGridField(grid, g, 3, 1, 1, "Total Nominal (Otomatis)", txtNominal);

        addGridField(grid, g, 0, 2, 1, "Pelanggan / Sumber", txtPelanggan);
        addGridField(grid, g, 1, 2, 1, "Metode Pembayaran", cbMetode);
        addGridField(grid, g, 2, 2, 2, "Keterangan (Opsional)", txtKeterangan);

        formCard.add(grid, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnBar.setOpaque(false);
        btnUbah.setToolTipText("Pilih baris dari tabel terlebih dahulu untuk mengubah data");
        btnHapus.setToolTipText("Pilih baris dari tabel terlebih dahulu untuk menghapus data");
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
        JLabel lblList = ThemeColors.createSectionTitle("Riwayat Pemasukan");
        tableTop.add(lblList, BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setOpaque(false);
        cbFilterProduk.setPreferredSize(new Dimension(150, 34));
        JLabel lblCariIcon = new JLabel(new NavIcon(NavIcon.Type.SEARCH, 15, ThemeColors.TEXT_SECONDARY));
        txtSearch.setPreferredSize(new Dimension(150, 34));
        txtSearch.setToolTipText("Cari berdasarkan ID, produk, pelanggan, atau keterangan");
        searchBox.add(cbFilterProduk);
        searchBox.add(lblCariIcon);
        searchBox.add(txtSearch);
        tableTop.add(searchBox, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Tanggal", "Produk / Kategori", "Pelanggan", "Qty", "Nominal", "Metode", "Keterangan"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernTableHelper.styleTable(table, 4, 5);
        ModernTableHelper.applyIdCodeRenderer(table, 0);
        ModernTableHelper.applyPaymentBadgeRenderer(table, 6);
        JScrollPane scroll = new JScrollPane(table);
        ThemeColors.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 420));
        tableCard.add(EmptyStateTableWrapper.wrap(table, scroll, com.pasobi.keuangan.ui.components.NavIcon.Type.MASUK,
                "Belum ada riwayat pemasukan",
                "Catat penjualan atau pemasukan pertama Anda melalui formulir di atas."), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("Tip: Klik salah satu baris di tabel untuk mengedit atau menghapus data.");
        tip.setFont(ThemeColors.FONT_CAPTION);
        tip.setForeground(ThemeColors.TEXT_SECONDARY);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalBox.setOpaque(false);
        JLabel lblSumCap = new JLabel("Total Pemasukan:");
        lblSumCap.setFont(ThemeColors.FONT_BODY);
        lblSumCap.setForeground(ThemeColors.TEXT_SECONDARY);
        lblTotalPemasukan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalPemasukan.setForeground(ThemeColors.SUCCESS);
        totalBox.add(lblSumCap);
        totalBox.add(lblTotalPemasukan);

        footer.add(tip, BorderLayout.WEST);
        footer.add(totalBox, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        add(ThemeColors.wrapScrollablePage(heroBanner, formCard, tableCard), BorderLayout.CENTER);

        // Listeners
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
        cbFilterProduk.addActionListener(e -> refreshTable());

        resetForm();
        refreshTable();
    }

    private void addGridField(JPanel panel, GridBagConstraints g, int col, int row, int span,
                              String label, java.awt.Component field) {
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
        g.gridwidth = span;
        g.weightx = 0.25 * span;
        panel.add(cell, g);
    }

    private static String[] buildFilterKategoriItems() {
        String[] base = buildKategoriItems();
        String[] items = new String[base.length + 1];
        items[0] = "Semua Produk";
        System.arraycopy(base, 0, items, 1, base.length);
        return items;
    }

    private static String[] buildKategoriItems() {
        String[] items = new String[ProdukKatalog.PRODUK.size() + 1];
        for (int i = 0; i < ProdukKatalog.PRODUK.size(); i++) {
            items[i] = ProdukKatalog.PRODUK.get(i).nama();
        }
        items[items.length - 1] = ProdukKatalog.LAINNYA;
        return items;
    }

    private Produk selectedProduk() {
        return ProdukKatalog.cari((String) cbKategori.getSelectedItem()).orElse(null);
    }

    private JenisHarga selectedJenisHarga() {
        return cbJenisHarga.getSelectedIndex() == 1 ? JenisHarga.GROSIR : JenisHarga.SATUAN;
    }

    /** Isi ulang pilihan Satuan/Grosir sesuai produk, lalu isi harga otomatis. */
    private void onProdukChanged() {
        Produk produk = selectedProduk();
        int jenisIndex = Math.max(0, cbJenisHarga.getSelectedIndex());
        jenisHargaModel.removeAllElements();
        if (produk != null) {
            jenisHargaModel.addElement("Satuan  ·  " + CurrencyFormatter.formatRupiah(produk.hargaSatuan()));
            jenisHargaModel.addElement("Grosir  ·  " + CurrencyFormatter.formatRupiah(produk.hargaGrosir()));
            cbJenisHarga.setEnabled(true);
            txtHarga.setEditable(false);
            txtHarga.setBackground(new Color(246, 245, 241));
            txtHarga.setToolTipText("Terisi otomatis dari daftar harga produk");
        } else {
            jenisHargaModel.addElement("Harga manual");
            cbJenisHarga.setEnabled(false);
            txtHarga.setEditable(true);
            txtHarga.setBackground(Color.WHITE);
            txtHarga.setToolTipText("Ketik harga per pcs, contoh: 50000 akan tampil sebagai 50.000");
        }
        cbJenisHarga.setSelectedIndex(Math.min(jenisIndex, jenisHargaModel.getSize() - 1));
        cbKategori.setToolTipText((String) cbKategori.getSelectedItem());
        onJenisHargaChanged();
    }

    private void onJenisHargaChanged() {
        if (sedangMengisiForm) {
            return;
        }
        Produk produk = selectedProduk();
        if (produk != null) {
            txtHarga.setText(CurrencyFormatter.formatPlainNumber(produk.harga(selectedJenisHarga())));
        } else if (!txtHarga.isEditable()) {
            txtHarga.setText("");
        }
        hitungTotal();
    }

    private double hargaPerPcs() {
        try {
            return CurrencyFormatter.parseAmount(txtHarga.getText());
        } catch (IllegalArgumentException ex) {
            return 0;
        }
    }

    private void hitungTotal() {
        int qty;
        try {
            qty = Integer.parseInt(txtJumlah.getText().trim());
        } catch (NumberFormatException ex) {
            qty = 0;
        }
        double total = Math.max(0, qty) * hargaPerPcs();
        txtNominal.setText(total > 0 ? CurrencyFormatter.formatRupiah(total) : "Rp 0");
    }

    /** Kategori lama (di luar daftar produk) tetap bisa dibuka & diedit tanpa berubah nama. */
    private void pilihKategori(String kategori) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cbKategori.getModel();
        if (kategori != null && model.getIndexOf(kategori) < 0) {
            model.insertElementAt(kategori, model.getSize() - 1);
        }
        cbKategori.setSelectedItem(kategori);
    }

    private void hapusKategoriLama() {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) cbKategori.getModel();
        for (int i = model.getSize() - 1; i >= 0; i--) {
            String item = model.getElementAt(i);
            if (!ProdukKatalog.LAINNYA.equals(item) && ProdukKatalog.cari(item).isEmpty()) {
                model.removeElementAt(i);
            }
        }
    }

    private TransaksiPemasukan readForm(boolean requireId) {
        String id = txtId.getText().trim();
        if (requireId && id.isEmpty()) {
            throw new IllegalArgumentException("Pilih baris data pada tabel terlebih dahulu untuk diubah.");
        }
        LocalDate tanggal = CurrencyFormatter.parseDate(txtTanggal.getText());
        String kategori = (String) cbKategori.getSelectedItem();
        String pelanggan = txtPelanggan.getText().trim();
        if (pelanggan.isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan / sumber pemasukan wajib diisi.");
        }
        int qty;
        try {
            qty = Integer.parseInt(txtJumlah.getText().trim());
            if (qty <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Jumlah (Qty) harus berupa angka bulat lebih dari 0.");
        }
        double harga = hargaPerPcs();
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga per pcs harus diisi dan lebih dari 0.");
        }
        double nominal = qty * harga;
        String metode = (String) cbMetode.getSelectedItem();
        String ket = txtKeterangan.getText().trim();

        return new TransaksiPemasukan(id.isEmpty() ? null : id, tanggal, kategori, pelanggan, qty, nominal, metode, ket);
    }

    private void handleSave() {
        try {
            TransaksiPemasukan item = readForm(false);
            item.setId(null);
            service.addPemasukan(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pemasukan berhasil disimpan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            TransaksiPemasukan item = readForm(true);
            service.updatePemasukan(item);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pemasukan berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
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
                "Yakin ingin menghapus transaksi pemasukan " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deletePemasukan(id);
            resetForm();
            refreshTable();
            onDataChanged.run();
        }
    }

    private void populateFormFromRow(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        service.getAllPemasukan().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .ifPresent(p -> {
                    txtId.setText(p.getId());
                    txtTanggal.setText(CurrencyFormatter.formatDateInput(p.getTanggal()));
                    pilihKategori(p.getKategori());
                    double hargaLama = p.getJumlah() > 0 ? p.getNominal() / p.getJumlah() : p.getNominal();
                    Produk produk = selectedProduk();
                    sedangMengisiForm = true;
                    if (produk != null && Math.abs(hargaLama - produk.hargaGrosir()) < 0.5) {
                        cbJenisHarga.setSelectedIndex(1);
                    } else if (produk != null) {
                        cbJenisHarga.setSelectedIndex(0);
                    }
                    sedangMengisiForm = false;
                    txtPelanggan.setText(p.getSumberPelanggan());
                    txtJumlah.setText(String.valueOf(p.getJumlah()));
                    // Tampilkan harga yang tersimpan (bisa berbeda bila harga katalog berubah)
                    txtHarga.setText(CurrencyFormatter.formatPlainNumber(Math.round(hargaLama)));
                    hitungTotal();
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
        hapusKategoriLama();
        cbJenisHarga.setSelectedIndex(-1);
        cbKategori.setSelectedIndex(0);
        onProdukChanged();
        txtPelanggan.setText("");
        txtJumlah.setText("1");
        hitungTotal();
        cbMetode.setSelectedIndex(0);
        txtKeterangan.setText("");
        table.clearSelection();

        lblModeBadge.setText("Tambah Transaksi Baru");
        lblModeBadge.setBackground(ThemeColors.SUCCESS_SOFT);
        lblModeBadge.setForeground(ThemeColors.SUCCESS);
    }

    public final void refreshTable() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String filterProduk = (String) cbFilterProduk.getSelectedItem();
        List<TransaksiPemasukan> list = service.getAllPemasukan();
        tableModel.setRowCount(0);
        double total = 0;
        for (TransaksiPemasukan p : list) {
            String hay = (p.getId() + " " + p.getKategori() + " " + p.getSumberPelanggan() + " " + p.getKeterangan()).toLowerCase();
            if (!keyword.isEmpty() && !hay.contains(keyword)) {
                continue;
            }
            if (filterProduk != null && !"Semua Produk".equals(filterProduk) && !filterProduk.equals(p.getKategori())) {
                continue;
            }
            total += p.getNominal();
            tableModel.addRow(new Object[]{
                    p.getId(),
                    CurrencyFormatter.formatDate(p.getTanggal()),
                    p.getKategori(),
                    p.getSumberPelanggan(),
                    p.getJumlah(),
                    CurrencyFormatter.formatRupiah(p.getNominal()),
                    p.getMetodePembayaran(),
                    p.getKeterangan()
            });
        }
        lblTotalPemasukan.setText(CurrencyFormatter.formatRupiah(total));
        heroBanner.updateStats(tableModel.getRowCount() + " Catatan", "Total: " + CurrencyFormatter.formatRupiah(total));
    }
}
