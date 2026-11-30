package library.service;

import library.exception.BookNotFoundException;
import library.exception.DuplicateBookException;
import library.exception.ValidationException;
import library.model.Book;
import library.model.BookStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all books and enforces the rules of the library.
 *
 * <p>Books are stored in a {@link LinkedHashMap} keyed by book ID. A map
 * makes the duplicate-ID check and every lookup O(1), and it keeps the books
 * in the order they were added. The user interface never touches the map
 * directly; it only calls the methods of this class.</p>
 *
 * @author Amaan, Naseem, Waseem
 */
public class LibraryService {

    private final Map<String, Book> books = new LinkedHashMap<>();

    /**
     * Creates an empty library with no books.
     */
    public LibraryService() {
        // The books map is created in its field declaration.
    }

    /**
     * Adds a new book after validating the input.
     *
     * <p>Leading and trailing spaces are removed from every field. The new
     * book starts as {@code AVAILABLE}.</p>
     *
     * @param id     the unique book ID
     * @param title  the book title
     * @param author the author's name
     * @return the book that was added
     * @throws ValidationException    if the ID, title or author is empty, or the author
     *                                 name contains anything other than letters
     * @throws DuplicateBookException if a book with this ID already exists, or another
     *                                 book has the same title and author
     */
    public Book addBook(String id, String title, String author)
            throws ValidationException, DuplicateBookException {
        String cleanId = requireText(id, ValidationException.FIELD_ID);
        String cleanTitle = requireText(title, ValidationException.FIELD_TITLE);
        String cleanAuthor = requireAuthor(author);

        if (books.containsKey(cleanId)) {
            throw new DuplicateBookException(cleanId);
        }
        checkTitleAndAuthorNotUsed(cleanTitle, cleanAuthor, null);

        Book book = new Book(cleanId, cleanTitle, cleanAuthor);
        books.put(cleanId, book);
        return book;
    }

    /**
     * Returns every book in the order it was added.
     *
     * <p>The returned list is a copy, so changing it does not change the
     * library.</p>
     *
     * @return a new list of all books; empty if the library has no books
     */
    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    /**
     * Searches the books by text and, optionally, by status.
     *
     * <p>A book matches the text if its ID, title or author contains the
     * search text, ignoring upper and lower case. An empty search text matches
     * every book. If {@code statusFilter} is not {@code null}, only books with
     * that status are returned.</p>
     *
     * @param query        the text to look for; {@code null} or empty matches all
     * @param statusFilter the status to keep, or {@code null} for any status
     * @return a new list of the matching books, in the order they were added
     */
    public List<Book> searchBooks(String query, BookStatus statusFilter) {
        String needle = query == null ? "" : query.trim().toLowerCase();
        List<Book> matches = new ArrayList<>();

        for (Book book : books.values()) {
            boolean statusMatches = statusFilter == null || book.getStatus() == statusFilter;
            boolean textMatches = needle.isEmpty()
                    || book.getId().toLowerCase().contains(needle)
                    || book.getTitle().toLowerCase().contains(needle)
                    || book.getAuthor().toLowerCase().contains(needle);

            if (statusMatches && textMatches) {
                matches.add(book);
            }
        }
        return matches;
    }

