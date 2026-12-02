package dut.pd3.practics.practic_2.FinanceAnalyzer;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Аналіз списку транзакцій (абстрактний клас зі статичними методами — екземпляри не створюються).
 * Витрата — це транзакція з від'ємною сумою.
 */
public abstract class TransactionAnalyzer {
    /** Скільки найбільших витрат показувати за замовчуванням. */
    public static final int DEFAULT_TOP_LIMIT = 10;

    private static final DateTimeFormatter MONTH_YEAR_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    // ---------- Задача 2: загальний баланс ----------

    /** Обчислює та повертає загальний баланс усіх транзакцій (доходи + витрати). */
    public static double calculateTotalBalance(List<Transaction> transactions) {
        requireTransactions(transactions);
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    // ---------- Задача 3: транзакції за місяць ----------

    /**
     * Повертає кількість транзакцій за вказаний місяць і рік.
     *
     * @param monthYear місяць і рік у форматі "MM-yyyy", наприклад "01-2024"
     * @throws IllegalArgumentException якщо формат некоректний
     */
    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        requireTransactions(transactions);
        YearMonth target = parseMonthYear(monthYear);
        int count = 0;
        for (Transaction transaction : transactions) {
            if (YearMonth.from(transaction.getLocalDate()).equals(target)) {
                count++;
            }
        }
        return count;
    }

    /** Розбирає "MM-yyyy" у {@link YearMonth}. */
    public static YearMonth parseMonthYear(String monthYear) {
        Objects.requireNonNull(monthYear, "Місяць і рік не можуть бути null");
        try {
            return YearMonth.parse(monthYear.trim(), MONTH_YEAR_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Місяць і рік мають бути у форматі MM-yyyy, наприклад 01-2024: " + monthYear, e);
        }
    }

    // ---------- Задача 5: найбільші витрати ----------

    /** 10 найбільших витрат (від найбільшої до меншої). */
    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return findTopExpenses(transactions, DEFAULT_TOP_LIMIT);
    }

    /** {@code limit} найбільших витрат: відбір від'ємних сум, сортування за зростанням суми, обмеження. */
    public static List<Transaction> findTopExpenses(List<Transaction> transactions, int limit) {
        requireTransactions(transactions);
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт не може бути від'ємним: " + limit);
        }
        return transactions.stream()
                .filter(Transaction::isExpense)                                  // лише витрати
                .sorted(Comparator.comparingDouble(Transaction::getAmount))      // найбільша витрата — перша
                .limit(limit)                                                    // обмеження результату
                .collect(Collectors.toList());
    }

    // ---------- Самостійна робота: найбільша / найменша витрата за період ----------

    /** Найбільша витрата за період (обидві межі включно). Порожній результат, якщо витрат не було. */
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions,
                                                           LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to)
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Найменша витрата за період (обидві межі включно). Порожній результат, якщо витрат не було. */
    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions,
                                                            LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to)
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Те саме, що {@link #findLargestExpense(List, LocalDate, LocalDate)}, дати у форматі dd-MM-yyyy. */
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions,
                                                           String from, String to) {
        return findLargestExpense(transactions, parseDate(from), parseDate(to));
    }

    /** Те саме, що {@link #findSmallestExpense(List, LocalDate, LocalDate)}, дати у форматі dd-MM-yyyy. */
    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions,
                                                            String from, String to) {
        return findSmallestExpense(transactions, parseDate(from), parseDate(to));
    }

    /** Розбирає дату у форматі dd-MM-yyyy. */
    public static LocalDate parseDate(String date) {
        Objects.requireNonNull(date, "Дата не може бути null");
        try {
            return LocalDate.parse(date.trim(), Transaction.DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Дата має бути у форматі dd-MM-yyyy, наприклад 31-12-2023: " + date, e);
        }
    }

    private static Stream<Transaction> expensesInPeriod(List<Transaction> transactions,
                                                        LocalDate from, LocalDate to) {
        requireTransactions(transactions);
        Objects.requireNonNull(from, "Початок періоду не може бути null");
        Objects.requireNonNull(to, "Кінець періоду не може бути null");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Початок періоду (" + from.format(Transaction.DATE_FORMAT)
                    + ") пізніше за його кінець (" + to.format(Transaction.DATE_FORMAT) + ")");
        }
        return transactions.stream()
                .filter(Transaction::isExpense)
                .filter(t -> {
                    LocalDate date = t.getLocalDate();
                    return !date.isBefore(from) && !date.isAfter(to);
                });
    }

    // ---------- Самостійна робота: суми витрат за категоріями та місяцями ----------

    /**
     * Сумарні витрати за категоріями (суми додатні), від найбільшої категорії до найменшої.
     * Порядок зберігається завдяки {@link LinkedHashMap}.
     */
    public static Map<String, Double> sumExpensesByCategory(List<Transaction> transactions) {
        requireTransactions(transactions);
        Map<String, Double> totals = new HashMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.isExpense()) {
                totals.merge(transaction.getDescription(), -transaction.getAmount(), Double::sum);
            }
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()
                        .thenComparing(Map.Entry.<String, Double>comparingByKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** Сумарні витрати за місяцями (суми додатні), у хронологічному порядку. */
    public static Map<YearMonth, Double> sumExpensesByMonth(List<Transaction> transactions) {
        requireTransactions(transactions);
        Map<YearMonth, Double> totals = new TreeMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.isExpense()) {
                totals.merge(YearMonth.from(transaction.getLocalDate()), -transaction.getAmount(), Double::sum);
            }
        }
        return totals;
    }

    private static void requireTransactions(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "Список транзакцій не може бути null");
    }
}
