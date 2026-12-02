package dut.pd3.practics.practic_2.FinanceAnalyzer;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Модель банківської транзакції.
 * Конструктор, геттери, сеттери, equals та hashCode генеруються Lombok.
 */
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class Transaction {
    /** Формат дати у CSV-файлі та в усій програмі: день-місяць-рік. */
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private String date;          // Дата у форматі dd-MM-yyyy
    private double amount;        // Сума: додатна — дохід, від'ємна — витрата
    private String description;   // Опис / категорія

    /** Дата транзакції як {@link LocalDate}. */
    public LocalDate getLocalDate() {
        return LocalDate.parse(date, DATE_FORMAT);
    }

    /** Чи є транзакція витратою (сума менша за нуль). */
    public boolean isExpense() {
        return amount < 0;
    }

    // toString для зручності виводу (формат як у презентації)
    @Override
    public String toString() {
        return "Transaction{" +
                "date='" + date + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                '}';
    }
}
