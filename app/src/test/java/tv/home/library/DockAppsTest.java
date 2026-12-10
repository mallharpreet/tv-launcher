package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class DockAppsTest {
    @Test
    public void dockIsTheSixAppsAndNotLibraryPosters() {
        assertEquals(6, DockApps.PACKAGES.length);
        assertEquals("com.github.damontecres.wholphin", DockApps.PACKAGES[0]);
        assertEquals("com.stremio.one", DockApps.PACKAGES[1]);
        assertEquals("app.smarttube.fdroid", DockApps.PACKAGES[2]);
        assertEquals("com.google.android.youtube.tv", DockApps.PACKAGES[3]);
        assertEquals("com.netflix.ninja", DockApps.PACKAGES[4]);
        assertEquals("com.spotify.tv.android", DockApps.PACKAGES[5]);
        assertFalse(DockApps.isLibraryPoster(DockApps.PACKAGES[0]));
        assertEquals(DockApps.PACKAGES, DockAdapter.PACKAGES);
    }
}
