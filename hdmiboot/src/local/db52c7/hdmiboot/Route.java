package local.db52c7.hdmiboot;

import android.content.Context;
import android.media.AudioManager;
import android.os.SystemClock;
import android.util.Log;

final class Route {
    static final String TAG = "DB52HDMI";
    private static final String KEY = "audio_devices_out_active";
    private static final String TARGET = "AUDIO_CODEC,AUDIO_HDMI";

    // The Allwinner HAL may present a value as a key with an empty value ("...=").
    static boolean codecOnly(String raw) {
        if (raw == null) return false;
        String value = raw.trim();
        if (value.startsWith(KEY + "=")) value = value.substring(KEY.length() + 1);
        if (value.endsWith(";")) value = value.substring(0, value.length() - 1);
        if (value.endsWith("=")) value = value.substring(0, value.length() - 1);
        for (String part : value.split(",", -1)) {
            if (!"AUDIO_CODEC".equals(part.trim())) return false;
        }
        return true;
    }

    static void check(Context context, String reason) {
        String prefix = reason + " elapsedMs=" + SystemClock.elapsedRealtime();
        try {
            AudioManager audio = context.getApplicationContext().getSystemService(AudioManager.class);
            String before = audio.getParameters(KEY);
            if (!codecOnly(before)) {
                Log.i(TAG, prefix + " keep route=[" + before + "]");
                return;
            }
            audio.setParameters(KEY + "=" + TARGET);
            Log.i(TAG, prefix + " set before=[" + before + "] after=[" + audio.getParameters(KEY) + "]");
        } catch (RuntimeException e) {
            Log.e(TAG, prefix + " audio unavailable", e);
        }
    }
}
