package com.pasobi.keuangan.ui.components;

import com.pasobi.keuangan.util.ThemeColors;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Dialog konfirmasi bergaya modern (kartu rapi + ikon ilustrasi), menggantikan
 * {@code JOptionPane} polos untuk momen penting seperti Keluar (logout).
 */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    /** @return true bila pengguna menekan tombol aksi utama (mis. "Ya, Keluar"). */
    public static boolean show(Window owner, String title, String message,
                                String confirmText, String cancelText, boolean danger) {
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null, true);
        dialog.setUndecorated(true);
        dialog.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);

        RoundedPanel card = new RoundedPanel(16, Color.WHITE, ThemeColors.BORDER_LIGHT, true);
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(28, 30, 24, 30));
        card.setPreferredSize(new Dimension(460, 320));

        JLabel icon = new JLabel(new OndelIcon(56), SwingConstants.CENTER);
        icon.setAlignmentX(javax.swing.JComponent.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);
        lblTitle.setAlignmentX(javax.swing.JComponent.CENTER_ALIGNMENT);

        JLabel lblMsg = new JLabel("<html><div style='text-align:center;width:260px;'>"
                + message + "</div></html>", SwingConstants.CENTER);
        lblMsg.setFont(ThemeColors.FONT_BODY);
        lblMsg.setForeground(ThemeColors.TEXT_SECONDARY);
        lblMsg.setAlignmentX(javax.swing.JComponent.CENTER_ALIGNMENT);
        lblMsg.setPreferredSize(new Dimension(380, 60));
        lblMsg.setMinimumSize(new Dimension(380, 60));
        lblMsg.setMaximumSize(new Dimension(380, 80));

        JPanel textBox = new JPanel();
        textBox.setOpaque(false);
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        textBox.add(icon);
        textBox.add(Box.createVerticalStrut(14));
        textBox.add(lblTitle);
        textBox.add(Box.createVerticalStrut(6));
        textBox.add(lblMsg);

        boolean[] result = {false};

        ModernButton btnConfirm = new ModernButton(confirmText,
                danger ? ThemeColors.DANGER : ThemeColors.BRAND_PRIMARY,
                danger ? ThemeColors.DANGER.darker() : ThemeColors.BRAND_PRIMARY_HOVER,
                Color.WHITE, null);
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnConfirm.setPreferredSize(new Dimension(150, 40));
        btnConfirm.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        ModernButton btnCancel = new ModernButton(cancelText,
                Color.WHITE, ThemeColors.SIDEBAR_HOVER, ThemeColors.TEXT_PRIMARY, ThemeColors.INPUT_BORDER);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.setPreferredSize(new Dimension(110, 40));
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel btnRow = new JPanel();
        btnRow.setOpaque(false);
        btnRow.setLayout(new BoxLayout(btnRow, BoxLayout.X_AXIS));
        btnRow.add(Box.createHorizontalGlue());
        btnRow.add(btnCancel);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(btnConfirm);
        btnRow.add(Box.createHorizontalGlue());

        card.add(textBox, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        wrapper.add(card, BorderLayout.CENTER);

        dialog.setContentPane(wrapper);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setVisible(true);
        return result[0];
    }
}
