package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HeroCropTest {
    @Test
    public void zoomsPastCoverSoTheRightSideCanClip() {
        assertTrue(HeroCrop.ZOOM > 1f);
        int width = HeroCrop.scaledWidth(1920, 1080, 1920, 1080);
        int height = HeroCrop.scaledHeight(1920, 1080, 1920, 1080);
        assertEquals(Math.round(1920 * HeroCrop.ZOOM), width);
        assertEquals(Math.round(1080 * HeroCrop.ZOOM), height);
        assertTrue(width > 1920);
        assertTrue(height > 1080);
    }

    @Test
    public void wideVideoStillCoversHeightAndOverflowsRight() {
        int width = HeroCrop.scaledWidth(1920, 1080, 1920, 800);
        int height = HeroCrop.scaledHeight(1920, 1080, 1920, 800);
        assertTrue(height >= 1080);
        assertTrue(width > 1920);
    }
}
