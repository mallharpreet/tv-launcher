package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class EpisodeResolverTest {
    @Test
    public void seriesPreviewUsesEpisodeIdNotSeriesId() throws Exception {
        LibraryItem series = new LibraryItem(
                "show-1", "Goliath", "Series", "A fallen lawyer.", "2016",
                "8.1", "TV-MA", "", "", "DRAMA", 0L);
        String nextUp = "{\"Items\":[{\"Id\":\"episode-7\",\"Name\":\"Hadleyville\","
                + "\"Type\":\"Episode\",\"Overview\":\"\",\"ProductionYear\":2016,"
                + "\"SeriesName\":\"Goliath\",\"SeriesId\":\"show-1\"}]}";
        String playable = EpisodeResolver.playableId(series, nextUp);
        assertEquals("episode-7", playable);
        assertNotEquals(series.id, playable);
    }

    @Test
    public void seasonPreviewUsesEpisodeIdNotSeasonId() throws Exception {
        LibraryItem season = new LibraryItem(
                "season-1", "Season 1", "Season", "", "2022",
                "", "", "WeCrashed", "show-2", "", 0L);
        String page = "{\"Items\":[{\"Id\":\"episode-1\",\"Name\":\"This Is Where It Begins\","
                + "\"Type\":\"Episode\",\"Overview\":\"\",\"SeriesName\":\"WeCrashed\","
                + "\"SeriesId\":\"show-2\"}]}";
        assertEquals("episode-1", EpisodeResolver.playableId(season, page));
        assertNotEquals(season.id, EpisodeResolver.playableId(season, page));
    }

    @Test
    public void moviePreviewKeepsTheMovieId() throws Exception {
        LibraryItem movie = new LibraryItem(
                "movie-1", "21 Jump Street", "Movie", "overview", "2012",
                "6.9", "R", "", "", "ACTION", 66000000000L);
        assertEquals("movie-1", EpisodeResolver.playableId(movie, "{\"Items\":[]}"));
    }
}
