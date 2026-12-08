# Adblockify

The Android version of the desktop extension `Adblockify`
(`spicetify/modules`, artifact `adblock`, source `rxri/spicetify-extensions/adblock`), for Spotify
**9.2.4.2644**, ARM64. It is off by default and **has not been built or run on a device**.

## What the desktop extension does, and what carries over

Adblockify lives in Spotify's web layer. It calls `Spicetify.Platform.AdManagers` and disables each
manager (`audio`, `billboard`, `embeddedAd`, `leaderboard`, `sponsoredPlaylist`, `inStreamApi`,
`vto`), overrides the Esperanto product state with `putOverridesValues({ads: "0", catalogue:
"premium", product: "premium", type: "premium"})`, adds fake playtime through
`sp://ads/v1/testing/playtime`, and clears slots through `adsCoreConnector.clearSlot`. It also hides
upsell UI with a stylesheet.

None of those objects exist on Android. No desktop code is ported. What is ported is the promise:

| Desktop Adblockify | Android, in this patch |
| --- | --- |
| `billboard`, `leaderboard`, `sponsoredPlaylist` managers disabled | `Hide Home and Browse ads` filters Home and Browse sections |
| `vto` and `embeddedAd` managers disabled | `Hide player ad cards` filters Now Playing cards and ad pages |
| `clearSlot`, `updateAdServerEndpoint` | `Block ad slot requests` answers slot requests with "no ad" |
| Product state overridden to `premium` | **Not ported.** It is a server-side product state; overriding it locally is what Spotify flags. |
| Fake playtime `-1e11` | **Not ported.** It is an Esperanto request, and it is an account-level change. |
| Upsell UI hidden by CSS | **Not ported.** Android has no CSS layer. `Hide Premium tab` hides the tab, not popups. |

## How it is built

`AdblockifyPatch` installs the three patches above and adds one switch over them. It inserts **no
dex hooks of its own**. Every hook stays in the patch that pins and verifies it, so this patch applies
on exactly the builds those three accept.

`Adblockify.setEnabled(on)` writes all three underlying settings at once, so the Home filter, the
Now Playing filter and the slot requests always agree. The individual switches still work; turning
one off by hand leaves Adblockify on, and turning Adblockify on puts all three back on.

Adblockify is `default = false`. Enable it in Expert mode, or it is not installed.

## Tested and not tested

Tested:

- `AdblockifyTest`, which checks that the master switch drives all three settings and that a single
  switch turned off afterwards is respected.
- Everything the three underlying patches already verify: the class shapes and the
  `scripts/verify_ad_slots.py` dex checks.

Not tested, because this repository's build needs Gradle dependencies and an Android SDK:

- Compiling `AdblockifyPatch.kt`, `Adblockify.java` and the test.
- Applying the patch with Morphe Manager or the CLI.
- Everything on a device: startup, Home, Browse, Now Playing, track changes, background playback, and
  whether ads actually stop.

## Limitations

- **In-stream audio ads may still play.** Java code requests only some slots; in-stream ads are
  largely decided natively and on Spotify's servers. Nothing here changes either.
- **It does not make the account premium.** Forced shuffle, queue limits, downloads and Very High
  quality are unchanged. That is also true of the desktop extension.
- It does not work on any other Spotify version. The class names are obfuscated per build.
- Blocking ads violates Spotify's terms of service. Use it at your own risk.
