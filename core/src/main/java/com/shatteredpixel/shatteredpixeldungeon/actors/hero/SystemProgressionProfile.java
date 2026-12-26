package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data-only System progression state.
 *
 * This profile intentionally records progression without awarding it. It does
 * not calculate XP, rank thresholds, attribute growth, ability effects or
 * combat modifiers. Unknown values remain explicit until an approved rule
 * supplies them.
 */
public final class SystemProgressionProfile implements Bundlable {

    public enum Rank {
        UNKNOWN, NORMAL, IRON, BRONZE, SILVER, GOLD, DIAMOND
    }

    public enum Attribute {
        POWER, SPEED, SPIRIT, RECOVERY
    }

    public enum EventType {
        TRAINING, ABILITY_USE, MASTERY, ESSENCE_ABSORPTION,
        ATTRIBUTE_ADVANCEMENT, RANK_THRESHOLD, CHALLENGE_OUTCOME
    }

    public enum Provenance {
        LAW_VERIFIED, BOOK_CANON, INFERENCE, GAME_DESIGN, UNKNOWN
    }

    private static final String SCHEMA_VERSION = "schema_version";
    private static final String OVERALL_RANK = "overall_rank";
    private static final String ATTRIBUTES = "attributes";
    private static final String ABILITIES = "abilities";
    private static final String EVENTS = "events";
    private static final String NEXT_SEQUENCE = "next_sequence";

    private int schemaVersion = 1;
    private Rank overallRank = Rank.UNKNOWN;
    private ArrayList<AttributeTrack> attributes = new ArrayList<>();
    private ArrayList<AbilityTrack> abilities = new ArrayList<>();
    private ArrayList<ProgressionEvent> events = new ArrayList<>();
    private int nextSequence = 1;

    public SystemProgressionProfile() {
        for (Attribute attribute : Attribute.values()) {
            attributes.add(new AttributeTrack(attribute, Rank.UNKNOWN, -1));
        }
    }

    public Rank overallRank() {
        return overallRank;
    }

    /** Sets an explicitly sourced rank; does not perform rank advancement. */
    public void setOverallRank(Rank rank) {
        if (rank == null) throw new IllegalArgumentException("Overall rank is required");
        overallRank = rank;
    }

    public AttributeTrack attribute(Attribute attribute) {
        if (attribute == null) throw new IllegalArgumentException("Attribute is required");
        for (AttributeTrack track : attributes) {
            if (track.attribute() == attribute) return track.copy();
        }
        throw new IllegalStateException("Missing attribute track: " + attribute);
    }

    /** Stores reviewed state only; this method never calculates progress. */
    public void setAttributeState(Attribute attribute, Rank rank, int sublevel) {
        if (attribute == null || rank == null) {
            throw new IllegalArgumentException("Attribute and rank are required");
        }
        if (sublevel < -1) throw new IllegalArgumentException("Sublevel cannot be below -1");
        for (int i = 0; i < attributes.size(); i++) {
            if (attributes.get(i).attribute() == attribute) {
                attributes.set(i, new AttributeTrack(attribute, rank, sublevel));
                return;
            }
        }
        throw new IllegalStateException("Missing attribute track: " + attribute);
    }

    /**
     * Stores an individually observed ability state. Rank, subrank and progress
     * are recorded independently; this method never awards or calculates them.
     * A value of -1 means the source did not establish that field.
     */
    public void setAbilityState(String essenceId, String abilityId, Rank rank,
                                int subrank, int progressPercent,
                                Provenance provenance, String sourceRef) {
        setAbilityState(essenceId, abilityId, "", rank, subrank,
                progressPercent, provenance, sourceRef);
    }

    /** Stores a source-observed ability type label without assigning gameplay meaning to it. */
    public void setAbilityState(String essenceId, String abilityId, String abilityType,
                                Rank rank, int subrank, int progressPercent,
                                Provenance provenance, String sourceRef) {
        requireText(essenceId, "essenceId");
        requireText(abilityId, "abilityId");
        requireText(sourceRef, "sourceRef");
        if (rank == null || provenance == null) {
            throw new IllegalArgumentException("Ability rank and provenance are required");
        }
        if (subrank < -1) throw new IllegalArgumentException("Subrank cannot be below -1");
        if (progressPercent < -1 || progressPercent > 100) {
            throw new IllegalArgumentException("Progress must be unknown (-1) or 0..100");
        }
        String observedType = abilityType == null ? "" : abilityType.trim();
        AbilityTrack replacement = new AbilityTrack(essenceId, abilityId, observedType, rank,
                subrank, progressPercent, provenance, sourceRef);
        for (int i = 0; i < abilities.size(); i++) {
            AbilityTrack current = abilities.get(i);
            if (current.essenceId().equals(essenceId)
                    && current.abilityId().equals(abilityId)) {
                abilities.set(i, replacement);
                return;
            }
        }
        abilities.add(replacement);
    }

