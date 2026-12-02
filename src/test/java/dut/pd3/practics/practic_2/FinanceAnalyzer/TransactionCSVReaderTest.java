package dut.pd3.practics.practic_2.FinanceAnalyzer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionCSVReaderTest {

    private static final String CSV = String.join("\n",
            "Дата,Сума,Категорія",
            "05-12-2023,-450,Сільпо",
            "10-12-2023,8000,Зарплата",
            "14-12-2023,-3200.50,Оренда квартири");

    @Test
    @DisplayName("Читає транзакції та пропускає рядок заголовка")
    void testReadsTransactionsAndSkipsHeader() {
        List<Transaction> result = TransactionCSVReader.parseTransactions(new StringReader(CSV));

        assertEquals(3, result.size(), "Заголовок не має потрапити в список транзакцій");
        assertEquals(new Transaction("05-12-2023", -450.0, "Сільпо"), result.get(0));
        assertEquals(new Transaction("10-12-2023", 8000.0, "Зарплата"), result.get(1));
        assertEquals(-3200.50, result.get(2).getAmount(), 0.0001);
        assertEquals("Оренда квартири", result.get(2).getDescription());
    }

    @Test
    @DisplayName("Працює з файлом без заголовка, порожніми рядками, CRLF та BOM")
    void testHandlesNoHeaderBlankLinesCrlfAndBom() {
        String csv = "﻿05-12-2023,-450,Сільпо\r\n\r\n   \r\n07-12-2023,-120,Аптека\r\n";

        List<Transaction> result = TransactionCSVReader.parseTransactions(new StringReader(csv));

        assertEquals(2, result.size());
        assertEquals("05-12-2023", result.get(0).getDate());
        assertEquals("Аптека", result.get(1).getDescription());
    }

    @Test
    @DisplayName("Пропускає некоректні рядки, але читає коректні")
    void testSkipsMalformedLines() {
        String csv = String.join("\n",
                "Дата,Сума,Категорія",
                "05-12-2023,-450,Сільпо",
                "це не транзакція",
                "07-12-2023,abc,Аптека",
                "32-13-2023,-100,Невірна дата",
                "10-12-2023,8000,Зарплата");

        List<Transaction> result = TransactionCSVReader.parseTransactions(new StringReader(csv));

        assertEquals(2, result.size());
        assertEquals("Сільпо", result.get(0).getDescription());
        assertEquals("Зарплата", result.get(1).getDescription());
    }

    @Test
    @DisplayName("Коми та лапки в описі не ламають розбір")
    void testDescriptionWithCommasAndQuotes() {
        String csv = String.join("\n",
                "05-12-2023,-450,\"Сільпо, Київ\"",
                "06-12-2023,-100,Магазин, філія 2",
                "07-12-2023,\"-1 200,50\",\"Подарунок \"\"найкращий\"\"\"");

        List<Transaction> result = TransactionCSVReader.parseTransactions(new StringReader(csv));

        assertEquals(3, result.size());
        assertEquals("Сільпо, Київ", result.get(0).getDescription());
        assertEquals("Магазин, філія 2", result.get(1).getDescription());
        assertEquals(-1200.50, result.get(2).getAmount(), 0.0001);
        assertEquals("Подарунок \"найкращий\"", result.get(2).getDescription());
    }

    @Test
    @DisplayName("Порожній файл дає порожній список")
    void testEmptyInput() {
        assertTrue(TransactionCSVReader.parseTransactions(new StringReader("")).isEmpty());
    }

    @Test
    @DisplayName("Читає CSV з локального файлу")
    void testReadFromFilePath() throws IOException {
        Path file = Files.createTempFile("transactions", ".csv");
        try {
            Files.writeString(file, CSV, StandardCharsets.UTF_8);

            List<Transaction> result = TransactionCSVReader.readTransactions(file.toString());

            assertEquals(3, result.size());
            assertEquals("Зарплата", result.get(1).getDescription());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    @DisplayName("Читає CSV за URL (file:) — те саме джерело-незалежне розбирання, що й для http")
    void testReadFromUrl() throws IOException {
        Path file = Files.createTempFile("transactions", ".csv");
        try {
            Files.writeString(file, CSV, StandardCharsets.UTF_8);

            List<Transaction> result = TransactionCSVReader.readTransactions(file.toUri().toString());

            assertEquals(3, result.size());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    @DisplayName("Неіснуюче джерело — UncheckedIOException")
    void testMissingSourceThrows() {
        assertThrows(UncheckedIOException.class,
                () -> TransactionCSVReader.readTransactions("/ne/isnuye/transactions.csv"));
        assertThrows(UncheckedIOException.class,
                () -> TransactionCSVReader.readTransactionsFromResource("/no-such-resource.csv"));
    }

    @Test
    @DisplayName("Вбудований зразок даних читається повністю")
    void testReadsBundledSample() {
        List<Transaction> result = TransactionCSVReader.readTransactionsFromResource("/sample-transactions.csv");

        assertEquals(14, result.size());
        assertEquals(new Transaction("05-12-2023", -450.0, "Сільпо"), result.get(0));
        assertEquals(new Transaction("05-01-2024", -500.0, "Сільпо"), result.get(13));
        assertEquals(6630.0, TransactionAnalyzer.calculateTotalBalance(result), 0.0001);
    }
}
