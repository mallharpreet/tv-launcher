package tv.home.library;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

final class WifiStatus {
    interface Listener {
        void onWifiChanged(boolean connected);
    }

    private final ConnectivityManager connectivity;
    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Callback callback = new Callback();
    private boolean watching;

    WifiStatus(Context context, Listener listener) {
        this.connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.listener = listener;
    }

    void start() {
        if (connectivity == null) {
            listener.onWifiChanged(false);
            return;
        }
        listener.onWifiChanged(isWifi(connectivity.getActiveNetwork()));
        if (!watching) {
            connectivity.registerDefaultNetworkCallback(callback);
            watching = true;
        }
    }

    void stop() {
        if (connectivity == null || !watching) {
            return;
        }
        connectivity.unregisterNetworkCallback(callback);
        watching = false;
    }

    private boolean isWifi(Network network) {
        if (connectivity == null || network == null) {
            return false;
        }
        NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
        return hasWifi(capabilities);
    }

    private static boolean hasWifi(NetworkCapabilities capabilities) {
        return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    private void postWifi(boolean connected) {
        main.post(new WifiUpdate(listener, connected));
    }

    private final class Callback extends ConnectivityManager.NetworkCallback {
        @Override
        public void onAvailable(Network network) {
            postWifi(isWifi(network));
        }

        @Override
        public void onLost(Network network) {
            postWifi(isWifi(connectivity.getActiveNetwork()));
        }

        @Override
        public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
            postWifi(hasWifi(capabilities));
        }
    }

    private static final class WifiUpdate implements Runnable {
        private final Listener listener;
        private final boolean connected;

        WifiUpdate(Listener listener, boolean connected) {
            this.listener = listener;
            this.connected = connected;
        }

        @Override
        public void run() {
            listener.onWifiChanged(connected);
        }
    }
}
