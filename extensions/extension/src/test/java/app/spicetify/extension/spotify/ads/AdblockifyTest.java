package app.spicetify.extension.spotify.ads;

import app.spicetify.extension.spotify.settings.PatchSettings;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AdblockifyTest {
    @Before public void initialize() {
        var app = RuntimeEnvironment.getApplication();
        app.deleteSharedPreferences("spicetify_patch_settings");
        PatchSettings.initialize(app);
    }

    @Test public void isOnWhenThePatchIsFreshlyInstalled() {
        assertTrue(Adblockify.enabled());
    }

    @Test public void turningItOffTurnsTheThreeUnderlyingSettingsOff() {
        Adblockify.setEnabled(false);
        assertFalse(Adblockify.enabled());
        assertFalse(PatchSettings.hideBrandAdsEnabled());
        assertFalse(PatchSettings.hidePlayerAdCardsEnabled());
        assertFalse(PatchSettings.blockAdSlotsEnabled());
    }

    @Test public void turningItOnTurnsTheThreeUnderlyingSettingsOn() {
        Adblockify.setEnabled(false);
        Adblockify.setEnabled(true);
        assertTrue(Adblockify.enabled());
        assertTrue(PatchSettings.hideBrandAdsEnabled());
        assertTrue(PatchSettings.hidePlayerAdCardsEnabled());
        assertTrue(PatchSettings.blockAdSlotsEnabled());
    }

    @Test public void oneSwitchNeverOverridesAnotherAfterwards() {
        Adblockify.setEnabled(true);
        PatchSettings.setBlockAdSlotsEnabled(false);
        assertTrue(Adblockify.enabled());
        assertFalse(PatchSettings.blockAdSlotsEnabled());
        assertFalse(AdSlots.suppress("preroll", "now"));
        Adblockify.setEnabled(true);
        assertTrue(AdSlots.suppress("preroll", "now"));
    }
}
