package tv.home.library;

/**
 * Quiet clock-row weather from the Weather add-on's game_day cursor: degrees,
 * then a tiny sky symbol when the add-on sent one. Empty hides the view.
 */
final class WeatherLine {
    private WeatherLine() {
    }

    static String display(String topLine, String symbol) {
        String degrees = degreesOf(topLine);
        if (degrees.isEmpty()) {
            return "";
        }
        if (symbol == null || symbol.isEmpty()) {
            return degrees;
        }
        return degrees + " " + symbol;
    }

    static String degreesOf(String topLine) {
        if (topLine == null) {
            return "";
        }
        String trimmed = topLine.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        int mark = trimmed.indexOf('°');
        if (mark < 0) {
            return trimmed;
        }
        return trimmed.substring(0, mark + 1).trim();
    }
}
