package model;

/**
 * Abstract base for library domain entities.
 * Demonstrates inheritance and shared identity behaviour.
 */
public abstract class LibraryEntity {

    /**
     * Returns the unique identifier of this entity.
     */
    public abstract String getId();

    /**
     * Returns a human-readable label for display in the UI.
     */
    public abstract String getDisplayName();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LibraryEntity other = (LibraryEntity) obj;
        String id = getId();
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        String id = getId();
        return id == null ? 0 : id.hashCode();
    }
}
