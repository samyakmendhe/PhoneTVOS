# Phone TV OS

**Turn any normal HDMI TV into a Smart TV using an Android smartphone.**

Phone TV OS is a Kotlin + Jetpack Compose Android application that detects external HDMI / USB-C DisplayPort Alt Mode displays via Android's `DisplayManager` API and presents a dedicated **10-foot Android TV-style launcher** on the television using the `Presentation` API — while the smartphone turns into a **virtual D-pad remote and swipe touchpad**.

---

## Features

1. **Dedicated External Display Architecture (`DisplayManager` + `Presentation`)**
   - Automatically detects HDMI / USB-C / wireless external displays and hot-plug events (connect / disconnect / mode change).
   - Inspects actual display capabilities: resolution (`720p`, `1080p`, `1440p`, `4K`), refresh rate, HDR support, and supported display modes.
   - Gracefully handles HDMI unplugging and reconnecting without crashing.
   - Includes a **Fullscreen Landscape TV Preview Mode** so you can test and use the entire TV UI even when no HDMI cable is attached.

2. **Smart TV Home Dashboard (10-Foot UI)**
   - Dark, minimal Google TV / Android TV aesthetic with ambient radial-glow wallpapers and smooth spring focus animations.
   - Live clock and date, optional **Open-Meteo weather chip** (disabled by default, no API key required, stays hidden when offline), quick shortcut dock, installed apps row, recently used apps row, and continue-watching local media row.
   - Custom wallpaper support: 5 built-in ambient gradient presets + system image picker for any custom wallpaper.

3. **Real Installed Application Launcher**
   - Discovers actual installed Android and Leanback TV apps using `PackageManager` (`ACTION_MAIN` + `CATEGORY_LAUNCHER` / `CATEGORY_LEANBACK_LAUNCHER`).
   - Highlights popular TV/media apps **when installed** (YouTube, Chrome, Play Store, VLC, MX Player, Spotify, Netflix, File Manager, Settings).
   - Launches real apps through Android `Intent`s (attempts `ActivityOptions.setLaunchDisplayId()` on API 26+ when permitted, with automatic fallback to default display).
   - **No fake clones or embedded unauthorized copies.**

4. **TV Remote & Touchpad Navigation**
   - Full D-pad focus engine in Jetpack Compose (`TvFocusableCard`, `TvNavPill`).
   - Works with Bluetooth remotes, USB keyboards (Arrows, Enter, Space, Esc, Back, Search, Media keys), and air mice.
   - Built-in **Phone Virtual Remote & Swipe Touchpad**: D-pad, OK, Back, Home, Search, Settings, Play/Pause, Next/Prev, ±10s seek, and hardware Volume Up/Down/Mute via `AudioManager`.

5. **Built-in Local Media Center (Media3 / ExoPlayer)**
   - Reads real local videos, music, and photos from device storage via `MediaStore`.
   - Fullscreen video player with custom TV-remote-friendly overlay controls, buffering indicator, and playback error handling.
   - Persistent resume position per file (remembers where you left off).
   - Background/now-playing bar for local music tracks.
   - Fullscreen photo viewer with Next/Prev navigation and slideshow mode.

6. **Settings & Hardware Diagnostics**
   - Wallpaper presets & custom image picker.
   - Auto-launch TV Mode on HDMI connect toggle.
   - Optional weather toggle & city input.
   - 24-hour clock toggle & haptic feedback toggle.
   - Live device & display compatibility report (`DisplayDiagnostics`).

---

## Project Structure

