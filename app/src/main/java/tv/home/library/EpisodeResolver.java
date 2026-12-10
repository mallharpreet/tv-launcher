package tv.home.library;

import java.util.List;

final class EpisodeResolver {
    private EpisodeResolver() {
    }

    static String playableId(LibraryItem item, String itemsJson) throws Exception {
        if (!item.needsEpisode()) {
            return item.id;
        }
        List<LibraryItem> episodes = CatalogBuilder.parsePage(itemsJson);
        if (episodes.isEmpty()) {
            return item.id;
        }
        return episodes.get(0).id;
    }
}
