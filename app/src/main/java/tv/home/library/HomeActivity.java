package tv.home.library;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class HomeActivity extends Activity implements
        JellyfinClient.Listener,
        JellyfinClient.VideoListener,
        DockAdapter.Listener,
        WifiStatus.Listener,
        WeatherFeed.Listener {

    private static final float TOP_BAR_ALPHA = 0x8A / 255f;
    private static final float CHEVRON_DIMMED = 0.38f;
    private static final float WIFI_OFF = 0.28f;

    private TextView titleView;
    private ImageView logoView;
    private TextView metaView;
    private ImageView wifiView;
    private TextView weatherView;
    private View settingsButton;
    private View playButton;
    private View prevMark;
    private View nextMark;
    private View timerTrack;
    private View timerFill;
    private RecyclerView dock;
    private FeaturedPlayer player;
    private ImageLoader images;
    private WifiStatus wifi;
    private WeatherFeed weather;
    private JellyfinClient client;
    private LibraryItem featured;
    private final FeaturedCarousel carousel = new FeaturedCarousel();
    private final AdvanceTimer timer = new AdvanceTimer();
    private final Handler ticks = new Handler(Looper.getMainLooper());
    private final Runnable timerTick = new TimerTick();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        titleView = findViewById(R.id.title);
        logoView = findViewById(R.id.titleLogo);
        metaView = findViewById(R.id.meta);
        wifiView = findViewById(R.id.wifi);
        weatherView = findViewById(R.id.weather);
        settingsButton = findViewById(R.id.settings);
        playButton = findViewById(R.id.play);
        prevMark = findViewById(R.id.prevMark);
        nextMark = findViewById(R.id.nextMark);
        timerTrack = findViewById(R.id.timerTrack);
        timerFill = findViewById(R.id.timerFill);
        timerTrack.addOnLayoutChangeListener(new TimerTrackLaidOut());
        VideoView preview = findViewById(R.id.preview);
        ImageView backdrop = findViewById(R.id.backdrop);
        dock = findViewById(R.id.dock);
        preview.setFocusable(false);
        preview.setFocusableInTouchMode(false);

        AuthStore auth = AuthStore.fromAssets(this);
        if (auth == null) {
            titleView.setText("Library server is not set");
            return;
        }
        client = new JellyfinClient(auth, this);
        images = new ImageLoader(auth);
        player = new FeaturedPlayer(preview, backdrop, images, client);
        wifi = new WifiStatus(this, this);
        weather = new WeatherFeed(this, this, ticks);
        dock.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dock.setAdapter(new DockAdapter(this, this));
        bindTopIcon(settingsButton, new SettingsClick(), new SettingsKey());
        bindChevron(prevMark, new PrevClick(), new PrevKey());
        bindChevron(nextMark, new NextClick(), new NextKey());
        playButton.setOnClickListener(new PlayClick());
        playButton.setOnKeyListener(new PlayKey());
        playButton.setFocusedByDefault(true);
        setIconFocus(settingsButton, false);
        setChevronFocus(prevMark, false);
        setChevronFocus(nextMark, false);
        playButton.requestFocus();
        client.load();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        playButton.requestFocus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        ticks.removeCallbacks(timerTick);
        if (player != null) {
            player.pause();
        }
        if (wifi != null) {
            wifi.stop();
        }
        if (weather != null) {
            weather.stop();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (player != null) {
            player.resume();
        }
        if (wifi != null) {
            wifi.start();
        }
        if (weather != null) {
            weather.start();
        }
        startTimerTicks();
    }

    @Override
    protected void onDestroy() {
        if (weather != null) {
            weather.shutdown();
        }
        super.onDestroy();
    }

    @Override
    public void onCatalog(Catalog catalog) {
        carousel.replace(catalog.featured);
        if (!carousel.isEmpty()) {
            showFeatured(carousel.current());
        }
        playButton.post(new FocusPlay());
    }

    @Override
    public void onError(String message) {
        titleView.setText(message);
    }

    @Override
    public void onVideo(LibraryItem item) {
        if (featured == null || !featured.id.equals(item.id)) {
            return;
        }
        featured = item;
        carousel.updateCurrent(item);
        player.show(item);
    }

    @Override
    public void onWifiChanged(boolean connected) {
        wifiView.setAlpha(connected ? TOP_BAR_ALPHA : WIFI_OFF);
    }

    @Override
    public void onWeather(String line) {
        if (line == null || line.isEmpty()) {
            weatherView.setText("");
            weatherView.setVisibility(View.GONE);
            return;
        }
        weatherView.setText(line);
        weatherView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDockChosen(String packageName) {
        PlayActions.openPackage(this, packageName);
    }

    @Override
    public void onDockLeaveUp() {
        playButton.requestFocus();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY
                || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            playFeatured();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showFeatured(LibraryItem item) {
        featured = item;
        titleView.setText(item.titleSpan());
        titleView.setVisibility(View.VISIBLE);
        logoView.setVisibility(View.INVISIBLE);
        logoView.setImageDrawable(null);
        metaView.setText(item.metaLine());
        images.into(logoView, client.logoUrl(item), new TitleLogoReady());
        player.show(item);
        client.ensureVideo(item, this);
        resetTimer();
    }

    private void cycle(int delta) {
        if (carousel.isEmpty()) {
            return;
        }
        if (delta > 0) {
            showFeatured(carousel.next());
        } else {
            showFeatured(carousel.previous());
        }
    }

    private void playFeatured() {
        if (featured != null) {
            PlayActions.play(this, featured.videoId);
        }
    }

    private void resetTimer() {
        timer.reset();
        updateTimerBar();
        startTimerTicks();
    }

    private void startTimerTicks() {
        ticks.removeCallbacks(timerTick);
        ticks.postDelayed(timerTick, AdvanceTimer.TICK_MS);
    }

    private void updateTimerBar() {
        int total = timerTrack.getWidth();
        ViewGroup.LayoutParams params = timerFill.getLayoutParams();
        params.width = Math.round(total * timer.progress());
        timerFill.setLayoutParams(params);
    }

    private void showLogo(boolean ok) {
        if (ok) {
            logoView.setVisibility(View.VISIBLE);
            titleView.setVisibility(View.GONE);
        } else {
            logoView.setVisibility(View.INVISIBLE);
            titleView.setVisibility(View.VISIBLE);
        }
        timerTrack.post(new TimerBarSync());
    }

    private final class TimerTrackLaidOut implements View.OnLayoutChangeListener {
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
            if (right - left != oldRight - oldLeft) {
                updateTimerBar();
            }
        }
    }

    private final class TimerBarSync implements Runnable {
        @Override
        public void run() {
            updateTimerBar();
        }
    }

    private void bindTopIcon(View icon, View.OnClickListener click, View.OnKeyListener keys) {
        icon.setOnClickListener(click);
        icon.setOnKeyListener(keys);
        icon.setOnFocusChangeListener(new IconFocus(icon));
    }

    private void bindChevron(View mark, View.OnClickListener click, View.OnKeyListener keys) {
        mark.setOnClickListener(click);
        mark.setOnKeyListener(keys);
        mark.setOnFocusChangeListener(new ChevronFocus(mark));
    }

    private void setIconFocus(View icon, boolean hasFocus) {
        icon.setAlpha(hasFocus ? 1f : TOP_BAR_ALPHA);
    }

    private void setChevronFocus(View mark, boolean hasFocus) {
        mark.setAlpha(hasFocus ? 1f : CHEVRON_DIMMED);
    }

    private void focusDock(int index) {
        dock.post(new FocusIndex(dock, index));
    }

    private final class FocusIndex implements Runnable {
        private final RecyclerView list;
        private final int index;

        FocusIndex(RecyclerView list, int index) {
            this.list = list;
            this.index = index;
        }

        @Override
        public void run() {
            RecyclerView.ViewHolder holder = list.findViewHolderForAdapterPosition(index);
            if (holder != null) {
                holder.itemView.requestFocus();
            }
        }
    }

    private final class PlayClick implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            playFeatured();
        }
    }

    private final class SettingsClick implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            PlayActions.openSettings(HomeActivity.this);
        }
    }

    private final class PlayKey implements View.OnKeyListener {
        @Override
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                cycle(-1);
                prevMark.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                cycle(1);
                nextMark.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                focusDock(lastDockIndex());
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                nextMark.requestFocus();
                return true;
            }
            return false;
        }
    }

    private int lastDockIndex() {
        return DockAdapter.PACKAGES.length - 1;
    }

    private final class SettingsKey implements View.OnKeyListener {
        @Override
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                playButton.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                return true;
            }
            return false;
        }
    }

    private final class IconFocus implements View.OnFocusChangeListener {
        private final View icon;

        IconFocus(View icon) {
            this.icon = icon;
        }

        @Override
        public void onFocusChange(View view, boolean hasFocus) {
            setIconFocus(icon, hasFocus);
        }
    }

    private final class ChevronFocus implements View.OnFocusChangeListener {
        private final View mark;

        ChevronFocus(View mark) {
            this.mark = mark;
        }

        @Override
        public void onFocusChange(View view, boolean hasFocus) {
            setChevronFocus(mark, hasFocus);
        }
    }

    private final class PrevClick implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            cycle(-1);
        }
    }

    private final class NextClick implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            cycle(1);
        }
    }

    private final class PrevKey implements View.OnKeyListener {
        @Override
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                    || keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                    || keyCode == KeyEvent.KEYCODE_ENTER) {
                cycle(-1);
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                nextMark.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                playButton.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                settingsButton.requestFocus();
                return true;
            }
            return false;
        }
    }

    private final class NextKey implements View.OnKeyListener {
        @Override
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                    || keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                    || keyCode == KeyEvent.KEYCODE_ENTER) {
                cycle(1);
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                prevMark.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                playButton.requestFocus();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                settingsButton.requestFocus();
                return true;
            }
            return false;
        }
    }

    private final class FocusPlay implements Runnable {
        @Override
        public void run() {
            playButton.requestFocus();
        }
    }

    private final class TitleLogoReady implements ImageLoader.Callback {
        @Override
        public void onLoaded(boolean ok) {
            showLogo(ok);
        }
    }

    private final class TimerTick implements Runnable {
        @Override
        public void run() {
            if (timer.tick(AdvanceTimer.TICK_MS)) {
                cycle(1);
                return;
            }
            updateTimerBar();
            ticks.postDelayed(this, AdvanceTimer.TICK_MS);
        }
    }
}
