package com.mycompany.mskproduction.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Pemformatan angka, uang, dan tanggal untuk tampilan aplikasi.
 */
public final class Format {

    private static final Locale ID = new Locale("id", "ID");
    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(ID);
    private static final DecimalFormat MONEY = new DecimalFormat("'Rp' #,##0", SYMBOLS);
    private static final DecimalFormat DECIMAL = new DecimalFormat("#,##0.###", SYMBOLS);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);

    private Format() {
    }

    public static String money(BigDecimal value) {
        return MONEY.format(value == null ? BigDecimal.ZERO : value);
    }

    public static String decimal(BigDecimal value) {
        return DECIMAL.format(value == null ? BigDecimal.ZERO : value);
    }

    public static String decimal(double value) {
        return DECIMAL.format(value);
    }

    public static String date(LocalDate value) {
        return value == null ? "-" : DATE.format(value);
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "-" : DATE_TIME.format(value);
    }

    public static BigDecimal decimal(String text) {
        if (text == null || text.isBlank()) {
            return BigDecimal.ZERO;
        }
        String value = text.trim().replace(" ", "").replace("Rp", "");
        if (value.contains(",") && value.contains(".")) {
            value = value.replace(".", "").replace(",", ".");
        } else if (value.contains(",")) {
            value = value.replace(",", ".");
        }
        return new BigDecimal(value);
    }

    public static int integer(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Integer.parseInt(text.trim().replace(".", ""));
    }
}
