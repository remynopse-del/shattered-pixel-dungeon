# Shattered System Dungeon — Android app identity

This branch gives the Android build a distinct application identity while preserving the already verified first-playable baseline on its own branch.

## Changes

- Display name: `Shattered System Dungeon`
- Android application ID: `com.scofox.shatteredsystemdungeon`
- The debug build retains the existing `.indev` application ID suffix, so it can be installed alongside the earlier baseline APK.

## Deliberately not changed yet

- Launcher icon and in-game title artwork still need original project artwork.
- `appDevEmail` still contains the upstream value as a temporary inherited setting. Replace it with a project-owned support address before any public distribution. Do not publish this build as a release while that value remains.
- Version code/name remain at the inherited baseline until release/versioning policy is set.

## Validation

The existing Android workflow is extended to run on this branch and on pull requests targeting the first-playable baseline branch. A successful workflow proves core tests and APK assembly only; install and launch must still be checked on the Android device.

## Review policy

This is a draft pull request stacked on the first-playable Android baseline. Do not merge it until the new APK is built, installed alongside the baseline, and reviewed.
