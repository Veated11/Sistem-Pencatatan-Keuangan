package com.pasobi.keuangan.ui.panels;

import com.pasobi.keuangan.model.User;
import com.pasobi.keuangan.service.UserAccountService;
import com.pasobi.keuangan.ui.components.ConfirmDialog;
import com.pasobi.keuangan.ui.components.EmptyStateTableWrapper;
import com.pasobi.keuangan.ui.components.ModernTableHelper;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.PageHeroBanner;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Manajemen Pengguna (hanya untuk peran Admin): membuat, mengubah,
 * dan menghapus akun Admin/Staff yang dapat masuk ke aplikasi.
 */
public class UserManagementPanel extends JPanel {

    private final UserAccountService userAccountService;
    private final Runnable onDataChanged;
    private final Long currentUserId;

    private final JTextField txtId = ThemeColors.createTextField();
    private final JTextField txtUsername = ThemeColors.createTextField();
    private final JTextField txtNamaLengkap = ThemeColors.createTextField();
    private final JComboBox<String> cbRole = ThemeColors.createComboBox(new String[]{"ADMIN", "STAFF"});
    private final JPasswordField txtPassword = new JPasswordField();

    private final JLabel lblModeBadge = new JLabel("Tambah Pengguna Baru");
    private final JButton btnSimpan = ThemeColors.createPrimaryButton("Simpan Pengguna");
    private final JButton btnUbah = ThemeColors.createSecondaryButton("Simpan Perubahan");
    private final JButton btnHapus = ThemeColors.createDangerButton("Hapus");
    private final JButton btnReset = ThemeColors.createSecondaryButton("Reset");

    private final PageHeroBanner heroBanner = new PageHeroBanner(
            "PELAPORAN & TATA KELOLA  ·  OTORISASI PENGGUNA",
            "Manajemen Pengguna & Hak Akses",
            "Kelola akun pengelola Admin dan Staff yang memiliki izin masuk ke portal keuangan perusahaan",
            ThemeColors.BRAND_PRIMARY,
            NavIcon.Type.USERS
    );
    private final DefaultTableModel tableModel;
    private final JTable table;

    public UserManagementPanel(UserAccountService userAccountService, Runnable onDataChanged, Long currentUserId) {
        this.userAccountService = userAccountService;
        this.onDataChanged = onDataChanged;
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout());
        setBackground(ThemeColors.BG_MAIN);

        JPanel formCard = ThemeColors.createAccentedCardPanel(ThemeColors.BRAND_PRIMARY);
        formCard.setLayout(new BorderLayout(0, 14));

        JPanel formHead = new JPanel(new BorderLayout());
        formHead.setOpaque(false);
        JLabel formTitle = ThemeColors.createSectionTitle("Kelola Akun Pengguna");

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

        addGridField(grid, g, 0, 0, "ID Pengguna", txtId);
        addGridField(grid, g, 1, 0, "Username", txtUsername);
        addGridField(grid, g, 2, 0, "Peran", cbRole);

        addGridField(grid, g, 0, 1, "Nama Lengkap", txtNamaLengkap);
        addGridField(grid, g, 1, 1, "Password (kosongkan jika tidak diubah)", txtPassword);

