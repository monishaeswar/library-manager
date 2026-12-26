package library;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Library {
    private final Map<String, Book> books = new LinkedHashMap<>();

    /** CSV columns: id,title,author,borrowed (no commas inside values). All or nothing. */
    public synchronized void load(Path file) throws IOException {
        Map<String, Book> loaded = new LinkedHashMap<>();
        int line = 0;
        for (String row : Files.readAllLines(file)) {
            line++;
            if (row.isBlank()) continue;
            String[] p = row.split(",", -1);
            if (p.length != 4 || p[0].isBlank() || p[1].isBlank() || p[2].isBlank()
                    || !(p[3].strip().equals("true") || p[3].strip().equals("false")))
                throw new IllegalArgumentException("Malformed record on line " + line);
            Book book = new Book(p[0].strip(), p[1].strip(), p[2].strip(), Boolean.parseBoolean(p[3].strip()));
            if (loaded.put(book.id(), book) != null)
                throw new IllegalArgumentException("Duplicate book ID: " + book.id());
        }
        books.clear();
        books.putAll(loaded);
    }

    public synchronized Book borrow(String id) { return setBorrowed(id, true); }

    public synchronized Book giveBack(String id) { return setBorrowed(id, false); }

    private Book setBorrowed(String id, boolean value) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Book ID is required");
        Book book = books.get(id.strip());
        if (book == null) throw new NoSuchElementException("Book not found: " + id);
        if (book.borrowed() == value)
            throw new IllegalStateException(value ? "Book is already borrowed" : "Book is not borrowed");
        Book updated = book.withBorrowed(value);
        books.put(updated.id(), updated);
        return updated;
    }

    /** A blank query returns no results; null is rejected. */
    public synchronized List<Book> search(String query) {
        if (query == null) throw new IllegalArgumentException("Search text is required");
        String q = query.strip().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return List.of();
        return books.values().stream()
                .filter(b -> (b.title() + "\n" + b.author()).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public synchronized List<Book> all() { return List.copyOf(books.values()); }
}
