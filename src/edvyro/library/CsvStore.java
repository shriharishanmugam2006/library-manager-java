package edvyro.library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reads and writes library-records CSV files. Titles in these files contain no commas. */
public final class CsvStore {
    public static final String HEADER = "book_id,title,author,category,year,status,borrower_id,due_date";

    private CsvStore() {
    }

    /**
     * Load books. Never throws for bad data: a missing file or bad row gives a warning.
     * Blank lines are skipped, and for a duplicate ID the first one is kept.
     */
    public static LoadResult load(Path file) {
        List<Book> books = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        if (!Files.exists(file)) {
            warnings.add("File not found: " + file);
            return new LoadResult(books, warnings);
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            Set<String> ids = new HashSet<>();
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) {
                    continue;
                }
                try {
                    Book b = parseRow(lines.get(i).split(",", -1));
                    if (ids.add(b.getId())) {
                        books.add(b);
                    } else {
                        warnings.add("Line " + (i + 1) + ": duplicate book ID " + b.getId());
                    }
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    warnings.add("Line " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            warnings.add("Could not read " + file + ": " + e.getMessage());
        }
        return new LoadResult(books, warnings);
    }

    /** Turn 8 columns into a Book or throw an exception with a short reason. */
    static Book parseRow(String[] c) {
        if (c.length != 8) {
            throw new IllegalArgumentException("expected 8 columns, found " + c.length);
        }
        int year = Integer.parseInt(c[4].trim());
        Status status = Status.fromFile(c[5]);
        String borrower = c[6].trim();
        String due = c[7].trim();
        if (status == Status.BORROWED && (borrower.isEmpty() || due.isEmpty())) {
            throw new IllegalArgumentException("borrowed book needs a borrower and due date");
        }
        if (status == Status.AVAILABLE && (!borrower.isEmpty() || !due.isEmpty())) {
            throw new IllegalArgumentException("available book cannot have a borrower or due date");
        }
        return new Book(c[0].trim(), c[1].trim(), c[2].trim(), c[3].trim(), year, status,
                borrower.isEmpty() ? null : borrower, due.isEmpty() ? null : LocalDate.parse(due));
    }

    /** Write to a temporary file first, then move it into place, so a crash never leaves a half-written file. */
    public static void save(Path file, Collection<Book> books) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Book b : books) {
            lines.add(String.join(",", b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    String.valueOf(b.getYear()), b.getStatus().toFile(),
                    b.getBorrowerId() == null ? "" : b.getBorrowerId(),
                    b.getDueDate() == null ? "" : b.getDueDate().toString()));
        }
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
