package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.JPanel;

/**
 * Grafik tren bulanan Pemasukan vs Pengeluaran bergaya portal analitik web perusahaan modern.
 */
public class TrendChartPanel extends JPanel {

    /** Satu titik data bulanan. */
    public record MonthPoint(String label, double pemasukan, double pengeluaran) {
    }

    private List<MonthPoint> data = List.of();

    public TrendChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(500, 230));
    }

    public void setData(List<MonthPoint> data) {
        this.data = data != null ? data : List.of();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 74;
        int padRight = 20;
        int padTop = 26;
        int padBottom = 36;
        int chartW = Math.max(100, w - padLeft - padRight);
        int chartH = Math.max(70, h - padTop - padBottom);

        if (data.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            String msg = "Belum ada data untuk ditampilkan";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        double maxVal = 1_000_000;
        for (MonthPoint p : data) {
            maxVal = Math.max(maxVal, Math.max(p.pemasukan(), p.pengeluaran()));
        }
        maxVal *= 1.2;

        BasicStroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 4f}, 0f);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            int y = padTop + chartH - (int) ((double) i / gridLines * chartH);
            g2.setStroke(i == 0 ? new BasicStroke(1.2f) : dashed);
            g2.setColor(i == 0 ? new Color(212, 210, 204) : new Color(238, 236, 230));
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            double val = maxVal * i / gridLines;
            String yText = formatCompact(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            g2.drawString(yText, padLeft - fm.stringWidth(yText) - 10, y + 4);
        }

        int count = data.size();
        int slotW = chartW / count;
        int barW = Math.min(24, Math.max(10, (slotW - 22) / 2));
        int gapBetween = 5;

        for (int i = 0; i < count; i++) {
            MonthPoint p = data.get(i);
            int slotX = padLeft + i * slotW;
            int groupW = barW * 2 + gapBetween;
            int xStart = slotX + (slotW - groupW) / 2;

            int hMasuk = (int) ((p.pemasukan() / maxVal) * chartH);
            int hKeluar = (int) ((p.pengeluaran() / maxVal) * chartH);

            int xMasuk = xStart;
            int yMasuk = padTop + chartH - hMasuk;
            g2.setColor(new Color(246, 245, 241));
            g2.fillRoundRect(xMasuk, padTop + 4, barW, chartH - 4, 7, 7);
            if (hMasuk > 0) {
                g2.setClip(xMasuk, yMasuk, barW, hMasuk);
                g2.setPaint(new GradientPaint(xMasuk, yMasuk, new Color(34, 197, 94),
                        xMasuk, yMasuk + hMasuk, new Color(21, 128, 61)));
                g2.fill(new RoundRectangle2D.Double(xMasuk, yMasuk, barW, hMasuk + 6, 7, 7));
                g2.setClip(null);
            } else {
                g2.setColor(new Color(22, 163, 74, 90));
                g2.fillRoundRect(xMasuk, padTop + chartH - 3, barW, 3, 2, 2);
            }

            int xKeluar = xStart + barW + gapBetween;
            int yKeluar = padTop + chartH - hKeluar;
            g2.setColor(new Color(246, 245, 241));
            g2.fillRoundRect(xKeluar, padTop + 4, barW, chartH - 4, 7, 7);
            if (hKeluar > 0) {
                g2.setClip(xKeluar, yKeluar, barW, hKeluar);
                g2.setPaint(new GradientPaint(xKeluar, yKeluar, new Color(244, 63, 94),
                        xKeluar, yKeluar + hKeluar, new Color(190, 18, 60)));
                g2.fill(new RoundRectangle2D.Double(xKeluar, yKeluar, barW, hKeluar + 6, 7, 7));
                g2.setClip(null);
            } else {
                g2.setColor(new Color(225, 29, 72, 90));
                g2.fillRoundRect(xKeluar, padTop + chartH - 3, barW, 3, 2, 2);
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fmLbl = g2.getFontMetrics();
            int lx = slotX + (slotW - fmLbl.stringWidth(p.label())) / 2;
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            g2.drawString(p.label(), lx, padTop + chartH + 20);
        }

        // Legenda bergaya pill kanan atas
        int legendY = 4;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fmLeg = g2.getFontMetrics();

        int pill1W = fmLeg.stringWidth("Pemasukan") + 28;
        int pill2W = fmLeg.stringWidth("Total Biaya & Pengeluaran") + 28;
        int x2 = w - padRight - pill2W;
        int x1 = x2 - pill1W - 8;

        g2.setColor(ThemeColors.SUCCESS_SOFT);
        g2.fillRoundRect(x1, legendY, pill1W, 20, 10, 10);
        g2.setColor(new Color(22, 163, 74));
        g2.fillOval(x1 + 8, legendY + 6, 8, 8);
        g2.setColor(ThemeColors.SUCCESS);
        g2.drawString("Pemasukan", x1 + 20, legendY + 14);

        g2.setColor(ThemeColors.DANGER_SOFT);
        g2.fillRoundRect(x2, legendY, pill2W, 20, 10, 10);
        g2.setColor(new Color(225, 29, 72));
        g2.fillOval(x2 + 8, legendY + 6, 8, 8);
        g2.setColor(ThemeColors.DANGER);
        g2.drawString("Total Biaya & Pengeluaran", x2 + 20, legendY + 14);

        g2.dispose();
    }

    private String formatCompact(double val) {
        if (val >= 1_000_000) {
            return String.format("Rp %.1f jt", val / 1_000_000.0);
        }
        if (val >= 1_000) {
            return String.format("Rp %.0f rb", val / 1_000.0);
        }
        return "Rp " + (int) val;
    }
}
