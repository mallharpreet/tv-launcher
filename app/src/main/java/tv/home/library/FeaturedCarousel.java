package tv.home.library;

import java.util.ArrayList;
import java.util.List;

final class FeaturedCarousel {
    private final List<LibraryItem> items = new ArrayList<>();
    private int index;

    void replace(List<LibraryItem> next) {
        items.clear();
        items.addAll(next);
        index = 0;
    }

    boolean isEmpty() {
        return items.isEmpty();
    }

    int size() {
        return items.size();
    }

    int index() {
        return index;
    }

    LibraryItem current() {
        if (items.isEmpty()) {
            return null;
        }
        return items.get(index);
    }

    LibraryItem next() {
        if (items.isEmpty()) {
            return null;
        }
        index = (index + 1) % items.size();
        return items.get(index);
    }

    LibraryItem previous() {
        if (items.isEmpty()) {
            return null;
        }
        index = (index - 1 + items.size()) % items.size();
        return items.get(index);
    }

    void updateCurrent(LibraryItem item) {
        if (items.isEmpty()) {
            return;
        }
        LibraryItem shown = items.get(index);
        if (!shown.id.equals(item.id)) {
            return;
        }
        items.set(index, item);
    }

    static long autoAdvanceMs() {
        return 0L;
    }

    static boolean advanceOnPreviewEnded() {
        return false;
    }
}
