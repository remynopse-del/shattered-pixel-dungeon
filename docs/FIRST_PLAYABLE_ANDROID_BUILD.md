# First playable Android build

## Goal

Prove that the unmodified Shattered Pixel Dungeon fork can compile its core
module and produce an installable Android debug APK before adding more
PROJECT SYSTEM gameplay features.

## Local build

Requirements:
- JDK 17
- Android SDK platform 37
- Android SDK build-tools 37.0.0
- Network access for Gradle and Maven dependencies

Run from the repository root:

```sh
./gradlew --no-daemon :core:test :android:assembleDebug
```

Expected APK location:

```
android/build/outputs/apk/debug/
```

The debug build uses the existing `.indev` application ID suffix, so it is
separate from a normal release installation of the original Shattered Pixel
Dungeon package. It is an unsigned/debug development build intended for
personal testing, not store distribution.

## Automated verification

The `first-playable-android.yml` workflow runs core tests, assembles the
Android debug APK, and uploads the APK as a 14-day Actions artifact. A workflow
being added or queued is not proof of a successful build: check the latest
workflow result and confirm the artifact exists before calling the build
complete.

## What this milestone does not claim

- It does not yet integrate PROJECT SYSTEM character creation, essences,
  familiars, or Scofox into the Android game.
- It does not replace Shattered's sprites or effects.
- It does not prove that the APK launches or plays correctly on a physical
  Android phone. That requires an install and device smoke test.
- It does not create a browser build. The upstream project has Android, iOS,
  and desktop targets; a browser port is a separate engineering task.

## Next playable-game checks

After a successful APK build:
1. Install on the user's Android device.
2. Confirm launch, title screen, touch input, map generation, movement,
   combat, inventory, stairs, save/load, and resume after force-close.
3. Record crashes and regressions before implementing custom gameplay.
4. Only then layer in the smallest PROJECT SYSTEM vertical slice.
