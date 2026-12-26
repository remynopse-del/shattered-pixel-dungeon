package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemAbilityDefinitionTest {

    @Test
    public void keepsRankEffectsAndSourceMetadataInAnImmutableDefinition() {
        Map<SystemProgressionProfile.Rank, String> effects =
                new EnumMap<>(SystemProgressionProfile.Rank.class);
        effects.put(SystemProgressionProfile.Rank.IRON, "Iron-rank reference effect");
        List<String> tags = new ArrayList<>();
        tags.add("reference-tag");

        SystemAbilityDefinition definition = new SystemAbilityDefinition(
                "essence:example", "ability:example", "Example", "spell",
                "Reference-only description", tags, "unknown", "unknown", effects,
                "No gate recorded", SystemProgressionProfile.Provenance.BOOK_CANON,
                "HWFWM:book-chapter-panel", true, false);

        tags.add("later-mutation");
        effects.put(SystemProgressionProfile.Rank.BRONZE, "not copied into definition");

        assertEquals(1, definition.classifications().size());
        assertFalse(definition.rankEffects().containsKey(SystemProgressionProfile.Rank.BRONZE));
        assertEquals("Iron-rank reference effect",
                definition.rankEffects().get(SystemProgressionProfile.Rank.IRON));
        assertFalse(definition.isRuntimeEligible());
    }

    @Test
    public void verifiedApprovedBookCanonAndSecondaryLawDefinitionsPassMetadataGate() {
        SystemAbilityDefinition allowed = definition(
                SystemProgressionProfile.Provenance.LAW_VERIFIED, true, true);
        SystemAbilityDefinition unapproved = definition(
                SystemProgressionProfile.Provenance.LAW_VERIFIED, true, false);
        SystemAbilityDefinition book = definition(
                SystemProgressionProfile.Provenance.BOOK_CANON, true, true);

        assertTrue(allowed.isRuntimeEligible());
        assertFalse(unapproved.isRuntimeEligible());
        assertTrue(book.isRuntimeEligible());
        SystemAbilityDefinition inference = definition(
                SystemProgressionProfile.Provenance.INFERENCE, true, true);
        assertFalse(inference.isRuntimeEligible());
    }

    @Test(expected = IllegalArgumentException.class)
    public void requiresAbilityAndEssenceIdentity() {
        new SystemAbilityDefinition("", "ability:example", "", "", "", null,
                "", "", null, "", SystemProgressionProfile.Provenance.UNKNOWN,
                "source:unknown", false, false);
    }

    private static SystemAbilityDefinition definition(
            SystemProgressionProfile.Provenance provenance,
            boolean verified, boolean approved) {
        return new SystemAbilityDefinition("essence:example", "ability:example",
                "Example", "unknown", "", null, "", "", null, "",
                provenance, "source:fixture", verified, approved);
    }
}
