package tv.home.library;

/**
 * Locked Library Home behaviour. Read this before changing the UI again.
 *
 * Featured is every movie and every series, fetched with pagination (Limit=100),
 * never a Resume-only handful.
 * Left and Right walk that full list and change the muted preview. Focusable
 * chevrons on the hero do the same: left is previous, right is next, wrapping
 * at both ends.
 * The title uses the Jellyfin Logo image when one exists, otherwise the text name.
 * Chevrons sit in the title band beside the logo, not over the logo art or the
 * middle of the trailer.
 * A thin timer bar under the title fills in about 18 seconds and then advances
 * to the next title. Manual next/prev resets the bar. Preview errors do not skip.
 * There is no synopsis. Clock and weather sit on the left of a quiet top bar,
 * same size; Wi-Fi sits next to Settings on the right. Weather is read from
 * the Weather add-on's game_day provider and hidden when that is empty.
 * Hero art and the muted preview are scaled up and shifted so the person sits
 * in the open left; overflow is clipped, never letterboxed.
 * Title, Play and the app dock sit at the bottom. The trailer is not covered by
 * a dark rectangle; a light bottom fade is allowed for title contrast.
 * There is no movie/show poster rail. The dock is Wholphin, Stremio, SmartTube,
 * YouTube, Netflix, Spotify.
 * Series and Season previews play an episode id, not the series or season id.
 * This app is not Home.
 */
final class Decisions {
    private Decisions() {
    }
}
