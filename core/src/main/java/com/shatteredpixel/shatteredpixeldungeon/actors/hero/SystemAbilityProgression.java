package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/**
 * Connects observed ability records to the Hero's existing Essence identity slots.
 *
 * This adapter records reviewed observations only. It does not create abilities,
 * infer an Essence's ability set, award progress, or activate gameplay effects.
 */
public final class SystemAbilityProgression {

    private SystemAbilityProgression() {}

    /**
     * Returns true only when the exact Essence ID is present in one of this
     * Hero's four existing Essence slots.
     */
    public static boolean hasEssence(Hero hero, String essenceId) {
        if (hero == null || essenceId == null || essenceId.trim().isEmpty()) return false;
        return essenceId.equals(hero.systemEssenceSlot1)
                || essenceId.equals(hero.systemEssenceSlot2)
                || essenceId.equals(hero.systemEssenceSlot3)
                || essenceId.equals(hero.systemEssenceSlot4);
    }

    /**
     * Records a source-backed ability observation for an Essence the Hero owns.
     * Unknown rank details remain explicit in the supplied values (-1 for
     * unknown subrank or progress). No progression is awarded.
     */
    public static void recordObservation(
            Hero hero,
            String essenceId,
            String abilityId,
            SystemProgressionProfile.Rank rank,
            int subrank,
            int progressPercent,
            SystemProgressionProfile.Provenance provenance,
            String sourceRef) {

        recordObservation(hero, essenceId, abilityId, "", rank, subrank,
                progressPercent, provenance, sourceRef);
    }

    /**
     * Records a reviewed ability observation with its source-provided type label.
     * The type is descriptive metadata only; it does not activate an ability.
     */
    public static void recordObservation(
            Hero hero,
            String essenceId,
            String abilityId,
            String abilityType,
            SystemProgressionProfile.Rank rank,
            int subrank,
            int progressPercent,
            SystemProgressionProfile.Provenance provenance,
            String sourceRef) {

        if (hero == null) throw new IllegalArgumentException("Hero is required");
        if (!hasEssence(hero, essenceId)) {
            throw new IllegalArgumentException("Ability observation must reference an Essence in a Hero slot");
        }
        if (hero.systemProgression == null) {
            hero.systemProgression = new SystemProgressionProfile();
        }
        hero.systemProgression.setAbilityState(essenceId, abilityId, abilityType, rank,
                subrank, progressPercent, provenance, sourceRef);
    }
}