    public List<AbilityTrack> abilities() {
        ArrayList<AbilityTrack> copy = new ArrayList<>();
        for (AbilityTrack ability : abilities) copy.add(ability.copy());
        return Collections.unmodifiableList(copy);
    }

    /**
     * Appends a source-linked event. Existing events cannot be edited or
     * removed through this API. The record is evidence/history, not an award.
     */
    public ProgressionEvent appendEvent(
            String eventId,
            EventType type,
            String subjectId,
            Provenance provenance,
            String sourceRef,
            String detail,
            boolean verified,
            boolean executable,
            boolean approvedForRuntime) {

        requireText(eventId, "eventId");
        requireText(subjectId, "subjectId");
        requireText(sourceRef, "sourceRef");
        if (type == null || provenance == null) {
            throw new IllegalArgumentException("Event type and provenance are required");
        }
        if (executable && !isRuntimeApproved(provenance, verified, approvedForRuntime)) {
            throw new IllegalArgumentException(
                    "Only verified, explicitly approved book-canon or secondary LAW records may be executable");
        }
        for (ProgressionEvent event : events) {
            if (event.eventId().equals(eventId)) {
                throw new IllegalArgumentException("Progression event ID already exists: " + eventId);
            }
        }
        ProgressionEvent event = new ProgressionEvent(
                nextSequence++, eventId, type, subjectId, provenance,
                sourceRef, detail == null ? "" : detail,
                verified, executable, approvedForRuntime);
        events.add(event);
        return event.copy();
    }

    public List<ProgressionEvent> events() {
        ArrayList<ProgressionEvent> copy = new ArrayList<>();
        for (ProgressionEvent event : events) copy.add(event.copy());
        return Collections.unmodifiableList(copy);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(SCHEMA_VERSION, schemaVersion);
        bundle.put(OVERALL_RANK, overallRank);
        bundle.put(ATTRIBUTES, attributes);
        bundle.put(ABILITIES, abilities);
        bundle.put(EVENTS, events);
        bundle.put(NEXT_SEQUENCE, nextSequence);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        schemaVersion = bundle.getInt(SCHEMA_VERSION);
        if (schemaVersion <= 0) schemaVersion = 1;
        overallRank = bundle.contains(OVERALL_RANK)
                ? bundle.getEnum(OVERALL_RANK, Rank.class) : Rank.UNKNOWN;

        attributes = new ArrayList<>();
        if (bundle.contains(ATTRIBUTES)) {
            Collection<Bundlable> restored = bundle.getCollection(ATTRIBUTES);
            for (Bundlable item : restored) {
                if (item instanceof AttributeTrack) attributes.add(((AttributeTrack) item).copy());
            }
        }
        for (Attribute attribute : Attribute.values()) {
            boolean present = false;
            for (AttributeTrack track : attributes) {
                if (track.attribute() == attribute) present = true;
            }
            if (!present) attributes.add(new AttributeTrack(attribute, Rank.UNKNOWN, -1));
        }

        abilities = new ArrayList<>();
        if (bundle.contains(ABILITIES)) {
            Collection<Bundlable> restored = bundle.getCollection(ABILITIES);
            for (Bundlable item : restored) {
                if (item instanceof AbilityTrack) abilities.add(((AbilityTrack) item).copy());
            }
        }

        events = new ArrayList<>();
        if (bundle.contains(EVENTS)) {
            Collection<Bundlable> restored = bundle.getCollection(EVENTS);
            Set<String> ids = new HashSet<>();
            for (Bundlable item : restored) {
                if (item instanceof ProgressionEvent) {
                    ProgressionEvent event = ((ProgressionEvent) item).copy();
                    if (ids.add(event.eventId())) events.add(event);
                }
            }
        }
        int highestSequence = 0;
        for (ProgressionEvent event : events) highestSequence = Math.max(highestSequence, event.sequence());
        nextSequence = Math.max(bundle.getInt(NEXT_SEQUENCE), highestSequence + 1);
    }

