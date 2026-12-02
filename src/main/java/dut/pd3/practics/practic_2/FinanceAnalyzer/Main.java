package dut.pd3.practics.practic_2.FinanceAnalyzer;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Точка входу: ініціалізує дані та запускає аналіз. Уся логіка аналізу — в {@link TransactionAnalyzer},
 * уся логіка виведення — в {@link TransactionReportGenerator}.
 *
 * <p>Запуск: {@code Main [джерело] [--all]}, де джерело — URL або шлях до CSV
 * (за замовчуванням — файл із завдання), {@code --all} — вивести всі транзакції, а не перші {@value #PREVIEW_SIZE}.
 */
public class Main {
    static final String DEFAULT_SOURCE = "https://informer.com.ua/dut/java/pr2.csv";
    static final String FALLBACK_RESOURCE = "/sample-transactions.csv";
    static final int PREVIEW_SIZE = 5;

    public static void main(String[] args) {
        // Щоб кирилиця коректно виводилась у консолі
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        boolean showAll = Arrays.asList(args).contains("--all");
        String source = Arrays.stream(args).filter(a -> !a.startsWith("--")).findFirst().orElse(DEFAULT_SOURCE);

        List<Transaction> transactions = loadTransactions(source);
        if (transactions.isEmpty()) {
            System.out.println("Не знайдено жодної транзакції.");
            return;
        }

        // Задача 1: прочитати файл та вивести його зміст
        System.out.println("Прочитано транзакцій: " + transactions.size());
        List<Transaction> toShow = showAll ? transactions
                : transactions.subList(0, Math.min(PREVIEW_SIZE, transactions.size()));
        toShow.forEach(System.out::println);
        if (toShow.size() < transactions.size()) {
            System.out.println("... (решту показує запуск з параметром --all)");
        }
        System.out.println();

        // Задача 2: загальний баланс
        double totalBalance = TransactionAnalyzer.calculateTotalBalance(transactions);
        TransactionReportGenerator.printBalanceReport(totalBalance);

        // Задача 3: кількість транзакцій за місяць
        String monthYear = "01-2024";
        int transactionsCount = TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear);
        TransactionReportGenerator.printTransactionsCountByMonth(monthYear, transactionsCount);
        System.out.println();

        // Задача 5: 10 найбільших витрат
        List<Transaction> topExpenses = TransactionAnalyzer.findTopExpenses(transactions);
        TransactionReportGenerator.printTopExpensesReport(topExpenses);
        System.out.println();

        // Самостійна робота: найбільша та найменша витрата за період
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(transactions, from, to);
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(transactions, from, to);
        TransactionReportGenerator.printExpenseExtremesReport(from, to, largest, smallest);
        System.out.println();

        // Самостійна робота: текстові звіти зі `*` (1 зірочка = 1000 грн)
        Map<String, Double> byCategory = TransactionAnalyzer.sumExpensesByCategory(transactions);
        TransactionReportGenerator.printCategoryChart(byCategory, TransactionReportGenerator.DEFAULT_UNIT);
        System.out.println();

        Map<YearMonth, Double> byMonth = TransactionAnalyzer.sumExpensesByMonth(transactions);
        TransactionReportGenerator.printMonthChart(byMonth, TransactionReportGenerator.DEFAULT_UNIT);
    }

    /** Читає дані з джерела; якщо воно недоступне (немає інтернету) — використовує вбудований зразок. */
    static List<Transaction> loadTransactions(String source) {
        try {
            return TransactionCSVReader.readTransactions(source);
        } catch (UncheckedIOException e) {
            System.err.println(e.getMessage() + " (" + e.getCause() + ")");
            System.err.println("Використовую вбудований зразок даних: " + FALLBACK_RESOURCE);
            return TransactionCSVReader.readTransactionsFromResource(FALLBACK_RESOURCE);
        }
    }
}
