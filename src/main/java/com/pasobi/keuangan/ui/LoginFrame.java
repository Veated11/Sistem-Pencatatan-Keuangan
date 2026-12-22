package com.pasobi.keuangan.ui;

import com.pasobi.keuangan.model.User;
import com.pasobi.keuangan.service.AuthService;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.service.UserAccountService;
import com.pasobi.keuangan.ui.components.ModernButton;
import com.pasobi.keuangan.ui.components.OndelIcon;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Portal login korporat bergaya aplikasi web perusahaan modern untuk Keuangan Pasobi.
 */
public class LoginFrame extends JFrame {

    private final KeuanganService service;
    private final AuthService authService;
    private final UserAccountService userAccountService;
    private final Preferences preferences = safePreferences();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JCheckBox chkIngatSaya = new JCheckBox("Ingat username saya di perangkat ini");

    private static Preferences safePreferences() {
        try {
            return Preferences.userNodeForPackage(LoginFrame.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public LoginFrame(KeuanganService service, AuthService authService, UserAccountService userAccountService) {
        this.service = service;
        this.authService = authService;
        this.userAccountService = userAccountService;

        setTitle("Portal Perusahaan — Sistem Manajemen Keuangan Pasobi");
        Image appIcon = OndelIcon.getLogoImage();
        if (appIcon != null) {
            setIconImage(appIcon);
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 585);
        setMinimumSize(new Dimension(800, 525));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Latar gradasi hangat korporat selaras identitas Pasobi
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(252, 248, 243),
                        0, h, new Color(242, 229, 214));
                g2.setPaint(gradient);
                g2.fillRect(0, 0, w, h);

                // Ornamen lingkaran arsitektural samar ala portal enterprise
                g2.setColor(new Color(217, 61, 96, 14));
                g2.fillOval(-70, -70, 230, 230);
                g2.setColor(new Color(180, 105, 43, 15));
                g2.fillOval(w - 150, h - 160, 230, 230);
                g2.setColor(new Color(217, 61, 96, 10));
                g2.drawOval(w / 2 - 150, h / 2 - 165, 300, 300);

                // Strip identitas utama di sisi kiri
                GradientPaint barGrad = new GradientPaint(
                        0, 0, ThemeColors.BRAND_PRIMARY,
                        0, h, ThemeColors.ACCENT_GOLD);
                g2.setPaint(barGrad);
                g2.fillRect(0, 0, 5, h);
                g2.dispose();
            }
        };
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(395, 585));
        brand.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeColors.BORDER_LIGHT),
                new EmptyBorder(34, 34, 28, 32)
        ));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        // Badge atas ala website perusahaan
        JPanel topBadgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        topBadgeWrap.setOpaque(false);
        JLabel topPill = new JLabel("PORTAL KEUANGAN PERUSAHAAN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 215));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(217, 61, 96, 55));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        topPill.setFont(new Font("Segoe UI", Font.BOLD, 10));
        topPill.setForeground(ThemeColors.BRAND_PRIMARY);
        topPill.setBorder(new EmptyBorder(5, 14, 5, 14));
        topBadgeWrap.add(topPill);
        topBadgeWrap.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        topBadgeWrap.setMaximumSize(new Dimension(330, 30));
        brand.add(topBadgeWrap);

        brand.add(Box.createVerticalGlue());

        // Kartu emblem putih bersih proporsional untuk menonjolkan logo resmi Pasobi
        JPanel logoCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 12));
                g2.fillRoundRect(2, 5, getWidth() - 4, getHeight() - 5, 28, 28);
                g2.setColor(new Color(255, 255, 255, 240));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 5, 28, 28);
                g2.setColor(new Color(228, 224, 216));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 5, 28, 28);
                g2.dispose();
            }
        };
        logoCard.setOpaque(false);
        logoCard.setPreferredSize(new Dimension(204, 204));
        logoCard.setMaximumSize(new Dimension(204, 204));
        logoCard.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        JLabel bigLogo = new JLabel(new OndelIcon(168), SwingConstants.CENTER);
        logoCard.add(bigLogo, BorderLayout.CENTER);
        brand.add(logoCard);

        brand.add(Box.createVerticalStrut(24));

        JLabel title = new JLabel("Keuangan Pasobi", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(ThemeColors.TEXT_PRIMARY);
        title.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("IKM ONDEL-ONDEL BETAWI", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        subtitle.setForeground(ThemeColors.ACCENT_GOLD);
        subtitle.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        brand.add(title);
        brand.add(Box.createVerticalStrut(5));
        brand.add(subtitle);
        brand.add(Box.createVerticalStrut(14));

        JLabel tagline = new JLabel(
                "<html><div style='text-align:center;width:270px;'>Sistem terpadu pengelolaan arus kas, bahan baku, biaya produksi, dan pelaporan keuangan usaha.</div></html>",
                SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(ThemeColors.TEXT_SECONDARY);
        tagline.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        brand.add(tagline);

        brand.add(Box.createVerticalGlue());

        JLabel footerNote = new JLabel("© IKM Ondel-Ondel Pasobi · Portal Internal Perusahaan", SwingConstants.CENTER);
        footerNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerNote.setForeground(ThemeColors.TEXT_SECONDARY);
        footerNote.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        brand.add(footerNote);

        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(38, 58, 28, 58));

        // Baris status sistem di kanan atas dengan titik hijau Java2D (tanpa karakter simbol Unicode)
        JPanel topRightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRightBar.setOpaque(false);
        JLabel statusBadge = new JLabel("Sistem Siap  |  Autentikasi Terenkripsi", new StatusDotIcon(ThemeColors.SUCCESS), SwingConstants.LEFT) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeColors.SUCCESS_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(21, 128, 61, 45));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusBadge.setIconTextGap(7);
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusBadge.setForeground(ThemeColors.SUCCESS);
        statusBadge.setBorder(new EmptyBorder(5, 12, 5, 12));
        topRightBar.add(statusBadge);
        area.add(topRightBar, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel welcomeTag = new JLabel("OTORISASI AKSES PENGGUNA");
        welcomeTag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        welcomeTag.setForeground(ThemeColors.BRAND_PRIMARY);
        welcomeTag.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Selamat Datang Kembali");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(ThemeColors.TEXT_PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Masuk menggunakan akun pengelola untuk mengakses dashboard keuangan.");
        subtitle.setFont(ThemeColors.FONT_BODY);
        subtitle.setForeground(ThemeColors.TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        form.add(Box.createVerticalGlue());
        form.add(welcomeTag);
        form.add(Box.createVerticalStrut(4));
        form.add(heading);
        form.add(Box.createVerticalStrut(6));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(26));

        form.add(createFieldLabel("Username Pengelola"));
        form.add(Box.createVerticalStrut(6));
        styleInput(txtUsername, "Masukkan username akun Anda");
        form.add(txtUsername);

        form.add(Box.createVerticalStrut(18));
        form.add(createFieldLabel("Kata Sandi (Password)"));
        form.add(Box.createVerticalStrut(6));
        styleInput(txtPassword, "Masukkan password akun Anda");
        form.add(createPasswordRow());

        form.add(Box.createVerticalStrut(12));
        chkIngatSaya.setOpaque(false);
        chkIngatSaya.setFont(ThemeColors.FONT_BODY);
        chkIngatSaya.setForeground(ThemeColors.TEXT_SECONDARY);
        chkIngatSaya.setAlignmentX(LEFT_ALIGNMENT);
        String savedUsername = preferences != null ? preferences.get("savedUsername", "") : "";
        if (!savedUsername.isBlank()) {
            txtUsername.setText(savedUsername);
            chkIngatSaya.setSelected(true);
        }
        form.add(chkIngatSaya);

        form.add(Box.createVerticalStrut(22));
        JButton loginButton = createLoginButton();
        form.add(loginButton);
        getRootPane().setDefaultButton(loginButton);
        form.add(Box.createVerticalGlue());

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(241, 240, 236)),
                new EmptyBorder(12, 0, 0, 0)
        ));
        JLabel footerLeft = new JLabel("Divisi Keuangan & Produksi · IKM Ondel-Ondel Pasobi");
        footerLeft.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLeft.setForeground(ThemeColors.TEXT_MUTED);
        JLabel footerRight = new JLabel("v1.2 Enterprise");
        footerRight.setFont(new Font("Segoe UI", Font.BOLD, 11));
        footerRight.setForeground(ThemeColors.TEXT_MUTED);
        footerPanel.add(footerLeft, BorderLayout.WEST);
        footerPanel.add(footerRight, BorderLayout.EAST);

        area.add(form, BorderLayout.CENTER);
        area.add(footerPanel, BorderLayout.SOUTH);
        return area;
    }

    private static class StatusDotIcon implements Icon {
        private final Color color;

        StatusDotIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, 7, 7);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 7; }
        @Override public int getIconHeight() { return 9; }
    }

    private JPanel createPasswordRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.setPreferredSize(new Dimension(300, 44));
        row.setAlignmentX(LEFT_ALIGNMENT);

        txtPassword.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 8));
        char maskedCharacter = txtPassword.getEchoChar();
        Border normalBorder = BorderFactory.createLineBorder(ThemeColors.INPUT_BORDER, 1);
        Border focusBorder = BorderFactory.createLineBorder(ThemeColors.INPUT_FOCUS, 2);
        row.setBorder(normalBorder);

        txtPassword.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { row.setBorder(focusBorder); }
            @Override public void focusLost(FocusEvent e) { row.setBorder(normalBorder); }
        });

        row.add(txtPassword, BorderLayout.CENTER);

        JToggleButton toggle = new JToggleButton(new EyeIcon(false));
        toggle.setToolTipText("Tampilkan password");
        toggle.getAccessibleContext().setAccessibleName("Tampilkan atau sembunyikan password");
        toggle.setForeground(ThemeColors.TEXT_SECONDARY);
        toggle.setBackground(Color.WHITE);
        toggle.setContentAreaFilled(false);
        toggle.setFocusPainted(false);
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        toggle.setPreferredSize(new Dimension(42, 42));
        toggle.addActionListener(e -> {
            if (toggle.isSelected()) {
                txtPassword.setEchoChar((char) 0);
                toggle.setIcon(new EyeIcon(true));
                toggle.setToolTipText("Sembunyikan password");
            } else {
                txtPassword.setEchoChar(maskedCharacter);
                toggle.setIcon(new EyeIcon(false));
                toggle.setToolTipText("Tampilkan password");
            }
        });
        row.add(toggle, BorderLayout.EAST);
        return row;
    }

    private static class EyeIcon implements Icon {
        private final boolean visible;

        EyeIcon(boolean visible) {
            this.visible = visible;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D eye = new Path2D.Double();
            eye.moveTo(2, 9);
            eye.quadTo(10, 1, 18, 9);
            eye.quadTo(10, 17, 2, 9);
            g2.draw(eye);
            g2.drawOval(7, 6, 6, 6);
            g2.fillOval(9, 8, 2, 2);

            if (!visible) {
                g2.drawLine(3, 17, 17, 3);
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return 20; }
        @Override public int getIconHeight() { return 20; }
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(63, 63, 70));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void styleInput(JTextField field, String placeholderHint) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(ThemeColors.TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setToolTipText(placeholderHint);
        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeColors.INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(9, 12, 9, 12));
        Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeColors.INPUT_FOCUS, 2),
                BorderFactory.createEmptyBorder(8, 11, 8, 11));
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.setBorder(focused); }
            @Override public void focusLost(FocusEvent e) { field.setBorder(normal); }
        });
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setPreferredSize(new Dimension(300, 44));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    private JButton createLoginButton() {
        ModernButton button = new ModernButton(
                "Masuk ke Portal Keuangan",
                ThemeColors.BRAND_PRIMARY,
                ThemeColors.BRAND_PRIMARY_HOVER,
                Color.WHITE,
                null
        );
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(300, 45));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addActionListener(e -> prosesLogin());
        return button;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        java.util.Optional<User> authenticated = authService.authenticate(username, password);
        if (authenticated.isPresent()) {
            if (preferences != null) {
                if (chkIngatSaya.isSelected()) {
                    preferences.put("savedUsername", username);
                } else {
                    preferences.remove("savedUsername");
                }
            }
            MainFrame mainFrame = new MainFrame(service, authService, userAccountService, authenticated.get());
            mainFrame.setVisible(true);
            dispose();
        } else {
            if (preferences != null && !chkIngatSaya.isSelected()) {
                preferences.remove("savedUsername");
            }
            JOptionPane.showMessageDialog(this,
                    "Username atau password tidak cocok. Periksa kembali lalu coba lagi.",
                    "Login gagal", JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }
}
