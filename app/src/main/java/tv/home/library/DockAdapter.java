package tv.home.library;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.graphics.drawable.Drawable;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.InputStream;

final class DockAdapter extends RecyclerView.Adapter<DockAdapter.Holder> {
    interface Listener {
        void onDockChosen(String packageName);

        void onDockLeaveUp();
    }

    static final String[] PACKAGES = DockApps.PACKAGES;

    private static final String[] ASSET_FILES = {
            "wholphin.png",
            "stremio.png",
            "smarttube.png",
            "youtube.png",
            "netflix.png",
            "spotify.png"
    };

    private final AssetManager assets;
    private final PackageManager packages;
    private final Listener listener;

    DockAdapter(Context context, Listener listener) {
        this.assets = context.getAssets();
        this.packages = context.getPackageManager();
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dock, parent, false);
        return new Holder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(PACKAGES[position], loadIcon(position));
    }

    @Override
    public int getItemCount() {
        return PACKAGES.length;
    }

    private Drawable loadIcon(int position) {
        Drawable fromAsset = loadAsset(ASSET_FILES[position]);
        if (fromAsset != null) {
            return fromAsset;
        }
        try {
            return packages.getApplicationIcon(PACKAGES[position]);
        } catch (PackageManager.NameNotFoundException ignored) {
            return null;
        }
    }

    private Drawable loadAsset(String fileName) {
        try (InputStream input = assets.open("dock/" + fileName)) {
            return Drawable.createFromStream(input, fileName);
        } catch (IOException ignored) {
            return null;
        }
    }

    static final class Holder extends RecyclerView.ViewHolder {
        private static final float DIMMED = 0.4f;

        private final ImageView icon;
        private final Listener listener;
        private String packageName;

        Holder(View view, Listener listener) {
            super(view);
            this.icon = view.findViewById(R.id.icon);
            this.listener = listener;
            view.setOnFocusChangeListener(new FocusChange());
            view.setOnClickListener(new Click());
            view.setOnKeyListener(new Key());
        }

        void bind(String packageName, Drawable drawable) {
            this.packageName = packageName;
            icon.setImageDrawable(drawable);
            applyFocus(itemView.hasFocus());
        }

        private void applyFocus(boolean hasFocus) {
            icon.setAlpha(hasFocus ? 1f : DIMMED);
        }

        private void focusNeighbor(int index) {
            if (index < 0 || index >= PACKAGES.length) {
                return;
            }
            RecyclerView list = (RecyclerView) itemView.getParent();
            RecyclerView.ViewHolder holder = list.findViewHolderForAdapterPosition(index);
            if (holder != null) {
                holder.itemView.requestFocus();
            }
        }

        private final class FocusChange implements View.OnFocusChangeListener {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                applyFocus(hasFocus);
            }
        }

        private final class Click implements View.OnClickListener {
            @Override
            public void onClick(View view) {
                if (packageName != null) {
                    listener.onDockChosen(packageName);
                }
            }
        }

        private final class Key implements View.OnKeyListener {
            @Override
            public boolean onKey(View view, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) {
                    return false;
                }
                int position = getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return false;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                    focusNeighbor(position - 1);
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                    focusNeighbor(position + 1);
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
}