        formCard.add(grid, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnBar.setOpaque(false);
        btnBar.add(btnSimpan);
        btnBar.add(btnUbah);
        btnBar.add(btnHapus);
        btnBar.add(btnReset);
        formCard.add(btnBar, BorderLayout.SOUTH);

        JPanel tableCard = ThemeColors.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        JLabel lblList = ThemeColors.createSectionTitle("Daftar Pengguna");
        tableTop.add(lblList, BorderLayout.WEST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Username", "Nama Lengkap", "Peran"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        ModernTableHelper.styleTable(table);
        ModernTableHelper.applyIdCodeRenderer(table, 0);
        ModernTableHelper.applyRoleBadgeRenderer(table, 3);
        JScrollPane scroll = new JScrollPane(table);
        ThemeColors.styleScrollPane(scroll);
        scroll.setPreferredSize(new Dimension(0, 320));
        tableCard.add(EmptyStateTableWrapper.wrap(table, scroll, NavIcon.Type.USERS,
                "Belum ada pengguna terdaftar",
                "Tambahkan akun Admin atau Staff melalui formulir di atas."), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel tip = new JLabel("Admin memiliki akses penuh termasuk hapus data & kelola akun. Staff hanya dapat mencatat & melihat transaksi.");
        tip.setFont(ThemeColors.FONT_CAPTION);
        tip.setForeground(ThemeColors.TEXT_SECONDARY);
        footer.add(tip, BorderLayout.WEST);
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
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 34));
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

    private void handleSave() {
        try {
            String username = txtUsername.getText().trim();
            if (username.isEmpty()) {
                throw new IllegalArgumentException("Username wajib diisi.");
            }
            if (userAccountService.usernameExists(username)) {
                throw new IllegalArgumentException("Username sudah digunakan, silakan pilih yang lain.");
            }
            String nama = txtNamaLengkap.getText().trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException("Nama lengkap wajib diisi.");
            }
            String password = new String(txtPassword.getPassword());
            if (password.isBlank()) {
                throw new IllegalArgumentException("Password wajib diisi untuk pengguna baru.");
            }
            String role = (String) cbRole.getSelectedItem();
            userAccountService.createUser(username, password, nama, role);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Pengguna baru berhasil ditambahkan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                throw new IllegalArgumentException("Pilih baris data pengguna pada tabel terlebih dahulu untuk diubah.");
            }
            String nama = txtNamaLengkap.getText().trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException("Nama lengkap wajib diisi.");
            }
            String role = (String) cbRole.getSelectedItem();
            String password = new String(txtPassword.getPassword());
            userAccountService.updateUser(Long.valueOf(idText), nama, role, password.isBlank() ? null : password);
            resetForm();
            refreshTable();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Data pengguna berhasil diperbarui.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pengguna yang ingin dihapus pada tabel.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long id = Long.valueOf(idText);
        if (id.equals(currentUserId)) {
            JOptionPane.showMessageDialog(this, "Anda tidak dapat menghapus akun yang sedang digunakan.", "Tidak Diizinkan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean confirm = ConfirmDialog.show(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                "Hapus Pengguna?",
                "Akun pengguna " + txtUsername.getText().trim() + " akan dihapus permanen dan tidak dapat masuk lagi.",
                "Ya, Hapus", "Batal", true
        );
        if (confirm) {
            userAccountService.deleteUser(id);
            resetForm();
            refreshTable();
            onDataChanged.run();
        }
    }

    private void populateFormFromRow(int viewRow) {
        int row = table.convertRowIndexToModel(viewRow);
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        userAccountService.getAllUsers().stream()
                .filter(u -> String.valueOf(u.getId()).equals(id))
                .findFirst()
                .ifPresent(u -> {
                    txtId.setText(String.valueOf(u.getId()));
                    txtUsername.setText(u.getUsername());
                    txtUsername.setEditable(false);
                    txtNamaLengkap.setText(u.getNamaLengkap());
                    cbRole.setSelectedItem(u.getRole());
                    txtPassword.setText("");

                    lblModeBadge.setText("Mengubah Pengguna " + u.getUsername());
                    lblModeBadge.setBackground(ThemeColors.ACCENT_GOLD_SOFT);
                    lblModeBadge.setForeground(ThemeColors.ACCENT_GOLD);
                });
    }

    public final void resetForm() {
        txtId.setText("");
        txtUsername.setText("");
        txtUsername.setEditable(true);
        txtNamaLengkap.setText("");
        cbRole.setSelectedIndex(1);
        txtPassword.setText("");
        table.clearSelection();

        lblModeBadge.setText("Tambah Pengguna Baru");
        lblModeBadge.setBackground(ThemeColors.INFO_SOFT);
        lblModeBadge.setForeground(ThemeColors.INFO);
    }

    public final void refreshTable() {
        List<User> list = userAccountService.getAllUsers();
        tableModel.setRowCount(0);
        for (User u : list) {
            tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getNamaLengkap(),
                    "ADMIN".equalsIgnoreCase(u.getRole()) ? "Admin" : "Staff"
            });
        }
        heroBanner.updateStats(null, list.size() + " Akun Terdaftar");
    }
}
