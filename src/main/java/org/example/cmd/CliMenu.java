package org.example.cmd;

import org.example.config.DbConnection;
import org.example.domain.*;
        import org.example.repository.*;
        import org.example.repository.impl.*;
        import org.example.service.*;
        import org.example.service.impl.*;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class CliMenu {

    private final BookService                bookService;
    private final ReaderService              readerService;
    private final LibraryCardService         cardService;
    private final LibraryCardCategoryService categoryService;
    private final LoanService                loanService;
    private final Scanner                    sc = new Scanner(System.in);

    public CliMenu(BookService bookService,
                       ReaderService readerService,
                       LibraryCardService cardService,
                       LibraryCardCategoryService categoryService,
                       LoanService loanService) {
        this.bookService     = bookService;
        this.readerService   = readerService;
        this.cardService     = cardService;
        this.categoryService = categoryService;
        this.loanService     = loanService;
    }

    public static void main(String[] args) {
        try (Connection c = DbConnection.getConnection()) {
            System.out.println("Подключение к БД успешно.");
        } catch (Exception e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            System.err.println("Проверьте src/main/resources/db.properties");
            System.exit(1);
        }

        BookRepository                bookRepo     = new PostgresBookRepository();
        ReaderRepository              readerRepo   = new PostgresReaderRepository();
        LibraryCardRepository         cardRepo     = new PostgresLibraryCardRepository();
        LibraryCardCategoryRepository categoryRepo = new PostgresLibraryCardCategoryRepository();
        LoanRepository                loanRepo     = new PostgresLoanRepository();

        BookService                bookService     = new AppBookService(bookRepo);
        ReaderService              readerService   = new AppReaderService(readerRepo);
        LibraryCardCategoryService categoryService = new AppLibraryCardCategoryService(categoryRepo);
        LibraryCardService         cardService     = new AppLibraryCardService(cardRepo, categoryRepo);
        LoanService                loanService     = new AppLoanService(loanRepo, bookRepo, readerRepo, cardRepo, categoryRepo);

        new CliMenu(bookService, readerService, cardService, categoryService, loanService).run();
    }

    private void run() {
        System.out.println("Библиотечная система");
        System.out.println();

        boolean running = true;
        while (running) {
            System.out.println("--- Главное меню ---");
            System.out.println("1. Книги");
            System.out.println("2. Читатели");
            System.out.println("3. Читательские билеты");
            System.out.println("4. Выдача / Возврат");
            System.out.println("5. Статистика");
            System.out.println("0. Выход");
            int choice = readInt(sc, "> ");
            System.out.println();
            try {
                switch (choice) {
                    case 1  -> menuBooks();
                    case 2  -> menuReaders();
                    case 3  -> menuCards();
                    case 4  -> menuLoans();
                    case 5  -> menuStats();
                    case 0  -> { running = false; System.out.println("До свидания."); }
                    default -> System.out.println("Неизвестный пункт.\n");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage() + "\n");
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage() + "\n");
            }
        }
    }

    // --- Книги ---

    private void menuBooks() {
        System.out.println("--- Книги ---");
        System.out.println("1. Добавить книгу");
        System.out.println("2. Список всех книг");
        System.out.println("3. Найти книгу по названию");
        System.out.println("0. Назад");
        int choice = readInt(sc, "> ");
        System.out.println();
        switch (choice) {
            case 1 -> addBook();
            case 2 -> listBooks();
            case 3 -> findBook();
            case 0 -> {}
            default -> System.out.println("Неизвестный пункт.\n");
        }
    }

    private void addBook() {
        System.out.println("--- Добавить книгу ---");
        String title  = readLine(sc,         "Название: ");
        String author = readLine(sc,         "Автор: ");
        String genre  = readOptionalLine(sc, "Жанр (Enter — пропустить): ", "");
        int    year   = readInt(sc,          "Год издания: ");
        String isbn   = readOptionalLine(sc, "ISBN (Enter — пропустить): ", "");
        Book book = bookService.add(title, author, genre, year, isbn);
        System.out.println("Добавлена: " + book + "\n");
    }

    private void listBooks() {
        System.out.println("--- Список книг ---");
        List<Book> books = bookService.getAll();
        if (books.isEmpty()) {
            System.out.println("Книг нет.\n");
            return;
        }
        books.forEach(b -> System.out.println(b));
        System.out.println("Итого: " + books.size() + "\n");
    }

    private void findBook() {
        System.out.println("--- Поиск по названию ---");
        String query = readLine(sc, "Запрос: ");
        List<Book> found = bookService.getByName(query);
        if (found.isEmpty()) {
            System.out.println("Не найдено.\n");
            return;
        }
        found.forEach(b -> System.out.println(b));
        System.out.println();
    }

    // --- Читатели ---

    private void menuReaders() {
        System.out.println("--- Читатели ---");
        System.out.println("1. Зарегистрировать читателя");
        System.out.println("2. Список всех читателей");
        System.out.println("0. Назад");
        int choice = readInt(sc, "> ");
        System.out.println();
        switch (choice) {
            case 1 -> registerReader();
            case 2 -> listReaders();
            case 0 -> {}
            default -> System.out.println("Неизвестный пункт.\n");
        }
    }

    private void registerReader() {
        System.out.println("--- Регистрация читателя ---");
        listCategories();
        int categoryId   = readInt(sc, "ID категории билета: ");
        LocalDate start  = LocalDate.now();
        LocalDate expire = start.plusYears(1);
        LibraryCard card = cardService.add(start, expire, categoryId);
        System.out.println("Билет #" + card.getId() + " выдан, действует до " + expire + "\n");

        String name  = readLine(sc,         "ФИО: ");
        String email = readOptionalLine(sc, "Email (Enter — пропустить): ", "");
        String phone = readOptionalLine(sc, "Телефон (Enter — пропустить): ", "");
        Reader reader = readerService.add(name, email, phone, card.getId());
        System.out.println("Зарегистрирован: " + reader + "\n");
    }

    private void listReaders() {
        System.out.println("--- Список читателей ---");
        List<Reader> readers = readerService.getAll();
        if (readers.isEmpty()) {
            System.out.println("Читателей нет.\n");
            return;
        }
        readers.forEach(r -> System.out.println(r));
        System.out.println("Итого: " + readers.size() + "\n");
    }

    // --- Читательские билеты ---

    private void menuCards() {
        System.out.println("--- Читательские билеты ---");
        System.out.println("1. Выдать новый билет");
        System.out.println("2. Список категорий");
        System.out.println("3. Добавить категорию");
        System.out.println("0. Назад");
        int choice = readInt(sc, "> ");
        System.out.println();
        switch (choice) {
            case 1 -> issueCard();
            case 2 -> listCategories();
            case 3 -> addCategory();
            case 0 -> {}
            default -> System.out.println("Неизвестный пункт.\n");
        }
    }

    private void issueCard() {
        System.out.println("--- Выдать читательский билет ---");
        listCategories();
        int       catId  = readInt(sc, "ID категории: ");
        LocalDate start  = LocalDate.now();
        LocalDate expire = start.plusYears(1);
        LibraryCard card = cardService.add(start, expire, catId);
        System.out.println("Билет #" + card.getId() + " выдан, действует до " + expire + "\n");
    }

    private void listCategories() {
        System.out.println("--- Категории билетов ---");
        List<LibraryCardCategory> cats = categoryService.getAll();
        if (cats.isEmpty()) {
            System.out.println("Категорий нет.\n");
            return;
        }
        cats.forEach(c -> System.out.println(c));
        System.out.println();
    }

    private void addCategory() {
        System.out.println("--- Добавить категорию ---");
        String name  = readLine(sc, "Название: ");
        int    limit = readInt(sc,  "Лимит книг: ");
        LibraryCardCategory cat = categoryService.add(name, limit);
        System.out.println("Добавлена: " + cat + "\n");
    }

    // --- Выдача / Возврат ---

    private void menuLoans() {
        System.out.println("--- Выдача / Возврат ---");
        System.out.println("1. Выдать книгу читателю");
        System.out.println("2. Принять возврат книги");
        System.out.println("3. Книги на руках у читателя");
        System.out.println("0. Назад");
        int choice = readInt(sc, "> ");
        System.out.println();
        switch (choice) {
            case 1 -> issueBook();
            case 2 -> returnBook();
            case 3 -> booksForReader();
            case 0 -> {}
            default -> System.out.println("Неизвестный пункт.\n");
        }
    }

    private void issueBook() {
        System.out.println("--- Выдать книгу ---");
        listBooks();
        int bookId = readInt(sc, "ID книги: ");
        listReaders();
        int readerId = readInt(sc, "ID читателя: ");
        Loan loan = loanService.issue(bookId, readerId);
        System.out.println("Выдана, запись #" + loan.getId() + ", дата: " + loan.getIssuedAt() + "\n");
    }

    private void returnBook() {
        System.out.println("--- Вернуть книгу ---");
        listBooks();
        int bookId = readInt(sc, "ID книги: ");
        loanService.returnBook(bookId);
        System.out.println("Книга возвращена.\n");
    }

    private void booksForReader() {
        System.out.println("--- Книги на руках у читателя ---");
        listReaders();
        int readerId = readInt(sc, "ID читателя: ");
        List<Loan> loans = loanService.getActiveByReader(readerId);
        if (loans.isEmpty()) {
            System.out.println("Книг на руках нет.\n");
            return;
        }
        loans.forEach(l -> System.out.println(l));
        System.out.println();
    }

    // --- Статистика ---

    private void menuStats() {
        System.out.println("--- Статистика ---");
        System.out.println("1. Популярные книги (топ-10)");
        System.out.println("2. Вся история выдач");
        System.out.println("0. Назад");
        int choice = readInt(sc, "> ");
        System.out.println();
        switch (choice) {
            case 1 -> showPopularBooks();
            case 2 -> showAllLoans();
            case 0 -> {}
            default -> System.out.println("Неизвестный пункт.\n");
        }
    }

    private void showPopularBooks() {
        System.out.println("--- Топ-10 популярных книг ---");
        List<Object[]> popular = loanService.getPopularBooks(10);
        if (popular.isEmpty()) {
            System.out.println("Данных о выдачах нет.\n");
            return;
        }
        int rank = 1;
        for (Object[] row : popular) {
            Book book  = (Book) row[0];
            long count = (Long)  row[1];
            System.out.println(rank++ + ". [" + count + " раз] " + book);
        }
        System.out.println();
    }

    private void showAllLoans() {
        System.out.println("--- История выдач ---");
        List<Loan> loans = loanService.getAll();
        if (loans.isEmpty()) {
            System.out.println("История пуста.\n");
            return;
        }
        loans.forEach(l -> System.out.println(l));
        System.out.println("Итого: " + loans.size() + "\n");
    }

    public static String readLine(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isBlank()) return line;
            System.out.println("Значение не может быть пустым.");
        }
    }

    public static String readOptionalLine(Scanner sc, String prompt, String defaultValue) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        return line.isBlank() ? defaultValue : line;
    }

    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }
}
