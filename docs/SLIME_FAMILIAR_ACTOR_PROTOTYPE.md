# Slime familiar actor prototype

Branch: `feature/slime-familiar-command-prototype`

This is the first Java actor prototype for the Shattered System Dungeon familiar system. It is deliberately limited to movement/stance commands and save-state fields.

## Implemented

- `SystemSlimeFamiliar` extends the existing `DirectableAlly` actor.
- Uses Shattered's native actor, grid movement, occupancy and Bundle lifecycle.
- Supports Follow, Hold and Guard commands.
- Guard can be assigned a legal passable/avoid cell; invalid cells and occupied cells are rejected.
- The selected command is saved/restored in the familiar's Bundle.
- Enemy targeting, manual enemy commands and autonomous attacks are disabled.
- Familiar has no XP reward and no combat damage output in this prototype.

## Explicit limitations

- `RatSprite` is only a temporary renderer placeholder. The imported `SystemSlimeSprite` adapter references local texture paths that are not yet staged in the game's runtime assets. It must not be wired until those textures are available in the local Android/desktop assets.
- This class does not yet create/spawn the familiar, register it as persistent hero state, restore it across floor transitions, or connect it to the PROJECT SYSTEM familiar record.
- Follow/Hold/Guard are actor-state methods only; there is no player-facing command window yet.
- Guard currently means move to/hold a guard post. It does not attack.
- The class still participates in Shattered's normal actor scheduler for movement. A strict one-familiar-sub-action-per-player-action gate is not implemented. That is why combat is disabled.
- No Android build, device test, renderer test, or manual browser test has been completed.

## Next required work

1. Add a persistent hero/campaign familiar record and a single controlled spawn/restore lifecycle.
2. Verify floor transition and save/load behaviour; guarantee no duplicate actor.
3. Add command UI with turn-free inspection and explicit action cost for changing an in-world command.
4. Solve and test the companion action budget against Hero action timing, actor priorities, haste/slow and status effects.
5. Stage the licensed Slime textures locally and switch from the temporary RatSprite placeholder to SystemSlimeSprite.
6. Only after the action gate passes, enable Guard combat and the first species ability.

## Review note

This is a prototype, not a completed familiar feature. The PR is intentionally based on the open sprite-adapter PR so it can be reviewed as a child change without merging either branch.
