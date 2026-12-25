/*
 * Shattered System Dungeon
 * Copyright (C) 2026
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.system;

import org.junit.Test;

import static org.junit.Assert.*;

public class SystemRuleRegistryTest {

    private SystemRuleRegistry.RuleRecord record(
            SystemRuleRegistry.EvidenceClass evidence,
            SystemRuleRegistry.Status status,
            boolean executable,
            boolean approved,
            String source) {
        return new SystemRuleRegistry.RuleRecord(
                "test.rule", 1, evidence, status, executable, approved, source);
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
    public void unverifiedLawRecordIsBlocked() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        registry.register(record(SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.PROPOSED, true, true, "LAW:M27:fixture"));
        assertEquals(SystemRuleRegistry.BlockReason.NOT_VERIFIED,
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

    @Test(expected = IllegalArgumentException.class)
    public void duplicateRuleIdsAreRejected() {
        SystemRuleRegistry registry = new SystemRuleRegistry();
        SystemRuleRegistry.RuleRecord first = record(
                SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:first");
        SystemRuleRegistry.RuleRecord second = new SystemRuleRegistry.RuleRecord(
                "test.rule", 2, SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:second");
        registry.register(first);
        registry.register(second);
    }

    @Test(expected = IllegalArgumentException.class)
    public void blankRuleIdsAreRejected() {
        new SystemRuleRegistry.RuleRecord(" ", 1,
                SystemRuleRegistry.EvidenceClass.LAW_VERIFIED,
                SystemRuleRegistry.Status.VERIFIED, true, true, "LAW:M27:source");
    }
}
