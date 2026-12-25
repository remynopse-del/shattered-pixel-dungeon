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

    private Map<String, Object> lawRecord(
            String evidence, String status, boolean executable,
            boolean approved, String sourceId) {
        Map<String, Object> data = new HashMap<>();
        data.put("rule_id", "test.rule");
        data.put("title", "Test rule");
        data.put("evidence_class", evidence);
        data.put("status", status);
        data.put("source_id", sourceId);
        data.put("executable", executable);
        data.put("approved_for_runtime", approved);
        data.put("constraints", Arrays.asList("fixture constraint"));
        return data;
    }

    private SystemRuleRegistry.RuleRecord decoded(
            String evidence, String status, boolean executable,
            boolean approved) {
        return SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord(evidence, status, executable, approved, "LAW:M27:fixture"));
    }

    @Test public void unknownRuleIsBlocked() {
        assertEquals(SystemRuleRegistry.BlockReason.UNKNOWN_RULE,
                new SystemRuleRegistry().evaluate("missing").reason);
    }

    @Test public void allSchemaGatesAllowOnlyFullyApprovedLawRule() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(decoded("law_verified", "verified", true, true));
        assertTrue(registry.evaluate("test.rule").allowed);
        assertEquals(SystemRuleRegistry.BlockReason.NONE, registry.evaluate("test.rule").reason);
    }

    @Test public void bookCanonInferenceGameDesignAndUnverifiedAreReferenceOnly() {
        for (String evidence : Arrays.asList("book_canon", "inference", "game_design", "unverified")) {
            SystemRuleRegistry.RuleRecord record = decoded(evidence, "verified", false, false);
            SystemRuleRegistry registry = new SystemRuleRegistry();
            registry.register(record);
            assertFalse(registry.evaluate("test.rule").allowed);
            assertEquals(SystemRuleRegistry.BlockReason.NOT_LAW_VERIFIED,
                    registry.evaluate("test.rule").reason);
        }
    }

    @Test public void referencePendingAndRejectedStatusesAreNotExecutable() {
        for (String status : Arrays.asList("reference_only", "pending_review", "rejected")) {
            SystemRuleRegistry.RuleRecord record = decoded("law_verified", status, false, false);
            SystemRuleRegistry registry = new SystemRuleRegistry();
            registry.register(record);
            assertFalse(registry.evaluate("test.rule").allowed);
        }
    }

    @Test public void decodedRecordPreservesAllFieldsAndOptionalConstraints() {
        SystemRuleRegistry.RuleRecord record = decoded("law_verified", "verified", true, true);
        assertEquals("test.rule", record.ruleId);
        assertEquals("Test rule", record.title);
        assertEquals("LAW:M27:fixture", record.sourceId);
        assertEquals(Arrays.asList("fixture constraint"), record.constraints);
        assertEquals(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED, record.evidenceClass);
        assertEquals(SystemRuleRegistry.Status.VERIFIED, record.status);

        Map<String, Object> noConstraints = lawRecord(
                "book_canon", "reference_only", false, false, "HWFWM:Book1:Ch1");
        noConstraints.remove("constraints");
        assertTrue(SystemRuleRegistry.RuleRecord.fromLawRecord(noConstraints).constraints.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class) public void missingTitleIsRejected() {
        Map<String, Object> data = lawRecord("law_verified", "verified", true, true, "LAW:M27:fixture");
        data.remove("title");
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void missingSourceIdIsRejected() {
        Map<String, Object> data = lawRecord("law_verified", "verified", true, true, "LAW:M27:fixture");
        data.remove("source_id");
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void unexpectedFieldIsRejected() {
        Map<String, Object> data = lawRecord("law_verified", "verified", true, true, "LAW:M27:fixture");
        data.put("runtime_effect", "damage");
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void explicitNullConstraintsAreRejected() {
        Map<String, Object> data = lawRecord("book_canon", "reference_only", false, false, "HWFWM:Book1:Ch1");
        data.put("constraints", null);
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void malformedBooleanIsRejected() {
        Map<String, Object> data = lawRecord("law_verified", "verified", true, true, "LAW:M27:fixture");
        data.put("approved_for_runtime", "true");
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void malformedConstraintsAreRejected() {
        Map<String, Object> data = lawRecord("book_canon", "reference_only", false, false, "HWFWM:Book1:Ch1");
        data.put("constraints", Arrays.asList("valid", 7));
        SystemRuleRegistry.RuleRecord.fromLawRecord(data);
    }

    @Test(expected = IllegalArgumentException.class) public void unsupportedEvidenceIsRejected() {
        SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("community", "verified", true, true, "community:thread"));
    }

    @Test(expected = IllegalArgumentException.class) public void nonEligibleRuleCannotSetEitherApprovalFlag() {
        SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("book_canon", "reference_only", false, true, "HWFWM:Book1:Ch1"));
    }

    @Test(expected = IllegalArgumentException.class) public void incompleteLawApprovalPairIsRejected() {
        SystemRuleRegistry.RuleRecord.fromLawRecord(
                lawRecord("law_verified", "verified", true, false, "LAW:M27:fixture"));
    }

    @Test(expected = IllegalArgumentException.class) public void duplicateRuleIdsAreRejected() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        SystemRuleRegistry.RuleRecord first = decoded("law_verified", "verified", true, true);
        SystemRuleRegistry.RuleRecord second = new SystemRuleRegistry.RuleRecord(
                "test.rule", "Second", SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:second", null);
        registry.register(first);
        registry.register(second);
    }

    @Test(expected = IllegalArgumentException.class) public void blankRuleIdsAreRejected() {
        new SystemRuleRegistry.RuleRecord(" ", "Blank",
                SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:source", null);
    }
}
