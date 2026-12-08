package app.spicetify.extension.spotify.ads;

import app.spicetify.extension.spotify.settings.PatchSettings;

/**
 * The one switch the "Adblockify" patch adds over the three ad patches it installs.
 * <p>
 * The desktop Adblockify extension has a single on/off state and disables every ad manager from it.
 * This class does the same on Android: {@link #setEnabled} writes all three underlying settings, so
 * the Home and Browse filter, the Now Playing filter and the ad slot requests always agree.
 * <p>
 * The individual switches in Spicetify settings still work. Turning one off by hand leaves the
 * Adblockify switch on, and turning Adblockify on again puts all three back on, which is what a
 * master switch should do.
 */
public final class Adblockify {
    private Adblockify() {}

    /** Whether the Adblockify switch is on. Read on every ad decision, so changing it needs no restart. */
    public static boolean enabled() {
        return PatchSettings.adblockifyEnabled();
    }

    /**
     * Turns the whole set on or off, and records the switch itself. Home and Browse ads are read at
     * startup, so Spicetify settings asks for a restart after this.
     */
    public static void setEnabled(boolean on) {
        PatchSettings.setAdblockifyEnabled(on);
        PatchSettings.setHideBrandAdsEnabled(on);
        PatchSettings.setHidePlayerAdCardsEnabled(on);
        PatchSettings.setBlockAdSlotsEnabled(on);
    }
}
