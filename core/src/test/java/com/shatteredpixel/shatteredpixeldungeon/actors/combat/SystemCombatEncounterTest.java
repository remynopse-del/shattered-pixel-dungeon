package com.shatteredpixel.shatteredpixeldungeon.actors.combat;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SystemCombatEncounterTest {

    private Map<String, Integer> speeds() {
        Map<String, Integer> result = new HashMap<>();
        result.put("hero", 10);
        result.put("wolf", 5);
        return result;
    }

    private Map<String, SystemCombatEncounter.TurnBudget> budgets() {
        Map<String, SystemCombatEncounter.TurnBudget> result = new HashMap<>();
        result.put("hero", new SystemCombatEncounter.TurnBudget(3, true, 1, true, 1));
        result.put("wolf", new SystemCombatEncounter.TurnBudget(2, true, 0, true, 0));
        return result;
    }

    @Test
    public void proximityAloneDoesNotRevealThePlayer() {
        SystemPerception.Result result = SystemPerception.evaluate(
                new SystemPerception.Input(2, 8, 0, false, 0, 50, 0, 0, 1, 0));
        assertFalse(result.detected);
        assertEquals(SystemPerception.Reason.NONE, result.reason);
    }

    @Test
    public void visualAndAuditoryPerceptionAreIndependent() {
        SystemPerception.Result visual = SystemPerception.evaluate(
                new SystemPerception.Input(4, 6, 0, true, 60, 20, 0, 20, 1, 0));
        assertTrue(visual.detected);
        assertEquals(SystemPerception.Reason.VISUAL, visual.reason);

        SystemPerception.Result auditory = SystemPerception.evaluate(
                new SystemPerception.Input(5, 2, 6, false, 0, 90, 30, 0, 10, 0));
        assertTrue(auditory.detected);
        assertEquals(SystemPerception.Reason.AUDITORY, auditory.reason);
    }

    @Test
    public void creatureSpecificSenseCanDetectWithoutSightOrNoise() {
        SystemPerception.Result result = SystemPerception.evaluate(
                new SystemPerception.Input(3, 0, 0, false, 0, 100, 0, 0, 1, 4));
        assertTrue(result.detected);
        assertEquals(SystemPerception.Reason.SPECIAL_SENSE, result.reason);
    }

    @Test
    public void attackOpeningIsPreservedAndUsesTheChosenActionSlot() {
        SystemCombatEncounter.OpeningAction opening =
                new SystemCombatEncounter.OpeningAction(
                        "opening-1", "hero", "wolf",
                        SystemCombatEncounter.ActionKind.MELEE,
                        SystemCombatEncounter.ActionSlot.MAIN);

        SystemCombatEncounter encounter = SystemCombatEncounter.start(
                "encounter-1", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.PLAYER_ATTACKED_HOSTILE,
                speeds(), budgets(), 1234L, opening);

        assertEquals("opening-1", encounter.actionLog().get(0).actionId);
        assertTrue(encounter.actionLog().get(0).opening);
        assertFalse(encounter.budgetFor("hero").mainActionAvailable());
        assertEquals(3, encounter.budgetFor("hero").movementPoints());
        assertEquals("hero", encounter.currentActorId());
    }

    @Test
    public void oneTurnSupportsMovementAndAnAbilityBeforeEnding() {
        SystemCombatEncounter encounter = SystemCombatEncounter.start(
                "encounter-2", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.ENEMY_DETECTED_PLAYER,
                speeds(), budgets(), 5L, null);

        encounter.commitAction("move-1", "hero",
                SystemCombatEncounter.ActionKind.MOVE,
                SystemCombatEncounter.ActionSlot.MOVEMENT, null, 2);
        encounter.commitAction("ability-1", "hero",
                SystemCombatEncounter.ActionKind.ABILITY,
                SystemCombatEncounter.ActionSlot.MAIN, "wolf", 0);
        encounter.commitAction("quick-1", "hero",
                SystemCombatEncounter.ActionKind.ITEM,
                SystemCombatEncounter.ActionSlot.BONUS, null, 0);

        assertEquals(1, encounter.budgetFor("hero").movementPoints());
        assertFalse(encounter.budgetFor("hero").mainActionAvailable());
        assertEquals(0, encounter.budgetFor("hero").bonusActions());

        encounter.endTurn("hero");
        assertEquals("wolf", encounter.currentActorId());
    }

    @Test
    public void reactionsCanBeCommittedOutsideTheActorTurnOncePerRound() {
        SystemCombatEncounter encounter = SystemCombatEncounter.start(
                "encounter-3", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.ENEMY_DETECTED_PLAYER,
                speeds(), budgets(), 8L, null);

        encounter.commitReaction("reaction-1", "wolf",
                SystemCombatEncounter.ActionKind.MELEE, "hero");
        assertFalse(encounter.budgetFor("wolf").reactionAvailable());

        try {
            encounter.commitReaction("reaction-2", "wolf",
                    SystemCombatEncounter.ActionKind.MELEE, "hero");
            fail("A second reaction in the same round must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Reaction"));
        }
    }

    @Test
    public void initiativeIsStableForTheSameSeedAndEncounter() {
        SystemCombatEncounter first = SystemCombatEncounter.start(
                "stable", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.ENEMY_DETECTED_PLAYER,
                speeds(), budgets(), 42L, null);
        SystemCombatEncounter second = SystemCombatEncounter.start(
                "stable", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.ENEMY_DETECTED_PLAYER,
                speeds(), budgets(), 42L, null);
        assertEquals(first.initiativeOrder(), second.initiativeOrder());
        assertEquals(Arrays.asList("hero", "wolf"), first.initiativeOrder());
    }

    @Test
    public void defeatingAllHostilesEndsTheEncounter() {
        SystemCombatEncounter encounter = SystemCombatEncounter.start(
                "victory", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.ENEMY_DETECTED_PLAYER,
                speeds(), budgets(), 1L, null);
        encounter.markDefeated("wolf");
        assertEquals(SystemCombatEncounter.Status.ENDED, encounter.status());
        assertEquals(SystemCombatEncounter.EndReason.HOSTILES_DEFEATED, encounter.endReason());
        assertNull(encounter.currentActorId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void playerAttackTriggerRequiresAnOpeningAction() {
        SystemCombatEncounter.start(
                "invalid", "hero", Arrays.asList("wolf"),
                SystemCombatEncounter.Trigger.PLAYER_ATTACKED_HOSTILE,
                speeds(), budgets(), 1L, null);
    }
}
