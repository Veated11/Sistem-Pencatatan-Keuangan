package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Kartu ringkasan KPI eksekutif bergaya portal web perusahaan modern dengan garis aksen atas,
 * ornamen lingkaran lembut, dan tata letak responsif tanpa memotong teks pada layar laptop.
 */
public class SummaryCard extends RoundedPanel {

    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final JLabel lblSubtitle;
    private final IconBadge iconBadge;
    private Color accent;

    public SummaryCard(String title, String initialValue, String subtitle, Color accentColor) {
        this(title, initialValue, subtitle, accentColor, NavIcon.Type.TREND);
    }

    public SummaryCard(String title, String initialValue, String subtitle, Color accentColor, NavIcon.Type iconType) {
        super(16, ThemeColors.CARD_BG, ThemeColors.BORDER_LIGHT, true);
        this.accent = accentColor != null ? accentColor : ThemeColors.BRAND_PRIMARY;
        setTopAccentColor(this.accent);
        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(210, 132));
        setMinimumSize(new Dimension(175, 132));
        setBorder(BorderFactory.createEmptyBorder(15, 17, 14, 15));

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(ThemeColors.TEXT_SECONDARY);

        iconBadge = new IconBadge(iconType, this.accent);
        topRow.add(lblTitle, BorderLayout.CENTER);
        topRow.add(iconBadge, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        lblValue = new JLabel(initialValue);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblValue.setForeground(ThemeColors.TEXT_PRIMARY);
        lblValue.setAlignmentX(LEFT_ALIGNMENT);

        lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(ThemeColors.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(LEFT_ALIGNMENT);

        body.add(Box.createVerticalStrut(2));
        body.add(lblValue);
        body.add(Box.createVerticalStrut(5));
        body.add(lblSubtitle);

        add(topRow, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight() - 4;
        g2.setClip(new RoundRectangle2D.Double(0, 0, w - 1, Math.max(10, h), 16, 16));
        Color c = accent != null ? accent : ThemeColors.BRAND_PRIMARY;
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 10));
        g2.fillOval(w - 72, -26, 98, 98);
        g2.setClip(null);
        g2.dispose();
    }

    public void updateData(String value, String subtitle, Color valueColor) {
        lblValue.setText(value);
        lblValue.setForeground(valueColor != null ? valueColor : ThemeColors.TEXT_PRIMARY);
        lblSubtitle.setText(subtitle);
    }

    public void setAccentColor(Color color) {
        this.accent = color != null ? color : ThemeColors.BRAND_PRIMARY;
        setTopAccentColor(this.accent);
        iconBadge.setBadgeColor(this.accent);
        repaint();
    }

    private static class IconBadge extends JPanel {
        private Color color;
        private final NavIcon.Type iconType;

        IconBadge(NavIcon.Type iconType, Color color) {
            this.iconType = iconType;
            this.color = color != null ? color : ThemeColors.TEXT_PRIMARY;
            setOpaque(false);
            setPreferredSize(new Dimension(32, 32));
        }

        void setBadgeColor(Color color) {
            this.color = color != null ? color : ThemeColors.TEXT_PRIMARY;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 22));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 48));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            new NavIcon(iconType, 16, color).paintIcon(this, g2, (getWidth() - 16) / 2, (getHeight() - 16) / 2);
            g2.dispose();
        }
    }
}
