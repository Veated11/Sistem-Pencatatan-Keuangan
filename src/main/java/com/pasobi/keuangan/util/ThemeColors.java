package com.pasobi.keuangan.util;

import com.pasobi.keuangan.ui.components.ModernButton;
import com.pasobi.keuangan.ui.components.RoundedPanel;
import com.pasobi.keuangan.ui.components.ScrollableContentPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Palet warna dan helper komponen UI portal web perusahaan modern selaras identitas Pasobi.
 */
public final class ThemeColors {

    // Identitas Brand PASOBI (diselaraskan dengan logo resmi Pasobi Ondel-Ondel Betawi)
    public static final Color BRAND_PRIMARY = new Color(217, 61, 96);        // Coral-Rose monogram Pasobi
    public static final Color BRAND_PRIMARY_HOVER = new Color(190, 44, 78);
    public static final Color BRAND_PRIMARY_SOFT = new Color(253, 241, 244); // Latar pill aktif sidebar
    public static final Color ACCENT_GOLD = new Color(180, 105, 43);         // Bronze "ONDEL-ONDEL BETAWI"
    public static final Color ACCENT_GOLD_SOFT = new Color(253, 246, 236);

    // Sidebar & Navigasi (Corporate Enterprise Portal Style)
    public static final Color SIDEBAR_BG = Color.WHITE;
    public static final Color SIDEBAR_HOVER = new Color(247, 246, 242);
    public static final Color SIDEBAR_ACTIVE = BRAND_PRIMARY;
    public static final Color SIDEBAR_BRAND_PANEL = new Color(250, 247, 242);

    // Permukaan & Garis
    public static final Color BG_MAIN = new Color(245, 245, 242);            // Warm Corporate Alabaster
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_LIGHT = new Color(228, 226, 220);
    public static final Color INPUT_BORDER = new Color(212, 212, 216);
    public static final Color INPUT_FOCUS = BRAND_PRIMARY;
    public static final Color TABLE_HEADER_BG = new Color(248, 248, 246);
    public static final Color TABLE_ALT_ROW = new Color(252, 252, 250);
    public static final Color TABLE_HOVER_BG = new Color(248, 244, 245);
    public static final Color TABLE_SELECT_BG = new Color(253, 241, 244);

    // Tipografi Warna
    public static final Color TEXT_PRIMARY = new Color(24, 24, 27);          // Charcoal tajam
    public static final Color TEXT_SECONDARY = new Color(100, 102, 112);     // Slate-zinc korporat
    public static final Color TEXT_MUTED = new Color(156, 160, 170);
    public static final Color TEXT_LIGHT = new Color(248, 250, 252);

    // Warna Semantik Keuangan (soft & profesional)
    public static final Color SUCCESS = new Color(21, 128, 61);
    public static final Color SUCCESS_SOFT = new Color(236, 253, 245);
    public static final Color DANGER = new Color(190, 18, 60);
    public static final Color DANGER_SOFT = new Color(255, 241, 242);
    public static final Color WARNING = new Color(180, 83, 9);
    public static final Color WARNING_SOFT = new Color(255, 251, 235);
    public static final Color INFO = new Color(29, 78, 216);
    public static final Color INFO_SOFT = new Color(239, 246, 255);

    // Tipografi
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_CAPTION = new Font("Segoe UI", Font.PLAIN, 12);

    private ThemeColors() {
    }

    public static Border createCardBorder() {
        return BorderFactory.createEmptyBorder(18, 22, 20, 22);
    }

    public static JPanel createCardPanel() {
        RoundedPanel panel = new RoundedPanel(16, CARD_BG, BORDER_LIGHT, true);
        panel.setBorder(createCardBorder());
        return panel;
    }

    public static JPanel createAccentedCardPanel(Color topAccent) {
        RoundedPanel panel = new RoundedPanel(16, CARD_BG, BORDER_LIGHT, true);
        panel.setTopAccentColor(topAccent);
        panel.setBorder(createCardBorder());
        return panel;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(63, 63, 70));
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 1, 6));
        return label;
    }

    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_PRIMARY);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 10));
        return label;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(Color.WHITE);
        tf.setPreferredSize(new Dimension(180, 36));
        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 11, 6, 11)
        );
        Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_FOCUS, 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );
        tf.setBorder(normalBorder);
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (tf.isEditable() && tf.isEnabled()) {
                    tf.setBorder(focusBorder);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(normalBorder);
            }
        });
        return tf;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(FONT_BODY);
        cb.setForeground(TEXT_PRIMARY);
        cb.setBackground(Color.WHITE);
        cb.setPreferredSize(new Dimension(180, 36));
        return cb;
    }

    public static JButton createButton(String text, Color bgColor, Color fgColor) {
        return new ModernButton(text, bgColor, bgColor.darker(), fgColor, null);
    }

    public static JButton createPrimaryButton(String text) {
        return new ModernButton(text, BRAND_PRIMARY, BRAND_PRIMARY_HOVER, Color.WHITE, null);
    }

    public static JButton createDarkButton(String text) {
        return new ModernButton(text, TEXT_PRIMARY, new Color(39, 39, 42), Color.WHITE, null);
    }

    public static JButton createSuccessButton(String text) {
        return new ModernButton(text, TEXT_PRIMARY, new Color(39, 39, 42), Color.WHITE, null);
    }

    public static JButton createSuccessButton(String text, Icon icon) {
        return new ModernButton(text, icon, new Color(21, 128, 61), new Color(22, 101, 52), Color.WHITE, null);
    }

    public static JButton createSecondaryButton(String text) {
        return new ModernButton(text, Color.WHITE, new Color(244, 244, 245), TEXT_PRIMARY, INPUT_BORDER);
    }

    public static JButton createDangerButton(String text) {
        return new ModernButton(text, Color.WHITE, DANGER_SOFT, DANGER, new Color(254, 205, 211));
    }

    public static JButton createInfoButton(String text) {
        return new ModernButton(text, new Color(246, 245, 241), new Color(235, 232, 224), TEXT_PRIMARY, INPUT_BORDER);
    }

    public static JScrollPane wrapScrollablePage(JComponent... sections) {
        ScrollableContentPanel content = new ScrollableContentPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));
        for (int i = 0; i < sections.length; i++) {
            sections[i].setAlignmentX(JComponent.LEFT_ALIGNMENT);
            content.add(sections[i]);
            if (i < sections.length - 1) {
                content.add(Box.createVerticalStrut(16));
            }
        }

        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getViewport().setBackground(BG_MAIN);
        pageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        styleScrollBar(pageScroll.getVerticalScrollBar());
        pageScroll.getVerticalScrollBar().setUnitIncrement(24);
        return pageScroll;
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        scrollPane.getViewport().setBackground(Color.WHITE);
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());
    }

    public static void styleScrollBar(JScrollBar bar) {
        if (bar == null) {
            return;
        }
        bar.setPreferredSize(new Dimension(8, 8));
        bar.setUnitIncrement(20);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(203, 200, 194);
                trackColor = new Color(245, 245, 242);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !bar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 1, r.y + 1, Math.max(4, r.width - 2), Math.max(4, r.height - 2), 6, 6);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
    }
}
