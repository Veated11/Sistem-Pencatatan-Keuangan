package com.pasobi.keuangan.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Ikon vektor minimalis (stroke 1.7px) untuk menu navigasi, kartu KPI, dan tombol aksi.
 */
public class NavIcon implements Icon {

    public enum Type {
        DASHBOARD,
        MASUK,
        KELUAR,
        BAHAN,
        PRODUKSI,
        LAPORAN,
        LOGOUT,
        SEARCH,
        EXCEL,
        PLUS,
        TREND,
        USERS
    }

    private final Type type;
    private final int size;
    private final Color color;

    public NavIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        double scale = size / 20.0;
        g2.scale(scale, scale);

        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case DASHBOARD -> {
                g2.drawRoundRect(2, 2, 7, 7, 2, 2);
                g2.drawRoundRect(11, 2, 7, 5, 2, 2);
                g2.drawRoundRect(11, 9, 7, 9, 2, 2);
                g2.drawRoundRect(2, 11, 7, 7, 2, 2);
            }
            case MASUK -> {
                g2.drawRoundRect(2, 3, 16, 14, 3, 3);
                g2.drawLine(10, 6, 10, 14);
                g2.drawLine(7, 11, 10, 14);
                g2.drawLine(13, 11, 10, 14);
            }
            case KELUAR -> {
                g2.drawRoundRect(2, 3, 16, 14, 3, 3);
                g2.drawLine(10, 14, 10, 6);
                g2.drawLine(7, 9, 10, 6);
                g2.drawLine(13, 9, 10, 6);
            }
            case BAHAN -> {
                g2.drawPolygon(new int[]{10, 17, 17, 10, 3, 3}, new int[]{2, 6, 14, 18, 14, 6}, 6);
                g2.drawLine(3, 6, 10, 10);
                g2.drawLine(17, 6, 10, 10);
                g2.drawLine(10, 10, 10, 18);
            }
            case PRODUKSI -> {
                g2.drawPolygon(new int[]{10, 18, 10, 2}, new int[]{2, 6, 10, 6}, 4);
                g2.drawPolyline(new int[]{2, 10, 18}, new int[]{10, 14, 10}, 3);
                g2.drawPolyline(new int[]{2, 10, 18}, new int[]{14, 18, 14}, 3);
            }
            case LAPORAN -> {
                g2.drawRoundRect(3, 2, 14, 16, 2, 2);
                g2.drawLine(7, 7, 13, 7);
                g2.drawLine(7, 11, 13, 11);
                g2.drawLine(7, 15, 10, 15);
            }
            case LOGOUT -> {
                g2.drawPolyline(new int[]{9, 4, 4, 9}, new int[]{3, 3, 17, 17}, 4);
                g2.drawLine(8, 10, 17, 10);
                g2.drawPolyline(new int[]{14, 17, 14}, new int[]{7, 10, 13}, 3);
            }
            case SEARCH -> {
                g2.drawOval(3, 3, 10, 10);
                g2.drawLine(12, 12, 17, 17);
            }
            case EXCEL -> {
                g2.drawRoundRect(3, 2, 14, 16, 2, 2);
                g2.drawLine(7, 8, 13, 14);
                g2.drawLine(13, 8, 7, 14);
            }
            case PLUS -> {
                g2.drawLine(10, 4, 10, 16);
                g2.drawLine(4, 10, 16, 10);
            }
            case TREND -> {
                g2.drawPolyline(new int[]{2, 8, 12, 18}, new int[]{14, 8, 11, 5}, 4);
                g2.drawPolyline(new int[]{14, 18, 18}, new int[]{5, 5, 9}, 3);
            }
            case USERS -> {
                g2.drawOval(5, 2, 7, 7);
                g2.drawArc(1, 11, 15, 10, 0, 180);
                g2.drawOval(15, 4, 5, 5);
                g2.drawArc(13, 12, 7, 8, 0, 180);
            }
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
