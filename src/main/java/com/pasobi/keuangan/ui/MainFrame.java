package com.pasobi.keuangan.ui;

import com.pasobi.keuangan.model.User;
import com.pasobi.keuangan.service.AuthService;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.service.UserAccountService;
import com.pasobi.keuangan.ui.components.ConfirmDialog;
import com.pasobi.keuangan.ui.components.NavIcon;
import com.pasobi.keuangan.ui.components.OndelIcon;
import com.pasobi.keuangan.ui.panels.DashboardPanel;
import com.pasobi.keuangan.ui.panels.LaporanPanel;
import com.pasobi.keuangan.ui.panels.PemasukanPanel;
import com.pasobi.keuangan.ui.panels.UserManagementPanel;
import com.pasobi.keuangan.ui.panels.TransaksiPengeluaranPanel;
import com.pasobi.keuangan.util.CurrencyFormatter;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Jendela utama aplikasi Manajemen Keuangan IKM Ondel-Ondel Pasobi
 * dengan tata letak portal web perusahaan (Enterprise Web Portal Shell).
 */
public class MainFrame extends JFrame {

    private final KeuanganService service;
    private final AuthService authService;
    private final UserAccountService userAccountService;
    private final User loggedInUser;
    private final boolean isAdmin;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private final Map<String, String> pageHints = new LinkedHashMap<>();
    private final Map<String, String> pageBreadcrumbs = new LinkedHashMap<>();
    private final JLabel lblTopBreadcrumb = new JLabel("PORTAL PASOBI  /  IKHTISAR EKSEKUTIF");
    private final JLabel lblTopPageTitle = new JLabel("Ringkasan Keuangan");

    private String activeKey = "DASHBOARD";

    private final DashboardPanel dashboardPanel;
    private final PemasukanPanel pemasukanPanel;
    private final TransaksiPengeluaranPanel transaksiPengeluaranPanel;
    private final LaporanPanel laporanPanel;
    private UserManagementPanel userManagementPanel;

