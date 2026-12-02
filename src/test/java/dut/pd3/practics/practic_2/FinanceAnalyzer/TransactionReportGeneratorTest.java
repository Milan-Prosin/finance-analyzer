package dut.pd3.practics.practic_2.FinanceAnalyzer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionReportGeneratorTest {

    @Test
    @DisplayName("formatBar: одна зірочка на кожну 1000 грн, округлення, мінімум одна")
    void testFormatBar() {
        assertEquals("***", TransactionReportGenerator.formatBar(3200, 1000));
        assertEquals("**", TransactionReportGenerator.formatBar(1500, 1000));
        assertEquals("**", TransactionReportGenerator.formatBar(2499, 1000));
        assertEquals("*", TransactionReportGenerator.formatBar(450, 1000), "Дрібна витрата не зникає");
        assertEquals("", TransactionReportGenerator.formatBar(0, 1000));
        assertEquals("", TransactionReportGenerator.formatBar(-5, 1000));
        assertEquals("*****", TransactionReportGenerator.formatBar(2500, 500));
    }

    @Test
    @DisplayName("formatBar: нульовий або від'ємний масштаб — IllegalArgumentException")
    void testFormatBarInvalidUnit() {
        assertThrows(IllegalArgumentException.class, () -> TransactionReportGenerator.formatBar(100, 0));
        assertThrows(IllegalArgumentException.class, () -> TransactionReportGenerator.formatBar(100, -1));
    }

    @Test
    @DisplayName("Діаграма за категоріями: мітки, зірочки, суми та легенда")
    void testCategoryChart() {
        Map<String, Double> data = new LinkedHashMap<>();
        data.put("Оренда квартири", 3200.0);
        data.put("Сільпо", 950.0);

        String chart = TransactionReportGenerator.formatCategoryChart(data, 1000);
        String[] lines = chart.split("\n");

        assertEquals("Витрати за категоріями (1 * ≈ 1000 грн):", lines[0]);
        assertTrue(lines[1].contains("Оренда квартири | *** | 3200.00 грн"), lines[1]);
        assertTrue(lines[2].contains("Сільпо"), lines[2]);
        assertTrue(lines[2].contains("| *   | 950.00 грн"), lines[2]);
        assertEquals(3, lines.length);
    }

    @Test
    @DisplayName("Діаграма за місяцями: мітки у форматі MM-yyyy в хронологічному порядку")
    void testMonthChart() {
        Map<YearMonth, Double> data = new LinkedHashMap<>();
        data.put(YearMonth.of(2023, 12), 7870.0);
        data.put(YearMonth.of(2024, 1), 500.0);

        String chart = TransactionReportGenerator.formatMonthChart(data, 1000);
        String[] lines = chart.split("\n");

        assertEquals("Витрати за місяцями (1 * ≈ 1000 грн):", lines[0]);
        assertTrue(lines[1].contains("12-2023 | ******** | 7870.00 грн"), lines[1]);
        assertTrue(lines[2].contains("01-2024"), lines[2]);
    }

    @Test
    @DisplayName("Порожня діаграма: повідомлення, а не помилка")
    void testEmptyChart() {
        String chart = TransactionReportGenerator.formatCategoryChart(Collections.emptyMap(), 1000);

        assertTrue(chart.contains("Немає даних про витрати."));
    }

    @Test
    @DisplayName("Звіт про баланс і кількість транзакцій")
    void testBalanceAndCountReports() {
        assertEquals("Загальний баланс: 6630.00 грн", TransactionReportGenerator.formatBalanceReport(6630.0));
        assertEquals("Кількість транзакцій за 01-2024: 13",
                TransactionReportGenerator.formatTransactionsCountByMonth("01-2024", 13));
    }

    @Test
    @DisplayName("Звіт про найбільші витрати")
    void testTopExpensesReport() {
        List<Transaction> top = Arrays.asList(
                new Transaction("14-12-2023", -3200.0, "Оренда квартири"),
                new Transaction("30-12-2023", -1200.0, "Новорічні прикраси"));

        assertEquals("2 найбільших витрат:\nОренда квартири: -3200.00\nНоворічні прикраси: -1200.00",
                TransactionReportGenerator.formatTopExpensesReport(top));
        assertEquals("Витрат не знайдено.", TransactionReportGenerator.formatTopExpensesReport(Collections.emptyList()));
    }

    @Test
    @DisplayName("Звіт про найбільшу та найменшу витрату за період")
    void testExpenseExtremesReport() {
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        Transaction largest = new Transaction("14-12-2023", -3200.0, "Оренда квартири");
        Transaction smallest = new Transaction("07-12-2023", -120.0, "Аптека");

        String report = TransactionReportGenerator.formatExpenseExtremesReport(
                from, to, Optional.of(largest), Optional.of(smallest));

        assertTrue(report.startsWith("Витрати за період 01-12-2023 – 31-12-2023:"));
        assertTrue(report.contains("Найбільша витрата: Оренда квартири (14-12-2023): -3200.00 грн"));
        assertTrue(report.contains("Найменша витрата:  Аптека (07-12-2023): -120.00 грн"));
        assertTrue(TransactionReportGenerator.formatExpenseExtremesReport(
                from, to, Optional.empty(), Optional.empty()).contains("Витрат за цей період немає."));
    }
}
