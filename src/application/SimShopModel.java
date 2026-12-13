package application;

import domain.SimSale;
import input.Validators;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class SimShopModel {
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    private record Entry(int id, SimSale sale) {}
    private record Passport(String series, String number) {}

    // Ключ — телефон. Порядок обхода совпадает с порядком оформления.
    private final Map<String, Entry> journal = new LinkedHashMap<>();
    private final Map<String, Integer> prices = new LinkedHashMap<>();

    public SimShopModel() {
        prices.put("Старт", 300);
        prices.put("Оптимум", 500);
        prices.put("Безлим", 900);
        prices.put("Премиум", 1500);

        load("03.12.2026", "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим");
        load("03.12.2026", "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт");
        load("03.12.2026", "Ольга Иванова", "4513", "345678", "450-003", "+79031112233", "Оптимум");
        load("01.12.2026", "Пётр Соколов", "4513", "456789", "450-004", "+79031112234", "Премиум");
        load("28.11.2026", "Мария Лебедева", "4514", "567890", "450-005", "+79129998877", "Безлим");
        load("27.11.2026", "Дмитрий Ким", "4514", "678901", "450-006", "+79035556677", "Старт");
        load("20.11.2026", "Сергей Волков", "4515", "789012", "450-007", "+79261112233", "Оптимум");
        load("15.10.2026", "Елена Морозова", "4515", "890123", "450-008", "+79261112234", "Безлим");
        load("05.03.2026", "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум");
        load("12.12.2025", "Иван Петров", "4512", "234567", "450-002", "+79121234570", "Старт");
        load("02.12.2026", "Артём Новиков", "4516", "901234", "450-009", "+79811112233", "Оптимум");
        load("03.12.2026", "Артём Новиков", "4516", "901234", "450-009", "+79811112234", "Безлим");
    }

    private void load(String date, String name, String series, String number,
                      String code, String phone, String tariff) {
        String error = tryAdd(name, series, number, code, phone, date, tariff);
        if (error != null) throw new IllegalStateException(error);
    }

    public List<String> tariffs() {
        return List.copyOf(prices.keySet());
    }

    public int size() {
        return journal.size();
    }

    public int idOf(SimSale sale) {
        return journal.get(sale.phone()).id();
    }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName)) return "ФИО клиента — укажите имя и фамилию";
        if (!Validators.isValidPassportSeries(series)) return "Серия паспорта — нужно 4 цифры";
        if (!Validators.isValidPassportNumber(number)) return "Номер паспорта — нужно 6 цифр";
        if (!Validators.isValidDepartmentCode(code)) return "Код подразделения — укажите в формате 000-000";
        if (!Validators.isValidPhone(phone)) return "Телефон — укажите +7 и 10 цифр без пробелов";
        if (!Validators.isValidDate(dateText)) return "Дата оформления — проверьте день, месяц и год";
        if (!prices.containsKey(tariff)) return "Тариф — выберите значение из списка";
        if (journal.containsKey(phone)) return "Телефон — этот номер уже оформлен";

        LocalDate date = LocalDate.parse(dateText, Validators.DATE_FORMAT);
        SimSale sale = new SimSale(date, fullName, series, number, code, phone, tariff, prices.get(tariff));
        journal.put(phone, new Entry(journal.size() + 1, sale));
        return null;
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        String query = nameQuery == null ? "" : nameQuery.toLowerCase(Locale.ROOT);
        return journal.values().stream()
                .map(Entry::sale)
                .filter(s -> "Все".equals(tariff) || s.tariff().equals(tariff))
                .filter(s -> s.fullName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public int countPeriod(List<SimSale> list, String period) {
        LocalDate firstDay = TODAY.minusDays(6);
        Predicate<LocalDate> inPeriod = switch (period) {
            case "День" -> TODAY::equals;
            case "Неделя" -> d -> !d.isBefore(firstDay) && !d.isAfter(TODAY);
            case "Месяц" -> d -> YearMonth.from(d).equals(YearMonth.from(TODAY));
            case "Год" -> d -> d.getYear() == TODAY.getYear();
            case null, default -> d -> false;
        };
        return (int) list.stream().map(SimSale::date).filter(inPeriod).count();
    }

    public int revenue(List<SimSale> list) {
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list.isEmpty()) return "—";
        return BigDecimal.valueOf(revenue(list))
                .divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return list.stream().filter(s -> s.tariff().equals(tariff))
                .mapToInt(SimSale::price).sum();
    }

    public List<String> top3(List<SimSale> list) {
        Map<String, Long> counts = list.stream()
                .collect(Collectors.groupingBy(SimSale::tariff, Collectors.counting()));
        return counts.keySet().stream()
                .sorted(Comparator.<String, Long>comparing(counts::get)
                        .reversed().thenComparing(String::compareTo))
                .limit(3)
                .map(name -> name + " — " + counts.get(name))
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        return (int) list.stream()
                .map(s -> new Passport(s.passportSeries(), s.passportNumber()))
                .distinct().count();
    }
}
