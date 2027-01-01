package local.db52c7.hdmiboot;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

public final class BootReceiver extends BroadcastReceiver {
    private static final String VERIFY = "local.db52c7.hdmiboot.VERIFY";

    @Override public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        long now = SystemClock.elapsedRealtime();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            // Allow the vendor receiver to finish its HPD-based reset. Use a
            // non-waking alarm so the app can be reclaimed between checks.
            schedule(context, 1, now + 12000);
            if (now < 68000) schedule(context, 2, 90000);
            Route.check(context, "BOOT_COMPLETED");
        } else if (VERIFY.equals(action)) {
            long due = intent.getLongExtra("due", 0);
            if (now >= due && now - due < 60000) {
                Route.check(context, "verify" + intent.getIntExtra("number", 0));
            } else {
                Log.i(Route.TAG, "skip stale alarm elapsedMs=" + now);
            }
        }
    }

    private static void schedule(Context context, int number, long due) {
        Intent check = new Intent(context, BootReceiver.class).setAction(VERIFY)
                .putExtra("due", due).putExtra("number", number);
        PendingIntent token = PendingIntent.getBroadcast(context, number, check,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            context.getSystemService(AlarmManager.class).setExact(
                    AlarmManager.ELAPSED_REALTIME, due, token);
            Log.i(Route.TAG, "scheduled verify" + number + " dueMs=" + due);
        } catch (RuntimeException e) {
            Log.e(Route.TAG, "alarm unavailable", e);
        }
    }
}
