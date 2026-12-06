<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="84" alt="Status Bar Lyric icon">

# 🎵 Status Bar Lyric

### Synced & word-by-word karaoke lyrics, right in your Android status bar.

An **Xposed / LSPosed module** for **Android 11+** (`minSdk 30`, `targetSdk 36`) that replaces the status bar clock with live synced lyrics while music plays. Works directly with **Spotify**, **YouTube Music**, and **YouTube Music ReVanced**, with **no companion app, no notification access, and no background service**.

[![Latest release](https://img.shields.io/github/v/release/afrizz19/io.github.afrizz19.statusbarlyric?style=for-the-badge&color=1db954)](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/afrizz19/io.github.afrizz19.statusbarlyric/total?style=for-the-badge&color=2ea44f)](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/afrizz19/io.github.afrizz19.statusbarlyric/build.yml?branch=master&style=for-the-badge)](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/actions/workflows/build.yml)
[![Android 11+ (API 30+)](https://img.shields.io/badge/Android-11%2B%20%28API%2030%2B%29-3ddc84?style=for-the-badge&logo=android&logoColor=white)](#-requirements)
[![LSPosed Repo](https://img.shields.io/badge/LSPosed-Repo-blue?style=for-the-badge)](https://github.com/Xposed-Modules-Repo/io.github.afrizz19.statusbarlyric)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue?style=for-the-badge)](#-license)
[![Issues](https://img.shields.io/github/issues/afrizz19/io.github.afrizz19.statusbarlyric?style=for-the-badge)](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues)

[**⬇️ Download**](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/latest) · [**📦 Xposed Repo**](https://github.com/Xposed-Modules-Repo/io.github.afrizz19.statusbarlyric) · [**✨ Features**](#-features) · [**🛠 Setup**](#-setup) · [**🐛 Report a bug**](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new) · [**💡 Request a feature**](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new)

<!-- Add a screenshot or GIF here, it is the best way to attract people:
<img src="docs/preview.gif" width="600" alt="Status Bar Lyric preview"> -->

</div>

---

## 🚧 Work in progress

This project is **still under active development**. Things may break, some ROMs may not work yet, and some songs may sync badly.

**If you see a problem or have an idea, please [open an issue](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new).** Every report helps, especially:

- 🐛 **Bugs**: lyrics out of sync, the clock not coming back, crashes in SystemUI
- 📱 **ROM / device compatibility**: tell me your device, ROM and Android version
- 💡 **Feature requests**: new players, styling options, anything you'd like to see
- 🎶 **Wrong or missing lyrics**: include the song title and artist

> **Tip:** when reporting a bug, attach your LSPosed log and say which player you used (Spotify, YouTube Music, or ReVanced). It makes fixing it much faster.

Pull requests are welcome too. ⭐ Star the repo if you like it, it helps other people find it!

---

## ✨ Features

|                                                  |                                                                                     |
| ------------------------------------------------ | ----------------------------------------------------------------------------------- |
| 🎤 **Synced lyrics**                             | Replaces the status bar clock while a line is active and restores it when stopped   |
| 🎼 **Line or karaoke mode**                      | Per-word karaoke highlighting with an optional frame-rate **Smooth sweep**          |
| 🎧 **Spotify, YouTube Music, YT Music ReVanced** | Reads active `MediaSession` metadata directly inside SystemUI                       |
| 📐 **Two-row or marquee layout**                 | Balanced two-row word wrap or smooth horizontal **Marquee long lines** scrolling    |
| ↔️ **Custom max width**                          | Adjustable **20 %–80 %** screen width cap for Dynamic Islands & camera cutouts      |
| 🔒 **Disable on lock screen**                    | Optional toggle keeps the regular clock visible while the device is locked          |
| 🎞 **Animated transitions**                      | Lines cross-fade upward and slide in smoothly from below (160 ms)                   |
| 🎨 **Fully styleable**                           | Clock-following or custom `#RRGGBB` / `#AARRGGBB` colour, shadow, outline & preview |
| ⏱ **Sync offset**                                | ±1500 ms (50 ms steps) to compensate for Bluetooth or audio pipeline latency        |
| ⚡ **Live changes**                              | Settings apply within 1 second, with no reboot and no SystemUI restart              |

---

## 📋 Requirements

- A **rooted** Android device with **LSPosed** (`xposedminversion 93`; developed on KernelSU + `zygisk_lsposed`)
- **Android 11+** (`minSdk 30`, `targetSdk 36`)
- A supported player: **Spotify**, **YouTube Music**, or **YouTube Music ReVanced**

That's it. No SuperLyric, no notification listener permission, and no separate renderer app.

---

## 🛠 Setup

1. **Download & install the APK** from [GitHub Releases](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/latest) or via LSPosed Manager's **Repository** tab ([Xposed-Modules-Repo](https://github.com/Xposed-Modules-Repo/io.github.afrizz19.statusbarlyric)).
2. Open **LSPosed → Modules → Status Bar Lyric**, enable the module, and make sure **System UI** (`com.android.systemui`) is ticked in its scope.
3. **Reboot** (or soft-restart SystemUI) so the hook loads.
4. **Open the Status Bar Lyric app once** (this creates the `xposedsharedprefs` settings file and verifies activation), then play a song in Spotify, YouTube Music, or YT Music ReVanced.

> **Updating between sources:** Android requires matching signatures for in-place updates. Stick with releases from the same channel/signing key (or uninstall before switching).

<details>
<summary><b>Using your own lyrics API mirror</b></summary>

The default base URL is `https://api.lrcmux.dev`. To override it at build time without touching code, add this to `local.properties`:

```properties
lrcmuxBaseUrl=https://your-lrcmux-mirror.example.com
```

The client calls `{base}/get?artist=<artist>&title=<title>&level=word&format=json` (plus optional `album` and `duration` parameters).

</details>

---

## ⚙️ How it works

Everything runs **inside the SystemUI process**. SystemUI already holds `MEDIA_CONTENT_CONTROL` and `INTERNET`, so the module can read active media sessions **without notification-listener access** and fetch lyrics directly.

```
                    ┌──────────────────────── SystemUI process ────────────────────────┐
 ┌────────────────┐ │  MediaSessionReader ──▶ LrcMuxApiClient ──▶ LyricSyncEngine ──┐   │
 │ Spotify /      │─┼─▶ (getActiveSessions)     GET lrcmux.dev     active line      │   │
 │ YT Music       │ │                                                               ▼   │
 └────────────────┘ │                                    LyricView (status bar)     ✦   │
                    └──────────────────────────────────────────────────────────────────┘
```

1. `SystemUiLyricHook` hooks `Clock.onAttachedToWindow` and injects a `LyricView` next to the status bar `clock`.
2. `LyricController` ticks every **100 ms** while `MediaSessionReader` polls the active media session every **500 ms** (reading title, artist, album, duration, position, speed, and play state).
3. On a track change, lyrics are fetched from lrcmux on a background thread (line and word timings when available).
4. `LyricSyncEngine` binary-searches the active line for the current extrapolated playback position.
5. The line is rendered in place of the clock, and the clock returns automatically once playback pauses or stops.

<details>
<summary><b>🎨 Rendering & layout details</b></summary>

- **Line / per-word (karaoke) mode:** In word mode (`Per-word (karaoke)`), the sung portion draws in the lyric colour while the unsung portion draws in a dimmed alpha (default `0.45`, adjustable `0.1–0.9`) or explicit colour. `WordProgressResolver` converts playback position into a fractional character offset that clips the highlight. Enabling **Smooth sweep** interpolates frame-by-frame at display refresh rate between ticks. Tracks without word timings fall back cleanly to plain line rendering.
- **Bilingual lyrics:** `TranslationFilter` strips interleaved Chinese translation lines returned by some sources so status bar text doesn't flicker between languages.
- **Animated transitions:** Line changes cross-fade upward and slide in from below (160 ms fade, 5 dp slide).
- **Two rows or marquee on overflow:**
  - By default, overflowing lines split at the word boundary (`balancedSplit`) that keeps the two rows most balanced at the clock's text size (scaling down only if two rows wouldn't fit the status bar height, and ellipsizing if even two rows overflow).
  - With **Marquee long lines** enabled, overflowing lines stay single-row with horizontal edge fade and scroll smoothly to the left (`40 dp/s`).
- **Max width (20 %–80 %, default 62 %):** Caps width as a percentage of screen width so lyrics avoid Dynamic Islands, camera punch-holes, or clipping status bar icons.

</details>

<details>
<summary><b>⏱ Sync details</b></summary>

Playback position is extrapolated from the media session's last `PlaybackState` sample. Two things get in the way, and both are handled:

- **Apps that lie about the position:** YouTube Music (including ReVanced) sometimes republishes `position=0` mid-song while moving `lastPositionUpdateTime` to _now_. Taken at face value, the lyric would jump back to an early line. `MediaSessionReader` keeps its own anchor and ignores near-zero (`<= 1500 ms`) reports once playback is already past `5000 ms`. A genuine backwards seek reports where it landed, so it's still honoured.
- **Audio & Bluetooth latency:** External delay can't be measured inside SystemUI, so there's a **Sync offset** slider (**−1500 ms to +1500 ms** in 50 ms steps). Positive values show lines earlier; Bluetooth headphones typically need **+150 to +300 ms**.

`LyricController` re-evaluates the active line every **100 ms**, polls the media binder every **500 ms**, and honours `PlaybackState.playbackSpeed` so speed changes don't drift.

</details>

<details>
<summary><b>🖌 Colour, shadow and outline</b></summary>

- **Colour:** **Follow the clock colour** (default: tracks light/dark status bar icons), 10 preset swatches, or a custom `#RGB` / `#RRGGBB` / `#AARRGGBB` field, shown in a live status bar preview strip.
- **Shadow:** Toggle, custom colour, blur radius (dp), and X/Y offset (dp).
- **Outline:** Toggle, custom colour, and stroke thickness (dp), drawn beneath the fill pass for legibility over busy wallpapers.

Settings are stored via LSPosed's `xposedsharedprefs` (`lyric_settings`) and checked by `HookPrefs` at most once per second, so **changes apply live** without restarting SystemUI.

</details>

---

## 🔨 Building

Prerequisites: **JDK 21** and the Android SDK with **API 36**. Ensure `local.properties` points to a valid `sdk.dir`.

```bash
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK
./gradlew testDebugUnitTest    # unit tests (API parser, sync engine, prefs, slot policy, word timing)
```

Local APK output: `app/build/outputs/apk/<variant>/StatusBarLyric16-<versionName>(<versionCode>)-<variant>.apk` (e.g. `StatusBarLyric16-1.1.0(2)-release.apk`; GitHub Releases normalizes parentheses to dots).

<details>
<summary><b>Signing and publishing a release</b></summary>

Without a keystore, `assembleRelease` signs with the debug key. To use your own, add this to `local.properties` (git-ignored):

```properties
androidStoreFile=/path/to/keystore.jks
androidStorePassword=...
androidKeyAlias=...
androidKeyPassword=...
```

> Keep signing with the **same key** across releases. Android only allows updating an installed app with an APK signed by the same key.

</details>

---

## 🗂 Project layout

```
app/src/main/kotlin/io/github/afrizz19/statusbarlyric/
├── xposed/   SystemUiLyricHook.kt     LSPosed entry; hooks SystemUI Clock & injects LyricView
│             LyricController.kt       100 ms tick / 500 ms session poll: read → fetch → render
│             LyricView.kt             Status bar TextView (fade/slide, 2-row/marquee, karaoke)
│             SlotPolicy.kt            Pure slot visibility & sync state decisions
│             HookPrefs.kt             Reads XSharedPreferences inside SystemUI (1 s throttle)
├── api/      LrcMuxApiClient.kt       HttpURLConnection + org.json client (no OkHttp)
│             LyricsRepository.kt      Applies TranslationFilter on fetched results
│             LyricsModels.kt          Data models (LyricsResult, SyncedLine, TimedWord)
│             TranslationFilter.kt     Strips interleaved Chinese translation lines
├── media/    MediaSessionReader.kt    Active MediaSession reader with bogus-rewind protection
│             TrackInfo.kt             Track snapshot, speed extrapolation & supported packages
├── prefs/    LyricPrefs.kt            Shared settings model, defaults, clamp helpers & hex parser
├── sync/     LyricSyncEngine.kt       Binary-search active line lookup
│             WordProgressResolver.kt  Per-word fractional character offset & smooth interpolation
│             WordTimingSynthesizer.kt Heuristic character-weighted word timings (unused at runtime)
└── ui/       MainActivity.kt          Jetpack Compose setup, live preview & style settings UI
```

> **Why no OkHttp / kotlinx-serialization?** Networking runs inside the **SystemUI** process, so runtime code uses only Android framework classes (`HttpURLConnection`, `org.json`) to avoid injecting third-party libraries into SystemUI. Please keep that rule in pull requests.

---

## ⚠️ Known limitations

- **Position accuracy:** Position is extrapolated between `PlaybackState` samples assuming steady playback speed. Accurate for line-level and most word-level sync.
- **Unsynced tracks:** If lrcmux returns nothing, or the track is instrumental, no lyric is shown (logged only).
- **Word-level karaoke** requires word timings from lrcmux. Tracks without them show as a plain line. `WordTimingSynthesizer` can approximate word windows by character weight, but it is **not wired into the renderer yet**.
- **Supported players:** Currently scoped to Spotify, YouTube Music, and YouTube Music ReVanced (`TrackInfo.SUPPORTED_PACKAGES`).
- **ROM compatibility:** The hook looks for `Clock` in `com.android.systemui.statusbar.policy` and `com.android.systemui.statusbar.views`. Heavily customized ROMs may need another class added to `CLOCK_CLASSES`. [Open an issue](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new) with your ROM and LSPosed log and I'll look into it.
- **Legality:** Make sure your lyrics API usage complies with the source's terms.

---

## 🤝 Contributing

1. Found a bug or have an idea? [Open an issue](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new).
2. Want to fix it yourself? Fork the repo, create a branch, run `./gradlew testDebugUnitTest`, and open a pull request.

## 📄 License

Released under the **GPL-3.0** license. See [LICENSE](LICENSE).
