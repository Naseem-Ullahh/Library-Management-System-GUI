# Library Book Management System

A JavaFX desktop application for managing library books.
Software Construction (BESE-30) - Open Ended Lab, Military College of Signals, NUST.

## Features

- **Add, update and delete books** (ID, title, author), with a confirmation before deleting
- **Status tracking:** Available / Issued / Reserved, shown as coloured badges
- **Summary cards:** live counts of total, available, issued and reserved books
- **Search and filter:** search by ID, title or author, and filter by status
- **View all** with a clear message when the library is empty
- **Input validation:** no empty ID, title or author; the author must be a name
  (letters only, no numbers); no duplicate ID; and no second book with the same
  title and author. The field that caused the problem turns red and the message
  appears under the form
- **Automatic saving:** every change is saved to `library-data.csv` and loaded again
  the next time the program starts
- Resizable window with a sortable table (click a column heading)

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- Git

In Visual Studio Code, install the **Extension Pack for Java** (it includes
*Maven for Java*). The first build needs an internet connection so Maven can
download JavaFX and JUnit.

## How to run

```bash
mvn javafx:run
```

Or open the project folder in VS Code, open `src/main/java/library/Launcher.java`
and press **Run**. (`Launcher` is used instead of `Main` because JavaFX
applications started directly from some IDEs fail with "JavaFX runtime
components are missing".)

## How to use the application

1. **Add** - type an ID, title and author, then click *Add book* (or press Enter in the Author box).
2. **Update** - click a row (or type an ID), edit the title, author and/or status, click *Update*.
3. **Set status** - click a row (or type an ID), pick a status, click *Set status*.
4. **Delete** - click a row (or type an ID), click *Delete* and confirm.
5. **Search / filter** - type in the search box or pick a status above the table.
6. **View all** - clears the search and the filter. An empty library shows a message.
7. **Clear** - empties the form.

Update, Delete and Set status always work on the ID in the *Book ID* box.
Clicking a table row simply copies that book into the form.

## How to run the tests

```bash
mvn test
```

All 41 tests should pass (see the full list under *Test cases* below).

## How to generate the Javadoc

```bash
mvn javadoc:javadoc
```

The HTML is written to `docs/javadoc/`. Open `docs/javadoc/index.html` in a browser.

## Project structure

```
library-management-system/
├── pom.xml                          build file: dependencies and plugins
├── README.md
├── library-data.csv                 created by the app when you add books (not in Git)
├── src/
│   ├── main/
│   │   ├── java/library/
│   │   │   ├── Launcher.java        starts the app from an IDE
│   │   │   ├── Main.java            JavaFX entry point
│   │   │   ├── model/               BACKEND - plain data
│   │   │   │   ├── Book.java
│   │   │   │   └── BookStatus.java
│   │   │   ├── service/             BACKEND - all rules and the in-memory books
│   │   │   │   └── LibraryService.java
│   │   │   ├── exception/           BACKEND - error types
│   │   │   │   └── LibraryException.java and its three subclasses
│   │   │   ├── storage/             BACKEND - saving and loading the CSV file
│   │   │   │   └── BookFileStore.java
│   │   │   └── ui/                  FRONTEND - what the user sees and clicks
│   │   │       └── MainView.java
│   │   └── resources/
│   │       └── styles.css           FRONTEND - colours, fonts, badges
│   └── test/java/library/           JUnit tests
│       ├── service/LibraryServiceTest.java
│       └── storage/BookFileStoreTest.java
└── docs/
    ├── javadoc/                     generated documentation
    ├── report/                      the lab report
    └── screenshots/                 screenshots used in the report
```

## Design

- **Layers:** `ui` shows the screen and calls `service`; `service` holds the
  books and enforces the rules; `storage` reads and writes the file; `model`
  holds plain data. The UI never changes data directly.
- **Data structure:** `LinkedHashMap<String, Book>` keyed by book ID. Duplicate
  checks and lookups take O(1) time and books stay in the order they were added.
  Search walks through the books once, which is O(n).
- **Errors:** the service throws `ValidationException`, `DuplicateBookException`
  or `BookNotFoundException` (all extend `LibraryException`). A
  `ValidationException` also names the field at fault, so the UI can mark it red.
  Bad input never crashes the program.
- **Storage:** books are saved as CSV (`id,title,author,status`). Commas and quotes
  in titles are escaped, damaged lines are skipped when loading, and the file is
  written to a temporary file first so a crash cannot corrupt it.

## Test cases

There are **41 automated JUnit tests**: 32 in `LibraryServiceTest` (the rules) and
9 in `BookFileStoreTest` (saving and loading). Every test is listed below. The
first eight are the test cases from the OEL brief (`tc1` to `tc8`), and they can
also be tried by hand in the window.

### Required test cases (OEL brief)

| # | Test case | Expected result |
|---|-----------|-----------------|
| 1 | Add a valid book | Book is added |
| 2 | Add a book with an empty title | Validation message shown, Title field turns red |
| 3 | Add a book with a duplicate ID | Error message shown, Book ID field turns red |
| 4 | View all books | All books displayed |
| 5 | View an empty library | "No books yet" message shown |
| 6 | Update an existing book | Details updated |
| 7 | Update a non-existing book | Error message shown, program keeps running |
| 8 | Delete an existing book | Book removed after confirmation |

### Extra tests: input validation (`LibraryServiceTest`)

| Test | What it checks |
|------|----------------|
| `addBookWithEmptyAuthor` | An empty author is rejected |
| `addBookWithEmptyId` | An empty ID is rejected |
| `whitespaceOnlyAndNullAreRejected` | Blank or null input is rejected |
| `validationErrorNamesTheField` | The error says which field is wrong (ID, title or author) |
| `inputIsTrimmedAndTrimmedIdsCollide` | Extra spaces are removed, so " B001 " and "B001" are the same ID |
| `addBookWithNumericAuthorIsRejected` | An author such as "123" is rejected and nothing is stored |
| `addBookAcceptsRealisticAuthorNames` | Names like "J. K. Rowling", "Jean-Paul Sartre" and "Flann O'Brien" are accepted |
| `updateBookWithNumericAuthorKeepsOldAuthor` | Updating with a numeric author is rejected and the old author stays |
| `failedUpdateDoesNotChangeBook` | A rejected update leaves the book unchanged |

### Extra tests: duplicates (`LibraryServiceTest`)

| Test | What it checks |
|------|----------------|
| `sameTitleAndAuthorWithNewIdIsRejected` | The same title and author under a new ID is rejected (ignoring case and spaces) |
| `sameTitleWithDifferentAuthorIsAllowed` | The same title with a different author is a different book |
| `updateIntoExistingTitleAndAuthorIsRejected` | Updating a book into another book's title and author is rejected |
| `updateKeepingOwnTitleAndAuthorIsAllowed` | Saving a book with its own unchanged title and author is fine |
| `loadBooksSkipsDuplicateIds` | Loading books from the file skips repeated IDs |

### Extra tests: other operations (`LibraryServiceTest`)

| Test | What it checks |
|------|----------------|
| `deleteNonExistingBook` | Deleting an unknown ID gives an error |
| `setStatusChangesStatus` | Set status changes Available / Issued / Reserved |
| `setStatusErrors` | Set status on a missing book or with no status gives an error |
| `findBookReturnsStoredBook` | Finding by ID returns the stored book |
| `getAllBooksReturnsACopy` | Changing the returned list does not change the stored books |

### Extra tests: search and counts (`LibraryServiceTest`)

| Test | What it checks |
|------|----------------|
| `searchMatchesTitleAuthorAndIdIgnoringCase` | Search matches title, author or ID, ignoring upper/lower case |
| `emptySearchReturnsAllBooks` | An empty search shows every book |
| `searchWithNoMatchReturnsEmptyList` | A search with no match returns an empty list |
| `searchCanFilterByStatus` | Search can be combined with a status filter |
| `countByStatusFollowsChanges` | The summary counts change when books are added or their status changes |

### Extra tests: saving and loading (`BookFileStoreTest`)

| Test | What it checks |
|------|----------------|
| `saveThenLoadReturnsTheSameBooks` | Books saved to the file load back unchanged |
| `commasAndQuotesAreEscaped` | Commas and quotes in titles survive saving and loading |
| `missingFileLoadsAsEmptyList` | A missing file gives an empty library, not a crash |
| `emptyLibraryRoundTrip` | An empty library saves and loads correctly |
| `saveReplacesOldContents` | Saving again replaces the old file contents |
| `damagedLinesAreSkipped` | Damaged lines are skipped so the program still starts |
| `fileHasHeaderAndStatusName` | The file has a header line and writes the status name |
| `savedLibraryIsRestoredByNewService` | A new service loads the books saved earlier |
| `noTemporaryFileRemains` | No temporary file is left behind after saving |