package com.shatteredpixel.shatteredpixeldungeon.system.rules;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ProjectSystemRulesetTest {

    private final ProjectSystemRuleset rules = ProjectSystemRuleset.prototypeDefaults();

    @Test
    public void prototypeDefaultsMatchPythonRuleset() {
        assertEquals("project-system-core", rules.getRulesetId());
        assertEquals(1, rules.getVersion());
        assertEquals(0, rules.getAttributeMin());
        assertEquals(100, rules.getAttributeMax());
        assertEquals(100L, rules.getXpPerLevel());
        assertEquals(100, rules.getMaxLevel());
        assertEquals(1, rules.levelForExperience(0));
        assertEquals(1, rules.levelForExperience(99));
        assertEquals(2, rules.levelForExperience(100));
        assertEquals(100, rules.levelForExperience(9900));
        assertEquals(100, rules.levelForExperience(100000));
    }

    @Test
    public void experienceGrantSeparatesLifetimeAndUnspentXp() {
        ProjectSystemRuleset.ExperienceGrant grant =
                rules.grantExperience(90L, 15L, 25L);

        assertEquals(90L, grant.xpBefore);
        assertEquals(115L, grant.xpAfter);
        assertEquals(15L, grant.unspentBefore);
        assertEquals(40L, grant.unspentAfter);
        assertEquals(1, grant.levelBefore);
        assertEquals(2, grant.levelAfter);
    }

    @Test
    public void experienceGrantStopsAtLevelCap() {
        ProjectSystemRuleset.ExperienceGrant grant =
                rules.grantExperience(9890L, 20L, 100L);

        assertEquals(9900L, grant.xpAfter);
        assertEquals(30L, grant.unspentAfter);
        assertEquals(100, grant.levelAfter);
    }

    @Test
    public void skillUnlockChecksLevelAndUnspentXp() {
        ProjectSystemRuleset.SkillUnlock unlock = rules.unlockSkill(
                "power-strike", 2, 30L, 150L, 50L, Collections.<String>emptyList());

        assertEquals(20L, unlock.unspentXpAfter);
        assertEquals(2, unlock.level);
        assertEquals(Collections.singletonList("power-strike"), unlock.skillsAfter);
    }

    @Test
    public void skillUnlockRejectsMissingPrerequisites() {
        assertThrows(IllegalArgumentException.class, () -> rules.unlockSkill(
                "power-strike", 3, 30L, 150L, 50L, Collections.<String>emptyList()));
    }

    @Test
    public void experienceGrantRejectsNonPositiveAwards() {
        assertThrows(IllegalArgumentException.class,
                () -> rules.grantExperience(0L, 0L, 0L));
    }
}
