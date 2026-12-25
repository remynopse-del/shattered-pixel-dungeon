# System Awakening Cinematic & LitRPG Interface Design

Status: design specification for a staged implementation. No runtime feature is claimed by this document.

## Goals

1. Add a short, skippable, first-run cinematic after the title/start menu and before new-character creation.
2. Establish the original Shattered System Dungeon premise: Earth is initialized into the System Scofox; portals open; humanity is invited/ordered to enter; entrants become Players; some undergo race changes; each new character receives the existing one-time first Essence draw; the Dungeon Labyrinth must be defeated to prevent Earth's integration and destruction.
3. Replace inherited Pixel Dungeon presentation with one coherent, phone-first LitRPG/System interface language across every major screen.
4. Preserve the 2D top-down pixel-art game, nature sprites, existing save compatibility, and the existing no-familiar rule.
5. Keep Scofox as an abstract, text-only System identity. No avatar, body, portrait, or spoken voice.

## Story and source boundaries

The premise and named events in this cinematic are original Shattered System Dungeon story decisions supplied by the user. They are not claimed as HWFWM book canon or as pre-existing LAW rules.

Use Scofox/PROJECT SYSTEM and LAW as the authoritative source for implemented rules. Consult relevant HWFWM books for book-derived concepts. Keep explicit provenance labels in data and documentation:
- Scofox/LAW-verified rule
- HWFWM book canon (with book/chapter locator)
- community catalogue
- inference
- original Shattered System Dungeon story or game design

The cinematic may foreshadow race transformation and Essence acquisition, but must not invent a race list, Essence ability, racial gift, progression formula, or mechanical effect. Show transformations abstractly until the approved race catalogue and source records are available. The first Essence is still awarded by the existing deterministic one-time draw during character creation; the cinematic must not roll a second Essence or alter its weights.

## Placement and first-run flow

Recommended flow:
- Existing title screen (title text remains exactly “System Dungeon”).
- New Game / empty save slot selected.
- If this profile has not seen the awakening cinematic: play it once.
- End cinematic at the first-person portal transition, then continue into existing nature/background character creation.
- Existing first-Essence draw/reveal remains after character confirmation, before expedition entry.
- Continue/load game bypasses the cinematic.
- Store a versioned, persistent “intro seen” flag at profile level; do not bind it to a single save slot. Provide a replay option from the System Archive/Codex or Settings without resetting the flag or character.
- Add Skip and Pause controls; tapping advances the current beat, holding or pressing Skip ends the sequence. Avoid tiny touch targets and respect Android safe insets.
- If cinematic assets fail to load, fall back to a static sequence with the same text and continue safely.

## Cinematic storyboard (target 45–60 seconds)

The sequence is designed for the existing pixel-art 2D presentation, with layered parallax, restrained particles, camera pans, palette shifts, and large readable System text. No voiceover is required; all System speech is displayed as text/speech bubbles.

### Beat 1 — Earth, before (0–6 s)
- Wide view of Earth from orbit, then slow approach toward the night side.
- City lights, cloud layers, ocean and atmospheric rim.
- Ambient low-frequency swell; no UI except a small “SYSTEM INITIALIZATION…” line that fades in.

### Beat 2 — Initialization (6–13 s)
- A geometric grid and faint glyphs sweep across the planet.
- Continents briefly illuminate as if scanned; a clean System frame locks around Earth.
- System text: “WORLD IDENTIFIED: EARTH”
- System text: “INITIALIZATION: SCOFOX”
- System text: “INTEGRATION PROCESS: BEGINNING”
- Do not imply a physical Scofox entity; the interface itself is the presence.

### Beat 3 — Portals open (13–21 s)
- Cut to several locations across Earth: city square, rural field, coastline, mountain pass.
- Vertical rifts/portals unfold in the air with distinct silhouettes and internal starfield depth.
- Environmental reaction: wind, loose debris, lights flicker, people stop and look.
- System text: “PORTAL NETWORK ESTABLISHED”
- System text: “ALL ELIGIBLE INHABITANTS: ATTEND”

