package com.pasobi.keuangan.ui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Panel kartu korporat modern dengan sudut membulat, bayangan berlapis halus ala web SaaS,
 * border tipis presisi, dan opsional aksen garis warna di sisi atas kartu.
 */
public class RoundedPanel extends JPanel {

    private int radius = 16;
    private Color surfaceColor = Color.WHITE;
    private Color borderColor = new Color(226, 224, 218);
    private Color topAccentColor = null;
    private boolean drawShadow = true;

    public RoundedPanel() {
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public RoundedPanel(int radius, Color surfaceColor, Color borderColor, boolean drawShadow) {
        this.radius = radius;
        this.surfaceColor = surfaceColor;
        this.borderColor = borderColor;
        this.drawShadow = drawShadow;
        setOpaque(false);
    }

    public void setSurfaceColor(Color surfaceColor) {
        this.surfaceColor = surfaceColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setTopAccentColor(Color topAccentColor) {
        this.topAccentColor = topAccentColor;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int shadowOffset = drawShadow ? 3 : 0;

        if (drawShadow) {
            // Bayangan berlapis halus (ambient + key shadow) menyerupai CSS box-shadow modern
            g2.setColor(new Color(15, 23, 42, 7));
            g2.fillRoundRect(1, 3, w - 2, h - 3, radius + 2, radius + 2);
            g2.setColor(new Color(15, 23, 42, 12));
            g2.fillRoundRect(1, 2, w - 2, h - 3, radius, radius);
        }

        int cardH = Math.max(10, h - 1 - shadowOffset);
        RoundRectangle2D cardShape = new RoundRectangle2D.Double(0, 0, w - 1, cardH, radius, radius);

        g2.setColor(surfaceColor);
        g2.fill(cardShape);

        if (topAccentColor != null) {
            g2.setClip(cardShape);
            g2.setColor(topAccentColor);
            g2.fillRect(0, 0, w, 3);
            g2.setClip(null);
        }

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(cardShape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
