package library.exception;

/**
 * Thrown when a book is added or updated in a way that would create a
 * duplicate: either the ID is already in use, or another book already has the
 * same title and author.
 *
 * @author Naseem, Waseem, Amaan
 */
public class DuplicateBookException extends LibraryException {

    private static final long serialVersionUID = 1L;

    private final boolean sameTitleAndAuthor;

    /**
     * Creates a duplicate-ID error.
     *
     * @param id the ID that is already in use
     */
    public DuplicateBookException(String id) {
        super("A book with ID '" + id + "' already exists.");
        this.sameTitleAndAuthor = false;
    }

    /**
     * Creates a duplicate title-and-author error.
     *
     * @param title      the title that is already in the library
     * @param author     the author of that book
     * @param existingId the ID of the book that already has this title and author
     */
    public DuplicateBookException(String title, String author, String existingId) {
        super("\"" + title + "\" by " + author + " is already in the library (ID '"
                + existingId + "').");
        this.sameTitleAndAuthor = true;
    }

    /**
     * Tells whether this error is about the title and author (true) or the ID (false).
     *
     * @return true if another book has the same title and author
     */
    public boolean isSameTitleAndAuthor() {
        return sameTitleAndAuthor;
    }
}