### Beat 4 — The summons (21–29 s)
- People gather at a portal. Some approach cautiously; others step forward.
- System speech panel appears, calm, precise, authoritative—not chatty.
- System message: “HUMANITY OF EARTH. YOUR WORLD HAS ENTERED THE SYSTEM.”
- System message: “CROSS THE GATE TO BE REGISTERED AS PLAYERS.”
- System message: “REFUSAL WILL NOT HALT INTEGRATION.”
- Avoid implying that every person willingly enters; show mixed reactions and cut away before depicting coercive violence.

### Beat 5 — Becoming Players (29–38 s)
- Silhouettes cross the threshold. Each is briefly outlined by a registration lattice.
- Some retain human silhouettes; some change shape/height/features in abstract, non-specific transformations. Do not show an unsourced race design as established canon.
- A compact registration panel flashes: “PLAYER REGISTRATION: COMPLETE”.
- System message: “RACIAL CONFIGURATION: ASSIGNED”
- System message: “ESSENCE CONFIGURATION: PENDING”
- Individual Essence draws are not shown as a universal mass roll; the playable character receives their own one-time draw in character creation.

### Beat 6 — The First Essence (38–45 s)
- A close-up of a single empty Essence slot; five rarity sigils briefly orbit it, then fade.
- System message: “YOUR FIRST ESSENCE WILL BE ASSIGNED UPON REGISTRATION.”
- The current game’s first-Essence draw screen remains the authoritative roll and reveal.
- Rarity colour treatment is a UI convention only. The books provide rarity labels but no universal gacha percentages.

### Beat 7 — The threat and objective (45–55 s)
- The view pulls back to reveal a vast labyrinth structure forming beneath/around the world, with portal lines converging toward it.
- A world map silhouette fractures at the edges; the Labyrinth pulses at the centre.
- System message: “DUNGEON LABYRINTH DETECTED”
- System message: “EARTH INTEGRATION: UNSTABLE”
- System message: “FAILURE WILL RESULT IN PLANETARY INTEGRATION AND DESTRUCTION.”
- System message: “OBJECTIVE: DEFEAT THE DUNGEON LABYRINTH.”
- System message: “PRESERVE EARTH.”

### Beat 8 — Player handoff (55–60 s)
- Camera passes through a portal into the game's top-down pixel-art world.
- Fade into character creation, with a final System card: “PLAYER REGISTRATION — COMPLETE YOUR CONFIGURATION.”
- The first player character's Essence is not rolled until the existing character-creation flow reaches its established draw step.

## Suggested exact System script

Use short, declarative lines with deliberate pauses. Avoid lengthy lore dumps.

“WORLD IDENTIFIED: EARTH.”

“INITIALIZATION: SCOFOX.”

“PORTAL NETWORK ESTABLISHED.”

“HUMANITY OF EARTH. YOUR WORLD HAS ENTERED THE SYSTEM.”

“CROSS THE GATE TO BE REGISTERED AS PLAYERS.”

“RACIAL CONFIGURATION WILL BE ASSIGNED.”

“YOUR FIRST ESSENCE WILL BE ASSIGNED UPON REGISTRATION.”

“DUNGEON LABYRINTH DETECTED.”

“EARTH INTEGRATION IS IN PROGRESS.”

“FAILURE WILL RESULT IN PLANETARY INTEGRATION AND DESTRUCTION.”

“OBJECTIVE: DEFEAT THE DUNGEON LABYRINTH.”

“PRESERVE EARTH.”

## LitRPG/System visual language

### Overall art direction

A hybrid of:
- crisp pixel-art framing that belongs with the existing 2D game;
- a high-technology System overlay: translucent dark panels, fine geometric lines, grid marks, scan sweeps, small glyphs, subtle animated borders;
- restrained fantasy ornament for Essence, nature and rare rewards;
- strong information hierarchy, generous spacing and readable touch targets.

The interface should feel generated by an intelligent world-System, not like a generic medieval parchment inventory and not like a modern phone app pasted over the game. The world remains pixel art; System windows are cleaner, precise and slightly luminous.

### Palette (presentation convention, not lore/rule)

- Base panel: deep charcoal / blue-black.
- Secondary panel: dark slate with subtle transparency.
- Primary System accent: cool cyan/teal.
- Secondary accent: muted silver.
- Important objective/confirmation: restrained warm gold.
- Warning/danger: crimson/red.
- Essence rarity accents: neutral/common grey, uncommon green, rare blue, epic violet, legendary gold. These colours are visual conventions only; they do not assert canon star mappings or power values.
- Text: near-white primary, muted grey secondary, high-contrast labels.

