# Freeze Dance (Android)

[![Build](https://github.com/zanderman12/freezedance/actions/workflows/build.yml/badge.svg)](https://github.com/zanderman12/freezedance/actions/workflows/build.yml)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20me%20a%20coffee-support%20the%20developer-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/alexcates)

Start music in Spotify (or any music app), open Freeze Dance, tap **Start**. The app pauses and
resumes the music at random times. When the music stops, everyone freezes.

## How it controls the music

The app sends the system **media play/pause key events**, the same signal a Bluetooth headset
button sends (`AudioManager.dispatchMediaKeyEvent`). That means:

- no Spotify login, no Spotify developer account, no API quotas
- works with Spotify Free and Premium, and with other music apps too
- the app uses no network access and collects no data

The command goes to whichever app played media most recently, so users should start their music
first. The home screen shows whether music is playing, and the game shows a warning if pressing
play didn't start any audio.

## Features (v1)

- Easy / Medium / Hard presets, or custom min/max dance and freeze times
- Full-screen DANCE / FREEZE colors, plus vibration on each change
- Optional 3-2-1 countdown
- Session length: until stopped, N minutes, or N freezes
- "Freeze now" / "Dance now" manual override button
- The screen stays on during a game. Leaving the app ends the game and pauses the music.
- "Support the developer" tip jar using Google Play Billing, behind an adult check

## Project layout

```
app/src/main/java/com/freezedance/app/
  game/      GameConfig, GameRules (pure timing logic), SessionRunner (the game loop), SettingsStore
  music/     MediaKeyMusicController, VibratorHaptics
  billing/   TipJar (Play Billing, consumable tips)
  ui/        Compose screens: Home, Game, Support (with adult check), About
app/src/test/  unit tests for the timing rules and game loop
```

## Building

GitHub Actions (`.github/workflows/build.yml`) runs the unit tests and builds a debug APK
on every push to `main` and on every pull request. Download the APK from the run's **Artifacts** section
and install it on a phone (allow "install unknown apps" for your browser or file manager).

Locally, with Android Studio or the Android SDK installed:

```
./gradlew testDebugUnitTest assembleDebug
```

## Before publishing to Google Play

1. **Pick the final application ID** in `app/build.gradle.kts` (currently `com.freezedance.app`).
   It can never change after the first upload.
2. **Create a signing key** and an upload build: Android Studio → Build → Generate Signed App Bundle.
   Keep the key safe and out of git (`*.jks` is already ignored).
3. **Play Console → create the app**, then fill in:
   - *Target audience and content*: include the kids' age groups. This enrolls the app in the
     **Families policy** (stricter review). The app is built for it: no ads, no analytics,
     no data collection, and purchases sit behind an adult check.
   - *Data safety*: "No data collected or shared."
   - *Privacy policy URL*: host `PRIVACY.md` somewhere public (for example GitHub Pages) and link it.
4. **Tips** (optional): set up a payments profile (merchant account), then under
   *Monetize → Products → In-app products* create three **consumable** products with IDs
   `tip_small`, `tip_medium`, `tip_large` (for example "Small coffee" $1.99, "Big coffee" $4.99,
   "Coffee and cake" $9.99). Tips only show up in copies installed from Play, including the
   internal testing track. Debug APKs show "Tips aren't available".
5. Upload to **Internal testing** first, try it on a real phone with Spotify, then promote it.

## Known limitations

- If another app (a video, a game) played audio more recently than Spotify, the media keys
  control that app instead.
- If Spotify has been closed by the system, "play" may not wake it. The in-game warning covers this.
- Spotify takes about a quarter-second to resume after "play".

## Support the developer

Freeze Dance is free, with no ads. If your family enjoys it, you can
[buy me a coffee](https://buymeacoffee.com/alexcates). Thank you! ☕
