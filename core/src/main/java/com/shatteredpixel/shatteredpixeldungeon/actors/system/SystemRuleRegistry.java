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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Offline, fail-closed adapter for the LAW M27 runtime-eligibility contract.
 *
 * The wire-field names and enum values mirror the LAW M27 RuleRecord model.
 * This class validates metadata only; it does not interpret effects or mutate
 * gameplay state.
 */
public final class SystemRuleRegistry {

    public enum EvidenceClass {
        LAW_VERIFIED,
        BOOK_CANON,
        INFERENCE,
        GAME_DESIGN,
        UNVERIFIED
    }

    public enum Status {
        REFERENCE_ONLY,
        PENDING_REVIEW,
        VERIFIED,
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

    /** Immutable metadata corresponding to LAW's rule_id/title/source_id record. */
    public static final class RuleRecord {
        public final String ruleId;
        public final String title;
        public final EvidenceClass evidenceClass;
        public final Status status;
        public final boolean executable;
        public final boolean approvedForRuntime;
        public final String sourceId;
        public final List<String> constraints;

        public RuleRecord(String ruleId, String title, EvidenceClass evidenceClass,
                          Status status, boolean executable,
                          boolean approvedForRuntime, String sourceId,
                          List<String> constraints) {
            if (ruleId == null || ruleId.trim().isEmpty()) {
                throw new IllegalArgumentException("Rule ID must be non-empty");
            }
            if (evidenceClass == null || status == null) {
                throw new IllegalArgumentException("Evidence class and status are required");
            }
            this.ruleId = ruleId.trim();
            this.title = title == null ? "" : title.trim();
            this.evidenceClass = evidenceClass;
            this.status = status;
            this.executable = executable;
            this.approvedForRuntime = approvedForRuntime;
            this.sourceId = sourceId == null ? "" : sourceId.trim();
            this.constraints = constraints == null
                    ? Collections.<String>emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(constraints));
        }

        /**
         * Maps a decoded LAW JSON object to the Java adapter's typed record.
         * Unknown enum values and malformed field types are rejected, never guessed.
         */
        public static RuleRecord fromLawRecord(Map<String, ?> data) {
            if (data == null) {
                throw new IllegalArgumentException("LAW rule record is required");
            }
            String ruleId = requiredString(data, "rule_id");
            String evidence = requiredString(data, "evidence_class");
            String status = requiredString(data, "status");
            String sourceId = optionalString(data, "source_id");
            String title = optionalString(data, "title");
            boolean executable = requiredBoolean(data, "executable");
            boolean approved = requiredBoolean(data, "approved_for_runtime");

            List<String> constraints = new ArrayList<>();
            Object rawConstraints = data.get("constraints");
            if (rawConstraints != null) {
                if (!(rawConstraints instanceof List<?>)) {
                    throw new IllegalArgumentException("constraints must be an array");
                }
                for (Object item : (List<?>) rawConstraints) {
                    if (!(item instanceof String)) {
                        throw new IllegalArgumentException("constraints entries must be strings");
                    }
                    constraints.add((String) item);
                }
            }

            try {
                EvidenceClass evidenceClass = EvidenceClass.valueOf(
                        evidence.toUpperCase(Locale.ROOT));
                Status recordStatus = Status.valueOf(status.toUpperCase(Locale.ROOT));
                return new RuleRecord(ruleId, title, evidenceClass, recordStatus,
                        executable, approved, sourceId, constraints);
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Unsupported LAW evidence_class or status value", exception);
            }
        }

        private static String requiredString(Map<String, ?> data, String key) {
            Object value = data.get(key);
            if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
                throw new IllegalArgumentException(key + " must be a non-empty string");
            }
            return ((String) value).trim();
        }

        private static String optionalString(Map<String, ?> data, String key) {
            Object value = data.get(key);
            if (value == null) return "";
            if (!(value instanceof String)) {
                throw new IllegalArgumentException(key + " must be a string");
            }
            return ((String) value).trim();
        }

        private static boolean requiredBoolean(Map<String, ?> data, String key) {
            Object value = data.get(key);
            if (!(value instanceof Boolean)) {
                throw new IllegalArgumentException(key + " must be a boolean");
            }
            return (Boolean) value;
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
        if (records.containsKey(record.ruleId)) {
            throw new IllegalArgumentException("Duplicate rule ID: " + record.ruleId);
        }
        records.put(record.ruleId, record);
    }

    /** Unknown or incomplete records always fail closed. */
    public Decision evaluate(String ruleId) {
        String id = ruleId == null ? "" : ruleId.trim();
        RuleRecord record = records.get(id);
        if (record == null) {
            return new Decision(id, false, BlockReason.UNKNOWN_RULE);
        }
        if (record.sourceId.isEmpty()) {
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
