package GeoGasto.domain.util;

import GeoGasto.persistence.entity.User;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

/**
 * Fechas y zonas horarias calculadas según el perfil del usuario.
 */
public final class UserTime {

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("America/Lima");
    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    private static final YearMonth MIN_MONTH = YearMonth.of(2000, 1);

    private UserTime() {
    }

    public static ZoneId zoneOf(User user) {
        try {
            return ZoneId.of(user.getTimezone());
        } catch (DateTimeException | NullPointerException e) {
            return DEFAULT_ZONE;
        }
    }

    public static LocalDate today(User user) {
        return LocalDate.now(zoneOf(user));
    }

    public static void requireValidDate(User user, LocalDate date) {
        if (date == null) {
            return;
        }
        requireNotBeforeMinimum(date);
        if (date.isAfter(today(user))) {
            throw new IllegalArgumentException("La fecha no puede ser futura");
        }
    }

    public static void requireNotBeforeMinimum(LocalDate date) {
        if (date != null && date.isBefore(MIN_DATE)) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al 1 de enero de 2000");
        }
    }

    public static void requireValidMonth(YearMonth month) {
        if (month != null && month.isBefore(MIN_MONTH)) {
            throw new IllegalArgumentException("El mes no puede ser anterior a enero de 2000");
        }
    }
}
