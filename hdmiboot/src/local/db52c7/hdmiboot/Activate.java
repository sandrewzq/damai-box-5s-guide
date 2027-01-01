package local.db52c7.hdmiboot;

import android.app.Activity;
import android.os.Bundle;

/** Explicit shell activation after installation. Never opens another app. */
public final class Activate extends Activity {
    @Override protected void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        try {
            Route.check(this, "activate");
        } finally {
            finish();
        }
    }
}
