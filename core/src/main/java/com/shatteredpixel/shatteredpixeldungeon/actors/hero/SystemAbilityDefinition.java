package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable catalogue metadata for one ability.
 *
 * Definitions are static reference data, not Hero save state. Character-specific
 * rank and progress remain in SystemProgressionProfile.AbilityTrack.
 * This class does not execute effects or calculate advancement.
 */
public final class SystemAbilityDefinition {

    private final String essenceId;
    private final String abilityId;
    private final String displayName;
    private final String abilityType;
    private final String description;
    private final List<String> classifications;
    private final String resourceCost;
    private final String cooldown;
    private final Map<SystemProgressionProfile.Rank, String> rankEffects;
    private final String advancementGate;
    private final SystemProgressionProfile.Provenance provenance;
    private final String sourceRef;
    private final boolean verified;
    private final boolean approvedForRuntime;

    public SystemAbilityDefinition(
            String essenceId,
            String abilityId,
            String displayName,
            String abilityType,
            String description,
            List<String> classifications,
            String resourceCost,
            String cooldown,
            Map<SystemProgressionProfile.Rank, String> rankEffects,
            String advancementGate,
            SystemProgressionProfile.Provenance provenance,
            String sourceRef,
            boolean verified,
            boolean approvedForRuntime) {

        this.essenceId = required(essenceId, "essenceId");
        this.abilityId = required(abilityId, "abilityId");
        this.displayName = optional(displayName);
        this.abilityType = optional(abilityType);
        this.description = optional(description);
        this.classifications = immutableStrings(classifications);
        this.resourceCost = optional(resourceCost);
        this.cooldown = optional(cooldown);
        this.rankEffects = immutableEffects(rankEffects);
        this.advancementGate = optional(advancementGate);
        if (provenance == null) {
            throw new IllegalArgumentException("provenance is required");
        }
        this.provenance = provenance;
        this.sourceRef = required(sourceRef, "sourceRef");
        this.verified = verified;
        this.approvedForRuntime = approvedForRuntime;
    }

    public String essenceId() { return essenceId; }
    public String abilityId() { return abilityId; }
    public String displayName() { return displayName; }
    public String abilityType() { return abilityType; }
    public String description() { return description; }
    public List<String> classifications() { return classifications; }
    public String resourceCost() { return resourceCost; }
    public String cooldown() { return cooldown; }
    public Map<SystemProgressionProfile.Rank, String> rankEffects() { return rankEffects; }
    public String advancementGate() { return advancementGate; }
    public SystemProgressionProfile.Provenance provenance() { return provenance; }
    public String sourceRef() { return sourceRef; }
    public boolean verified() { return verified; }
    public boolean approvedForRuntime() { return approvedForRuntime; }

    /**
     * Metadata gate only. This definition still has no effect executor.
     * Book-canon records are primary and may pass this gate when verified and explicitly approved. LAW-verified records may also pass as secondary cross-checks. Inference, game-design and unknown records remain reference-only.
     */
    public boolean isRuntimeEligible() {
        return (provenance == SystemProgressionProfile.Provenance.BOOK_CANON
                || provenance == SystemProgressionProfile.Provenance.LAW_VERIFIED)
                && verified && approvedForRuntime;
    }

    private static String required(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    private static String optional(String value) {
        return value == null ? "" : value.trim();
    }

    private static List<String> immutableStrings(List<String> values) {
        ArrayList<String> copy = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.trim().isEmpty()) copy.add(value.trim());
            }
        }
        return Collections.unmodifiableList(copy);
    }

    private static Map<SystemProgressionProfile.Rank, String> immutableEffects(
            Map<SystemProgressionProfile.Rank, String> effects) {
        EnumMap<SystemProgressionProfile.Rank, String> copy =
                new EnumMap<>(SystemProgressionProfile.Rank.class);
        if (effects != null) {
            for (Map.Entry<SystemProgressionProfile.Rank, String> entry : effects.entrySet()) {
                if (entry.getKey() != null && entry.getKey() != SystemProgressionProfile.Rank.UNKNOWN
                        && entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                    copy.put(entry.getKey(), entry.getValue().trim());
                }
            }
        }
        return Collections.unmodifiableMap(copy);
    }
}
