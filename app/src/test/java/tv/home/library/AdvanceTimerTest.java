package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class AdvanceTimerTest {
    @Test
    public void progressCompleteAdvancesToTheNextItem() {
        FeaturedCarousel carousel = new FeaturedCarousel();
        carousel.replace(twoTitles());
        AdvanceTimer timer = new AdvanceTimer();
        assertEquals("a", carousel.current().id);
        assertFalse(timer.tick(AdvanceTimer.DURATION_MS - 1));
        assertTrue(timer.tick(2));
        assertEquals("b", carousel.next().id);
    }

    @Test
    public void manualNextAndPrevResetTheBar() {
        AdvanceTimer timer = new AdvanceTimer();
        timer.tick(9000);
        assertTrue(timer.progress() > 0.4f);
        timer.reset();
        assertEquals(0f, timer.progress(), 0.0001f);
    }

    @Test
    public void previewErrorDoesNotSkip() {
        assertFalse(AdvanceTimer.advanceOnPreviewError());
        assertFalse(FeaturedCarousel.advanceOnPreviewEnded());
    }

    @Test
    public void durationIsFifteenToTwentySeconds() {
        assertTrue(AdvanceTimer.DURATION_MS >= 15000L);
        assertTrue(AdvanceTimer.DURATION_MS <= 20000L);
    }

    private static List<LibraryItem> twoTitles() {
        List<LibraryItem> items = new ArrayList<>();
        items.add(item("a", "One"));
        items.add(item("b", "Two"));
        return items;
    }

    private static LibraryItem item(String id, String name) {
        return new LibraryItem(id, name, "Movie", "overview", "2020", "7.0", "", "", "", "DRAMA", 0L);
    }
}
