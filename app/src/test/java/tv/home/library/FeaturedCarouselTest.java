package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class FeaturedCarouselTest {
    @Test
    public void leftAndRightWalkTheFullList() {
        FeaturedCarousel carousel = new FeaturedCarousel();
        carousel.replace(threeTitles());
        assertEquals("a", carousel.current().id);
        assertEquals("b", carousel.next().id);
        assertEquals("c", carousel.next().id);
        assertEquals("a", carousel.next().id);
        assertEquals("c", carousel.previous().id);
        assertEquals("b", carousel.previous().id);
        assertEquals(3, carousel.size());
    }

    @Test
    public void chevronsWrapAtBothEnds() {
        FeaturedCarousel carousel = new FeaturedCarousel();
        carousel.replace(threeTitles());
        assertEquals("c", carousel.previous().id);
        assertEquals("a", carousel.next().id);
        assertEquals("b", carousel.next().id);
        assertEquals("c", carousel.next().id);
        assertEquals("a", carousel.next().id);
    }

    @Test
    public void previewEndDoesNotSkipTitles() {
        assertFalse(FeaturedCarousel.advanceOnPreviewEnded());
        assertFalse(AdvanceTimer.advanceOnPreviewError());
        assertNotEquals(30000L, AdvanceTimer.DURATION_MS);
    }

    private static List<LibraryItem> threeTitles() {
        List<LibraryItem> items = new ArrayList<>();
        items.add(item("a", "One", "Movie"));
        items.add(item("b", "Two", "Movie"));
        items.add(item("c", "Three", "Series"));
        return items;
    }

    private static LibraryItem item(String id, String name, String type) {
        return new LibraryItem(id, name, type, "overview", "2020", "7.0", "", "", "", "DRAMA", 0L);
    }
}
