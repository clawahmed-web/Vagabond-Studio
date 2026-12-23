# Build and Development

## Toolchain baseline

The initial Android foundation is configured for:
- JDK 17
- Gradle 8.11.1
- Android Gradle Plugin 8.9.2
- Kotlin 2.1.20 and the Kotlin Compose compiler plugin
- Android SDK platform 35 / build tools 35.0.0
- Android NDK 27.2.12479018
- CMake 3.22.1

Toolchain versions are a baseline and must be updated together after CI validation.

## Build

The repository currently contains Gradle build configuration and wrapper properties, but does not yet include the Gradle wrapper scripts/JAR. Use an installed Gradle 8.11.1 distribution for now:

```bash
gradle :android:app:testDebugUnitTest
gradle :android:app:assembleDebug
```

The debug APK, if the build succeeds, is expected at:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

This path is an expected build output, not a claim that an APK has already been generated.

## Native build

The Android app uses CMake from `engine/native/CMakeLists.txt`. The current native library only exposes a status bridge. It is not a renderer and does not yet initialize Vulkan or OpenGL ES.

## CI

GitHub Actions workflow `.github/workflows/android-ci.yml` installs the Android toolchain, runs unit tests and assembles a debug APK. A green CI run is required before the foundation is considered build-verified.

## Local device install

After a successful build and with an authorized Android device connected:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

Physical-device support must be recorded with model, OS build, GPU, selected graphics backend and test results.