Use colour plus icon/label/pattern so rarity and status are not communicated by colour alone. Support colour-vision differences.

### Typography and layout

- Use the existing pixel font for world labels and small retro details where legible.
- Use a clean, high-legibility bitmap-compatible face for System headings and body text.
- Clear hierarchy: section title > field label > value > helper text.
- Avoid long all-caps paragraphs; reserve uppercase for short System notices and category labels.
- Scale panels to Android safe areas and portrait first; reflow for landscape.
- Minimum touch targets should be comfortably tappable; keep critical actions away from screen edges.
- Use nine-slice panel frames and reusable component styles rather than unique one-off window artwork.

### Shared components

Create a shared System UI theme/component layer:
- SystemPanel / compact panel
- SystemHeader / title strip
- SystemButton (primary, secondary, warning, disabled, selected)
- SystemTab
- SystemRow / stat row
- SystemBar / segmented progress bar
- EssenceSlot / rarity frame / locked slot
- AbilitySlot / cooldown or unavailable state
- StatusEffectChip
- SystemToast / high-priority notification
- SystemDialogue / text-only Scofox message
- SystemTooltip / detail window
- SystemListRow
- SystemConfirmDialog
- SystemCodexEntry
- SystemObjectiveCard

Every component must have normal, pressed, selected, disabled and unavailable states as applicable. Avoid relying on hover because Android is touch-first.

## Screen-by-screen redesign

### Title and start flow
- Keep title text exactly “System Dungeon”.
- Replace inherited visual framing with the System's dark, geometric panel language.
- New Game, Continue, Settings, Journal/Codex and Exit use matching System buttons.
- Keep existing functionality and platform-specific actions.

### Character creation
- Nature selection uses the existing nature sprites as the primary visual identity.
- Background selection becomes a System profile record.
- Attributes display only actual stored values and clearly distinguish provisional game-design values from sourced rank/sublevel systems.
- Do not introduce race choices or random race mechanics until the Scofox/LAW race rules and the intended transformation/selection flow are verified.
- First Essence draw uses the existing one-time seeded roll; no rerolls.

### Main gameplay HUD
- Preserve the playfield as the visual focus.
- Compact top strip: health/resources only when their semantics are established; current floor/area; a small System menu control.
- Bottom action area: quick slots and context-sensitive actions, adapted to mobile touch.
- Objective card: one active directive, expandable for details.
- Minimal event feed: only significant System events; no constant chatter.
- Combat mode may expose initiative and action slots once the hybrid runtime is implemented; do not display fake action economy before then.

### Character / Status
- Identity, nature, background and race (only if sourced/assigned).
- Four Essence slots; show slot 1 when actually assigned and slots 2–4 empty until acquired.
- Attributes: Power, Speed, Spirit, Recovery, while distinguishing starting numeric attributes from HWFWM rank/sublevel progression.
- Show rank/level only when a valid system record exists. Unknown values must say “UNASSIGNED” or “UNKNOWN”, not invented numbers.

### Essence configuration
- One panel per slot with name, rarity label, provenance and acquisition state.
- Slot 1 shows the first draw only after the actual draw.
- Slots 2–4 show locked/empty state, not fake essences.
- Rarity is scarcity, not a direct measure of combat strength or player fit.
- Ability list is hidden/locked until verified abilities are actually acquired.

### Abilities / Skill Codex
- Group abilities by Essence and acquisition/awakening state.
- Display costs, cooldowns, range, requirements, rank, limitations and counters only when verified data exists.
- Separate “locked”, “known”, “available”, “suppressed” and “unverified” states.
- Never turn a book observation or community catalogue entry into an executable ability.

### Inventory / Equipment
- Grid inventory remains suitable for a touch screen.
- System-styled slots, clear item rarity, stack count, equipment status and concise tooltips.
- Do not add unverified item properties or new equipment slots.

### Quest / Directives
- Primary objective, optional objectives, discovered clues and completion history.
- Clearly mark original game quests separately from book-canon references.
- Main story directive: defeat the Dungeon Labyrinth to prevent Earth's integration/destruction.

### Map / Exploration
- Keep map legible and top-down.
- System markers should distinguish known exits, portals, hazards, discovered rooms and objectives.
- Never reveal undiscovered map information through the UI.

