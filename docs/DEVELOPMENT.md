# Developer notes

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

## Known limitations

- If another app (a video, a game) played audio more recently than Spotify, the media keys
  control that app instead.
- If Spotify has been closed by the system, "play" may not wake it. The in-game warning covers this.
- Spotify takes about a quarter-second to resume after "play".


## Making a release

Releases are built by `.github/workflows/release.yml` whenever a tag starting with `v` is pushed:

1. Bump `versionCode` (by 1) and `versionName` in `app/build.gradle.kts` and commit.
2. Tag and push: `git tag v1.0.1 && git push origin v1.0.1`
3. The workflow runs the tests, builds a signed release APK and publishes it on the
   [Releases](https://github.com/zanderman12/freezedance/releases) page as `FreezeDance-v1.0.1.apk`.

### Signing key

Android only installs an update over an existing app if both are signed with the **same key**,
so releases must always use one permanent key. The workflow reads it from these repository
secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | the keystore file, base64-encoded (`base64 -w0 release.jks`) |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password |

Create the keystore once:

```
keytool -genkeypair -v -keystore release.jks -alias freezedance -keyalg RSA -keysize 4096 -validity 10000
```

Back up `release.jks` and its passwords somewhere safe, outside this repository. If they're lost,
existing users can't update without uninstalling. Without the secrets, the workflow falls back to
a temporary debug key and prints a warning.
