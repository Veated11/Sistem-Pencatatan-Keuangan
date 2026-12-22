package com.pasobi.keuangan.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Helper format mata uang Rupiah, angka, dan tanggal untuk tampilan UI.
 */
public final class CurrencyFormatter {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DecimalFormat RUPIAH_FORMAT;
    private static final DecimalFormat NUMBER_FORMAT;
    public static final DateTimeFormatter DATE_DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(ID_LOCALE);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        RUPIAH_FORMAT = new DecimalFormat("'Rp '#,##0", symbols);
        NUMBER_FORMAT = new DecimalFormat("#,##0.##", symbols);
    }

    private CurrencyFormatter() {
    }

    public static String formatRupiah(double amount) {
        if (amount < 0) {
            return "-Rp " + formatPlainNumber(Math.abs(amount));
        }
        return RUPIAH_FORMAT.format(amount);
    }

    public static String formatPlainNumber(double amount) {
        return NUMBER_FORMAT.format(amount);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_DISPLAY);
    }

    public static String formatDateInput(LocalDate date) {
        return date == null ? "" : date.format(DATE_INPUT);
    }

    /**
     * Mem-parse input angka dari form (mengizinkan titik pemisah ribuan seperti 1.500.000).
     */
    public static double parseAmount(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Nominal tidak boleh kosong.");
        }
        String cleaned = text.trim()
                .replace("Rp", "")
                .replace("rp", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(",", ".");
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Format angka tidak valid: " + text);
        }
    }

    /**
     * Mem-parse tanggal dari format yyyy-MM-dd atau dd/MM/yyyy.
     */
    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        String s = text.trim();
        try {
            return LocalDate.parse(s, DATE_INPUT);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(s, DATE_DISPLAY);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd atau dd/MM/yyyy.");
            }
        }
    }
}