### Bestiary / Encounter inspection
- Show only observed or sourced creature information.
- Separate player-known observations from hidden fields.
- Combat telegraphs and detection indicators must reflect actual perception/encounter state.

### Dialogue / Scofox notices
- Text-only speech/System panels, no avatar or voice.
- Messages are brief, context-sensitive and prioritized.
- Silence is intentional. No repetitive prompts or constant status chatter.

### Combat
- When hybrid combat runtime exists, use a dedicated tactical System overlay for initiative, turn owner, movement/main/bonus/reaction/free action budgets and ability choices.
- Action availability must be driven by the encounter model and verified rule resolver.
- Do not show BG3-specific mechanics or numeric costs unless independently designed and approved for this game.
- Until runtime integration is complete, preserve the existing combat UI behaviour rather than presenting a fake tactical interface.

### Rewards / Loot / Level-up / Death / Settings
- Use consistent reward cards, item/Essence rarity frames, result summaries and clear confirmations.
- Death/revival and progression notices must use only implemented game states.
- Settings include text size, UI scale, animation intensity, sound, contrast and cinematic replay controls where feasible.

## Accessibility, performance and implementation constraints

- Portrait-first Android layout; test landscape as a separate layout.
- Prefer atlas-backed pixel assets and simple transforms over expensive real-time effects.
- Keep animation brief, deterministic and skippable.
- Provide reduced-motion mode; no intense flashes or rapid strobing.
- All cinematic dialogue must have readable text and sufficient display time.
- UI text must scale without clipping and support localisation.
- Reuse assets and nine-slice panels; avoid large full-screen textures where a tileable frame works.
- Preserve old saves and the current title-screen title.
- No familiars, pets, followers, or combat-effect redesign in this phase.
- Do not merge any PR without explicit user approval.

## Research references

The visual study is informed by game-UI design guidance and inspectable RPG interface examples:
- Sketch, “What is game UI?” — HUDs, prompts, interface categories and feedback previews: https://www.sketch.com/blog/game-ui-design/
- Unity, “Video game UI/UX basics” — diegetic, non-diegetic, spatial and meta interface placement; hierarchy and accessibility: https://unity.com/blog/video-game-ui-ux-basics
- Game UI Database — searchable reference collection across HUD, dialogue, cutscenes, menus, RPG, roguelike, pixel-art, top-down and UI transition categories: https://www.gameuidatabase.com/
- Interface In Game — screenshots and videos of game interfaces for comparative study: https://interfaceingame.com/
- Wayfarer Pixel UI — pixel-art RPG interface kit example with HUD, inventory, combat, character and dialogue screens: https://c2games.itch.io/wayfarer-pixel-ui
- Slate & Brass — coherent fantasy RPG UI kit example spanning title, HUD, inventory, dialogue, quests, map and settings: https://lukaraii.itch.io/slate-brass-ui

These are visual/UX references only. Do not copy proprietary artwork, layouts wholesale, code, fonts or assets. Create an original System Dungeon interface and verify each external asset's licence before any use.

## Implementation phases and acceptance criteria

### Phase A — cinematic prototype
- Add a dedicated cinematic scene/state after new-game selection.
- Use original layered pixel art / parallax and System text panels.
- First-run flag persists; continue bypasses; replay is available.
- Skip works at every beat; Android safe-area and portrait/landscape layouts work.
- Handoff reaches existing character creation and first-Essence draw without duplicate rolls.

### Phase B — shared UI foundation
- Implement reusable theme tokens and shared System components.
- Apply to title/start flow, character creation and primary windows first.
- Add screenshots/tests for portrait and landscape.

### Phase C — gameplay screens
- Migrate HUD, character, Essence, ability, inventory, map, journal, bestiary, dialogue, combat, reward, death and settings screens.
- Preserve all underlying game actions and data semantics.
- Unknown/unverified information remains non-executable and visibly labelled.

### Phase D — polish and validation
- Verify all windows and flows on Android.
- Check text scaling, safe areas, touch targets, reduced motion and localisation.
- Run core tests and Android debug build.
- Provide a verified APK for user testing; do not claim device validation until the user confirms it.

## Known source/file gap

Some files previously uploaded in other conversations have expired and are not currently available for direct inspection. The Notion research record notes that Books 10–13 were not found in the prior Gmail source search, and some older uploads expired. Re-upload any specific missing HWFWM books, Scofox/LAW rule files, or visual references you want used directly. Until then, do not invent their contents.


