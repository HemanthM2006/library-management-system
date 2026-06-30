package model;

import java.math.BigDecimal;

/**
 * Domain entity representing a book in the library catalog.
 * Extends {@link LibraryEntity} for shared identity behaviour (inheritance).
 */
public class Book extends LibraryEntity {

    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_ISSUED = "ISSUED";

    private String bookId;
    private String title;
    private String author;
    private String category;
    private String publisher;
    private BigDecimal price;
    private String availabilityStatus;

    /** Default constructor for JDBC row mapping. */
    public Book() {
        this.availabilityStatus = STATUS_AVAILABLE;
    }

    /** Constructor with essential fields; defaults availability to AVAILABLE. */
    public Book(String bookId, String title, String author, String category,
                String publisher, BigDecimal price) {
        this(bookId, title, author, category, publisher, price, STATUS_AVAILABLE);
    }

    /** Full constructor with explicit availability status. */
    public Book(String bookId, String title, String author, String category,
                String publisher, BigDecimal price, String availabilityStatus) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publisher = publisher;
        this.price = price;
        this.availabilityStatus = availabilityStatus;
    }

    @Override
    public String getId() {
        return bookId;
    }

    @Override
    public String getDisplayName() {
        return title;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public boolean isAvailable() {
        return STATUS_AVAILABLE.equalsIgnoreCase(availabilityStatus);
    }

    @Override
    public String toString() {
        return String.format("Book{id='%s', title='%s', author='%s', status='%s'}",
                bookId, title, author, availabilityStatus);
    }
}