```text
PhoneTVOS/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.properties
├── README.md
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/          # Adaptive vector icon foreground & background
        │   ├── mipmap-anydpi-v26/ # Adaptive launcher icon definitions
        │   ├── values/            # Strings & dark fullscreen theme
        │   └── values-night/
        └── java/com/phonetvos/launcher/
            ├── PhoneTvApp.kt                     # App-scoped DI container
            ├── MainActivity.kt                   # Host Activity (Hub / Remote / TV Preview)
            ├── core/
            │   ├── display/
            │   │   ├── DisplayModels.kt          # ExternalDisplayInfo, DisplayDiagnostics
            │   │   ├── ExternalDisplayManager.kt # DisplayManager + DisplayListener
            │   │   ├── PresentationLifecycleOwner.kt # Compose lifecycle inside Presentation
            │   │   └── TvPresentation.kt         # External HDMI TV launcher window
            │   ├── apps/
            │   │   ├── AppModels.kt              # InstalledApp, KnownApps catalog
            │   │   └── AppRepository.kt          # PackageManager discovery & Intent launching
            │   ├── media/
            │   │   ├── MediaModels.kt            # MediaItem, MediaLibrary
            │   │   ├── MediaRepository.kt        # MediaStore queries & permissions
            │   │   └── PlaybackEngine.kt         # Shared Media3 ExoPlayer wrapper
            │   ├── remote/
            │   │   ├── RemoteCommand.kt          # Sealed command hierarchy
            │   │   ├── RemoteCommandBus.kt       # SharedFlow command bus
            │   │   └── SystemVolumeController.kt # AudioManager volume controls
            │   ├── settings/
            │   │   ├── TvPreferences.kt          # SharedPreferences + StateFlow persistence
            │   │   └── WeatherService.kt         # Optional Open-Meteo weather client
            │   └── util/
            │       └── ThumbnailLoader.kt        # LruCache video/photo thumbnail loader
            └── ui/
                ├── theme/Theme.kt                # Dark 10-foot Material3 theme
                ├── components/                   # TvFocusableCard, AmbientWallpaper, AppIconImage, Clock
                ├── tv/                           # Dashboard, Apps, Media, VideoPlayer, PhotoViewer, Search, Settings
                └── phone/                        # PhoneHubScreen & PhoneRemoteScreen
```

---

## Important Hardware & Android Limitations

1. **USB-C Video Output Is Hardware-Dependent**  
   Not all Android phones support HDMI output. The phone's USB-C port must support **DisplayPort Alt Mode** (or MHL on older devices). Many budget smartphones only support charging and USB 2.0 data.

2. **DRM / HDCP-Protected Video Apps**  
   Apps such as Netflix, Prime Video, and Disney+ enforce Widevine DRM / HDCP checks. Depending on the phone, adapter, and TV, they may refuse playback, restrict resolution, or display a black screen on an external display. Phone TV OS surfaces honest warnings and never attempts to bypass DRM.

3. **Android Multi-Display Security Restrictions**  
   While Phone TV OS attempts to launch compatible apps directly onto the external display using `ActivityOptions.setLaunchDisplayId()` on Android 8.0+, some OEM skins or apps force activities onto the primary phone screen. Phone TV OS gracefully falls back to normal launching when restricted.

4. **System Controls**  
   Standard Android apps cannot replace the system Home/Recents keys on every device or modify protected OS settings. Phone TV OS uses only documented Android APIs.

---

## Build Instructions

### Prerequisites
- **JDK 17+** (tested with OpenJDK 21)
- **Android SDK** with `compileSdk 35` / `build-tools 35.0.0` (configured via `local.properties` or `ANDROID_HOME`)
- **Gradle 8.8** (or Android Studio Ladybug / newer)

### Build Debug APK (Command Line)
```bash
cd PhoneTVOS
gradle assembleDebug
```
The compiled debug APK will be generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Install on a Connected Android Device
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Open in Android Studio
1. Open **Android Studio** → **Open** → select the `PhoneTVOS` folder.
2. Let Gradle sync complete.
3. Click **Run** on your Android smartphone (Android 8.0 / API 26 or newer).
4. Connect your phone to a TV via a compatible USB-C to HDMI adapter, or tap **Preview TV Mode (Landscape)** inside the app.
