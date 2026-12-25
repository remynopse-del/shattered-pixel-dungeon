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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Offline, fail-closed adapter for the LAW M27 rule-record JSON Schema.
 *
 * This class validates metadata only; it does not interpret effects or mutate
 * gameplay state. Its decoded-map checks mirror the checked-in LAW schema.
 */
public final class SystemRuleRegistry {

    private static final List<String> ALLOWED_FIELDS = Collections.unmodifiableList(
            Arrays.asList("rule_id", "title", "evidence_class", "source_id",
                    "status", "executable", "approved_for_runtime", "constraints"));

    public enum EvidenceClass {
        LAW_VERIFIED, BOOK_CANON, INFERENCE, GAME_DESIGN, UNVERIFIED
    }

    public enum Status {
        REFERENCE_ONLY, PENDING_REVIEW, VERIFIED, REJECTED
    }

    public enum BlockReason {
        NONE, UNKNOWN_RULE, NOT_LAW_VERIFIED, NOT_VERIFIED, NOT_EXECUTABLE,
        NOT_APPROVED_FOR_RUNTIME, MISSING_SOURCE
    }

    /** Immutable metadata corresponding to LAW's rule-record schema. */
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
                throw new IllegalArgumentException("rule_id must be a non-empty string");
            }
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("title must be a non-empty string");
            }
            if (evidenceClass == null || status == null) {
                throw new IllegalArgumentException("evidence_class and status are required");
            }
            if (sourceId == null || sourceId.trim().isEmpty()) {
                throw new IllegalArgumentException("source_id must be a non-empty string");
            }
            this.ruleId = ruleId.trim();
            this.title = title.trim();
            this.evidenceClass = evidenceClass;
            this.status = status;
            this.executable = executable;
            this.approvedForRuntime = approvedForRuntime;
            this.sourceId = sourceId.trim();
            this.constraints = constraints == null
                    ? Collections.<String>emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(constraints));
        }

        /**
         * Maps a decoded LAW JSON object to the typed record.
         * Enforces required fields, enum values, types, additionalProperties=false,
         * and the schema's conditional approval rule.
         */
        public static RuleRecord fromLawRecord(Map<String, ?> data) {
            if (data == null) {
                throw new IllegalArgumentException("LAW rule record is required");
            }
            for (String key : data.keySet()) {
                if (!ALLOWED_FIELDS.contains(key)) {
                    throw new IllegalArgumentException("Unexpected LAW rule field: " + key);
                }
            }

            String ruleId = requiredString(data, "rule_id");
            String title = requiredString(data, "title");
            String evidence = requiredString(data, "evidence_class");
            String status = requiredString(data, "status");
            String sourceId = requiredString(data, "source_id");
            boolean executable = requiredBoolean(data, "executable");
            boolean approved = requiredBoolean(data, "approved_for_runtime");

            List<String> constraints = new ArrayList<>();
            if (data.containsKey("constraints")) {
                Object rawConstraints = data.get("constraints");
                if (!(rawConstraints instanceof List<?>)) {
                    throw new IllegalArgumentException("constraints must be an array of strings");
                }
                for (Object item : (List<?>) rawConstraints) {
                    if (!(item instanceof String)) {
                        throw new IllegalArgumentException("constraints entries must be strings");
                    }
                    constraints.add((String) item);
                }
            }

            final EvidenceClass evidenceClass;
            final Status recordStatus;
            try {
                evidenceClass = EvidenceClass.valueOf(evidence.toUpperCase(Locale.ROOT));
                recordStatus = Status.valueOf(status.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Unsupported LAW evidence_class or status value", exception);
            }

            boolean schemaAllowsRuntime = evidenceClass == EvidenceClass.LAW_VERIFIED
                    && recordStatus == Status.VERIFIED && executable && approved;
            if (!schemaAllowsRuntime && (executable || approved)) {
                throw new IllegalArgumentException(
                        "Non-eligible LAW records must set executable and approved_for_runtime to false");
            }

            return new RuleRecord(ruleId, title, evidenceClass, recordStatus,
                    executable, approved, sourceId, constraints);
        }

        private static String requiredString(Map<String, ?> data, String key) {
            Object value = data.get(key);
            if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
                throw new IllegalArgumentException(key + " must be a non-empty string");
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
        if (record == null) return new Decision(id, false, BlockReason.UNKNOWN_RULE);
        if (record.sourceId.isEmpty()) return new Decision(id, false, BlockReason.MISSING_SOURCE);
        if (record.evidenceClass != EvidenceClass.LAW_VERIFIED) {
            return new Decision(id, false, BlockReason.NOT_LAW_VERIFIED);
        }
        if (record.status != Status.VERIFIED) return new Decision(id, false, BlockReason.NOT_VERIFIED);
        if (!record.executable) return new Decision(id, false, BlockReason.NOT_EXECUTABLE);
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
