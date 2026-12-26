# Library Manager

A small library app to search, borrow and return books.

**Technologies:** Java 21, Maven, JUnit 5, Maven Surefire, JaCoCo, HTML/CSS/JavaScript, GitHub Actions.

## Run (Windows, VS Code terminal)

    mvn clean test
    mvn compile
    java -cp target/classes library.App

Then open http://localhost:8080 (Ctrl+C stops the app). Borrow and return changes are kept in memory only.

## Testing

JUnit 5 comes from the `junit-jupiter` dependency and Surefire runs it. The 16 tests in `LibraryTest` use `@BeforeEach` and `@TempDir`.

| Area | What is tested |
|---|---|
| Borrowing (4) | success, already borrowed, missing book, invalid ID |
| Returning (3) | success, not borrowed, missing book |
| Searching (4) | match, no match, empty text, null |
| File loading (5) | valid, empty, missing, malformed, duplicate ID |

Reports: `target/surefire-reports/`. Coverage: `target/site/jacoco/index.html`.

## Results

16 run, 16 passed, 0 failed, 0 skipped, using the JUnit 1.9.1 console launcher on Java 21.
The Maven build has not yet been run. After running `mvn clean test`, add its output and a screenshot here.
