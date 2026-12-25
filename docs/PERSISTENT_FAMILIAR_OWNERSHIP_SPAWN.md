# Persistent familiar ownership and controlled spawning

## Purpose

This milestone separates durable player ownership from the floor-local slime familiar actor. It does not decide how or when the player earns a familiar.

## Implemented contract

- Hero owns a SystemFamiliarRecord, serialized in the hero Bundle.
- A new run starts with no familiar. Ownership is granted only by an explicit call to Hero.grantSystemSlimeFamiliar(); no automatic starting familiar or invented quest reward is added.
- Dungeon.switchLevel reconciles ownership after Shattered's native Mob.restoreAllies and before Actor.init.
- The lifecycle scans for an existing slime actor first, preventing normal floor transitions from creating a duplicate.
- A missing owned actor is spawned on a free adjacent passable, non-solid, non-avoid cell.
- If no safe adjacent cell exists, the actor is kept in reserve by leaving the durable ownership record intact. It is never deliberately placed on the hero's tile.

## Important limitations

- This is an ownership/spawn prototype, not a complete familiar save model. Health, bond, growth, unlocked abilities and the last command are not yet copied into the campaign record.
- Shattered's native held-ally list is in-memory during the transition window. Crash recovery in that window still needs a dedicated durable snapshot.
- If a transferred actor cannot be placed, this prototype may remove that transient actor and recreate it later from ownership. Actor-specific state may therefore be lost in this rare reserve path.
- The actor still has no combat, no action-economy gate, and no command UI.
- No familiar acquisition event is wired. A later quest/progression decision must call the explicit grant API.
- No Android build, device test or manual full-game browser test has been run.

## Required tests before enabling this in a release

1. New run has no familiar and saves/loads that state.
2. Explicit grant survives save/load and creates exactly one familiar.
3. Re-entering a saved floor does not duplicate the actor.
4. Descend, ascend, fall and branch transitions preserve exactly one owned familiar.
5. No safe adjacent tile leaves the familiar in reserve without overlap.
6. Interrupted transition recovers actor health and other campaign state.
7. Unowned characters never spawn a familiar.
