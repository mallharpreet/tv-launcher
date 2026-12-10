package tv.home.library;

import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Reads {@code io.github.sumyabazar1.weather.games} while Home is on screen.
 * An empty or missing provider hides weather; it never fetches Open-Meteo itself.
 */
final class WeatherFeed {
    static final String AUTHORITY = "io.github.sumyabazar1.weather.games";
    static final Uri TURNS = Uri.parse("content://" + AUTHORITY + "/turns");

    interface Listener {
        void onWeather(String line);
    }

    private final Context context;
    private final Listener listener;
    private final Handler main;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Observer observer;
    private boolean watching;

    WeatherFeed(Context context, Listener listener, Handler main) {
        this.context = context.getApplicationContext();
        this.listener = listener;
        this.main = main;
        this.observer = new Observer();
    }

    void start() {
        if (!watching) {
            try {
                context.getContentResolver().registerContentObserver(TURNS, false, observer);
                watching = true;
            } catch (SecurityException ignored) {
                listener.onWeather("");
                return;
            }
        }
        read();
    }

    void stop() {
        if (!watching) {
            return;
        }
        context.getContentResolver().unregisterContentObserver(observer);
        watching = false;
    }

    void shutdown() {
        stop();
        io.shutdownNow();
    }

    private void read() {
        try {
            io.execute(new QueryJob());
        } catch (RejectedExecutionException ignored) {
        }
    }

    private String lineFrom(Cursor cursor) {
        if (cursor == null || !cursor.moveToFirst()) {
            return "";
        }
        int topIndex = cursor.getColumnIndex("top_line");
        if (topIndex < 0) {
            return "";
        }
        int wordIndex = cursor.getColumnIndex("word");
        String top = cursor.getString(topIndex);
        String symbol = wordIndex < 0 ? "" : cursor.getString(wordIndex);
        return WeatherLine.display(top, symbol);
    }

    private final class Observer extends ContentObserver {
        Observer() {
            super(main);
        }

        @Override
        public void onChange(boolean selfChange) {
            read();
        }
    }

    private final class QueryJob implements Runnable {
        @Override
        public void run() {
            String line = "";
            try (Cursor cursor = context.getContentResolver().query(TURNS, null, null, null, null)) {
                line = lineFrom(cursor);
            } catch (RuntimeException ignored) {
                line = "";
            }
            main.post(new ApplyWeather(line));
        }
    }

    private final class ApplyWeather implements Runnable {
        private final String line;

        ApplyWeather(String line) {
            this.line = line;
        }

        @Override
        public void run() {
            listener.onWeather(line);
        }
    }
}
