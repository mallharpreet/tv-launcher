package tv.home.library;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import java.util.Locale;

final class LibraryItem {
    final String id;
    final String name;
    final String type;
    final String overview;
    final String year;
    final String rating;
    final String officialRating;
    final String seriesName;
    final String seriesId;
    final String genres;
    final long runtimeTicks;
    final String videoId;

    LibraryItem(
            String id,
            String name,
            String type,
            String overview,
            String year,
            String rating,
            String officialRating,
            String seriesName,
            String seriesId,
            String genres,
            long runtimeTicks) {
        this(id, name, type, overview, year, rating, officialRating, seriesName, seriesId, genres, runtimeTicks, id);
    }

    LibraryItem(
            String id,
            String name,
            String type,
            String overview,
            String year,
            String rating,
            String officialRating,
            String seriesName,
            String seriesId,
            String genres,
            long runtimeTicks,
            String videoId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.overview = overview;
        this.year = year;
        this.rating = rating;
        this.officialRating = officialRating;
        this.seriesName = seriesName;
        this.seriesId = seriesId;
        this.genres = genres;
        this.runtimeTicks = runtimeTicks;
        if (videoId == null || videoId.isEmpty()) {
            this.videoId = id;
        } else {
            this.videoId = videoId;
        }
    }

    LibraryItem withVideoId(String nextVideoId) {
        return new LibraryItem(
                id, name, type, overview, year, rating, officialRating,
                seriesName, seriesId, genres, runtimeTicks, nextVideoId);
    }

    boolean needsEpisode() {
        return "Series".equals(type) || "Season".equals(type);
    }

    boolean videoReady() {
        return !needsEpisode() || !videoId.equals(id);
    }

    String displayName() {
        if (!seriesName.isEmpty() && ("Season".equals(type) || "Episode".equals(type))) {
            return seriesName;
        }
        return name;
    }

    CharSequence titleSpan() {
        String text = displayName().toUpperCase(Locale.US);
        SpannableString span = new SpannableString(text);
        int lastSpace = text.lastIndexOf(' ');
        if (lastSpace > 0 && lastSpace < text.length() - 1) {
            span.setSpan(
                    new ForegroundColorSpan(0xFFE50914),
                    lastSpace + 1,
                    text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return span;
    }

    String metaLine() {
        StringBuilder line = new StringBuilder();
        appendMeta(line, year);
        if (!rating.isEmpty()) {
            appendMeta(line, rating);
        }
        appendMeta(line, runtimeLabel());
        appendMeta(line, genres);
        appendMeta(line, officialRating);
        return line.toString();
    }

    String runtimeLabel() {
        if (runtimeTicks <= 0) {
            return "";
        }
        long minutes = runtimeTicks / 600000000L;
        long hours = minutes / 60;
        long rest = minutes % 60;
        if (hours > 0) {
            return hours + "h " + rest + "m";
        }
        return rest + "m";
    }

    private static void appendMeta(StringBuilder line, String part) {
        if (part == null || part.isEmpty()) {
            return;
        }
        if (line.length() > 0) {
            line.append("  ·  ");
        }
        line.append(part);
    }
}