## Research synthesis and visual decisions (expanded)

### LitRPG/System interface conventions

The sources reviewed support a consistent interface grammar rather than one-off fantasy windows:

- **System as a narrative interface:** the interface should feel like an entity in the fiction. Short notices, registration states, objective updates and status windows are the System speaking through its own UI. The player should be able to understand what the System knows versus what the player has discovered.
- **Four interface placements:** non-diegetic HUD, diegetic in-world interface, spatial/world-anchored indicators and meta feedback can coexist. For this game, the main HUD remains non-diegetic and compact; System transmissions and character/Essence windows are diegetic-feeling overlays; portals and discovered hazards use spatial markers; brief scan/glitch transitions are meta feedback.
- **Information on demand:** important information is easy to find, but not permanently displayed if it is not currently useful. Keep the centre of the playfield clear; put detailed stats, ability descriptions, inventory and bestiary behind deliberate taps.
- **Reusable components before screen polish:** settle information hierarchy, behaviour and edge states first; then style shared panels, tabs, buttons, cards and status rows. This avoids different windows inventing different patterns for the same action.
- **Mobile-specific interaction:** the interface must be designed for touch rather than shrinking a desktop HUD. Use larger targets, concise labels, portrait-first reflow, safe insets, clear pressed/selected states and minimal overlapping overlays.
- **Pixel art + System contrast:** preserve the world sprite scale and pixel language; use a cleaner System layer with dark translucent panels, high-contrast type, restrained cyan scan accents, and gold/red only for meaningful statuses. Rarity uses label + icon + colour/pattern, never colour alone.
- **Motion restraint:** use brief, purposeful scan sweeps, panel transitions and reward reveals. Avoid constant shimmer, blinking, background noise or notifications.

### Cutscene direction and pacing findings

The cinematic should be an in-engine sequence rather than a pre-rendered video, so it loads quickly, inherits the game's pixel-art presentation, can be skipped at any time, and hands control directly to character creation. Research on game cutscenes emphasizes shot composition, staging, pacing, storyboards/animatics and continuity at the transition back to gameplay.

Apply those findings as follows:

1. Establish Earth with a wide establishing view before showing detail.
2. Use a slow push-in or scan sweep for initialization; do not start with rapid cuts.
3. Reveal portals in a wide shot, then use short location inserts to establish global scale.
4. Show human reactions and silhouettes to make the summons emotionally legible without a long dialogue scene.
5. Use registration geometry as a transition motif for Player status and racial transformation.
6. Keep the Essence foreshadow brief; do not show a mass draw or imply a gacha result for every person on screen.
7. Hold on the Labyrinth reveal long enough to communicate the stakes.
8. End by moving through a portal into the game's normal camera framing, then hand off to character creation.

Use an animatic/storyboard pass to check the 45–60 second rhythm before producing final illustration and animation assets. Audio is optional; every story-critical beat must be communicated in text and visible action. Skip and reduced-motion settings must not block progress.

### Research sources reviewed

- Unity, *Video game UX and UI basics: How games talk to players* (23 Oct 2026): UI vs UX, HUD, diegetic and non-diegetic placements, information hierarchy and accessibility. https://unity.com/blog/video-game-ui-ux-basics
- Sketch, *What is game UI?* — mobile touch interaction, interface cues, HUD and game UI categories. https://www.sketch.com/blog/game-ui-design/
- Game UI Database — categories for title/system menus, game setup, stats, resource management, equipping, HUD messages and notifications; filters for RPG, pixel and transitions. https://www.gameuidatabase.com/
- Interface In Game — searchable screenshots across RPG, fantasy, pixel art and sci-fi interfaces. https://interfaceingame.com/
- Game Developer, *How to Build a Better Cutscene* — shot composition, staging, pacing, storyboard and animatic workflow, in-engine cutscene constraints and transition continuity. https://www.gamedeveloper.com/art/how-to-build-a-better-cutscene
- VFS, *What Is Narrative Design in Video Games?* (8 Dec 2026): environmental storytelling, consistency between story and mechanics, and narrative handoff/edge cases. https://vfs.edu/news/what-is-narrative-design-in-video-games-a-practical-guide
- MoCap Online, *Cutscene Direction for Games* — in-engine timelines, camera/event tracks, transitions and accessibility. https://mocaponline.com/blogs/mocap-news/cutscene-direction-game-cinematics
- Wayfarer Pixel UI (visual asset example; no assets copied): https://c2games.itch.io/wayfarer-pixel-ui
- Slate & Brass UI kit (visual asset example; no assets copied): https://lukaraii.itch.io/slate-brass-ui

