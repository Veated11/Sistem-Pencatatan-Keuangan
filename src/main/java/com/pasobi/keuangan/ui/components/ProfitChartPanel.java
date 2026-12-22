package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.model.RingkasanKeuangan;
import com.pasobi.keuangan.util.CurrencyFormatter;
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
import javax.swing.JPanel;

/**
 * Grafik batang komparasi arus kas bergaya dashboard analitik web perusahaan modern
 * lengkap dengan track latar halus dan gradasi batang vertikal.
 */
public class ProfitChartPanel extends JPanel {

    private RingkasanKeuangan ringkasan = new RingkasanKeuangan(0, 0, 0, 0);

    public ProfitChartPanel() {
        setBackground(ThemeColors.CARD_BG);
        setOpaque(false);
        setPreferredSize(new Dimension(500, 240));
    }

    public void setRingkasan(RingkasanKeuangan ringkasan) {
        this.ringkasan = ringkasan != null ? ringkasan : new RingkasanKeuangan(0, 0, 0, 0);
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
        int padTop = 32;
        int padBottom = 42;
        int chartW = Math.max(100, w - padLeft - padRight);
        int chartH = Math.max(80, h - padTop - padBottom);

        String[] labels = {"Pemasukan", "Operasional", "Bahan Baku", "Produksi", "Laba Bersih"};
        double[] values = {
                ringkasan.getTotalPemasukan(),
                ringkasan.getTotalPengeluaranOperasional(),
                ringkasan.getTotalPembelianBahanBaku(),
                ringkasan.getTotalBiayaProduksi(),
                Math.max(0, ringkasan.getKeuntunganBersih())
        };
        Color[] topColors = {
                new Color(34, 197, 94),
                new Color(244, 63, 94),
                new Color(245, 158, 11),
                new Color(59, 130, 246),
                ringkasan.getKeuntunganBersih() >= 0 ? new Color(20, 184, 166) : new Color(244, 63, 94)
        };
        Color[] bottomColors = {
                new Color(21, 128, 61),
                new Color(190, 18, 60),
                new Color(180, 83, 9),
                new Color(29, 78, 216),
                ringkasan.getKeuntunganBersih() >= 0 ? new Color(15, 118, 110) : new Color(190, 18, 60)
        };

        double maxVal = 1_000_000;
        for (double v : values) {
            if (v > maxVal) {
                maxVal = v;
            }
        }
        maxVal *= 1.18;

        // Grid horizontal putus-putus halus
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        BasicStroke dashed = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 4f}, 0f);
        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            int y = padTop + chartH - (int) ((double) i / gridLines * chartH);
            g2.setStroke(i == 0 ? new BasicStroke(1.2f) : dashed);
            g2.setColor(i == 0 ? new Color(212, 210, 204) : new Color(238, 236, 230));
            g2.drawLine(padLeft, y, padLeft + chartW, y);

            double val = maxVal * i / gridLines;
            String yText = formatCompactRupiah(val);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            g2.drawString(yText, padLeft - fm.stringWidth(yText) - 10, y + 4);
        }

        int count = labels.length;
        int slotW = chartW / count;
        int barW = Math.min(52, Math.max(22, slotW - 30));

        for (int i = 0; i < count; i++) {
            int x = padLeft + i * slotW + (slotW - barW) / 2;
            int barH = (int) ((values[i] / maxVal) * chartH);
            int y = padTop + chartH - barH;

            // Track latar kolom halus ala grafik analitik web
            g2.setColor(new Color(246, 245, 241));
            g2.fillRoundRect(x, padTop + 4, barW, chartH - 4, 10, 10);

            if (barH > 0) {
                g2.setClip(x, y, barW, barH);
                g2.setPaint(new GradientPaint(x, y, topColors[i], x, y + barH, bottomColors[i]));
                g2.fill(new RoundRectangle2D.Double(x, y, barW, barH + 8, 10, 10));
                g2.setClip(null);
            } else {
                g2.setColor(new Color(topColors[i].getRed(), topColors[i].getGreen(), topColors[i].getBlue(), 95));
                g2.fillRoundRect(x, padTop + chartH - 4, barW, 4, 3, 3);
            }

            // Label nominal di atas batang
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String valStr = i == 4 && ringkasan.getKeuntunganBersih() < 0
                    ? "-" + formatCompactRupiah(Math.abs(ringkasan.getKeuntunganBersih()))
                    : formatBarLabel(values[i], slotW < 105);
            FontMetrics fmVal = g2.getFontMetrics();
            int vx = x + (barW - fmVal.stringWidth(valStr)) / 2;
            g2.setColor(values[i] > 0 ? ThemeColors.TEXT_PRIMARY : ThemeColors.TEXT_MUTED);
            g2.drawString(valStr, Math.max(padLeft, vx), Math.max(16, (barH > 0 ? y : padTop + chartH - 4) - 7));

            // Label kategori
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fmLbl = g2.getFontMetrics();
            int lx = x + (barW - fmLbl.stringWidth(labels[i])) / 2;
            g2.setColor(ThemeColors.TEXT_SECONDARY);
            g2.drawString(labels[i], lx, padTop + chartH + 22);
        }

        g2.dispose();
    }

    private String formatBarLabel(double val, boolean compact) {
        if (val == 0) {
            return "Rp 0";
        }
        return compact ? formatCompactRupiah(val) : CurrencyFormatter.formatRupiah(val);
    }

    private String formatCompactRupiah(double val) {
        if (val >= 1_000_000) {
            return String.format("Rp %.1f jt", val / 1_000_000.0);
        }
        if (val >= 1_000) {
            return String.format("Rp %.0f rb", val / 1_000.0);
        }
        return "Rp " + (int) val;
    }
}
