package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.HierarchyBoundsAdapter;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

/**
 * Helper konfigurasi tampilan JTable bergaya tabel portal web perusahaan modern:
 * header bersih, efek sorot baris saat kursor melintas (row hover), dan pill badge status.
 */
public final class ModernTableHelper {

    private static final String HOVER_ROW_PROP = "pasobi.hoveredRow";
    private static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TABLE_FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font TABLE_HEADER_FONT = new Font("Segoe UI", Font.BOLD, 11);

    private ModernTableHelper() {
    }

    public static void styleTable(JTable table, int... rightAlignedCols) {
        table.setFont(TABLE_FONT);
        table.setRowHeight(46);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(239, 238, 234));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(ThemeColors.TABLE_SELECT_BG);
        table.setSelectionForeground(ThemeColors.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        installHoverTracker(table);

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(ThemeColors.TABLE_HEADER_BG);
        header.setForeground(ThemeColors.TEXT_SECONDARY);
        header.setFont(TABLE_HEADER_FONT);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);

        boolean[] isRight = new boolean[table.getColumnModel().getColumnCount()];
        for (int col : rightAlignedCols) {
            if (col >= 0 && col < isRight.length) {
                isRight[col] = true;
            }
        }

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, isSelected, hasFocus, row, column);
                int modelCol = source.convertColumnIndexToModel(column);
                label.setOpaque(true);
                label.setBackground(ThemeColors.TABLE_HEADER_BG);
                label.setForeground(ThemeColors.TEXT_SECONDARY);
                label.setFont(TABLE_HEADER_FONT);
                label.setHorizontalAlignment(modelCol < isRight.length && isRight[modelCol]
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                label.setText(value == null ? "" : value.toString().toUpperCase());
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                return label;
            }
        });

        DefaultTableCellRenderer baseRenderer = new CleanRowRenderer(SwingConstants.LEFT, false);
        table.setDefaultRenderer(Object.class, baseRenderer);

        DefaultTableCellRenderer rightRenderer = new CleanRowRenderer(SwingConstants.RIGHT, true);
        for (int col : rightAlignedCols) {
            if (col >= 0 && col < table.getColumnModel().getColumnCount()) {
                table.getColumnModel().getColumn(col).setCellRenderer(rightRenderer);
            }
        }

        enableAutoFitColumns(table);
    }

    private static void installHoverTracker(JTable table) {
        MouseAdapter hoverListener = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                Integer prev = (Integer) table.getClientProperty(HOVER_ROW_PROP);
                if (prev == null || prev != row) {
                    table.putClientProperty(HOVER_ROW_PROP, row);
                    table.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Integer prev = (Integer) table.getClientProperty(HOVER_ROW_PROP);
                if (prev != null && prev != -1) {
                    table.putClientProperty(HOVER_ROW_PROP, -1);
                    table.repaint();
                }
            }
        };
        table.addMouseMotionListener(hoverListener);
        table.addMouseListener(hoverListener);
    }

    private static Color resolveRowBackground(JTable table, int row, boolean isSelected) {
        if (isSelected) {
            return ThemeColors.TABLE_SELECT_BG;
        }
        Integer hovered = (Integer) table.getClientProperty(HOVER_ROW_PROP);
        if (hovered != null && hovered == row) {
            return ThemeColors.TABLE_HOVER_BG;
        }
        return row % 2 == 0 ? Color.WHITE : ThemeColors.TABLE_ALT_ROW;
    }

    public static void enableAutoFitColumns(JTable table) {
        boolean[] scheduled = {false};
        Runnable fit = () -> {
            if (scheduled[0]) {
                return;
            }
            scheduled[0] = true;
            SwingUtilities.invokeLater(() -> {
                scheduled[0] = false;
                fitColumns(table);
            });
        };
        table.getModel().addTableModelListener(e -> fit.run());
        table.addPropertyChangeListener("model", e -> {
            table.getModel().addTableModelListener(ev -> fit.run());
            fit.run();
        });
        table.addHierarchyBoundsListener(new HierarchyBoundsAdapter() {
            @Override
            public void ancestorResized(HierarchyEvent e) {
                fit.run();
            }
        });
        fit.run();
    }

    private static void fitColumns(JTable table) {
        int total = 0;
        int rows = Math.min(table.getRowCount(), 500);
        for (int col = 0; col < table.getColumnCount(); col++) {
            TableColumn column = table.getColumnModel().getColumn(col);
            TableCellRenderer headerRenderer = column.getHeaderRenderer() != null
                    ? column.getHeaderRenderer() : table.getTableHeader().getDefaultRenderer();
            int width = headerRenderer.getTableCellRendererComponent(
                    table, column.getHeaderValue(), false, false, -1, col).getPreferredSize().width;
            for (int row = 0; row < rows; row++) {
                Component c = table.prepareRenderer(table.getCellRenderer(row, col), row, col);
                width = Math.max(width, c.getPreferredSize().width);
            }
            width = Math.max(68, width + 10);
            column.setMinWidth(Math.min(width, 68));
            column.setPreferredWidth(width);
            total += width;
        }
        Container parent = table.getParent();
        int available = parent instanceof JViewport ? parent.getWidth() : table.getWidth();
        int mode = available > 0 && total > available ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS;
        if (table.getAutoResizeMode() != mode) {
            table.setAutoResizeMode(mode);
        }
        table.revalidate();
        table.repaint();
    }

    /** Badge modul (Pemasukan / Pengeluaran / Bahan Baku / Biaya Produksi). */
    public static void applyModuleBadgeRenderer(JTable table, int column) {
        if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new PillBadgeRenderer(val -> {
                if ("Pemasukan".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.SUCCESS_SOFT, ThemeColors.SUCCESS};
                } else if ("Pengeluaran".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.DANGER_SOFT, ThemeColors.DANGER};
                } else if ("Bahan Baku".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.WARNING_SOFT, ThemeColors.WARNING};
                }
                return new Color[]{ThemeColors.INFO_SOFT, ThemeColors.INFO};
            }));
        }
    }

    /** Badge metode pembayaran (Tunai / Transfer Bank / QRIS). */
    public static void applyPaymentBadgeRenderer(JTable table, int column) {
        if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new PillBadgeRenderer(val -> {
                if ("Transfer Bank".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.INFO_SOFT, ThemeColors.INFO};
                } else if ("QRIS".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.ACCENT_GOLD_SOFT, ThemeColors.ACCENT_GOLD};
                }
                return new Color[]{ThemeColors.SUCCESS_SOFT, ThemeColors.SUCCESS};
            }));
        }
    }

    /** Badge peran pengguna (Admin / Staff). */
    public static void applyRoleBadgeRenderer(JTable table, int column) {
        if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new PillBadgeRenderer(val -> {
                if ("Admin".equalsIgnoreCase(val) || "ADMIN".equalsIgnoreCase(val)) {
                    return new Color[]{ThemeColors.BRAND_PRIMARY_SOFT, ThemeColors.BRAND_PRIMARY};
                }
                return new Color[]{ThemeColors.INFO_SOFT, ThemeColors.INFO};
            }));
        }
    }

    /** Renderer kode ID berhuruf tebal rapi ala kode referensi enterprise. */
    public static void applyIdCodeRenderer(JTable table, int column) {
        if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new PillBadgeRenderer(val ->
                    new Color[]{new Color(243, 242, 238), new Color(63, 63, 70)}));
        }
    }

    /** Renderer warna nominal (+ hijau, - merah rose). */
    public static void applySignedAmountRenderer(JTable table, int column) {
        if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(column).setCellRenderer(new SignedAmountRenderer());
        }
    }

    private static class CleanRowRenderer extends DefaultTableCellRenderer {
        private final int alignment;
        private final boolean bold;

        CleanRowRenderer(int alignment, boolean bold) {
            this.alignment = alignment;
            this.bold = bold;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            c.setHorizontalAlignment(alignment);
            c.setFont(bold ? TABLE_FONT_BOLD : TABLE_FONT);
            c.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            String full = value == null ? "" : value.toString();
            c.setToolTipText(full.isEmpty() ? null : full);
            c.setBackground(resolveRowBackground(table, row, isSelected));
            c.setForeground(ThemeColors.TEXT_PRIMARY);
            return c;
        }
    }

    private static class SignedAmountRenderer extends CleanRowRenderer {
        SignedAmountRenderer() {
            super(SwingConstants.RIGHT, true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String txt = value == null ? "" : value.toString();
            if (!isSelected) {
                if (txt.startsWith("-")) {
                    c.setForeground(ThemeColors.DANGER);
                } else if (txt.startsWith("+") || txt.startsWith("Rp")) {
                    c.setForeground(ThemeColors.SUCCESS);
                }
            }
            return c;
        }
    }

    @FunctionalInterface
    private interface PillPaletteResolver {
        Color[] resolve(String text);
    }

    private static class PillBadgeRenderer extends DefaultTableCellRenderer {
        private final PillPaletteResolver resolver;
        private Color pillBg = ThemeColors.BG_MAIN;
        private Color pillFg = ThemeColors.TEXT_PRIMARY;
        private boolean rowSelected;

        PillBadgeRenderer(PillPaletteResolver resolver) {
            this.resolver = resolver;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            rowSelected = isSelected;
            c.setHorizontalAlignment(SwingConstants.LEFT);
            c.setFont(new Font("Segoe UI", Font.BOLD, 12));
            c.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 14));
            c.setOpaque(true);
            c.setBackground(resolveRowBackground(table, row, isSelected));

            Color[] pair = resolver.resolve(text);
            pillBg = pair[0];
            pillFg = pair[1];
            c.setForeground(pillFg);
            return c;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            String txt = getText();
            if (txt != null && !txt.isEmpty()) {
                int textW = getFontMetrics(getFont()).stringWidth(txt);
                int pillW = Math.min(getWidth() - 16, textW + 20);
                int pillH = 24;
                int y = (getHeight() - pillH) / 2;
                g2.setColor(rowSelected ? Color.WHITE : pillBg);
                g2.fillRoundRect(9, y, pillW, pillH, 12, 12);
                g2.setColor(new Color(pillFg.getRed(), pillFg.getGreen(), pillFg.getBlue(), 45));
                g2.drawRoundRect(9, y, pillW - 1, pillH - 1, 12, 12);
            }
            g2.dispose();
            setOpaque(false);
            super.paintComponent(g);
        }
    }
}
