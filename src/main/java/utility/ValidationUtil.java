package utility;

import interfaces.LibraryException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Centralized input validation for all user-entered and business data.
 * Keeps validation rules in one place to avoid duplication.
 */
public final class ValidationUtil {

    /** Book IDs may contain letters, digits, hyphen, and underscore only. */
    private static final Pattern BOOK_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");

    /** Price must be a valid decimal with up to two fractional digits. */
    private static final Pattern PRICE_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Validates and normalizes a Book ID.
     *
     * @return trimmed Book ID
     */
    public static String validateBookId(String bookId) throws LibraryException {
        if (isBlank(bookId)) {
            throw new LibraryException("Book ID is required.");
        }

        String trimmedId = bookId.trim();

        if (trimmedId.length() > AppConstants.MAX_BOOK_ID_LENGTH) {
            throw new LibraryException(
                    "Book ID must not exceed " + AppConstants.MAX_BOOK_ID_LENGTH + " characters.");
        }

        if (!BOOK_ID_PATTERN.matcher(trimmedId).matches()) {
            throw new LibraryException(
                    "Book ID may only contain letters, numbers, hyphen (-), and underscore (_).");
        }

        return trimmedId;
    }

    /**
     * Validates required text fields such as title, author, category, and publisher.
     */
    public static String validateRequiredText(String value, String fieldName, int maxLength)
            throws LibraryException {
        if (isBlank(value)) {
            throw new LibraryException(fieldName + " is required.");
        }

        String trimmed = value.trim();

        if (trimmed.length() > maxLength) {
            throw new LibraryException(
                    fieldName + " must not exceed " + maxLength + " characters.");
        }

        return trimmed;
    }

    /**
     * Parses and validates a price string from the UI or external input.
     */
    public static BigDecimal parseAndValidatePrice(String priceText) throws LibraryException {
        if (isBlank(priceText)) {
            throw new LibraryException("Price is required.");
        }

        String trimmed = priceText.trim();

        if (!PRICE_PATTERN.matcher(trimmed).matches()) {
            throw new LibraryException(
                    "Price must be a valid number with at most two decimal places (e.g. 29.99).");
        }

        BigDecimal price;
        try {
            price = new BigDecimal(trimmed);
        } catch (NumberFormatException ex) {
            throw new LibraryException("Price must be a valid numeric value.");
        }

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new LibraryException("Price cannot be negative.");
        }

        if (price.compareTo(new BigDecimal("9999999.99")) > 0) {
            throw new LibraryException("Price exceeds the maximum allowed value.");
        }

        return price;
    }
}
