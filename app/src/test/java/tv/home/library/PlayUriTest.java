package tv.home.library;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlayUriTest {
    @Test
    public void playIntentUsesWholphinItemId() {
        assertEquals("wholphin://play?itemId=movie-1", PlayUri.play("movie-1"));
        assertEquals("wholphin://play?itemId=episode-9", PlayUri.play("episode-9"));
    }
}
