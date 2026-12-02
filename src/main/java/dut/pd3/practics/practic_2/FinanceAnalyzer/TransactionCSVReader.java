package dut.pd3.practics.practic_2.FinanceAnalyzer;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Читання транзакцій з CSV (абстрактний клас зі статичними методами — екземпляри не створюються).
 *
 * <p>Завдання 1.2: читання розділене на дві незалежні частини:
 * <ol>
 *   <li><b>джерело даних</b> — {@link #openSource(String)} (URL, file:-URL або шлях до файлу)
 *       та {@link #readTransactionsFromResource(String)} (ресурс у classpath);</li>
 *   <li><b>обробка даних</b> — {@link #parseTransactions(Reader)}, яка працює з будь-яким
 *       {@link Reader} і нічого не знає про те, звідки дані прийшли.</li>
 * </ol>
 * Щоб підтримати нове джерело, достатньо отримати {@link Reader} — логіка розбору не змінюється.
 */
public abstract class TransactionCSVReader {

    /**
     * Читає транзакції з URL (http/https/file) або з локального файлу.
     *
     * @throws UncheckedIOException якщо джерело недоступне
     */
    public static List<Transaction> readTransactions(String source) {
        Objects.requireNonNull(source, "Джерело даних не може бути null");
        try (Reader reader = openSource(source)) {
            return parseTransactions(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося прочитати джерело даних: " + source, e);
        }
    }

    /**
     * Читає транзакції з ресурсу в classpath (наприклад, "/sample-transactions.csv").
     *
     * @throws UncheckedIOException якщо ресурс не знайдено або його не вдалося прочитати
     */
    public static List<Transaction> readTransactionsFromResource(String resourcePath) {
        InputStream in = TransactionCSVReader.class.getResourceAsStream(resourcePath);
        if (in == null) {
            throw new UncheckedIOException("Ресурс не знайдено: " + resourcePath,
                    new FileNotFoundException(resourcePath));
        }
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return parseTransactions(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося прочитати ресурс: " + resourcePath, e);
        }
    }

    /** Відкриває потік символів для URL або локального файлу (кодування UTF-8). */
    static Reader openSource(String source) throws IOException {
        if (isUrl(source)) {
            URLConnection connection = URI.create(source).toURL().openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            return new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8);
        }
        return Files.newBufferedReader(Path.of(source), StandardCharsets.UTF_8);
    }

    private static boolean isUrl(String source) {
        String s = source.trim().toLowerCase(Locale.ROOT);
        return s.startsWith("http://") || s.startsWith("https://") || s.startsWith("file:");
    }

    /**
     * Розбирає CSV з будь-якого {@link Reader}.
     * Перший рядок вважається заголовком, якщо його не вдалося розібрати як транзакцію.
     * Порожні рядки ігноруються, некоректні — пропускаються з попередженням у System.err.
     */
    public static List<Transaction> parseTransactions(Reader reader) {
        Objects.requireNonNull(reader, "Reader не може бути null");
        List<Transaction> transactions = new ArrayList<>();
        BufferedReader br = new BufferedReader(reader);
        try {
            String line;
            int lineNumber = 0;
            boolean firstContentLine = true;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("﻿")) {
                    line = line.substring(1); // прибираємо BOM
                }
                if (line.isBlank()) {
                    continue;
                }
                try {
                    transactions.add(parseLine(line));
                } catch (IllegalArgumentException | DateTimeException e) {
                    if (!firstContentLine) { // перший рядок без помилки попередження — це заголовок
                        System.err.println("Рядок " + lineNumber + " пропущено (" + e.getMessage() + "): " + line);
                    }
                }
                firstContentLine = false;
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Помилка читання CSV", e);
        }
        return transactions;
    }

    /** Розбирає один рядок формату {@code Дата,Сума,Категорія}. */
    static Transaction parseLine(String line) {
        List<String> fields = splitFields(line, 3);
        if (fields.size() < 3) {
            throw new IllegalArgumentException("очікується 3 поля, знайдено " + fields.size());
        }
        String date = unquote(fields.get(0));
        LocalDate.parse(date, Transaction.DATE_FORMAT); // перевірка дати (кине DateTimeException)
        double amount = parseAmount(unquote(fields.get(1)));
        String description = unquote(fields.get(2));
        return new Transaction(date, amount, description);
    }

    private static double parseAmount(String text) {
        String normalized = text.replace(" ", "").replace(" ", "").replace(',', '.');
        double value;
        try {
            value = Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("некоректна сума '" + text + "'");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("некоректна сума '" + text + "'");
        }
        return value;
    }

    /**
     * Ділить рядок CSV по комах з урахуванням лапок. Останнє поле (номер {@code limit})
     * бере весь залишок рядка, тому коми в описі не ламають розбір.
     */
    static List<String> splitFields(String line, int limit) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            if (fields.size() == limit - 1) {
                current.append(line, i, line.length());
                break;
            }
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static String unquote(String field) {
        String s = field.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
