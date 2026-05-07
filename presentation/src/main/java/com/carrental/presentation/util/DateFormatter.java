package com.carrental.presentation.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DateFormatter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "ES"));

    private DateFormatter() {}

    public static String format(LocalDate d) {
        return d == null ? "—" : DATE.format(d);
    }

    public static String formatLong(LocalDate d) {
        return d == null ? "—" : LONG.format(d);
    }

    public static String formatDate(LocalDateTime dt) {
        return dt == null ? "—" : DATE.format(dt.toLocalDate());
    }
}
