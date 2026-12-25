/*
 * Shattered System Dungeon
 * Copyright (C) 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.system;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Offline, fail-closed adapter for the LAW M27 runtime-eligibility contract.
 *
 * This class validates provenance and approval only. It does not interpret rule
 * effects, calculate attributes, resolve combat, or promote book observations
 * into LAW rules. No rules are bundled or approved by this foundation.
 */
public final class SystemRuleRegistry {

    public enum EvidenceClass {
        LAW_VERIFIED,
        BOOK_CANON,
        COMMUNITY,
        INFERENCE,
        ORIGINAL_GAME_DESIGN,
        UNKNOWN
    }

    public enum Status {
        VERIFIED,
        PROPOSED,
        UNVERIFIED,
        REJECTED
    }

    public enum BlockReason {
        NONE,
        UNKNOWN_RULE,
        NOT_LAW_VERIFIED,
        NOT_VERIFIED,
        NOT_EXECUTABLE,
        NOT_APPROVED_FOR_RUNTIME,
        MISSING_SOURCE
    }

    /** Immutable metadata only; effect payloads belong to a later validated rules layer. */
    public static final class RuleRecord {
        public final String id;
        public final int version;
        public final EvidenceClass evidenceClass;
        public final Status status;
        public final boolean executable;
        public final boolean approvedForRuntime;
        public final String sourceRef;

        public RuleRecord(String id, int version, EvidenceClass evidenceClass,
                          Status status, boolean executable,
                          boolean approvedForRuntime, String sourceRef) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Rule ID must be non-empty");
            }
            if (version < 1) {
                throw new IllegalArgumentException("Rule version must be positive");
            }
            if (evidenceClass == null || status == null) {
                throw new IllegalArgumentException("Evidence class and status are required");
            }
            this.id = id.trim();
            this.version = version;
            this.evidenceClass = evidenceClass;
            this.status = status;
            this.executable = executable;
            this.approvedForRuntime = approvedForRuntime;
            this.sourceRef = sourceRef == null ? "" : sourceRef.trim();
        }
    }

    public static final class Decision {
        public final String ruleId;
        public final boolean allowed;
        public final BlockReason reason;

        private Decision(String ruleId, boolean allowed, BlockReason reason) {
            this.ruleId = ruleId;
            this.allowed = allowed;
            this.reason = reason;
        }
    }

    private final Map<String, RuleRecord> records = new HashMap<>();

    /** Reject duplicate IDs rather than silently replacing a source record. */
    public void register(RuleRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Rule record is required");
        }
        if (records.containsKey(record.id)) {
            throw new IllegalArgumentException("Duplicate rule ID: " + record.id);
        }
        records.put(record.id, record);
    }

    /** Unknown or incomplete records always fail closed. */
    public Decision evaluate(String ruleId) {
        String id = ruleId == null ? "" : ruleId.trim();
        RuleRecord record = records.get(id);
        if (record == null) {
            return new Decision(id, false, BlockReason.UNKNOWN_RULE);
        }
        if (record.sourceRef.isEmpty()) {
            return new Decision(id, false, BlockReason.MISSING_SOURCE);
        }
        if (record.evidenceClass != EvidenceClass.LAW_VERIFIED) {
            return new Decision(id, false, BlockReason.NOT_LAW_VERIFIED);
        }
        if (record.status != Status.VERIFIED) {
            return new Decision(id, false, BlockReason.NOT_VERIFIED);
        }
        if (!record.executable) {
            return new Decision(id, false, BlockReason.NOT_EXECUTABLE);
        }
        if (!record.approvedForRuntime) {
            return new Decision(id, false, BlockReason.NOT_APPROVED_FOR_RUNTIME);
        }
        return new Decision(id, true, BlockReason.NONE);
    }

    public RuleRecord get(String ruleId) {
        if (ruleId == null) return null;
        return records.get(ruleId.trim());
    }

    public Map<String, RuleRecord> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(records));
    }

    public int size() {
        return records.size();
    }
}
