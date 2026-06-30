package ui;

import model.Book;

import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Custom table model for displaying books in the JTable.
 * Extends DefaultTableModel and disables in-table editing (inheritance + polymorphism).
 */
public class BookTableModel extends DefaultTableModel {

    private static final String[] COLUMN_NAMES = {
            "Book ID", "Title", "Author", "Category", "Publisher", "Price", "Status"
    };

    public BookTableModel() {
        super(COLUMN_NAMES, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 5) {
            return java.math.BigDecimal.class;
        }
        return String.class;
    }

    /**
     * Replaces all rows with the supplied book list.
     */
    public void setBooks(List<Book> books) {
        setRowCount(0);
        for (Book book : books) {
            addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getPublisher(),
                    book.getPrice(),
                    book.getAvailabilityStatus()
            });
        }
    }

    /**
     * Returns the Book ID at the given row, or null if the row is invalid.
     */
    public String getBookIdAt(int row) {
        if (row < 0 || row >= getRowCount()) {
            return null;
        }
        Object value = getValueAt(row, 0);
        return value == null ? null : value.toString();
    }
}
