package local.db52c7.hdmiboot;

/** JVM-only checks of vendor parameter formatting. No device or route changes. */
public final class RouteTest {
    public static void main(String[] args) {
        for (String value : new String[]{"AUDIO_CODEC=", "AUDIO_CODEC", "AUDIO_CODEC,AUDIO_CODEC=",
                "audio_devices_out_active=AUDIO_CODEC;", " AUDIO_CODEC=; "}) {
            if (!Route.codecOnly(value)) throw new AssertionError(value);
        }
        for (String value : new String[]{null, "", "=", "unknown", "AUDIO_HDMI",
                "AUDIO_CODEC,AUDIO_HDMI=", "AUDIO_CODEC,AUDIO_SPDIF", "AUDIO_CODEC,",
                "audio_devices_out_active=AUDIO_CODEC,AUDIO_HDMI;"}) {
            if (Route.codecOnly(value)) throw new AssertionError(value);
        }
        System.out.println("Route checks passed");
    }
}
