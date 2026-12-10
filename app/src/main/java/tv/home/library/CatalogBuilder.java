package tv.home.library;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class CatalogBuilder {
    static final int PAGE_SIZE = 100;
    static final String ITEM_FIELDS =
            "Overview,ProductionYear,CommunityRating,OfficialRating,SeriesName,SeriesId,RunTimeTicks,Genres";

    private CatalogBuilder() {
    }

    static String itemsQuery(String userId, String itemType, int startIndex) {
        return "/Users/" + userId
                + "/Items?IncludeItemTypes=" + itemType
                + "&Recursive=true&SortBy=DateCreated&SortOrder=Descending"
                + "&StartIndex=" + startIndex
                + "&Limit=" + PAGE_SIZE
                + "&Fields=" + ITEM_FIELDS;
    }

    static boolean hasMorePages(int received) {
        return received >= PAGE_SIZE;
    }

    static List<LibraryItem> mergeFeatured(List<LibraryItem> movies, List<LibraryItem> shows) {
        List<LibraryItem> featured = new ArrayList<>();
        featured.addAll(movies);
        featured.addAll(shows);
        return featured;
    }

    static List<LibraryItem> parsePage(String json) throws Exception {
        JSONObject body = new JSONObject(json);
        JSONArray array = body.optJSONArray("Items");
        List<LibraryItem> list = new ArrayList<>();
        if (array == null) {
            return list;
        }
        for (int i = 0; i < array.length(); i++) {
            list.add(parseItem(array.getJSONObject(i)));
        }
        return list;
    }

    static LibraryItem parseItem(JSONObject json) throws Exception {
        String rating = "";
        if (json.has("CommunityRating") && !json.isNull("CommunityRating")) {
            rating = String.format(Locale.US, "%.1f", json.getDouble("CommunityRating"));
        }
        String year = "";
        if (json.has("ProductionYear") && !json.isNull("ProductionYear")) {
            year = String.valueOf(json.getInt("ProductionYear"));
        }
        long runtimeTicks = 0;
        if (json.has("RunTimeTicks") && !json.isNull("RunTimeTicks")) {
            runtimeTicks = json.getLong("RunTimeTicks");
        }
        return new LibraryItem(
                json.getString("Id"),
                json.optString("Name", ""),
                json.optString("Type", ""),
                json.optString("Overview", ""),
                year,
                rating,
                json.optString("OfficialRating", ""),
                json.optString("SeriesName", ""),
                json.optString("SeriesId", ""),
                genreLine(json.optJSONArray("Genres")),
                runtimeTicks
        );
    }

    static String genreLine(JSONArray genres) throws Exception {
        if (genres == null || genres.length() == 0) {
            return "";
        }
        StringBuilder line = new StringBuilder();
        int count = Math.min(3, genres.length());
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                line.append("  ·  ");
            }
            line.append(genres.getString(i).toUpperCase(Locale.US));
        }
        return line.toString();
    }
}
