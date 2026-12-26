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
    public void rejectsExecutableBookCanonOrInferenceRecords() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        profile.appendEvent("event", SystemProgressionProfile.EventType.RANK_THRESHOLD, "overall",
                SystemProgressionProfile.Provenance.BOOK_CANON, "HWFWM Book 5, Chapter 4",
                "Observed rank pace", true, true, true);
    }

    @Test
    public void onlyExplicitlyApprovedVerifiedLawEventsCanBeMarkedExecutable() {
        SystemProgressionProfile profile = new SystemProgressionProfile();
        SystemProgressionProfile.ProgressionEvent event = profile.appendEvent(
                "law-event", SystemProgressionProfile.EventType.ATTRIBUTE_ADVANCEMENT, "power",
                SystemProgressionProfile.Provenance.LAW_VERIFIED, "Scofox LAW rule: LAW-001",
                "Approved event record", true, true, true);
        assertTrue(event.verified());
        assertTrue(event.executable());
        assertTrue(event.approvedForRuntime());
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
}