    /**
     * Counts the books that have a given status.
     *
     * @param status the status to count
     * @return how many books currently have this status
     */
    public int countByStatus(BookStatus status) {
        int count = 0;
        for (Book book : books.values()) {
            if (book.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    /**
     * Adds books that were read from a saved file.
     *
     * <p>Books whose ID is already in the library are skipped, so loading can
     * never create a duplicate ID.</p>
     *
     * @param loaded the books to add
     */
    public void loadBooks(List<Book> loaded) {
        for (Book book : loaded) {
            books.putIfAbsent(book.getId(), book);
        }
    }

    /**
     * Returns the number of books in the library.
     *
     * @return the book count
     */
    public int getBookCount() {
        return books.size();
    }

    /**
     * Finds a book by its ID.
     *
     * @param id the book ID to look for
     * @return the matching book
     * @throws ValidationException   if the ID is empty
     * @throws BookNotFoundException if no book has this ID
     */
    public Book findBook(String id) throws ValidationException, BookNotFoundException {
        String cleanId = requireText(id, ValidationException.FIELD_ID);
        Book book = books.get(cleanId);
        if (book == null) {
            throw new BookNotFoundException(cleanId);
        }
        return book;
    }

    /**
     * Changes the title and author of an existing book.
     *
     * <p>All input is validated before anything is changed, so a failed
     * update never leaves a book half-modified. The ID and the status are not
     * changed by this method.</p>
     *
     * @param id        the ID of the book to update
     * @param newTitle  the new title
     * @param newAuthor the new author
     * @return the updated book
     * @throws ValidationException   if the ID, title or author is empty, or the author
     *                               name contains anything other than letters
     * @throws BookNotFoundException if no book has this ID
     * @throws DuplicateBookException if another book already has this title and author
     */
    public Book updateBook(String id, String newTitle, String newAuthor)
            throws ValidationException, BookNotFoundException, DuplicateBookException {
        String cleanTitle = requireText(newTitle, ValidationException.FIELD_TITLE);
        String cleanAuthor = requireAuthor(newAuthor);
        Book book = findBook(id);
        checkTitleAndAuthorNotUsed(cleanTitle, cleanAuthor, book.getId());

        book.setTitle(cleanTitle);
        book.setAuthor(cleanAuthor);
        return book;
    }

    /**
     * Removes a book from the library.
     *
     * @param id the ID of the book to delete
     * @return the book that was removed
     * @throws ValidationException   if the ID is empty
     * @throws BookNotFoundException if no book has this ID
     */
    public Book deleteBook(String id) throws ValidationException, BookNotFoundException {
        Book book = findBook(id);
        books.remove(book.getId());
        return book;
    }

    /**
     * Sets the status of an existing book to Available, Issued or Reserved.
     *
     * @param id     the ID of the book
     * @param status the new status
     * @return the updated book
     * @throws ValidationException   if the ID is empty or the status is null
     * @throws BookNotFoundException if no book has this ID
     */
    public Book setStatus(String id, BookStatus status)
            throws ValidationException, BookNotFoundException {
        if (status == null) {
            throw new ValidationException("Please choose a status.", ValidationException.FIELD_STATUS);
        }
        Book book = findBook(id);
        book.setStatus(status);
        return book;
    }

    /**
     * Checks that a text field is not empty and returns it without
     * surrounding spaces.
     *
     * @param value     the text to check
     * @param fieldName the field name used in the error message
     * @return the trimmed text
     * @throws ValidationException if the text is null, empty or only spaces
     */
    private String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.", fieldName);
        }
        return value.trim();
    }

    /**
     * Checks an author name. It must not be empty and must be a real name:
     * it starts with a letter and contains only letters, spaces, dots,
     * commas, hyphens and apostrophes (for example "J. K. Rowling" or
     * "O'Brien"). A value such as "123" is rejected.
     *
     * @param value the author text to check
     * @return the trimmed author name
     * @throws ValidationException if the author is empty or not a valid name
     */
    private String requireAuthor(String value) throws ValidationException {
        String author = requireText(value, ValidationException.FIELD_AUTHOR);
        if (!author.matches("\\p{L}[\\p{L} .,'\\-]*")) {
            throw new ValidationException(
                    "Author must be a name with letters only (no numbers or symbols).",
                    ValidationException.FIELD_AUTHOR);
        }
        return author;
    }

    /**
     * Makes sure no other book has the same title and author. The check ignores
     * upper and lower case, so "Clean Code" and "clean code" are the same.
     *
     * @param title     the (trimmed) title to check
     * @param author    the (trimmed) author to check
     * @param ownIdOrNull the ID of the book being updated, so it is not compared
     *                  with itself; {@code null} when adding a new book
     * @throws DuplicateBookException if another book has this title and author
     */
    private void checkTitleAndAuthorNotUsed(String title, String author, String ownIdOrNull)
            throws DuplicateBookException {
        for (Book other : books.values()) {
            boolean isItself = other.getId().equals(ownIdOrNull);
            if (!isItself
                    && other.getTitle().equalsIgnoreCase(title)
                    && other.getAuthor().equalsIgnoreCase(author)) {
                throw new DuplicateBookException(other.getTitle(), other.getAuthor(), other.getId());
            }
        }
    }
}