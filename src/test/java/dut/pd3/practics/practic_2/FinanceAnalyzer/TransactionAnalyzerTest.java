package dut.pd3.practics.practic_2.FinanceAnalyzer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionAnalyzerTest {

    /** Дані як у вбудованому зразку: грудень 2023 + один запис січня 2024. */
    private static List<Transaction> sample() {
        return Arrays.asList(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("07-12-2023", -120.0, "Аптека"),
                new Transaction("10-12-2023", 8000.0, "Зарплата"),
                new Transaction("12-12-2023", 1500.0, "Авторські винагороди"),
                new Transaction("14-12-2023", -3200.0, "Оренда квартири"),
                new Transaction("16-12-2023", 2500.0, "Фріланс"),
                new Transaction("18-12-2023", -200.0, "Кав'ярня"),
                new Transaction("20-12-2023", -750.0, "Подарунки"),
                new Transaction("22-12-2023", -600.0, "Бензин"),
                new Transaction("24-12-2023", -950.0, "Ресторан"),
                new Transaction("26-12-2023", 3000.0, "Премія"),
                new Transaction("28-12-2023", -400.0, "Кінотеатр"),
                new Transaction("30-12-2023", -1200.0, "Новорічні прикраси"),
                new Transaction("05-01-2024", -500.0, "Сільпо"));
    }

    // ---------- Задача 2.2: загальний баланс ----------

    @Test
    @DisplayName("calculateTotalBalance: доходи та витрати разом")
    void testCalculateTotalBalance() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("2023-01-01", 100.0, "Дохід"),
                new Transaction("2023-01-02", -50.0, "Витрата"),
                new Transaction("2023-01-03", 150.0, "Дохід"));

        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        assertEquals(200.0, result, 0.0001, "Розрахунок загального балансу неправильний");
    }

    @Test
    @DisplayName("calculateTotalBalance: порожній список дає 0")
    void testCalculateTotalBalanceOfEmptyList() {
        assertEquals(0.0, TransactionAnalyzer.calculateTotalBalance(Collections.emptyList()), 0.0001);
    }

    @Test
    @DisplayName("calculateTotalBalance: на зразку даних 6630")
    void testCalculateTotalBalanceOnSample() {
        assertEquals(6630.0, TransactionAnalyzer.calculateTotalBalance(sample()), 0.0001);
    }

    // ---------- Задача 3.2: транзакції за місяць ----------

    @Test
    @DisplayName("countTransactionsByMonth: правильна кількість за лютий і березень")
    void testCountTransactionsByMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-02-2023", 50.0, "Дохід"),
                new Transaction("15-02-2023", -20.0, "Витрата"),
                new Transaction("05-03-2023", 100.0, "Дохід"));

        int countFeb = TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023");
        int countMar = TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023");

        assertEquals(2, countFeb, "Кількість транзакцій за лютий неправильна");
        assertEquals(1, countMar, "Кількість транзакцій за березень неправильна");
    }

    @Test
    @DisplayName("countTransactionsByMonth: той самий місяць різних років не змішується")
    void testCountTransactionsByMonthDistinguishesYears() {
        List<Transaction> transactions = sample();

        assertEquals(13, TransactionAnalyzer.countTransactionsByMonth(transactions, "12-2023"));
        assertEquals(1, TransactionAnalyzer.countTransactionsByMonth(transactions, "01-2024"));
        assertEquals(0, TransactionAnalyzer.countTransactionsByMonth(transactions, "01-2023"));
    }

    @Test
    @DisplayName("countTransactionsByMonth: некоректний формат місяця — IllegalArgumentException")
    void testCountTransactionsByMonthInvalidFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalyzer.countTransactionsByMonth(sample(), "2024-01"));
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalyzer.countTransactionsByMonth(sample(), "січень"));
    }

    // ---------- Задача 5 + самостійна: 10 найбільших витрат ----------

    @Test
    @DisplayName("findTopExpenses: не більше 10, відсортовані від найбільшої, без доходів")
    void testFindTopExpenses() {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            transactions.add(new Transaction(String.format("%02d-01-2024", i), -100.0 * i, "Витрата " + i));
        }
        transactions.add(new Transaction("20-01-2024", 99999.0, "Великий дохід"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        assertEquals(10, top.size());
        assertEquals("Витрата 12", top.get(0).getDescription());
        assertEquals(-1200.0, top.get(0).getAmount(), 0.0001);
        assertEquals("Витрата 3", top.get(9).getDescription());
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).getAmount() <= top.get(i).getAmount(), "Список має бути відсортований");
        }
        assertTrue(top.stream().allMatch(Transaction::isExpense), "Доходи не можуть бути у списку витрат");
    }

    @Test
    @DisplayName("findTopExpenses: на зразку даних — перші три витрати")
    void testFindTopExpensesOnSample() {
        List<Transaction> top = TransactionAnalyzer.findTopExpenses(sample());

        assertEquals(10, top.size());
        assertEquals("Оренда квартири", top.get(0).getDescription());
        assertEquals("Новорічні прикраси", top.get(1).getDescription());
        assertEquals("Ресторан", top.get(2).getDescription());
    }

    @Test
    @DisplayName("findTopExpenses: якщо витрат менше 10 — повертає всі")
    void testFindTopExpensesFewerThanLimit() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2024", -10.0, "А"),
                new Transaction("02-01-2024", 500.0, "Дохід"),
                new Transaction("03-01-2024", -30.0, "Б"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        assertEquals(2, top.size());
        assertEquals("Б", top.get(0).getDescription());
        assertEquals("А", top.get(1).getDescription());
    }

    @Test
    @DisplayName("findTopExpenses: власний ліміт, нуль і від'ємне значення")
    void testFindTopExpensesCustomLimit() {
        assertEquals(3, TransactionAnalyzer.findTopExpenses(sample(), 3).size());
        assertTrue(TransactionAnalyzer.findTopExpenses(sample(), 0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> TransactionAnalyzer.findTopExpenses(sample(), -1));
    }

    @Test
    @DisplayName("findTopExpenses: без витрат — порожній список")
    void testFindTopExpensesWithoutExpenses() {
        List<Transaction> incomeOnly = Arrays.asList(new Transaction("01-01-2024", 100.0, "Дохід"));

        assertTrue(TransactionAnalyzer.findTopExpenses(incomeOnly).isEmpty());
    }

    // ---------- Самостійна: найбільша / найменша витрата за період ----------

    @Test
    @DisplayName("Найбільша та найменша витрата за грудень 2023")
    void testLargestAndSmallestExpenseInPeriod() {
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(sample(), from, to);
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(sample(), from, to);

        assertTrue(largest.isPresent());
        assertEquals("Оренда квартири", largest.get().getDescription());
        assertTrue(smallest.isPresent());
        assertEquals("Аптека", smallest.get().getDescription());
        assertEquals(-120.0, smallest.get().getAmount(), 0.0001);
    }

    @Test
    @DisplayName("Межі періоду включаються, транзакції поза періодом ігноруються")
    void testExpenseExtremesRespectPeriodBounds() {
        // Рівно 14-12 і 18-12: оренда (-3200) і кав'ярня (-200)
        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(sample(), "14-12-2023", "18-12-2023");
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(sample(), "14-12-2023", "18-12-2023");

        assertEquals("Оренда квартири", largest.orElseThrow().getDescription());
        assertEquals("Кав'ярня", smallest.orElseThrow().getDescription());

        // Одна доба — одна витрата є і найбільшою, і найменшою
        Optional<Transaction> single = TransactionAnalyzer.findLargestExpense(sample(), "05-01-2024", "05-01-2024");
        assertEquals(-500.0, single.orElseThrow().getAmount(), 0.0001);
        assertEquals(single, TransactionAnalyzer.findSmallestExpense(sample(), "05-01-2024", "05-01-2024"));
    }

    @Test
    @DisplayName("Період без витрат — порожній Optional (доходи не враховуються)")
    void testExpenseExtremesEmptyPeriod() {
        // 10-12-2023 — лише дохід (зарплата)
        assertTrue(TransactionAnalyzer.findLargestExpense(sample(), "10-12-2023", "10-12-2023").isEmpty());
        assertTrue(TransactionAnalyzer.findSmallestExpense(sample(), "01-02-2024", "28-02-2024").isEmpty());
    }

    @Test
    @DisplayName("Некоректний період — IllegalArgumentException")
    void testExpenseExtremesInvalidPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalyzer.findLargestExpense(sample(), "31-12-2023", "01-12-2023"));
        assertThrows(IllegalArgumentException.class,
                () -> TransactionAnalyzer.findSmallestExpense(sample(), "2023-12-01", "2023-12-31"));
    }

    // ---------- Самостійна: суми за категоріями та місяцями ----------

    @Test
    @DisplayName("sumExpensesByCategory: суми додатні, категорії об'єднуються, порядок за спаданням")
    void testSumExpensesByCategory() {
        Map<String, Double> byCategory = TransactionAnalyzer.sumExpensesByCategory(sample());

        assertEquals(950.0, byCategory.get("Сільпо"), 0.0001, "450 + 500");
        assertEquals(3200.0, byCategory.get("Оренда квартири"), 0.0001);
        assertFalse(byCategory.containsKey("Зарплата"), "Доходи не є витратами");

        List<String> order = new ArrayList<>(byCategory.keySet());
        assertEquals("Оренда квартири", order.get(0));
        assertEquals("Новорічні прикраси", order.get(1));
        // «Ресторан» і «Сільпо» мають однакову суму 950 — тоді категорії йдуть за алфавітом
        assertEquals("Ресторан", order.get(2));
        assertEquals("Сільпо", order.get(3));
    }

    @Test
    @DisplayName("sumExpensesByMonth: суми за місяцями у хронологічному порядку (різні роки)")
    void testSumExpensesByMonth() {
        Map<YearMonth, Double> byMonth = TransactionAnalyzer.sumExpensesByMonth(sample());

        List<YearMonth> months = new ArrayList<>(byMonth.keySet());
        assertEquals(List.of(YearMonth.of(2023, 12), YearMonth.of(2024, 1)), months);
        assertEquals(8370.0 - 500.0, byMonth.get(YearMonth.of(2023, 12)), 0.0001);
        assertEquals(500.0, byMonth.get(YearMonth.of(2024, 1)), 0.0001);
    }
}
