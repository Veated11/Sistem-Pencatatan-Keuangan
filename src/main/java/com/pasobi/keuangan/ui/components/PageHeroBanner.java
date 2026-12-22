package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Banner header halaman bergaya portal web perusahaan modern.
 * Bila terdapat bilah aksi tambahan (seperti filter periode atau tombol ekspor),
 * bilah tersebut ditempatkan pada baris toolbar bawah di dalam kartu banner
 * sehingga judul dan deskripsi halaman tidak pernah terdesak atau terpotong ("...").
 */
public class PageHeroBanner extends JPanel {

    private final Color accentColor;
    private final JLabel lblStatPrimary = new JLabel();
    private final JLabel lblStatSecondary = new JLabel();
    private final JPanel statPillPrimary;
    private final JPanel statPillSecondary;

    public PageHeroBanner(String breadcrumb, String title, String subtitle,
                          Color accentColor, NavIcon.Type iconType) {
        this(breadcrumb, title, subtitle, accentColor, iconType, null, null);
    }

    public PageHeroBanner(String breadcrumb, String title, String subtitle,
                          Color accentColor, NavIcon.Type iconType, JComponent actionToolbar) {
        this(breadcrumb, title, subtitle, accentColor, iconType, actionToolbar,
                "Filter periode & pintasan aksi cepat:");
    }

    public PageHeroBanner(String breadcrumb, String title, String subtitle,
                          Color accentColor, NavIcon.Type iconType,
                          JComponent actionToolbar, String toolbarHint) {
        this.accentColor = accentColor != null ? accentColor : ThemeColors.BRAND_PRIMARY;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, actionToolbar != null ? 156 : 104));

        // Baris Utama: Ikon + Judul di kiri, hanya chip ringkasan ringkas di kanan
        JPanel topRow = new JPanel(new BorderLayout(14, 0));
        topRow.setOpaque(false);

        JPanel leftWrap = new JPanel(new BorderLayout(14, 0));
        leftWrap.setOpaque(false);

        JPanel iconBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = PageHeroBanner.this.accentColor;
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 24));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                new NavIcon(iconType, 21, c).paintIcon(this, g2,
                        (getWidth() - 21) / 2, (getHeight() - 21) / 2);
                g2.dispose();
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(46, 46));
        JPanel iconHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        iconHolder.setOpaque(false);
        iconHolder.add(iconBox);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        JLabel lblCrumb = new JLabel(breadcrumb.toUpperCase());
        lblCrumb.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblCrumb.setForeground(this.accentColor);
        lblCrumb.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);
        lblTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.TEXT_SECONDARY);
        lblSub.setAlignmentX(LEFT_ALIGNMENT);

        textStack.add(lblCrumb);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(lblTitle);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(lblSub);

        leftWrap.add(iconHolder, BorderLayout.WEST);
        leftWrap.add(textStack, BorderLayout.CENTER);

        JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        rightWrap.setOpaque(false);

        statPillSecondary = createPillPanel(lblStatSecondary, false);
        statPillPrimary = createPillPanel(lblStatPrimary, true);
        statPillSecondary.setVisible(false);
        statPillPrimary.setVisible(false);

        rightWrap.add(statPillSecondary);
        rightWrap.add(statPillPrimary);

        topRow.add(leftWrap, BorderLayout.CENTER);
        topRow.add(rightWrap, BorderLayout.EAST);
        add(topRow, BorderLayout.CENTER);

        // Baris Kedua (Opsional): Toolbar filter / aksi memiliki lebar penuh sehingga tidak pernah terpotong
        if (actionToolbar != null) {
            JPanel bottomBar = new JPanel(new BorderLayout(12, 0));
            bottomBar.setOpaque(false);
            bottomBar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(236, 234, 228)),
                    BorderFactory.createEmptyBorder(10, 2, 0, 0)
            ));

            JLabel lblHint = new JLabel(toolbarHint != null ? toolbarHint : "");
            lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblHint.setForeground(ThemeColors.TEXT_SECONDARY);

            bottomBar.add(lblHint, BorderLayout.WEST);
            bottomBar.add(actionToolbar, BorderLayout.EAST);
            add(bottomBar, BorderLayout.SOUTH);
        }
    }

    private JPanel createPillPanel(JLabel targetLabel, boolean accent) {
        JPanel pill = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = PageHeroBanner.this.accentColor;
                if (accent) {
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 20));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 65));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else {
                    g2.setColor(new Color(248, 248, 246));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(ThemeColors.BORDER_LIGHT);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
            }
        };
        pill.setOpaque(false);
        pill.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        targetLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        targetLabel.setForeground(accent ? this.accentColor : ThemeColors.TEXT_SECONDARY);
        pill.add(targetLabel, BorderLayout.CENTER);
        return pill;
    }

    /** Memperbarui chip ringkasan di sudut kanan atas banner. */
    public void updateStats(String secondaryText, String primaryText) {
        if (secondaryText != null && !secondaryText.isBlank()) {
            lblStatSecondary.setText(secondaryText);
            statPillSecondary.setVisible(true);
        } else {
            statPillSecondary.setVisible(false);
        }
        if (primaryText != null && !primaryText.isBlank()) {
            lblStatPrimary.setText(primaryText);
            statPillPrimary.setVisible(true);
        } else {
            statPillPrimary.setVisible(false);
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(15, 23, 42, 10));
        g2.fillRoundRect(1, 3, w - 2, h - 3, 16, 16);

        Color tint = new Color(
                (255 * 11 + accentColor.getRed()) / 12,
                (255 * 11 + accentColor.getGreen()) / 12,
                (255 * 11 + accentColor.getBlue()) / 12
        );
        g2.setPaint(new GradientPaint(0, 0, Color.WHITE, w, h, tint));
        g2.fillRoundRect(0, 0, w - 1, h - 3, 16, 16);

        g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w - 1, h - 3, 16, 16));
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 12));
        g2.fillOval(w - 170, -60, 190, 190);
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 9));
        g2.fillOval(w - 95, 10, 140, 140);

        g2.setColor(accentColor);
        g2.fillRoundRect(0, 14, 4, Math.max(16, h - 31), 4, 4);
        g2.setClip(null);

        g2.setColor(ThemeColors.BORDER_LIGHT);
        g2.drawRoundRect(0, 0, w - 1, h - 3, 16, 16);

        g2.dispose();
        super.paintComponent(g);
    }
}