These are UX and visual-design references, not LitRPG canon. The actual look of Scofox and any source-specific HWFWM System presentation must be checked against the relevant book files and Scofox materials before claiming a match. Some previously uploaded files have expired; request re-upload for direct inspection when needed.

## Runtime implementation status — first cinematic pass

Implemented on branch `feature/system-awakening-cinematic-litrpg-ui`:

- Added `SystemAwakeningScene`, a timed seven-beat in-engine sequence using a dark System overlay, geometric grid and moving scan line.
- Beats cover Earth identification, Scofox initialization, global portals, summons, Player registration/racial assignment, pending first Essence, and the Dungeon Labyrinth threat.
- Added persistent `SPDSettings.systemIntroSeen` profile flag.
- Main title-screen new-game path routes through the cinematic on first run.
- Empty save-slot new-game path also routes through the cinematic, even when other save slots exist.
- Continue/load of existing saves bypasses the cinematic.
- Continue button advances beats; Skip and Back end the sequence; the final beat hands off to existing nature selection.
- The cinematic does not roll or modify the first Essence; existing character-creation gacha remains the only draw.
- Added the new branch to the Android CI workflow's push filter and its base branch to the pull-request filter.

Limitations still open:
- This is a functional text-and-System-overlay prototype, not the final illustrated cinematic. Earth, portal, crowd, race transformation and Labyrinth artwork/animation still need original pixel-art assets and a visual review.
- No voiceover or audio cues are added.
- Replay entry in Settings/Codex is not implemented yet.
- Cinematic strings are currently English literals; localisation is pending.
- CI run and Android APK validation are pending; do not claim a successful build or device test until verified.
- The full LitRPG UI redesign remains a staged migration. Only the cinematic System panel has the new presentation at this point.


### Illustrated cinematic and shared chrome pass

- Generated an original four-frame illustrated atlas for the opening sequence and integrated it as `core/src/main/assets/sprites/system_awakening.png` (80×120 atlas, four 40×60 source frames).
- Frames are mapped to: Earth initialization; portals opening; entrants crossing/transforming; Dungeon Labyrinth reveal. The in-engine scene scales each frame to the active viewport and changes frame by beat while keeping System text, skip and continue controls overlaid.
- Added `Assets.Sprites.SYSTEM_AWAKENING` for the atlas.
- Applied a shared cyan/slate/gold tint to the existing Chrome nine-patch styles used by windows, toasts, tabs, tags, scroll panels and grey buttons. Red warning buttons remain red. This is the first broad visual migration step; individual HUD icons, layouts, inventory grids, typography and detailed screen hierarchy still need dedicated redesign passes.
- The artwork is original generated game art, processed to a small indexed-colour pixel-style atlas for mobile memory/performance. It is not an HWFWM or Scofox canon asset.
- Android CI for the shared Chrome commit `5e5acd3` passed. CI for the later illustrated-scene integration is running/pending; APK availability and device testing are not yet confirmed.


### Follow-up visual hierarchy pass

- Replaced the generic yellow window-title accent with System cyan and shifted the shared resource accent to warm gold; shared Chrome already carries the slate/cyan/gold palette.
- Reworked the in-run Player > System profile tab into clear PLAYER PROFILE, ATTRIBUTES and ESSENCE CONFIGURATION sections, with separate muted labels and brighter values. Nature, background/path, four existing attributes and four Essence slots are displayed without changing their underlying values or progression logic.
- Added a seven-segment progress indicator to the awakening transmission.
- Refined the story text so it does not imply every entrant changes race, and clarifies that the first Essence draw follows character configuration rather than happening in the cinematic.
- No formulas, attribute values, Essence chances, rarity labels, or ability effects were changed.
- The latest branch head now includes these UI changes. CI workflows have been repeatedly queued/cancelled while newer commits superseded earlier runs; no successful build for this latest head is confirmed yet.
