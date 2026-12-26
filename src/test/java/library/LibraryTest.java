package library;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class LibraryTest {
    @TempDir Path dir;
    Library library;

    @BeforeEach
    void setUp() throws IOException {
        library = new Library();
        library.load(csv("B1,Clean Code,Robert Martin,false\nB2,Refactoring,Martin Fowler,true\n"));
    }

    private Path csv(String content) throws IOException {
        return Files.writeString(Files.createTempFile(dir, "books", ".csv"), content);
    }

    @Test void borrowsAvailableBook() { assertTrue(library.borrow("B1").borrowed()); }

    @Test void rejectsBorrowingBorrowedBook() {
        assertThrows(IllegalStateException.class, () -> library.borrow("B2"));
    }

    @Test void rejectsBorrowingMissingBook() {
        assertThrows(NoSuchElementException.class, () -> library.borrow("B9"));
    }

    @Test void rejectsInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> library.borrow(null));
        assertThrows(IllegalArgumentException.class, () -> library.borrow("  "));
    }

    @Test void returnsBorrowedBook() { assertFalse(library.giveBack("B2").borrowed()); }

    @Test void rejectsReturningAvailableBook() {
        assertThrows(IllegalStateException.class, () -> library.giveBack("B1"));
    }

    @Test void rejectsReturningMissingBook() {
        assertThrows(NoSuchElementException.class, () -> library.giveBack("B9"));
    }

    @Test void findsExistingBookIgnoringCase() {
        var found = library.search("clean");
        assertEquals(1, found.size());
        assertNotNull(found.get(0));
        assertEquals("B1", found.get(0).id());
    }

    @Test void findsNothingForUnknownTitle() { assertTrue(library.search("Dune").isEmpty()); }

    @Test void findsNothingForEmptyText() { assertTrue(library.search("   ").isEmpty()); }

    @Test void rejectsNullSearch() {
        assertThrows(IllegalArgumentException.class, () -> library.search(null));
    }

    @Test void loadsValidFile() { assertEquals(2, library.all().size()); }

    @Test void loadsEmptyFile() throws IOException {
        library.load(csv(""));
        assertTrue(library.all().isEmpty());
    }

    @Test void rejectsMissingFile() {
        assertThrows(NoSuchFileException.class, () -> library.load(dir.resolve("none.csv")));
    }

    @Test void rejectsMalformedRecordAndKeepsOldData() throws IOException {
        Path bad = csv("B3,Only two\n");
        assertThrows(IllegalArgumentException.class, () -> library.load(bad));
        assertEquals(2, library.all().size());
    }

    @Test void rejectsDuplicateIds() throws IOException {
        Path duplicate = csv("B3,A,X,false\nB3,B,Y,false\n");
        assertThrows(IllegalArgumentException.class, () -> library.load(duplicate));
    }
}
