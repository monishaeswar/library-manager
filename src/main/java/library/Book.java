package library;

public record Book(String id, String title, String author, boolean borrowed) {
    Book withBorrowed(boolean value) { return new Book(id, title, author, value); }
}
