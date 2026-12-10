package tv.home.library;

import java.util.ArrayList;
import java.util.List;

/**
 * Featured is movies+shows from paginated library fetches, not Resume.
 * See Decisions.java for the rest of the locked behaviour.
 */
final class Catalog {
    final String userId;
    final List<LibraryItem> featured = new ArrayList<>();

    Catalog(String userId, List<LibraryItem> featured) {
        this.userId = userId;
        this.featured.addAll(featured);
    }
}
