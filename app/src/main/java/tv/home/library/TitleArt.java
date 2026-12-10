package tv.home.library;

final class TitleArt {
    static final String IMAGE_TYPE = "Logo";

    private TitleArt() {
    }

    static String logoUrl(String serverUrl, String itemId) {
        return serverUrl + "/Items/" + itemId + "/Images/" + IMAGE_TYPE;
    }

    static boolean usesLogo() {
        return true;
    }
}
