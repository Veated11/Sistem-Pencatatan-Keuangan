package com.pasobi.keuangan.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;

/**
 * Tombol korporat modern membulat dengan efek bayangan halus dan transisi hover ala web SaaS.
 */
public class ModernButton extends JButton {

    private Color normalBg;
    private Color hoverBg;
    private Color borderColor;
    private int radius = 10;
    private boolean hovered = false;

    public ModernButton(String text, Color normalBg, Color hoverBg, Color fgColor, Color borderColor) {
        super(text);
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;

        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(fgColor);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 16, 8, 16));
        setIconTextGap(8);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public ModernButton(String text, Icon icon, Color normalBg, Color hoverBg, Color fgColor, Color borderColor) {
        this(text, normalBg, hoverBg, fgColor, borderColor);
        setIcon(icon);
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public void setButtonColors(Color normalBg, Color hoverBg, Color fgColor, Color borderColor) {
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.borderColor = borderColor;
        setForeground(fgColor);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width + 8, 94), Math.max(d.height, 37));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color fill;
        if (!isEnabled()) {
            fill = new Color(241, 240, 236);
        } else if (getModel().isPressed()) {
            fill = hoverBg.darker();
        } else if (hovered) {
            fill = hoverBg;
        } else {
            fill = normalBg;
        }

        // Bayangan tipis di bawah tombol solid agar terasa berdimensi seperti tombol website modern
        if (isEnabled() && borderColor == null && !getModel().isPressed()) {
            g2.setColor(new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 45));
            g2.fillRoundRect(1, 2, w - 2, h - 2, radius, radius);
        } else if (isEnabled() && borderColor != null && hovered) {
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fillRoundRect(1, 2, w - 2, h - 2, radius, radius);
        }

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 2, radius, radius);

        // Kilau highlight tipis di tepi atas untuk tombol utama
        if (isEnabled() && borderColor == null) {
            g2.setColor(new Color(255, 255, 255, 38));
            g2.drawRoundRect(1, 1, w - 3, h - 4, Math.max(2, radius - 1), Math.max(2, radius - 1));
        }

        if (borderColor != null) {
            g2.setColor(isEnabled() ? borderColor : new Color(229, 226, 220));
            g2.drawRoundRect(0, 0, w - 1, h - 2, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
