package com.expense.tracker.repository.jdbc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

final class SqlValues {
    private SqlValues() {
    }

    static String now() {
        return LocalDateTime.now().toString();
    }

    static LocalDateTime parseDateTime(String value) {
        return value == null ? null : LocalDateTime.parse(value);
    }

    static String yearMonth(YearMonth month) {
        return month.toString();
    }

    static YearMonth parseYearMonth(String value) {
        return YearMonth.parse(value);
    }

    static LocalDate parseDate(String value) {
        return LocalDate.parse(value);
    }
}
