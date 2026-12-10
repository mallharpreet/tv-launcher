package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HeroCopyTest {
    @Test
    public void heroShowsTitleAndMetaWithoutOverviewOrPosterRail() {
        LibraryItem item = new LibraryItem(
                "movie-1",
                "21 Jump Street",
                "Movie",
                "When cops Schmidt and Jenko join the secret Jump Street unit.",
                "2012",
                "6.9",
                "R",
                "",
                "",
                "ACTION  ·  COMEDY",
                66000000000L);
        HeroCopy copy = new HeroCopy(item);
        assertEquals("21 Jump Street", copy.title);
        assertTrue(copy.meta.contains("2012"));
        assertTrue(copy.meta.contains("6.9"));
        assertEquals("", copy.overview);
        assertFalse(copy.showOverview);
        assertFalse(copy.showPosterRail);
        assertTrue(copy.chromeAtBottom);
        assertTrue(copy.trailerTopClear);
        assertFalse(copy.heavyScrim);
        assertTrue(copy.topBarClockWifiSettings);
        assertTrue(copy.weatherBesideClock);
        assertTrue(copy.wifiBesideSettings);
        assertTrue(copy.showChevrons);
        assertFalse(copy.chevronsBesideTitle);
        assertTrue(copy.usesLogoArt);
        assertEquals(AdvanceTimer.DURATION_MS, copy.autoAdvanceMs);
    }
}
