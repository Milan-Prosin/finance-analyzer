# Фінансовий аналізатор (Практична робота 2)

Конструювання програмного забезпечення JAVA — Практична робота 2.
Тема: розробка програми для аналізу банківських транзакцій у форматі CSV.

**Виконав:** Просін Міланій, група ПД-34

Програма читає транзакції з CSV-файлу (за замовчуванням `https://informer.com.ua/dut/java/pr2.csv`)
і формує текстові звіти: загальний баланс, кількість транзакцій за місяць, 10 найбільших витрат,
найбільша/найменша витрата за період, а також діаграми витрат за категоріями та місяцями.

## Технології

- Java 21, Maven
- [Lombok](https://projectlombok.org/) (`@Getter`, `@Setter`, `@AllArgsConstructor`, `@EqualsAndHashCode`) у класі `Transaction`
- JUnit 5 для модульних тестів

## Структура проєкту

```
src/main/java/dut/pd3/practics/practic_2/FinanceAnalyzer/
├── Transaction.java                 // модель транзакції (Lombok)
├── TransactionCSVReader.java        // абстрактний клас: читання CSV (джерело ≠ розбір)
├── TransactionAnalyzer.java         // абстрактний клас: усі розрахунки
├── TransactionReportGenerator.java  // абстрактний клас: усі текстові звіти
└── Main.java                        // лише ініціалізація та запуск
src/main/resources/sample-transactions.csv   // зразок даних (запасний варіант без інтернету)
src/test/java/.../FinanceAnalyzer/           // JUnit-тести
```

`TransactionCSVReader`, `TransactionAnalyzer` і `TransactionReportGenerator` — **абстрактні класи зі
статичними методами**, щоб уникнути створення зайвих екземплярів об'єктів (п. 4 завдання).

## Виконані завдання

| Завдання | Реалізація |
|---|---|
| 1. Прочитати файл і вивести зміст | `TransactionCSVReader.readTransactions`, вивід у `Main` |
| 1.2* Універсальне рішення | Джерело (`openSource`: URL / файл / ресурс) відокремлене від розбору (`parseTransactions(Reader)`) — можна підключити будь-яке нове джерело, не чіпаючи логіку обробки |
| 2. Загальний баланс | `TransactionAnalyzer.calculateTotalBalance` |
| 2.2 Тест балансу | `TransactionAnalyzerTest.testCalculateTotalBalance` |
| 3. Транзакції за місяць (`MM-yyyy`) | `TransactionAnalyzer.countTransactionsByMonth` |
| 3.2 Тест місяця | `TransactionAnalyzerTest.testCountTransactionsByMonth` |
| 4. Клас для виведення | `TransactionReportGenerator`, `Main` лише викликає його |
| 5. 10 найбільших витрат | `TransactionAnalyzer.findTopExpenses` (Java Streams) + `printTopExpensesReport` |
| Самостійна: тест читання CSV | `TransactionCSVReaderTest` |
| Самостійна: тест 10 найбільших витрат | `TransactionAnalyzerTest.testFindTopExpenses*` |
| Самостійна: найбільша/найменша витрата за період | `findLargestExpense` / `findSmallestExpense` (+ `printExpenseExtremesReport`) |
| Самостійна: звіт зі `*` по категоріях і місяцях | `sumExpensesByCategory`, `sumExpensesByMonth`, `printCategoryChart`, `printMonthChart` (1 `*` = 1000 грн) |

## Запуск

```bash
mvn test                  # модульні тести
mvn compile exec:java     # запуск програми (джерело за замовчуванням — URL із завдання)
```

Параметри запуску (необов'язкові):

```bash
mvn compile exec:java -Dexec.args="шлях/або/URL/до/файлу.csv --all"
```

- перший аргумент — власне джерело даних (URL або файл);
- `--all` — вивести всі транзакції, а не перші 5.

Якщо URL недоступний (немає інтернету), програма повідомить про це і використає вбудований
зразок `sample-transactions.csv`.

### IntelliJ IDEA

1. `File → Open` → папка проєкту (підтягнеться `pom.xml`).
2. `Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing`.
3. Запустити `Main`, а тести — через зелену стрілку біля класів `*Test`.

## Формат CSV

```
Дата,Сума,Категорія
05-12-2023,-450,Сільпо
10-12-2023,8000,Зарплата
```

Дата — `dd-MM-yyyy`, від'ємна сума — витрата, додатна — дохід. Заголовок, порожні рядки, BOM та
лапки навколо полів підтримуються; некоректні рядки пропускаються з попередженням у `System.err`.
