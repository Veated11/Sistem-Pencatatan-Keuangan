package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;

/**
 * Membungkus tabel data dengan tampilan keadaan kosong (empty state) bergaya dashboard web
 * korporat modern saat belum ada catatan transaksi.
 */
public final class EmptyStateTableWrapper {

    private EmptyStateTableWrapper() {
    }

    public static JComponent wrap(JTable table, JScrollPane scroll, NavIcon.Type iconType,
                                   String title, String message) {
        JPanel empty = buildEmptyPanel(iconType, title, message);

        JPanel holder = new JPanel(new CardLayout());
        holder.setOpaque(false);
        holder.add(scroll, "TABLE");
        holder.add(empty, "EMPTY");

        Runnable sync = () -> {
            CardLayout cl = (CardLayout) holder.getLayout();
            cl.show(holder, table.getModel().getRowCount() == 0 ? "EMPTY" : "TABLE");
        };

        table.getModel().addTableModelListener(e -> sync.run());
        table.addPropertyChangeListener("model", e -> {
            table.getModel().addTableModelListener(e2 -> sync.run());
            sync.run();
        });
        sync.run();

        return holder;
    }

    private static JPanel buildEmptyPanel(NavIcon.Type iconType, String title, String message) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(250, 249, 247));
                g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 14, 14);
                g2.setColor(new Color(224, 221, 214));
                g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[]{6f, 5f}, 0f));
                g2.drawRoundRect(4, 4, getWidth() - 9, getHeight() - 9, 14, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(44, 24, 44, 24));

        JPanel badge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeColors.BRAND_PRIMARY_SOFT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(217, 61, 96, 40));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                new NavIcon(iconType, 26, ThemeColors.BRAND_PRIMARY).paintIcon(this, g2,
                        (getWidth() - 26) / 2, (getHeight() - 26) / 2);
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(62, 62));
        badge.setMaximumSize(new Dimension(62, 62));
        badge.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);
        lblTitle.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        JLabel lblMessage = new JLabel(
                "<html><div style='text-align:center;width:300px;'>" + message + "</div></html>",
                SwingConstants.CENTER);
        lblMessage.setFont(ThemeColors.FONT_BODY);
        lblMessage.setForeground(ThemeColors.TEXT_SECONDARY);
        lblMessage.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        lblMessage.setPreferredSize(new Dimension(410, 48));
        lblMessage.setMinimumSize(new Dimension(410, 48));
        lblMessage.setMaximumSize(new Dimension(410, 68));

        panel.add(Box.createVerticalGlue());
        panel.add(badge);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblMessage);
        panel.add(Box.createVerticalGlue());
        return panel;
    }
}
