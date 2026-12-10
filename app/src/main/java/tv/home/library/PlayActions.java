package tv.home.library;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

final class PlayActions {
    private PlayActions() {
    }

    static void play(Context context, String itemId) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(PlayUri.play(itemId)));
        intent.setPackage("com.github.damontecres.wholphin");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    static void view(Context context, String itemId) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(PlayUri.view(itemId)));
        intent.setPackage("com.github.damontecres.wholphin");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    static void openPackage(Context context, String packageName) {
        Intent launch = context.getPackageManager().getLeanbackLaunchIntentForPackage(packageName);
        if (launch == null) {
            launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
        }
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(launch);
        }
    }

    static void openSettings(Context context) {
        Intent leanback = context.getPackageManager().getLeanbackLaunchIntentForPackage("com.android.tv.settings");
        if (leanback != null) {
            leanback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(leanback);
            return;
        }
        Intent settings = new Intent(Settings.ACTION_SETTINGS);
        settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(settings);
        } catch (ActivityNotFoundException ignored) {
        }
    }
}