    /** Books are the primary authority; Scofox/LAW may corroborate or constrain implementation. */
    private static boolean isRuntimeApproved(Provenance provenance, boolean verified,
                                             boolean approvedForRuntime) {
        return (provenance == Provenance.BOOK_CANON || provenance == Provenance.LAW_VERIFIED)
                && verified && approvedForRuntime;
    }

    private static Provenance readProvenance(Bundle bundle, String key) {
        if (!bundle.contains(key)) return Provenance.UNKNOWN;
        try {
            return Provenance.valueOf(bundle.getString(key));
        } catch (RuntimeException invalidValue) {
            return Provenance.UNKNOWN;
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }

    public static final class AttributeTrack implements Bundlable {
        private static final String ATTRIBUTE = "attribute";
        private static final String RANK = "rank";
        private static final String SUBLEVEL = "sublevel";

        private Attribute attribute = Attribute.POWER;
        private Rank rank = Rank.UNKNOWN;
        private int sublevel = -1;

        public AttributeTrack() {}

        private AttributeTrack(Attribute attribute, Rank rank, int sublevel) {
            this.attribute = attribute;
            this.rank = rank;
            this.sublevel = sublevel;
        }

        public Attribute attribute() { return attribute; }
        public Rank rank() { return rank; }
        public int sublevel() { return sublevel; }

        private AttributeTrack copy() {
            return new AttributeTrack(attribute, rank, sublevel);
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put(ATTRIBUTE, attribute);
            bundle.put(RANK, rank);
            bundle.put(SUBLEVEL, sublevel);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            attribute = bundle.getEnum(ATTRIBUTE, Attribute.class);
            rank = bundle.getEnum(RANK, Rank.class);
            sublevel = bundle.getInt(SUBLEVEL);
            if (attribute == null) attribute = Attribute.POWER;
            if (rank == null) rank = Rank.UNKNOWN;
            if (sublevel < -1) sublevel = -1;
        }
    }

    /** Per-ability state, kept separate from Essence and attribute progression. */
    public static final class AbilityTrack implements Bundlable {
        private static final String ESSENCE_ID = "essence_id";
        private static final String ABILITY_ID = "ability_id";
        private static final String ABILITY_TYPE = "ability_type";
        private static final String RANK = "rank";
        private static final String SUBRANK = "subrank";
        private static final String PROGRESS = "progress_percent";
        private static final String PROVENANCE = "provenance";
        private static final String SOURCE_REF = "source_ref";

        private String essenceId = "";
        private String abilityId = "";
        private String abilityType = "";
        private Rank rank = Rank.UNKNOWN;
        private int subrank = -1;
        private int progressPercent = -1;
        private Provenance provenance = Provenance.UNKNOWN;
        private String sourceRef = "";

        public AbilityTrack() {}

        private AbilityTrack(String essenceId, String abilityId, String abilityType, Rank rank,
                             int subrank, int progressPercent,
                             Provenance provenance, String sourceRef) {
            this.essenceId = essenceId;
            this.abilityId = abilityId;
            this.abilityType = abilityType;
            this.rank = rank;
            this.subrank = subrank;
            this.progressPercent = progressPercent;
            this.provenance = provenance;
            this.sourceRef = sourceRef;
        }

        public String essenceId() { return essenceId; }
        public String abilityId() { return abilityId; }
        public String abilityType() { return abilityType; }
        public Rank rank() { return rank; }
        public int subrank() { return subrank; }
        public int progressPercent() { return progressPercent; }
        public Provenance provenance() { return provenance; }
        public String sourceRef() { return sourceRef; }

        private AbilityTrack copy() {
            return new AbilityTrack(essenceId, abilityId, abilityType, rank, subrank,
                    progressPercent, provenance, sourceRef);
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put(ESSENCE_ID, essenceId);
            bundle.put(ABILITY_ID, abilityId);
            bundle.put(ABILITY_TYPE, abilityType);
            bundle.put(RANK, rank);
            bundle.put(SUBRANK, subrank);
            bundle.put(PROGRESS, progressPercent);
            bundle.put(PROVENANCE, provenance);
            bundle.put(SOURCE_REF, sourceRef);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            essenceId = safe(bundle.getString(ESSENCE_ID));
            abilityId = safe(bundle.getString(ABILITY_ID));
            abilityType = safe(bundle.getString(ABILITY_TYPE));
            rank = bundle.getEnum(RANK, Rank.class);
            subrank = bundle.getInt(SUBRANK);
            progressPercent = bundle.contains(PROGRESS) ? bundle.getInt(PROGRESS) : -1;
            provenance = readProvenance(bundle, PROVENANCE);
            sourceRef = safe(bundle.getString(SOURCE_REF));
            if (rank == null) rank = Rank.UNKNOWN;
            if (provenance == null) provenance = Provenance.UNKNOWN;
            if (subrank < -1) subrank = -1;
            if (progressPercent < -1 || progressPercent > 100) progressPercent = -1;
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }

    public static final class ProgressionEvent implements Bundlable {
        private static final String SEQUENCE = "sequence";
        private static final String EVENT_ID = "event_id";
        private static final String TYPE = "type";
        private static final String SUBJECT_ID = "subject_id";
        private static final String PROVENANCE = "provenance";
        private static final String SOURCE_REF = "source_ref";
        private static final String DETAIL = "detail";
        private static final String VERIFIED = "verified";
        private static final String EXECUTABLE = "executable";
        private static final String APPROVED = "approved";

        private int sequence;
        private String eventId = "";
        private EventType type = EventType.TRAINING;
        private String subjectId = "";
        private Provenance provenance = Provenance.UNKNOWN;
        private String sourceRef = "";
        private String detail = "";
        private boolean verified;
        private boolean executable;
        private boolean approvedForRuntime;

        public ProgressionEvent() {}

        private ProgressionEvent(int sequence, String eventId, EventType type,
                                 String subjectId, Provenance provenance,
                                 String sourceRef, String detail, boolean verified,
                                 boolean executable, boolean approvedForRuntime) {
            this.sequence = sequence;
            this.eventId = eventId;
            this.type = type;
            this.subjectId = subjectId;
            this.provenance = provenance;
            this.sourceRef = sourceRef;
            this.detail = detail;
            this.verified = verified;
            this.executable = executable;
            this.approvedForRuntime = approvedForRuntime;
        }

        public int sequence() { return sequence; }
        public String eventId() { return eventId; }
        public EventType type() { return type; }
        public String subjectId() { return subjectId; }
        public Provenance provenance() { return provenance; }
        public String sourceRef() { return sourceRef; }
        public String detail() { return detail; }
        public boolean verified() { return verified; }
        public boolean executable() { return executable; }
        public boolean approvedForRuntime() { return approvedForRuntime; }

        private ProgressionEvent copy() {
            return new ProgressionEvent(sequence, eventId, type, subjectId,
                    provenance, sourceRef, detail, verified, executable, approvedForRuntime);
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put(SEQUENCE, sequence);
            bundle.put(EVENT_ID, eventId);
            bundle.put(TYPE, type);
            bundle.put(SUBJECT_ID, subjectId);
            bundle.put(PROVENANCE, provenance);
            bundle.put(SOURCE_REF, sourceRef);
            bundle.put(DETAIL, detail);
            bundle.put(VERIFIED, verified);
            bundle.put(EXECUTABLE, executable);
            bundle.put(APPROVED, approvedForRuntime);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            sequence = bundle.getInt(SEQUENCE);
            eventId = safe(bundle.getString(EVENT_ID));
            type = bundle.getEnum(TYPE, EventType.class);
            subjectId = safe(bundle.getString(SUBJECT_ID));
            provenance = readProvenance(bundle, PROVENANCE);
            sourceRef = safe(bundle.getString(SOURCE_REF));
            detail = safe(bundle.getString(DETAIL));
            verified = bundle.getBoolean(VERIFIED);
            executable = bundle.getBoolean(EXECUTABLE);
            approvedForRuntime = bundle.getBoolean(APPROVED);
            if (type == null) type = EventType.TRAINING;
            if (provenance == null) provenance = Provenance.UNKNOWN;
            // Revalidate the LAW gate on restore; malformed or older records fail closed.
            if (executable && !isRuntimeApproved(provenance, verified, approvedForRuntime)) {
                executable = false;
            }
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }
}
