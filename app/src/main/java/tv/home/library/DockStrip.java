package tv.home.library;

import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

final class DockStrip {
    interface Listener {
        void onDockChosen(String packageName);

        void onDockLeaveUp();
    }

    static final String[] PACKAGES = {
            "com.github.damontecres.wholphin",
            "com.stremio.one",
            "app.smarttube.fdroid",
            "com.google.android.youtube.tv",
            "com.netflix.ninja",
            "com.spotify.tv.android"
    };

    private final LinearLayout row;
    private final Listener listener;

    DockStrip(LinearLayout row, PackageManager packages, Listener listener) {
        this.row = row;
        this.listener = listener;
        LayoutInflater inflater = LayoutInflater.from(row.getContext());
        for (int i = 0; i < PACKAGES.length; i++) {
            View item = inflater.inflate(R.layout.item_dock, row, false);
            ImageView icon = item.findViewById(R.id.icon);
            icon.setImageDrawable(iconFor(packages, PACKAGES[i]));
            item.setTag(i);
            item.setOnClickListener(new Click(PACKAGES[i]));
            item.setOnKeyListener(new Key());
            row.addView(item);
        }
    }

    void focusIndex(int index) {
        if (index < 0 || index >= row.getChildCount()) {
            return;
        }
        row.getChildAt(index).requestFocus();
    }

    private static Drawable iconFor(PackageManager packages, String packageName) {
        try {
            return packages.getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException ignored) {
            return null;
        }
    }

    private final class Click implements View.OnClickListener {
        private final String packageName;

        Click(String packageName) {
            this.packageName = packageName;
        }

        @Override
        public void onClick(View view) {
            listener.onDockChosen(packageName);
        }
    }

    private final class Key implements View.OnKeyListener {
        @Override
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (event.getAction() != KeyEvent.ACTION_DOWN) {
                return false;
            }
            int index = (Integer) view.getTag();
            if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                focusIndex(index - 1);
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                focusIndex(index + 1);
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                listener.onDockLeaveUp();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                return true;
            }
            return false;
        }
    }
}
