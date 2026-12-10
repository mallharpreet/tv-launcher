package tv.home.library;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class JellyfinClient {
    interface Listener {
        void onCatalog(Catalog catalog);

        void onError(String message);
    }

    interface VideoListener {
        void onVideo(LibraryItem item);
    }

    private final AuthStore auth;
    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());

    JellyfinClient(AuthStore auth, Listener listener) {
        this.auth = auth;
        this.listener = listener;
    }

    void load() {
        Thread worker = new Thread(this::loadOnWorker, "jellyfin-load");
        worker.start();
    }

    String imageUrl(String itemId, String imageType, int width) {
        return auth.url + "/Items/" + itemId + "/Images/" + imageType
                + "?maxWidth=" + width + "&quality=85&api_key=" + auth.token;
    }

    String logoUrl(LibraryItem item) {
        return imageUrl(item.id, TitleArt.IMAGE_TYPE, 960);
    }

    String[] heroImageUrls(LibraryItem item) {
        List<String> urls = new ArrayList<>();
        addHeroUrls(urls, item.id);
        if (!item.seriesId.isEmpty() && !item.seriesId.equals(item.id)) {
            addHeroUrls(urls, item.seriesId);
        }
        return urls.toArray(new String[0]);
    }

    String previewUrl(LibraryItem item) {
        long startTicks = item.needsEpisode() ? 1200000000L : 4800000000L;
        return auth.url + "/Videos/" + item.videoId + "/stream.mp4"
                + "?VideoCodec=h264&AudioCodec=aac&MaxWidth=1280"
                + "&StartTimeTicks=" + startTicks + "&api_key=" + auth.token;
    }

    void ensureVideo(LibraryItem item, VideoListener videoListener) {
        if (item.videoReady()) {
            main.post(new VideoReady(videoListener, item));
            return;
        }
        Thread worker = new Thread(new ResolveJob(item, videoListener), "jellyfin-episode");
        worker.start();
    }

    private void addHeroUrls(List<String> urls, String itemId) {
        urls.add(imageUrl(itemId, "Backdrop", 1280));
        urls.add(imageUrl(itemId, "Thumb", 1280));
        urls.add(imageUrl(itemId, "Primary", 720));
    }

    private void loadOnWorker() {
        try {
            JSONArray users = getArray("/Users");
            if (users.length() == 0) {
                postError("No Jellyfin user");
                return;
            }
            String userId = users.getJSONObject(0).getString("Id");
            List<LibraryItem> movies = pagedItems(userId, "Movie");
            List<LibraryItem> shows = pagedItems(userId, "Series");
            List<LibraryItem> featured = CatalogBuilder.mergeFeatured(movies, shows);
            if (featured.isEmpty()) {
                postError("Library is empty");
                return;
            }
            Catalog catalog = new Catalog(userId, featured);
            main.post(new CatalogReady(listener, catalog));
        } catch (Exception error) {
            postError(error.getMessage() == null ? "Could not load library" : error.getMessage());
        }
    }

    private List<LibraryItem> pagedItems(String userId, String itemType) throws Exception {
        List<LibraryItem> all = new ArrayList<>();
        int start = 0;
        while (true) {
            List<LibraryItem> page = items(CatalogBuilder.itemsQuery(userId, itemType, start));
            all.addAll(page);
            if (!CatalogBuilder.hasMorePages(page.size())) {
                break;
            }
            start += CatalogBuilder.PAGE_SIZE;
        }
        return all;
    }

    private void postError(String message) {
        main.post(new CatalogFailed(listener, message));
    }

    private List<LibraryItem> items(String path) throws Exception {
        return CatalogBuilder.parsePage(get(path));
    }

    private String episodePage(String userId, LibraryItem item) throws Exception {
        if ("Season".equals(item.type)) {
            return get("/Users/" + userId + "/Items?ParentId=" + item.id
                    + "&IncludeItemTypes=Episode&Recursive=true&Limit=1&SortBy=IndexNumber");
        }
        String nextUp = get("/Shows/NextUp?UserId=" + userId + "&SeriesId=" + item.id + "&Limit=1");
        if (!CatalogBuilder.parsePage(nextUp).isEmpty()) {
            return nextUp;
        }
        return get("/Shows/" + item.id + "/Episodes?userId=" + userId + "&Limit=1");
    }

    private JSONArray getArray(String path) throws Exception {
        return new JSONArray(get(path));
    }

    private String get(String path) throws Exception {
        URL url = new URL(auth.url + path);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("Authorization", auth.authorization());
        connection.setRequestProperty("Accept", "application/json");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(30000);
        try (InputStream input = connection.getInputStream()) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int read;
            while ((read = input.read(chunk)) > 0) {
                buffer.write(chunk, 0, read);
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            connection.disconnect();
        }
    }

    private final class ResolveJob implements Runnable {
        private final LibraryItem item;
        private final VideoListener videoListener;

        ResolveJob(LibraryItem item, VideoListener videoListener) {
            this.item = item;
            this.videoListener = videoListener;
        }

        @Override
        public void run() {
            try {
                JSONArray users = getArray("/Users");
                if (users.length() == 0) {
                    return;
                }
                String userId = users.getJSONObject(0).getString("Id");
                String resolvedId = EpisodeResolver.playableId(item, episodePage(userId, item));
                LibraryItem resolved = item.withVideoId(resolvedId);
                main.post(new VideoReady(videoListener, resolved));
            } catch (Exception ignored) {
            }
        }
    }

    private static final class CatalogReady implements Runnable {
        private final Listener listener;
        private final Catalog catalog;

        CatalogReady(Listener listener, Catalog catalog) {
            this.listener = listener;
            this.catalog = catalog;
        }

        @Override
        public void run() {
            listener.onCatalog(catalog);
        }
    }

    private static final class CatalogFailed implements Runnable {
        private final Listener listener;
        private final String message;

        CatalogFailed(Listener listener, String message) {
            this.listener = listener;
            this.message = message;
        }

        @Override
        public void run() {
            listener.onError(message);
        }
    }

    private static final class VideoReady implements Runnable {
        private final VideoListener videoListener;
        private final LibraryItem item;

        VideoReady(VideoListener videoListener, LibraryItem item) {
            this.videoListener = videoListener;
            this.item = item;
        }

        @Override
        public void run() {
            videoListener.onVideo(item);
        }
    }
}
