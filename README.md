# X1

X1 is planned as a local, command-driven Android assistant. It is designed for the
low-RAM target device listed below and must not require an internet connection.

## Current implementation

The project contains a minimal dark Android app with Home, Files, Player, Memory, and
Settings sections. It currently supports a small, explicit set of offline actions:
open a matching installed app, open Android Settings, choose a file for another
installed app, calculate basic arithmetic, show local date/time, create text files
and folders in a user-selected storage tree, edit/delete local memory entries, and
play selected audio/video using Android media APIs.

The Light/Mid/Full setting is saved locally, but does not yet select different AI
models. Natural-language understanding is intentionally limited to supported command
patterns. Voice recognition, background tap-to-talk, screen reading/touch automation,
multi-step planning, routines, OCR, command learning/history, and cleanup of other
apps are not implemented. Android does not allow a regular app to force-stop other
apps or clear their private caches.

The app manifest intentionally does not request `android.permission.INTERNET`.
There are no third-party runtime libraries. Android build tooling may need network
access on the development machine to resolve the Android Gradle Plugin and SDK;
that does not add networking capability to the installed app.

## Build

Open the project in Android Studio with JDK 17 and Android SDK Platform 35 installed,
or run `gradle assembleDebug` with Gradle 8.9. The configured minimum Android
version is API 23; the target API is 34 for broader compatibility with the expected
device generation.

## Target device

- ABI: `armeabi-v7a` (secondary ABI: `armeabi`)
- Total RAM: 1,875,668 kB; latest available sample: 715,508 kB
- Dalvik heap growth limit: 128 MB; maximum: 256 MB
- Low-RAM device flag: true
- OpenGL ES: 2.0
- Internal storage: 24 GB; available: 8.1 GB
- Security patch: 2024-09-01
