package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import org.junit.Test;

import static org.junit.Assert.*;

public class SystemAbilityProgressionTest {

    @Test
    public void recordsObservationAgainstAnEssenceInTheHeroSlots() {
        Hero hero = new Hero();
        hero.systemEssenceSlot1 = "dark";

        SystemAbilityProgression.recordObservation(hero, "dark", "test-ability-1", "test-type",
                SystemProgressionProfile.Rank.IRON, 2, 65,
                SystemProgressionProfile.Provenance.BOOK_CANON,
                "HWFWM Book 3, character status sheet");

        assertEquals(1, hero.systemProgression.abilities().size());
        SystemProgressionProfile.AbilityTrack track = hero.systemProgression.abilities().get(0);
        assertEquals("dark", track.essenceId());
        assertEquals("test-ability-1", track.abilityId());
        assertEquals("test-type", track.abilityType());
        assertEquals(65, track.progressPercent());
    }

    @Test
    public void recognisesEachExistingEssenceSlot() {
        Hero hero = new Hero();
        hero.systemEssenceSlot1 = "dark";
        hero.systemEssenceSlot2 = "blood";
        hero.systemEssenceSlot3 = "sin";
        hero.systemEssenceSlot4 = "doom";

        assertTrue(SystemAbilityProgression.hasEssence(hero, "dark"));
        assertTrue(SystemAbilityProgression.hasEssence(hero, "blood"));
        assertTrue(SystemAbilityProgression.hasEssence(hero, "sin"));
        assertTrue(SystemAbilityProgression.hasEssence(hero, "doom"));
        assertFalse(SystemAbilityProgression.hasEssence(hero, "fire"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsObservationForAnEssenceTheHeroDoesNotOwn() {
        Hero hero = new Hero();
        hero.systemEssenceSlot1 = "dark";

        SystemAbilityProgression.recordObservation(hero, "fire", "unknown-ability",
                SystemProgressionProfile.Rank.UNKNOWN, -1, -1,
                SystemProgressionProfile.Provenance.UNKNOWN, "unverified");
    }

    @Test
    public void preservesUnknownAbilityFieldsForOwnedEssence() {
        Hero hero = new Hero();
        hero.systemEssenceSlot1 = "dark";

        SystemAbilityProgression.recordObservation(hero, "dark", "unknown-ability",
                SystemProgressionProfile.Rank.UNKNOWN, -1, -1,
                SystemProgressionProfile.Provenance.UNKNOWN, "unverified");

        SystemProgressionProfile.AbilityTrack track = hero.systemProgression.abilities().get(0);
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, track.rank());
        assertEquals(-1, track.subrank());
        assertEquals(-1, track.progressPercent());
    }
}
