package tv.home.library;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

final class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.Holder> {
    interface Listener {
        void onPosterFocused(LibraryItem item);

        void onPosterChosen(LibraryItem item);

        void onPosterLeaveUp();

        void onPosterLeaveDown();
    }

    private static final float DIMMED = 0.55f;

    private final ImageLoader images;
    private final JellyfinClient client;
    private final Listener listener;
    private final List<LibraryItem> items = new ArrayList<>();

    PosterAdapter(ImageLoader images, JellyfinClient client, Listener listener) {
        this.images = images;
        this.client = client;
        this.listener = listener;
    }

    void setItems(List<LibraryItem> next) {
        items.clear();
        items.addAll(next);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_poster, parent, false);
        return new Holder(view, images, client, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        private final ImageView poster;
        private final View marker;
        private final ImageLoader images;
        private final JellyfinClient client;
        private final Listener listener;
        private LibraryItem item;

        Holder(View view, ImageLoader images, JellyfinClient client, Listener listener) {
            super(view);
            this.poster = view.findViewById(R.id.poster);
            this.marker = view.findViewById(R.id.marker);
            this.images = images;
            this.client = client;
            this.listener = listener;
            view.setOnFocusChangeListener(new FocusChange());
            view.setOnClickListener(new Click());
            view.setOnKeyListener(new Key());
        }

        void bind(LibraryItem item) {
            this.item = item;
            images.into(poster, client.imageUrl(item.id, "Primary", 240));
            applyFocus(itemView.hasFocus());
        }

        private void applyFocus(boolean hasFocus) {
            poster.setAlpha(hasFocus ? 1f : DIMMED);
            marker.setVisibility(hasFocus ? View.VISIBLE : View.INVISIBLE);
        }

        private final class FocusChange implements View.OnFocusChangeListener {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                applyFocus(hasFocus);
                if (hasFocus && item != null) {
                    listener.onPosterFocused(item);
                }
            }
        }

        private final class Click implements View.OnClickListener {
            @Override
            public void onClick(View view) {
                if (item != null) {
                    listener.onPosterChosen(item);
                }
            }
        }

        private final class Key implements View.OnKeyListener {
            @Override
            public boolean onKey(View view, int keyCode, KeyEvent event) {
                if (event.getAction() != KeyEvent.ACTION_DOWN) {
                    return false;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                    listener.onPosterLeaveUp();
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    listener.onPosterLeaveDown();
                    return true;
                }
                if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY
                        || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                    if (item != null) {
                        listener.onPosterChosen(item);
                    }
                    return true;
                }
                return false;
            }
        }
    }
}
