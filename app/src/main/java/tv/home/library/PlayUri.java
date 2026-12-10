package tv.home.library;

final class PlayUri {
    private PlayUri() {
    }

    static String play(String itemId) {
        return "wholphin://play?itemId=" + itemId;
    }

    static String view(String itemId) {
        return "wholphin://view?itemId=" + itemId;
    }
}
