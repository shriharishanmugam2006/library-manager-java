package edvyro.library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The library rules. LinkedHashMap gives fast lookup by book ID and keeps the file order. */
public class Library {
    public static final int LOAN_DAYS = 14;

    private final Map<String, Book> books = new LinkedHashMap<>();

    public Library(Collection<Book> initial) {
        for (Book b : initial) {
            books.put(b.getId(), b);
        }
    }

    public List<Book> all() {
        return new ArrayList<>(books.values());
    }

    public Optional<Book> find(String id) {
        return Optional.ofNullable(books.get(id));
    }

    /** The book must exist and be available, and the member ID must look like M014. */
    public Book borrow(String bookId, String memberId, LocalDate today) {
        Book book = require(bookId);
        if (!book.isAvailable()) {
            throw new LibraryException(bookId + " is already borrowed.");
        }
        if (memberId == null || !memberId.matches("M\\d{3}")) {
            throw new LibraryException("Member ID must look like M014.");
        }
        book.markBorrowed(memberId, today.plusDays(LOAN_DAYS));
        return book;
    }

    /** The book must exist and be borrowed. */
    public Book giveBack(String bookId) {
        Book book = require(bookId);
        if (book.isAvailable()) {
            throw new LibraryException(bookId + " is not borrowed.");
        }
        book.markReturned();
        return book;
    }

    /** Books whose title or author contains the text, ignoring upper and lower case. */
    public List<Book> search(String text) {
        String wanted = text.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(wanted)
                        || b.getAuthor().toLowerCase().contains(wanted))
                .toList();
    }

    /** Borrowed books with a due date before today, earliest first. */
    public List<Book> overdue(LocalDate today) {
        return books.values().stream()
                .filter(b -> !b.isAvailable() && b.getDueDate().isBefore(today))
                .sorted(Comparator.comparing(Book::getDueDate))
                .toList();
    }

    private Book require(String id) {
        return find(id).orElseThrow(() -> new LibraryException("No book with ID " + id));
    }
}
