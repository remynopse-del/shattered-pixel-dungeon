package com.shatteredpixel.shatteredpixeldungeon.system.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Versioned progression rules ported from PROJECT SYSTEM's offline Python
 * simulation prototype. This is deliberately a small rules contract, not the
 * complete game's future race/class/ability/spell catalogue.
 */
public final class ProjectSystemRuleset {

    public static final String PROTOTYPE_RULESET_ID = "project-system-core";
    public static final int PROTOTYPE_RULESET_VERSION = 1;

    private final String rulesetId;
    private final int version;
    private final int attributeMin;
    private final int attributeMax;
    private final long xpPerLevel;
    private final int maxLevel;

    public ProjectSystemRuleset(String rulesetId, int version,
                                int attributeMin, int attributeMax,
                                long xpPerLevel, int maxLevel) {
        if (rulesetId == null || rulesetId.trim().isEmpty() || version < 1) {
            throw new IllegalArgumentException("Ruleset ID and positive version are required");
        }
        if (attributeMin >= attributeMax) {
            throw new IllegalArgumentException("attributeMin must be lower than attributeMax");
        }
        if (xpPerLevel < 1 || maxLevel < 1) {
            throw new IllegalArgumentException("Progression limits must be positive");
        }
        this.rulesetId = rulesetId;
        this.version = version;
        this.attributeMin = attributeMin;
        this.attributeMax = attributeMax;
        this.xpPerLevel = xpPerLevel;
        this.maxLevel = maxLevel;
    }

    /** Defaults currently defined by PROJECT SYSTEM's Python Ruleset prototype. */
    public static ProjectSystemRuleset prototypeDefaults() {
        return new ProjectSystemRuleset(
                PROTOTYPE_RULESET_ID,
                PROTOTYPE_RULESET_VERSION,
                0,
                100,
                100L,
                100
        );
    }

    public String getRulesetId() {
        return rulesetId;
    }

    public int getVersion() {
        return version;
    }

    public int getAttributeMin() {
        return attributeMin;
    }

    public int getAttributeMax() {
        return attributeMax;
    }

    public long getXpPerLevel() {
        return xpPerLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public long getMaximumExperience() {
        return xpPerLevel * (maxLevel - 1L);
    }

    /** Mirrors Ruleset.level_for_xp in PROJECT SYSTEM's Python prototype. */
    public int levelForExperience(long experience) {
        long nonNegativeExperience = Math.max(0L, experience);
        long level = 1L + nonNegativeExperience / xpPerLevel;
        return (int) Math.min(maxLevel, level);
    }

    /**
     * Mirrors grant_xp: lifetime XP determines level; unspent XP is a separate
     * pool used for skill unlock costs. XP is capped at the configured level cap.
     */
    public ExperienceGrant grantExperience(long lifetimeXp, long unspentXp, long amount) {
        if (amount < 1L) {
            throw new IllegalArgumentException("Experience award must be positive");
        }
        if (lifetimeXp < 0L || unspentXp < 0L) {
            throw new IllegalArgumentException("Experience values cannot be negative");
        }

        long xpAfter = Math.min(getMaximumExperience(), Math.addExact(lifetimeXp, amount));
        long gained = xpAfter - lifetimeXp;
        long unspentAfter = Math.addExact(unspentXp, gained);

        return new ExperienceGrant(
                lifetimeXp,
                xpAfter,
                unspentXp,
                unspentAfter,
                levelForExperience(lifetimeXp),
                levelForExperience(xpAfter)
        );
    }

    /**
     * Validates a skill unlock using the same prerequisites as the Python
     * prototype. The caller persists the returned unspent XP and skill list.
     */
    public SkillUnlock unlockSkill(String skillId, int requiredLevel, long costXp,
                                   long lifetimeXp, long unspentXp,
                                   Set<String> alreadyUnlocked) {
        String normalizedId = skillId == null ? "" : skillId.trim();
        if (normalizedId.isEmpty() || requiredLevel < 1 || costXp < 0L) {
            throw new IllegalArgumentException("Skill ID, required level, or XP cost is invalid");
        }
        if (lifetimeXp < 0L || unspentXp < 0L) {
            throw new IllegalArgumentException("Experience values cannot be negative");
        }
        if (alreadyUnlocked != null && alreadyUnlocked.contains(normalizedId)) {
            throw new IllegalArgumentException("Skill is already unlocked");
        }
        int currentLevel = levelForExperience(lifetimeXp);
        if (currentLevel < requiredLevel || unspentXp < costXp) {
            throw new IllegalArgumentException("Character does not meet skill prerequisites");
        }

        List<String> nextSkills = new ArrayList<>();
        if (alreadyUnlocked != null) {
            nextSkills.addAll(alreadyUnlocked);
        }
        nextSkills.add(normalizedId);
        return new SkillUnlock(unspentXp - costXp, currentLevel, nextSkills);
    }

    public static final class ExperienceGrant {
        public final long xpBefore;
        public final long xpAfter;
        public final long unspentBefore;
        public final long unspentAfter;
        public final int levelBefore;
        public final int levelAfter;

        private ExperienceGrant(long xpBefore, long xpAfter,
                                long unspentBefore, long unspentAfter,
                                int levelBefore, int levelAfter) {
            this.xpBefore = xpBefore;
            this.xpAfter = xpAfter;
            this.unspentBefore = unspentBefore;
            this.unspentAfter = unspentAfter;
            this.levelBefore = levelBefore;
            this.levelAfter = levelAfter;
        }
    }

    public static final class SkillUnlock {
        public final long unspentXpAfter;
        public final int level;
        public final List<String> skillsAfter;

        private SkillUnlock(long unspentXpAfter, int level, List<String> skillsAfter) {
            this.unspentXpAfter = unspentXpAfter;
            this.level = level;
            this.skillsAfter = Collections.unmodifiableList(new ArrayList<>(skillsAfter));
        }
    }
}
