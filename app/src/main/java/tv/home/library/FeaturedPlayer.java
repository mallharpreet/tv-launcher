package tv.home.library;

import android.media.MediaPlayer;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.VideoView;

final class FeaturedPlayer {
    private final VideoView video;
    private final ImageView backdrop;
    private final ImageLoader images;
    private final JellyfinClient client;
    private String playingKey = "";

    FeaturedPlayer(VideoView video, ImageView backdrop, ImageLoader images, JellyfinClient client) {
        this.video = video;
        this.backdrop = backdrop;
        this.images = images;
        this.client = client;
        video.setFocusable(false);
        video.setFocusableInTouchMode(false);
        video.setOnPreparedListener(new Prepared());
        video.setOnCompletionListener(new Completed());
        video.setOnErrorListener(new Failed());
        View parent = (View) video.getParent();
        parent.addOnLayoutChangeListener(new ParentLaidOut());
    }

    void show(LibraryItem item) {
        String key = item.id + ":" + item.videoId;
        if (key.equals(playingKey)) {
            return;
        }
        boolean sameTitle = playingKey.startsWith(item.id + ":");
        playingKey = key;
        if (!sameTitle) {
            video.setVisibility(View.INVISIBLE);
            backdrop.setVisibility(View.VISIBLE);
            images.into(backdrop, client.heroImageUrls(item));
        }
        if (!item.videoReady()) {
            return;
        }
        video.setVideoURI(Uri.parse(client.previewUrl(item)));
    }

    void pause() {
        if (video.isPlaying()) {
            video.pause();
        }
    }

    void resume() {
        if (!video.isPlaying() && playingKey.length() > 0) {
            video.start();
        }
    }

    private void pinBackdrop() {
        View parent = (View) backdrop.getParent();
        HeroCrop.applyCover(backdrop, parent.getWidth(), parent.getHeight());
    }

    private void coverScreen(MediaPlayer player) {
        View parent = (View) video.getParent();
        HeroCrop.apply(
                video,
                parent.getWidth(),
                parent.getHeight(),
                player.getVideoWidth(),
                player.getVideoHeight());
    }

    private final class ParentLaidOut implements View.OnLayoutChangeListener {
        @Override
        public void onLayoutChange(
                View view,
                int left,
                int top,
                int right,
                int bottom,
                int oldLeft,
                int oldTop,
                int oldRight,
                int oldBottom) {
            pinBackdrop();
        }
    }

    private final class Prepared implements MediaPlayer.OnPreparedListener {
        @Override
        public void onPrepared(MediaPlayer player) {
            player.setVolume(0f, 0f);
            player.setLooping(true);
            coverScreen(player);
            video.setFocusable(false);
            video.setFocusableInTouchMode(false);
            video.setVisibility(View.VISIBLE);
            backdrop.setVisibility(View.GONE);
            video.start();
            video.clearFocus();
        }
    }

    private final class Completed implements MediaPlayer.OnCompletionListener {
        @Override
        public void onCompletion(MediaPlayer player) {
            video.start();
        }
    }

    private final class Failed implements MediaPlayer.OnErrorListener {
        @Override
        public boolean onError(MediaPlayer player, int what, int extra) {
            if (video.isPlaying()) {
                return true;
            }
            video.setVisibility(View.INVISIBLE);
            backdrop.setVisibility(View.VISIBLE);
            return true;
        }
    }
}
