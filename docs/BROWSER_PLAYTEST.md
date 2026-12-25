# Browser Playtest Strategy

Status: local sprite-browser preview available; full-game browser build not available yet.

## Current platform boundary

The current Gradle project includes the `:core`, `:android`, `:ios`, and `:desktop` modules. The desktop launcher uses LibGDX's LWJGL3 backend. There is no browser/GWT/TeaVM/web module in the current project configuration, so the existing Java game cannot currently be published as a browser-playable build without a substantial platform-porting effort.

Do not describe the desktop build, a screenshot, or a sprite preview as a browser build of the full game.

## Browser playtest available now

A standalone, local HTML Sprite Lab can preview the 28 imported character animation strips:

- Human Soldier: 8 animations
- Slime: 8 animations
- Demon A: 6 animations
- Blood Monster A: 6 animations

The preview supports character and animation selection, play/pause, frame stepping, playback speed, and sprite scaling. It is an asset/rendering smoke test only. It does not run game logic, collision, combat, AI, dungeon generation, save/load, or the Java renderer.

The HTML preview embeds the user-supplied licensed assets so it can be opened locally without uploading the original art to a public hosting service. Do not commit or publish that generated HTML or the embedded asset binaries.

## Required checkpoint after each major change

1. Run the relevant unit tests and CI workflow.
2. If the change affects character art or animation, regenerate the local Sprite Lab and inspect every affected animation.
3. If the change affects rules or gameplay, add deterministic tests and golden fixtures in the Java rules adapter; a sprite preview is not sufficient.
4. When a change affects the full game renderer, run a desktop build and renderer test once the actual licensed assets are staged in a real checkout.
5. Run an Android build and device test for platform/input/rendering changes.
6. Record exactly which checks ran and their results. Mark unavailable checks as pending; never infer success.

## Future full-game browser option

A true browser playtest requires a supported web target for the current engine or a separately maintained browser client that consumes the same authoritative PROJECT SYSTEM rules contract. Evaluate this as a separate engineering milestone; do not weaken or fork gameplay rules merely to make a web demo easier.
