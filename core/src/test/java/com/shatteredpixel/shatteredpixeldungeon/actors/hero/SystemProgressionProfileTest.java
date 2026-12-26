package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.watabou.utils.Bundle;
import org.junit.Test;

import static org.junit.Assert.*;

public class SystemProgressionProfileTest {

    @Test
    public void startsWithUnknownProgressInsteadOfInventedThresholds() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, profile.overallRank());
        for (SystemProgressionProfile.Attribute attribute : SystemProgressionProfile.Attribute.values()) {
            SystemProgressionProfile.AttributeTrack track = profile.attribute(attribute);
            assertEquals(SystemProgressionProfile.Rank.UNKNOWN, track.rank());
            assertEquals(-1, track.sublevel());
        }
    }

    @Test
    public void storesFourAttributesSeparatelyFromStartingNumbers() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setAttributeState(SystemProgressionProfile.Attribute.POWER,
                SystemProgressionProfile.Rank.IRON, 0);
        profile.setAttributeState(SystemProgressionProfile.Attribute.SPEED,
                SystemProgressionProfile.Rank.NORMAL, -1);

        assertEquals(SystemProgressionProfile.Rank.IRON,
                profile.attribute(SystemProgressionProfile.Attribute.POWER).rank());
        assertEquals(0, profile.attribute(SystemProgressionProfile.Attribute.POWER).sublevel());
        assertEquals(SystemProgressionProfile.Rank.NORMAL,
                profile.attribute(SystemProgressionProfile.Attribute.SPEED).rank());
        assertEquals(-1, profile.attribute(SystemProgressionProfile.Attribute.SPEED).sublevel());
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, profile.overallRank());
    }

    @Test
    public void storesAbilityProgressIndividuallyWithoutCalculatingIt() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setAbilityState("essence:dark", "ability:test-ability-1",
                SystemProgressionProfile.Rank.IRON, 2, 65,
                SystemProgressionProfile.Provenance.BOOK_CANON,
                "test:ability-observation-fixture");

        assertEquals(1, profile.abilities().size());
        SystemProgressionProfile.AbilityTrack track = profile.abilities().get(0);
        assertEquals("essence:dark", track.essenceId());
        assertEquals("ability:test-ability-1", track.abilityId());
        assertEquals(SystemProgressionProfile.Rank.IRON, track.rank());
        assertEquals(2, track.subrank());
        assertEquals(65, track.progressPercent());
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, profile.overallRank());
    }

    @Test
    public void storesDifferentObservedProgressForAbilitiesOfTheSameEssence() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        String source = "test:ability-progress-fixture";
        profile.setAbilityState("essence-test", "ability-test-1", "type-test",
                SystemProgressionProfile.Rank.IRON, 2, 99,
                SystemProgressionProfile.Provenance.GAME_DESIGN, source);
        profile.setAbilityState("essence-test", "ability-test-2", "type-test",
                SystemProgressionProfile.Rank.IRON, 2, 12,
                SystemProgressionProfile.Provenance.GAME_DESIGN, source);

        assertEquals(2, profile.abilities().size());
        assertEquals(99, profile.abilities().get(0).progressPercent());
        assertEquals(12, profile.abilities().get(1).progressPercent());
        assertEquals("type-test", profile.abilities().get(0).abilityType());
        assertEquals("type-test", profile.abilities().get(1).abilityType());
        assertEquals(SystemProgressionProfile.Provenance.GAME_DESIGN,
                profile.abilities().get(0).provenance());
    }

    @Test
    public void leavesUnobservedAbilityFieldsExplicitlyUnknown() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setAbilityState("essence:unknown", "ability:unknown",
                SystemProgressionProfile.Rank.UNKNOWN, -1, -1,
                SystemProgressionProfile.Provenance.UNKNOWN, "unverified");

        SystemProgressionProfile.AbilityTrack track = profile.abilities().get(0);
        assertEquals(-1, track.subrank());
        assertEquals(-1, track.progressPercent());
    }

    @Test
    public void updatesExistingAbilityObservationInsteadOfDuplicatingIt() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setAbilityState("essence:dark", "ability:one",
                SystemProgressionProfile.Rank.IRON, 0, 20,
                SystemProgressionProfile.Provenance.BOOK_CANON, "Book 3 status sheet");
        profile.setAbilityState("essence:dark", "ability:one",
                SystemProgressionProfile.Rank.IRON, 1, 45,
                SystemProgressionProfile.Provenance.BOOK_CANON, "Later status sheet");

        assertEquals(1, profile.abilities().size());
        assertEquals(1, profile.abilities().get(0).subrank());
        assertEquals(45, profile.abilities().get(0).progressPercent());
    }

    @Test
    public void savesAndRestoresIndividualAbilityObservation() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setAbilityState("dark", "test-ability-1", "test-type",
                SystemProgressionProfile.Rank.IRON, 2, 65,
                SystemProgressionProfile.Provenance.BOOK_CANON,
                "test:ability-observation-fixture");

        Bundle bundle = new Bundle();
        profile.storeInBundle(bundle);
        SystemProgressionProfile restored = new SystemProgressionProfile();
        restored.restoreFromBundle(bundle);

        assertEquals(1, restored.abilities().size());
        SystemProgressionProfile.AbilityTrack track = restored.abilities().get(0);
        assertEquals("dark", track.essenceId());
        assertEquals("test-ability-1", track.abilityId());
        assertEquals("test-type", track.abilityType());
        assertEquals(SystemProgressionProfile.Rank.IRON, track.rank());
        assertEquals(2, track.subrank());
        assertEquals(65, track.progressPercent());
        assertEquals(SystemProgressionProfile.Provenance.BOOK_CANON, track.provenance());
        assertEquals("test:ability-observation-fixture", track.sourceRef());
    }

    @Test
    public void appendsSourceLinkedEventsInSequence() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        SystemProgressionProfile.ProgressionEvent first = profile.appendEvent(
                "event-1", SystemProgressionProfile.EventType.TRAINING, "power",
                SystemProgressionProfile.Provenance.BOOK_CANON,
                "HWFWM Book 5, Chapter 18", "Training observation only",
                true, false, false);
        SystemProgressionProfile.ProgressionEvent second = profile.appendEvent(
                "event-2", SystemProgressionProfile.EventType.ABILITY_USE, "ability:dark-1",
                SystemProgressionProfile.Provenance.INFERENCE,
                "Research note: ability mastery", "No automatic award",
                false, false, false);

        assertEquals(1, first.sequence());
        assertEquals(2, second.sequence());
        assertEquals(2, profile.events().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateEventIds() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.appendEvent("same", SystemProgressionProfile.EventType.TRAINING, "power",
                SystemProgressionProfile.Provenance.GAME_DESIGN, "design:training",
                "", false, false, false);
        profile.appendEvent("same", SystemProgressionProfile.EventType.MASTERY, "power",
                SystemProgressionProfile.Provenance.GAME_DESIGN, "design:mastery",
                "", false, false, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsExecutableInferenceRecords() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.appendEvent("event", SystemProgressionProfile.EventType.RANK_THRESHOLD, "overall",
                SystemProgressionProfile.Provenance.INFERENCE, "research:unverified-formula",
                "Unverified inferred formula", true, true, true);
    }

    @Test
    public void verifiedApprovedBookCanonAndSecondaryLawEventsCanBeMarkedExecutable() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        SystemProgressionProfile.ProgressionEvent event = profile.appendEvent(
                "law-event", SystemProgressionProfile.EventType.ATTRIBUTE_ADVANCEMENT, "power",
                SystemProgressionProfile.Provenance.LAW_VERIFIED, "Scofox LAW rule: LAW-001",
                "Approved event record", true, true, true);
        assertTrue(event.verified());
        assertTrue(event.executable());
        assertTrue(event.approvedForRuntime());

        SystemProgressionProfile.ProgressionEvent bookEvent = profile.appendEvent(
                "book-event", SystemProgressionProfile.EventType.RANK_THRESHOLD, "overall",
                SystemProgressionProfile.Provenance.BOOK_CANON, "HWFWM Book 5, Chapter 4",
                "Explicit book rule, approved for implementation", true, true, true);
        assertTrue(bookEvent.executable());
    }


    @Test
    public void restoresMissingProfileKeysAsUnknownForLegacySaves() {
        SystemProgressionProfile restored = new SystemProgressionProfile();
        restored.restoreFromBundle(new Bundle());
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, restored.overallRank());
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN,
                restored.attribute(SystemProgressionProfile.Attribute.RECOVERY).rank());
        assertEquals(-1,
                restored.attribute(SystemProgressionProfile.Attribute.RECOVERY).sublevel());
        assertTrue(restored.events().isEmpty());
    }

    @Test
    public void savesAndRestoresProfileAndEventHistory() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.setOverallRank(SystemProgressionProfile.Rank.IRON);
        profile.setAttributeState(SystemProgressionProfile.Attribute.SPIRIT,
                SystemProgressionProfile.Rank.IRON, 1);
        profile.appendEvent("absorb-1", SystemProgressionProfile.EventType.ESSENCE_ABSORPTION,
                "essence:dark", SystemProgressionProfile.Provenance.BOOK_CANON,
                "HWFWM Book 1, Chapter 6", "Reference event only",
                true, false, false);

        Bundle bundle = new Bundle();
        profile.storeInBundle(bundle);
        SystemProgressionProfile restored = new SystemProgressionProfile();
        restored.restoreFromBundle(bundle);

        assertEquals(SystemProgressionProfile.Rank.IRON, restored.overallRank());
        assertEquals(SystemProgressionProfile.Rank.IRON,
                restored.attribute(SystemProgressionProfile.Attribute.SPIRIT).rank());
        assertEquals(1, restored.attribute(SystemProgressionProfile.Attribute.SPIRIT).sublevel());
        assertEquals(1, restored.events().size());
        assertEquals("absorb-1", restored.events().get(0).eventId());

        SystemProgressionProfile.ProgressionEvent next = restored.appendEvent(
                "training-2", SystemProgressionProfile.EventType.TRAINING, "spirit",
                SystemProgressionProfile.Provenance.GAME_DESIGN, "design:training",
                "", false, false, false);
        assertEquals(2, next.sequence());
    }
    @Test
    public void restoredEventWithMissingProvenanceCannotRemainExecutable() {
        Bundle bundle = new Bundle();
        bundle.put("executable", true);
        bundle.put("verified", true);
        bundle.put("approved", true);

        SystemProgressionProfile.ProgressionEvent event =
                new SystemProgressionProfile.ProgressionEvent();
        event.restoreFromBundle(bundle);

        assertEquals(SystemProgressionProfile.Provenance.UNKNOWN, event.provenance());
        assertFalse(event.executable());
    }

    @Test
    public void restoredEventWithInvalidProvenanceCannotRemainExecutable() {
        Bundle bundle = new Bundle();
        bundle.put("provenance", "NOT_A_PROVENANCE");
        bundle.put("executable", true);
        bundle.put("verified", true);
        bundle.put("approved", true);

        SystemProgressionProfile.ProgressionEvent event =
                new SystemProgressionProfile.ProgressionEvent();
        event.restoreFromBundle(bundle);

        assertEquals(SystemProgressionProfile.Provenance.UNKNOWN, event.provenance());
        assertFalse(event.executable());
    }

    @Test
    public void restoredAbilityWithMissingProvenanceRemainsUnknown() {
        SystemProgressionProfile.AbilityTrack ability =
                new SystemProgressionProfile.AbilityTrack();
        ability.restoreFromBundle(new Bundle());

        assertEquals(SystemProgressionProfile.Provenance.UNKNOWN, ability.provenance());
        assertEquals(SystemProgressionProfile.Rank.UNKNOWN, ability.rank());
        assertEquals(-1, ability.subrank());
        assertEquals(-1, ability.progressPercent());
    }

}
