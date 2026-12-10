package tv.home.library;

final class AdvanceTimer {
    static final long DURATION_MS = 18000L;
    static final long TICK_MS = 50L;

    private long elapsed;

    void reset() {
        elapsed = 0L;
    }

    boolean tick(long deltaMs) {
        elapsed += deltaMs;
        return elapsed >= DURATION_MS;
    }

    float progress() {
        if (elapsed <= 0L) {
            return 0f;
        }
        if (elapsed >= DURATION_MS) {
            return 1f;
        }
        return elapsed / (float) DURATION_MS;
    }

    static boolean advanceOnPreviewError() {
        return false;
    }
}
