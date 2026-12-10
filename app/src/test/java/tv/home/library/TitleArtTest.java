package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TitleArtTest {
    @Test
    public void logoUrlUsesLogoImageType() {
        String url = TitleArt.logoUrl("http://jellyfin.example", "abc123");
        assertEquals("http://jellyfin.example/Items/abc123/Images/Logo", url);
        assertEquals("Logo", TitleArt.IMAGE_TYPE);
        assertTrue(TitleArt.usesLogo());
    }
}
