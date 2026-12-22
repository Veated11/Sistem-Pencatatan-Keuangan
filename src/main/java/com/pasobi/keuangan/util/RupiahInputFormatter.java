package com.pasobi.keuangan.util;

import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Menambahkan titik pemisah ribuan pada input Rupiah tanpa mengubah nilai angkanya. */
public final class RupiahInputFormatter {

    private RupiahInputFormatter() {
    }

    public static void attach(JTextField field) {
        boolean[] formatting = {false};
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { format(); }
            @Override public void removeUpdate(DocumentEvent e) { format(); }
            @Override public void changedUpdate(DocumentEvent e) { format(); }

            private void format() {
                if (formatting[0]) return;
                SwingUtilities.invokeLater(() -> {
                    if (formatting[0]) return;
                    String current = field.getText();
                    int caret = Math.min(field.getCaretPosition(), current.length());
                    int digitsBeforeCaret = current.substring(0, caret).replaceAll("\\D", "").length();
                    String digits = current.replaceAll("\\D", "");
                    StringBuilder result = new StringBuilder(digits.length() + digits.length() / 3);
                    for (int i = 0; i < digits.length(); i++) {
                        if (i > 0 && (digits.length() - i) % 3 == 0) result.append('.');
                        result.append(digits.charAt(i));
                    }
                    String formatted = result.toString();
                    if (!formatted.equals(current)) {
                        formatting[0] = true;
                        field.setText(formatted);
                        int newCaret = 0;
                        int digitsCounted = 0;
                        while (newCaret < formatted.length() && digitsCounted < digitsBeforeCaret) {
                            if (Character.isDigit(formatted.charAt(newCaret))) digitsCounted++;
                            newCaret++;
                        }
                        field.setCaretPosition(newCaret);
                        formatting[0] = false;
                    }
                });
            }
        };
        field.getDocument().addDocumentListener(listener);
    }
}
