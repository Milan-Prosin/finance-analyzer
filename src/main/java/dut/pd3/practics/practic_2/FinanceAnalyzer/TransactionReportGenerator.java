package dut.pd3.practics.practic_2.FinanceAnalyzer;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Формування та виведення текстових звітів (абстрактний клас зі статичними методами).
 *
 * <p>Кожен звіт має дві версії: {@code format...} повертає текст (зручно тестувати),
 * {@code print...} виводить його в консоль.
 */
public abstract class TransactionReportGenerator {
    /** Скільки гривень відповідає одній зірочці `*` у текстових діаграмах за замовчуванням. */
    public static final double DEFAULT_UNIT = 1000.0;

    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    // ---------- Задача 4: баланс та кількість транзакцій за місяць ----------

    public static String formatBalanceReport(double totalBalance) {
        return "Загальний баланс: " + money(totalBalance) + " грн";
    }

    public static void printBalanceReport(double totalBalance) {
        System.out.println(formatBalanceReport(totalBalance));
    }

    public static String formatTransactionsCountByMonth(String monthYear, int count) {
        return "Кількість транзакцій за " + monthYear + ": " + count;
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println(formatTransactionsCountByMonth(monthYear, count));
    }

    // ---------- Задача 5: найбільші витрати ----------

    public static String formatTopExpensesReport(List<Transaction> topExpenses) {
        if (topExpenses.isEmpty()) {
            return "Витрат не знайдено.";
        }
        List<String> lines = new ArrayList<>();
        lines.add(topExpenses.size() + " найбільших витрат:");
        for (Transaction expense : topExpenses) {
            lines.add(expense.getDescription() + ": " + money(expense.getAmount()));
        }
        return String.join("\n", lines);
    }

    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println(formatTopExpensesReport(topExpenses));
    }

    // ---------- Самостійна робота: найбільша / найменша витрата за період ----------

    public static String formatExpenseExtremesReport(LocalDate from, LocalDate to,
                                                     Optional<Transaction> largest,
                                                     Optional<Transaction> smallest) {
        String header = "Витрати за період " + from.format(Transaction.DATE_FORMAT)
                + " – " + to.format(Transaction.DATE_FORMAT) + ":";
        if (largest.isEmpty() || smallest.isEmpty()) {
            return header + "\n  Витрат за цей період немає.";
        }
        return header
                + "\n  Найбільша витрата: " + describe(largest.get())
                + "\n  Найменша витрата:  " + describe(smallest.get());
    }

    public static void printExpenseExtremesReport(LocalDate from, LocalDate to,
                                                  Optional<Transaction> largest,
                                                  Optional<Transaction> smallest) {
        System.out.println(formatExpenseExtremesReport(from, to, largest, smallest));
    }

    private static String describe(Transaction t) {
        return t.getDescription() + " (" + t.getDate() + "): " + money(t.getAmount()) + " грн";
    }

    // ---------- Самостійна робота: текстові діаграми зі `*` ----------

    /**
     * Рядок із зірочок для суми: одна `*` на кожні {@code unit} грн (округлення до найближчого цілого).
     * Будь-яка додатна сума, навіть менша за півзірочки, отримує щонайменше одну `*`,
     * щоб дрібні витрати не зникали з діаграми.
     */
    public static String formatBar(double amount, double unit) {
        if (unit <= 0) {
            throw new IllegalArgumentException("Одиниця масштабу має бути додатною: " + unit);
        }
        if (amount <= 0) {
            return "";
        }
        long stars = Math.max(1, Math.round(amount / unit));
        return "*".repeat((int) stars);
    }

    /** Діаграма витрат за категоріями. */
    public static String formatCategoryChart(Map<String, Double> expensesByCategory, double unit) {
        return formatChart("Витрати за категоріями", expensesByCategory, unit);
    }

    public static void printCategoryChart(Map<String, Double> expensesByCategory, double unit) {
        System.out.println(formatCategoryChart(expensesByCategory, unit));
    }

    /** Діаграма витрат за місяцями (мітки у форматі MM-yyyy). */
    public static String formatMonthChart(Map<YearMonth, Double> expensesByMonth, double unit) {
        Map<String, Double> labelled = new LinkedHashMap<>();
        expensesByMonth.forEach((month, sum) -> labelled.put(month.format(MONTH_YEAR_FORMAT), sum));
        return formatChart("Витрати за місяцями", labelled, unit);
    }

    public static void printMonthChart(Map<YearMonth, Double> expensesByMonth, double unit) {
        System.out.println(formatMonthChart(expensesByMonth, unit));
    }

    private static String formatChart(String title, Map<String, Double> data, double unit) {
        String header = title + " (1 * ≈ " + formatUnit(unit) + " грн):";
        if (data.isEmpty()) {
            return header + "\n  Немає даних про витрати.";
        }
        int labelWidth = Math.max(1, data.keySet().stream().mapToInt(String::length).max().orElse(1));
        int barWidth = Math.max(1, data.values().stream().mapToInt(v -> formatBar(v, unit).length()).max().orElse(1));
        String rowFormat = "  %-" + labelWidth + "s | %-" + barWidth + "s | %s грн";

        List<String> lines = new ArrayList<>();
        lines.add(header);
        data.forEach((label, sum) ->
                lines.add(String.format(Locale.US, rowFormat, label, formatBar(sum, unit), money(sum))));
        return String.join("\n", lines);
    }

    private static String formatUnit(double unit) {
        return unit == Math.rint(unit)
                ? String.format(Locale.US, "%.0f", unit)
                : String.format(Locale.US, "%.2f", unit);
    }

    private static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
