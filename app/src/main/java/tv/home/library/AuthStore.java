package tv.home.library;

import android.content.Context;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class AuthStore {
    final String url;
    final String token;

    AuthStore(String url, String token) {
        this.url = url;
        this.token = token;
    }

    static AuthStore fromAssets(Context context) {
        try (InputStream input = context.getAssets().open("server.json")) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[1024];
            int read;
            while ((read = input.read(chunk)) > 0) {
                buffer.write(chunk, 0, read);
            }
            JSONObject json = new JSONObject(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            String url = json.getString("url");
            String token = json.getString("token");
            if (url.endsWith("/")) {
                url = url.substring(0, url.length() - 1);
            }
            return new AuthStore(url, token);
        } catch (Exception error) {
            return null;
        }
    }

    String authorization() {
        return "MediaBrowser Client=\"LibraryHome\", Device=\"TCL\", DeviceId=\"library-home\", Version=\"0.1\", Token=\""
                + token + "\"";
    }
}