    public MainFrame(KeuanganService service, AuthService authService,
                      UserAccountService userAccountService, User loggedInUser) {
        this.service = service;
        this.authService = authService;
        this.userAccountService = userAccountService;
        this.loggedInUser = loggedInUser;
        this.isAdmin = loggedInUser == null || "ADMIN".equalsIgnoreCase(loggedInUser.getRole());

        setTitle("Portal Perusahaan — Sistem Manajemen Keuangan IKM Ondel-Ondel Pasobi");
        Image appIcon = OndelIcon.getLogoImage();
        if (appIcon != null) {
            setIconImage(appIcon);
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 790);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Runnable refreshAll = this::refreshAllViews;

        dashboardPanel = new DashboardPanel(service, this::navigateTo);
        pemasukanPanel = new PemasukanPanel(service, refreshAll);
        transaksiPengeluaranPanel = new TransaksiPengeluaranPanel(service, refreshAll);
        laporanPanel = new LaporanPanel(service);

        pemasukanPanel.setCanDelete(isAdmin);
        transaksiPengeluaranPanel.setCanDelete(isAdmin);

        contentArea.setBackground(ThemeColors.BG_MAIN);
        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(pemasukanPanel, "PEMASUKAN");
        contentArea.add(transaksiPengeluaranPanel, "TRANSAKSI_PENGELUARAN");
        contentArea.add(laporanPanel, "LAPORAN");

        if (isAdmin && userAccountService != null) {
            Long currentId = loggedInUser != null ? loggedInUser.getId() : null;
            userManagementPanel = new UserManagementPanel(userAccountService, refreshAll, currentId);
            contentArea.add(userManagementPanel, "PENGGUNA");
        }

        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(ThemeColors.BG_MAIN);
        rightWrapper.add(buildTopHeader(), BorderLayout.NORTH);
        rightWrapper.add(contentArea, BorderLayout.CENTER);
        rightWrapper.add(buildCorporateFooter(), BorderLayout.SOUTH);

        add(rightWrapper, BorderLayout.CENTER);

        navigateTo("DASHBOARD");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(246, 0));
        sidebar.setBackground(ThemeColors.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeColors.BORDER_LIGHT));

        // Header Brand Perusahaan
        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setBackground(ThemeColors.SIDEBAR_BRAND_PANEL);
        brandPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(16, 16, 16, 14)
        ));

        JPanel logoBadge = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(ThemeColors.BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(46, 46));
        logoBadge.add(new JLabel(new OndelIcon(38), SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblEnterprise = new JLabel("ENTERPRISE PORTAL");
        lblEnterprise.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblEnterprise.setForeground(ThemeColors.BRAND_PRIMARY);

        JLabel lblPasobi = new JLabel("PASOBI");
        lblPasobi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPasobi.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Ondel-Ondel Betawi");
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSub.setForeground(ThemeColors.ACCENT_GOLD);

        brandText.add(lblEnterprise);
        brandText.add(lblPasobi);
        brandText.add(lblSub);

        brandPanel.add(logoBadge, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Menu Navigasi Terkelompok ala Portal Web Korporat
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 14, 12));

        addSectionHeader(menuPanel, "IKHTISAR EKSEKUTIF");
        addNavItem(menuPanel, "DASHBOARD", "Dashboard Utama", "Ringkasan Keuangan",
                "Pantau arus kas & laba bersih usaha secara real-time",
                "PORTAL PASOBI  /  IKHTISAR EKSEKUTIF", NavIcon.Type.DASHBOARD);

        menuPanel.add(Box.createVerticalStrut(12));
        addSectionHeader(menuPanel, "TRANSAKSI & OPERASIONAL");
        addNavItem(menuPanel, "PEMASUKAN", "Uang Masuk", "Pencatatan Pemasukan",
                "Catat hasil penjualan produk, pesanan & sewa",
                "PORTAL PASOBI  /  TRANSAKSI & OPERASIONAL", NavIcon.Type.MASUK);
        addNavItem(menuPanel, "TRANSAKSI_PENGELUARAN", "Transaksi Pengeluaran", "Transaksi Pengeluaran",
                "Kelola pembelian bahan baku, biaya produksi & pengeluaran operasional dalam satu menu",
                "PORTAL PASOBI  /  TRANSAKSI & OPERASIONAL", NavIcon.Type.KELUAR);

        menuPanel.add(Box.createVerticalStrut(12));
        addSectionHeader(menuPanel, "PELAPORAN & TATA KELOLA");
        addNavItem(menuPanel, "LAPORAN", "Laporan & Ekspor", "Pusat Laporan Keuangan",
                "Pratinjau rekap laba rugi & unduh Excel / PDF resmi",
                "PORTAL PASOBI  /  PELAPORAN & TATA KELOLA", NavIcon.Type.LAPORAN);

        if (isAdmin && userManagementPanel != null) {
            addNavItem(menuPanel, "PENGGUNA", "Manajemen Pengguna", "Manajemen Pengguna & Akses",
                    "Kelola akun pengelola Admin & Staff perusahaan",
                    "PORTAL PASOBI  /  PELAPORAN & TATA KELOLA", NavIcon.Type.USERS);
        }

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // Kartu Profil Pengguna Aktif + Tombol Keluar di Kaki Sidebar
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 12, 14, 12)
        ));

        JPanel userCard = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(249, 248, 245));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g2.setColor(ThemeColors.BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
                g2.dispose();
            }
        };
        userCard.setOpaque(false);
        userCard.setAlignmentX(LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        userCard.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        String displayName = loggedInUser != null ? loggedInUser.getNamaLengkap() : "Admin Pasobi";
        String displayRole = isAdmin ? "ADMIN" : "STAFF";
        String initials = initialsOf(displayName);

        JLabel avatar = new JLabel(initials, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeColors.BRAND_PRIMARY_SOFT);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(new Color(217, 61, 96, 60));
                g2.drawOval(0, 0, getWidth() - 2, getHeight() - 2);
                // Titik status online hijau
                g2.setColor(Color.WHITE);
                g2.fillOval(getWidth() - 11, getHeight() - 11, 10, 10);
                g2.setColor(new Color(22, 163, 74));
                g2.fillOval(getWidth() - 9, getHeight() - 9, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        avatar.setForeground(ThemeColors.BRAND_PRIMARY);

        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        JLabel uName = new JLabel(displayName);
        uName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uName.setForeground(ThemeColors.TEXT_PRIMARY);
        JLabel uRole = new JLabel("Peran: " + displayRole);
        uRole.setFont(new Font("Segoe UI", Font.BOLD, 10));
        uRole.setForeground(isAdmin ? ThemeColors.BRAND_PRIMARY : ThemeColors.INFO);
        userInfo.add(uName);
        userInfo.add(Box.createVerticalStrut(1));
        userInfo.add(uRole);

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userInfo, BorderLayout.CENTER);

        footer.add(userCard);
        footer.add(Box.createVerticalStrut(8));
        footer.add(createLogoutButton());
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addSectionHeader(JPanel parent, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(ThemeColors.TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 0));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
    }

    private JButton createLogoutButton() {
        JButton btnLogout = new JButton("Keluar dari Portal", new NavIcon(NavIcon.Type.LOGOUT, 16, ThemeColors.TEXT_SECONDARY)) {
            private boolean hovered;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? ThemeColors.DANGER_SOFT : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(hovered ? new Color(254, 205, 211) : ThemeColors.BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(ThemeColors.TEXT_PRIMARY);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setOpaque(false);
        btnLogout.setIconTextGap(10);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogout.setPreferredSize(new Dimension(230, 38));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btnLogout.addActionListener(e -> prosesLogout());
        return btnLogout;
    }

    private void prosesLogout() {
        boolean konfirmasi = ConfirmDialog.show(
                this,
                "Keluar dari Sesi?",
                "Anda akan keluar dari Portal Keuangan Pasobi. Seluruh data yang sudah disimpan tetap aman di database.",
                "Ya, Keluar", "Batal", true
        );

        if (konfirmasi) {
            LoginFrame loginFrame = new LoginFrame(service, authService, userAccountService);
            loginFrame.setVisible(true);
            dispose();
        }
    }

    private static String initialsOf(String name) {
        if (name == null || name.isBlank()) {
            return "??";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
            if (sb.length() >= 2) {
                break;
            }
        }
        return sb.length() > 0 ? sb.toString() : "??";
    }

    private void addNavItem(JPanel parent, String key, String buttonLabel,
                            String pageTitle, String hint, String breadcrumb, NavIcon.Type iconType) {
        pageTitles.put(key, pageTitle);
        pageHints.put(key, hint);
        pageBreadcrumbs.put(key, breadcrumb);

        SidebarNavButton btn = new SidebarNavButton(buttonLabel, iconType);
        btn.addActionListener(e -> navigateTo(key));
        navButtons.put(key, btn);

        parent.add(btn);
        parent.add(Box.createVerticalStrut(3));
    }

    private JPanel buildTopHeader() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 68));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 26, 10, 26)
        ));

        JPanel leftBox = new JPanel();
        leftBox.setOpaque(false);
        leftBox.setLayout(new BoxLayout(leftBox, BoxLayout.Y_AXIS));

        lblTopBreadcrumb.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTopBreadcrumb.setForeground(ThemeColors.TEXT_MUTED);
        lblTopBreadcrumb.setAlignmentX(LEFT_ALIGNMENT);

        lblTopPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTopPageTitle.setForeground(ThemeColors.TEXT_PRIMARY);
        lblTopPageTitle.setAlignmentX(LEFT_ALIGNMENT);

        leftBox.add(lblTopBreadcrumb);
        leftBox.add(Box.createVerticalStrut(2));
        leftBox.add(lblTopPageTitle);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        rightInfo.setOpaque(false);

        JLabel statusChip = createHeaderChip(
                "MySQL Aktif",
                ThemeColors.SUCCESS,
                ThemeColors.SUCCESS_SOFT,
                new Color(21, 128, 61, 45),
                true
        );
        JLabel lblDate = createHeaderChip(
                CurrencyFormatter.formatDate(LocalDate.now()),
                ThemeColors.TEXT_SECONDARY,
                new Color(248, 248, 246),
                ThemeColors.BORDER_LIGHT,
                false
        );
        JLabel badge = createHeaderChip(
                "IKM Ondel-Ondel Pasobi",
                ThemeColors.ACCENT_GOLD,
                ThemeColors.ACCENT_GOLD_SOFT,
                new Color(180, 105, 43, 50),
                false
        );

        rightInfo.add(statusChip);
        rightInfo.add(lblDate);
        rightInfo.add(badge);

        top.add(leftBox, BorderLayout.WEST);
        top.add(rightInfo, BorderLayout.EAST);
        return top;
    }

    private JLabel createHeaderChip(String text, Color fg, Color bg, Color border, boolean showDot) {
        JLabel chip = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                if (showDot) {
                    g2.setColor(fg);
                    g2.fillOval(10, (getHeight() - 7) / 2, 7, 7);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setFont(new Font("Segoe UI", Font.BOLD, 11));
        chip.setForeground(fg);
        chip.setBorder(BorderFactory.createEmptyBorder(5, showDot ? 23 : 11, 5, 11));
        return chip;
    }

    private JPanel buildCorporateFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setPreferredSize(new Dimension(0, 32));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(6, 26, 6, 26)
        ));

        JLabel left = new JLabel("© IKM Ondel-Ondel Pasobi — Sistem Informasi Manajemen Keuangan & Produksi Terpadu");
        left.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        left.setForeground(ThemeColors.TEXT_SECONDARY);

        JLabel right = new JLabel("Portal Internal Perusahaan  ·  Mata Uang: IDR (Rp)");
        right.setFont(new Font("Segoe UI", Font.BOLD, 11));
        right.setForeground(ThemeColors.TEXT_MUTED);

        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    public final void navigateTo(String key) {
        this.activeKey = key;
        cardLayout.show(contentArea, key);
        lblTopBreadcrumb.setText(pageBreadcrumbs.getOrDefault(key, "PORTAL PASOBI"));
        lblTopPageTitle.setText(pageTitles.getOrDefault(key, "Keuangan Pasobi"));

        for (Map.Entry<String, SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(key));
        }

        if ("DASHBOARD".equals(key)) {
            dashboardPanel.scrollToTop();
            dashboardPanel.refreshData();
        } else if ("LAPORAN".equals(key)) {
            laporanPanel.refreshData();
        }
    }

    private void refreshAllViews() {
        dashboardPanel.refreshData();
        laporanPanel.refreshData();
    }

    /** Tombol navigasi sidebar dengan gaya pill portal web modern dan indikator aksen kiri. */
    private static class SidebarNavButton extends JButton {
        private final NavIcon.Type iconType;
        private boolean active;
        private boolean hovered;

        SidebarNavButton(String text, NavIcon.Type iconType) {
            super(text);
            this.iconType = iconType;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setIconTextGap(11);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(222, 40));
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
            setActive(false);
        }

        void setActive(boolean active) {
            this.active = active;
            Color fg = active ? ThemeColors.BRAND_PRIMARY : new Color(75, 80, 90);
            setForeground(fg);
            setIcon(new NavIcon(iconType, 17, fg));
            setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(ThemeColors.BRAND_PRIMARY_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(217, 61, 96, 42));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(ThemeColors.BRAND_PRIMARY);
                g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
            } else if (hovered) {
                g2.setColor(ThemeColors.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
