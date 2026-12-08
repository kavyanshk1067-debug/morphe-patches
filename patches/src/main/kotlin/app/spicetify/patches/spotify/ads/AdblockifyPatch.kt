package app.spicetify.patches.spotify.ads

import app.morphe.patcher.patch.bytecodePatch
import app.spicetify.patches.spotify.settings.enableSetting
import app.spicetify.patches.spotify.settings.settingsPatch
import app.spicetify.patches.spotify.spotifyCompatibility

/**
 * Adblockify, the Android version of the desktop extension `spicetify/modules` publishes as `adblock`.
 *
 * The desktop extension works in Spotify's web layer: it calls
 * `Spicetify.Platform.AdManagers.audio.disable()` and the other ad managers, overrides the Apache
 * Esperanto product state with `putOverridesValues({ads: "0", product: "premium"})`, and clears each
 * slot through `adsCoreConnector.clearSlot`. None of those objects exist on Android, so no desktop
 * code is ported. What is ported is the outcome the extension promises: no ads between songs and in
 * the UI.
 *
 * The reachable Android equivalent of that outcome is the three ad patches this repository already
 * pins to verified Spotify 9.2.4.2644 bytecode:
 *
 * - [brandAdsPatch] drops the image and video brand-ad sections from Home and Browse, the desktop
 *   extension's `billboard`, `leaderboard` and `sponsoredPlaylist` managers.
 * - [playerAdCardsPatch] drops the brand-ad cards and embedded ad pages in Now Playing, its `vto`
 *   and `embeddedAd` managers.
 * - [adSlotsPatch] answers Spotify's ad slot requests with "no ad" without contacting the ad
 *   service, the closest Android form of `clearSlot` and `updateAdServerEndpoint`.
 *
 * This patch installs all three and adds one switch over them, `Adblockify`, so a user can turn the
 * whole set on or off at once. It installs no dex hooks of its own: each hook stays in the patch
 * that verifies it, which is why this one can be trusted to apply on any build the others accept.
 *
 * Not ported, because Android has no equivalent: overriding the product state to `premium`, fake
 * playtime, and hiding upsell UI with CSS. See ADBLOCKIFY.md.
 */
@Suppress("unused")
val adblockifyPatch = bytecodePatch(
    name = "Adblockify",
    description = "Blocks ads the way the desktop Adblockify extension does: no ad slot requests, and no " +
        "brand-ad sections on Home and Browse or ad cards in Now Playing, behind one switch. Does not change " +
        "your subscription or hide upsell popups, and in-stream audio ads are decided on Spotify's servers, so " +
        "they may still play. Experimental.",
    default = false,
) {
    compatibleWith(spotifyCompatibility)

    // Each of these already depends on settingsPatch, so it runs once.
    dependsOn(brandAdsPatch)
    dependsOn(playerAdCardsPatch)
    dependsOn(adSlotsPatch)
    dependsOn(settingsPatch)

    execute {
        // Lists the Adblockify switch in Spicetify settings. The three patches above have already
        // turned on their own entries, so nothing else has to be enabled here.
        enableSetting("adblockify")
    }
}
