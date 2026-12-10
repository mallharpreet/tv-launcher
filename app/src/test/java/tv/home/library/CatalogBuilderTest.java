package tv.home.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class CatalogBuilderTest {
    @Test
    public void pageQueryUsesHighLimitAndNotResume() {
        String query = CatalogBuilder.itemsQuery("user-1", "Movie", 0);
        assertTrue(query.contains("Limit=" + CatalogBuilder.PAGE_SIZE));
        assertTrue(query.contains("StartIndex=0"));
        assertTrue(query.contains("IncludeItemTypes=Movie"));
        assertFalse(query.contains("Resume"));
        assertEquals(100, CatalogBuilder.PAGE_SIZE);
    }

    @Test
    public void hasMorePagesWhenAFullPageArrives() {
        assertTrue(CatalogBuilder.hasMorePages(100));
        assertFalse(CatalogBuilder.hasMorePages(16));
        assertFalse(CatalogBuilder.hasMorePages(0));
    }

    @Test
    public void parsePageReadsMovieAndShowFields() throws Exception {
        List<LibraryItem> page = CatalogBuilder.parsePage(samplePage());
        assertEquals(2, page.size());
        assertEquals("movie-1", page.get(0).id);
        assertEquals("21 Jump Street", page.get(0).name);
        assertEquals("Movie", page.get(0).type);
        assertEquals("2012", page.get(0).year);
        assertEquals("6.9", page.get(0).rating);
        assertTrue(page.get(0).overview.contains("Schmidt"));
        assertEquals("ACTION  ·  COMEDY", page.get(0).genres);
        assertEquals("show-1", page.get(1).id);
        assertEquals("Series", page.get(1).type);
    }

    @Test
    public void mergeFeaturedIsMoviesThenShowsNotResume() throws Exception {
        List<LibraryItem> movies = CatalogBuilder.parsePage(moviePage());
        List<LibraryItem> shows = CatalogBuilder.parsePage(showPage());
        List<LibraryItem> resume = new ArrayList<>();
        resume.add(movies.get(0));
        List<LibraryItem> featured = CatalogBuilder.mergeFeatured(movies, shows);
        assertEquals(2, featured.size());
        assertEquals("movie-1", featured.get(0).id);
        assertEquals("show-1", featured.get(1).id);
        assertTrue(featured.size() > resume.size());
    }

    private static String samplePage() {
        return "{\"Items\":["
                + movieJson()
                + ","
                + showJson()
                + "]}";
    }

    private static String moviePage() {
        return "{\"Items\":[" + movieJson() + "]}";
    }

    private static String showPage() {
        return "{\"Items\":[" + showJson() + "]}";
    }

    private static String movieJson() {
        return "{\"Id\":\"movie-1\",\"Name\":\"21 Jump Street\",\"Type\":\"Movie\","
                + "\"Overview\":\"When cops Schmidt and Jenko join the secret Jump Street unit.\","
                + "\"ProductionYear\":2012,\"CommunityRating\":6.9,\"OfficialRating\":\"R\","
                + "\"SeriesName\":\"\",\"SeriesId\":\"\",\"RunTimeTicks\":66000000000,"
                + "\"Genres\":[\"Action\",\"Comedy\"]}";
    }

    private static String showJson() {
        return "{\"Id\":\"show-1\",\"Name\":\"Goliath\",\"Type\":\"Series\","
                + "\"Overview\":\"A fallen lawyer takes a case.\","
                + "\"ProductionYear\":2016,\"CommunityRating\":8.1,\"OfficialRating\":\"TV-MA\","
                + "\"SeriesName\":\"\",\"SeriesId\":\"\",\"RunTimeTicks\":0,"
                + "\"Genres\":[\"Drama\"]}";
    }
}
