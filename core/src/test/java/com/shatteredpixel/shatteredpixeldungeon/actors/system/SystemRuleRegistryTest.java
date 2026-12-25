/*
 * Shattered System Dungeon
 * Copyright (C) 2026
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.system;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemRuleRegistryTest {

    private SystemRuleRegistry.RuleRecord record(
            SystemRuleRegistry.EvidenceClass evidence,
            SystemRuleRegistry.Status status,
            boolean executable,
            boolean approved,
            String source) {
        return new SystemRuleRegistry.RuleRecord(
                "test.rule", "Test rule", evidence, status,
                executable, approved, source, Arrays.asList("fixture constraint"));
    }

    private Map<String, Object> lawRecord(
            String evidence, String status, boolean executable,
            boolean approved, String sourceId) {
        Map<String, Object> data = new HashMap<>();
        data.put("rule_id", "test.rule");
        data.put("title", "Test rule");
        data.put("evidence_class", evidence);
        data.put("status", status);
        data.put("executable", executable);
        data.put("approved_for_runtime", approved);
        data.put("source_id", sourceId);
        data.put("constraints", Arrays.asList("fixture constraint"));
        return data;
    }

    @Test
    public void unknownRuleIsBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        SystemRuleRegistry.Decision decision = registry.evaluate("missing");
        assertFalse(decision.allowed);
        assertEquals(SystemRuleRegistry.BlockReason.UNKNOWN_RULE, decision.reason);
    }

    @Test
    public void bookCanonCannotBecomeExecutableByItself() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.BOOK_CANON,
                SystemRuleRegistry.Status.VERIFIED, true, true, "HWFWM:Book1:Ch8"));
        SystemRuleRegistry.Decision decision = registry.evaluate("test.rule");
        assertFalse(decision.allowed);
        assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED, decision.reason);
    }

    @Test
    public void inferenceCannotBecomeExecutableByItself() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.INFERENCE,
                SystemRuleRegistry.Status.VERIFIED, true, true, "research:inference-1"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void unverifiedAndReferenceOnlyRecordsAreBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.REFERENCE_ONLY, true, true, "LAW:M27:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void pendingReviewRecordsAreBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.PENDING_REVIEW, true, true, "LAW:M27:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void gameDesignCannotBecomeExecutable() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.GAME_DESIGN,
                SystemRuleRegistry.Status.VERIFIED, true, true, "design:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void unverifiedEvidenceCannotBecomeExecutable() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.UNVERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "source:unverified"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void nonExecutableLawRecordIsBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, false, true, "LAW:M27:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_EXECUTABLE,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void unapprovedLawRecordIsBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, false, "LAW:M27:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_APPROVED_FOR_RUNTIME,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void missingSourceIsBlockedEvenWhenOtherGatesPass() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, " "));
        assertEquals(SystemRuleRegistry.BlockReason.MISSING_SOURCE,
                registry.evaluate("test.rule").reason);
    }

    @Test
    public void allM27GatesAndSourceAreRequiredForEligibility() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:verified-fixture"));
        SystemRuleRegistry.Decision decision = registry.evaluate("test.rule");
        assertTrue(decision.allowed);
        assertEquals(SystemRuleRegistry.BlockReason.NONE, decision.reason);
    }

    @Test
    public void lawWireRecordMapsToTypedRecordWithoutLosingFields() {
        SystemRuleRegistry.RuleRecord record = SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("law_verified", "verified", true, true, "LAW:M27:fixture"));
        assertEquals("test.rule", record.ruleId);
        assertEquals("Test rule", record.title);
        assertEquals("LAW:M27:fixture", record.sourceId);
        assertEquals(Arrays.asList("fixture constraint"), record.constraints);
        assertEquals(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED, record.evidenceClass);
        assertEquals(SystemRuleRegistry.Status.VERIFIED, record.status);
    }

    @Test
    public void decodedLawBookObservationRemainsReferenceOnly() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("book_canon", "reference_only", false, false, "HWFWM:Book1:Ch1")));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED,
                registry.evaluate("test.rule").reason);
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownEvidenceValueIsRejectedRatherThanGuessed() {
        SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("community", "verified", true, true, "community:thread"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void malformedBooleanIsRejected() {
        Map<String, Object> data = lawRecord(
                "law_verified", "verified", true, true, "LAW:M27:fixture");
        data.put("approved_for_runtime", "true");
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class)
    public void malformedConstraintsAreRejected() {
        Map<String, Object> data = lawRecord(
                "law_verified", "verified", true, true, "LAW:M27:fixture");
        data.put("constraints", Arrays.asList("valid", 7));
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateRuleIdsAreRejected() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        SystemRuleRegistry.RuleRecord first = record(
                SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:first");
        SystemRuleRegistry.RuleRecord second = new SystemRuleRegistry.RuleRecord(
                "test.rule", "Second", SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:second", null);
        registry.register(first);
        registry.register(second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankRuleIdsAreRejected() {
        new SystemRuleRegistry.RuleRecord(" ", "Blank",
                SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:source", null);
    }
}
