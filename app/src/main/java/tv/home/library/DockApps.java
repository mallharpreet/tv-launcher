package tv.home.library;

final class DockApps {
    static final String[] PACKAGES = {
            "com.github.damontecres.wholphin",
            "com.stremio.one",
            "app.smarttube.fdroid",
            "com.google.android.youtube.tv",
            "com.netflix.ninja",
            "com.spotify.tv.android"
    };

    private DockApps() {
    }

    static boolean isLibraryPoster(String packageName) {
        return false;
    }
}
