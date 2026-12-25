# Nature sprite integration

## User-provided art

This feature uses the nature sprite sheets and animated GIFs uploaded in the ChatGPT conversation on 2026-12-25. The art is treated as user-supplied project material; no third-party source is inferred.

Generated runtime atlases are stored in `core/src/main/assets/sprites/`:

- `system_nature_static.png`: eight transparent static nature portraits extracted from the uploaded multi-row sprite sheet.
- `system_nature_idle.png`: nine-frame idle animation for four clearly identifiable characters in the uploaded GIF: human, elf, leonid and red reptilian/draconian.
- `system_nature_move.png`: nine-frame movement animation for the same four characters from the second uploaded GIF.

The uploaded source GIFs are not loaded directly by LibGDX; they are converted into fixed-cell PNG atlases for runtime use. The third uploaded GIF and the larger combat/effect sheets are not wired into gameplay yet.

## Current visual mapping

The eight static visual families are mapped to the existing 12 nature IDs in `SystemCharacterCreation`. Some IDs share a family where the uploaded sheets do not provide a clearly labelled one-to-one mapping. This is a visual placeholder mapping only; it does not change race/nature rules, attributes, essence rules or combat.

The six existing Pixel Dungeon class choices remain as gameplay kits. Their menu icons now preview nature artwork (human, elf, draconian, runic, leonid and celestine). The chosen nature then controls the player sprite in the dungeon. Existing class mechanics, unlocks and starting equipment remain unchanged.

## Current limitations

- Four nature families have animated idle and movement cycles. The other nature families currently use a static sprite.
- The animated GIFs provide front-facing character cycles; directional facings are not yet implemented.
- The combat/effect sheets have not yet been connected to attack, spell, damage or death animations.
- This is a first integration pass. Visual mapping and frame timing need an Android device review.
- No familiars, pets, companions or followers are included.

## Validation still required

Run the core tests and Android debug APK workflow. Then install on Android and inspect:
1. All six hero menu previews.
2. Each nature selection and the resulting in-dungeon character.
3. Idle and movement animation timing for the four animated natures.
4. Loading an existing save and disguises, to confirm the original fallback visuals still work.
