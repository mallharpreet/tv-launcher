package tv.home.library;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class ImageLoader {
    interface Callback {
        void onLoaded(boolean ok);
    }

    private final AuthStore auth;
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());

    ImageLoader(AuthStore auth) {
        this.auth = auth;
    }

    void into(ImageView view, String url) {
        into(view, new String[]{url}, null);
    }

    void into(ImageView view, String url, Callback callback) {
        into(view, new String[]{url}, callback);
    }

    void into(ImageView view, String[] urls) {
        into(view, urls, null);
    }

    void into(ImageView view, String[] urls, Callback callback) {
        Request request = new Request(urls);
        view.setTag(request);
        view.setImageDrawable(null);
        pool.execute(new LoadJob(auth, main, view, request, callback));
    }

    private static final class Request {
        final String[] urls;

        Request(String[] urls) {
            this.urls = urls;
        }
    }

    private static final class LoadJob implements Runnable {
        private final AuthStore auth;
        private final Handler main;
        private final ImageView view;
        private final Request request;
        private final Callback callback;

        LoadJob(AuthStore auth, Handler main, ImageView view, Request request, Callback callback) {
            this.auth = auth;
            this.main = main;
            this.view = view;
            this.request = request;
            this.callback = callback;
        }

        @Override
        public void run() {
            Bitmap bitmap = null;
            for (int i = 0; i < request.urls.length; i++) {
                bitmap = download(request.urls[i]);
                if (bitmap != null) {
                    break;
                }
            }
            main.post(new ApplyImage(view, request, bitmap, callback));
        }

        private Bitmap download(String url) {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setRequestProperty("Authorization", auth.authorization());
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(12000);
                if (connection.getResponseCode() != 200) {
                    connection.disconnect();
                    return null;
                }
                try (InputStream input = connection.getInputStream()) {
                    return BitmapFactory.decodeStream(input);
                } finally {
                    connection.disconnect();
                }
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private static final class ApplyImage implements Runnable {
        private final ImageView view;
        private final Request request;
        private final Bitmap bitmap;
        private final Callback callback;

        ApplyImage(ImageView view, Request request, Bitmap bitmap, Callback callback) {
            this.view = view;
            this.request = request;
            this.bitmap = bitmap;
            this.callback = callback;
        }

        @Override
        public void run() {
            if (view.getTag() != request) {
                return;
            }
            if (bitmap != null) {
                view.setImageBitmap(bitmap);
            }
            if (callback != null) {
                callback.onLoaded(bitmap != null);
            }
        }
    }
}
