package input;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Validators {
    private Validators() {}

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT)
                    .withResolverStyle(ResolverStyle.STRICT);

    public static boolean isValidFullName(String s) {
        if (s == null || !s.contains(" ")) return false;
        String[] parts = s.split(" +", -1);
        for (String part : parts) {
            if (!part.matches("^\\p{L}+(?:-\\p{L}+)*+$")) return false;
        }
        return true;
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && s.matches("^[0-9]{4}$");
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && s.matches("^[0-9]{6}$");
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && s.matches("^[0-9]{3}-[0-9]{3}$");
    }

    public static boolean isValidPhone(String s) {
        return s != null && s.matches("^\\+7[0-9]{10}$");
    }

    public static boolean isValidDate(String s) {
        if (s == null || !s.matches("^[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}$")) return false;
        try {
            LocalDate date = LocalDate.parse(s, DATE_FORMAT);
            return date.getYear() >= 1;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
