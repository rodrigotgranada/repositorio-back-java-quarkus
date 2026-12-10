package dev.portfolio.api.common.util;

import dev.portfolio.api.common.exception.BusinessRuleException;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Utilitarios puros de manipulacao e validacao de datas em UTC.
 */
public final class DateTimeUtils {

    private DateTimeUtils() {
    }

    public static Instant nowUtc() {
        return Instant.now();
    }

    public static String formatIsoUtc(Instant instant) {
        if (instant == null) {
            return null;
        }
        return DateTimeFormatter.ISO_INSTANT.format(instant);
    }

    public static void requireValidRange(Instant startDate, Instant endDate) {
        if (startDate == null) {
            throw new BusinessRuleException("Start date is required.");
        }
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessRuleException("End date cannot be earlier than start date.");
        }
    }
}
