package tv.home.library;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

final class HeroCrop {
    static final float ZOOM = 1.36f;

    static float scale(int parentWidth, int parentHeight, int contentWidth, int contentHeight) {
        float cover = Math.max(
                parentWidth / (float) contentWidth,
                parentHeight / (float) contentHeight);
        return cover * ZOOM;
    }

    static int scaledWidth(int parentWidth, int parentHeight, int contentWidth, int contentHeight) {
        float scale = scale(parentWidth, parentHeight, contentWidth, contentHeight);
        return Math.round(contentWidth * scale);
    }

    static int scaledHeight(int parentWidth, int parentHeight, int contentWidth, int contentHeight) {
        float scale = scale(parentWidth, parentHeight, contentWidth, contentHeight);
        return Math.round(contentHeight * scale);
    }

    static int gravity() {
        return Gravity.END | Gravity.CENTER_VERTICAL;
    }

    static void apply(View view, int parentWidth, int parentHeight, int contentWidth, int contentHeight) {
        if (parentWidth <= 0 || parentHeight <= 0 || contentWidth <= 0 || contentHeight <= 0) {
            return;
        }
        int width = scaledWidth(parentWidth, parentHeight, contentWidth, contentHeight);
        int height = scaledHeight(parentWidth, parentHeight, contentWidth, contentHeight);
        int gravity = gravity();
        FrameLayout.LayoutParams current = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (current != null
                && current.width == width
                && current.height == height
                && current.gravity == gravity) {
            return;
        }
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        params.gravity = gravity;
        view.setLayoutParams(params);
    }

    static void applyCover(View view, int parentWidth, int parentHeight) {
        apply(view, parentWidth, parentHeight, parentWidth, parentHeight);
    }
}
