/*
 * Shattered System Dungeon
 * Copyright (C) 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.combat;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Engine-neutral encounter state for the hybrid combat system.
 *
 * This class owns encounter triggers, stable initiative, turn ownership and
 * flexible action slots. It does not resolve damage or mutate Hero/Mob state;
 * those effects must pass through the verified rule resolver.
 */
public final class SystemCombatEncounter {

    public enum Trigger {
        ENEMY_DETECTED_PLAYER,
        PLAYER_ATTACKED_HOSTILE
    }

    public enum ActionKind {
        MOVE, MELEE, RANGED, ABILITY, ITEM, INTERACT, DEFEND, WAIT, FLEE
    }

    public enum ActionSlot {
        MOVEMENT, MAIN, BONUS, REACTION, FREE
    }

    public enum Status {
        ACTIVE, ENDED
    }

    public enum EndReason {
        HOSTILES_DEFEATED, PLAYER_ESCAPED, HOSTILES_DISENGAGED, PLAYER_DEFEATED, SCRIPTED
    }

    /** Per-round action capacity supplied by the approved game rules. */
    public static final class TurnBudget {
        private int movementPoints;
        private boolean mainActionAvailable;
        private int bonusActions;
        private boolean reactionAvailable;
        private int freeActions;

        public TurnBudget(int movementPoints, boolean mainActionAvailable,
                          int bonusActions, boolean reactionAvailable, int freeActions) {
            if (movementPoints < 0 || bonusActions < 0 || freeActions < 0) {
                throw new IllegalArgumentException("Turn budget values cannot be negative");
            }
            this.movementPoints = movementPoints;
            this.mainActionAvailable = mainActionAvailable;
            this.bonusActions = bonusActions;
            this.reactionAvailable = reactionAvailable;
            this.freeActions = freeActions;
        }

        public int movementPoints() { return movementPoints; }
        public boolean mainActionAvailable() { return mainActionAvailable; }
        public int bonusActions() { return bonusActions; }
        public boolean reactionAvailable() { return reactionAvailable; }
        public int freeActions() { return freeActions; }

        private TurnBudget copy() {
            return new TurnBudget(movementPoints, mainActionAvailable, bonusActions,
                    reactionAvailable, freeActions);
        }

        private void consume(ActionSlot slot, int movementCost) {
            if (slot != ActionSlot.MOVEMENT && movementCost != 0) {
                throw new IllegalArgumentException("Only movement actions may consume movement points");
            }
            switch (slot) {
                case MOVEMENT:
                    if (movementCost <= 0 || movementCost > movementPoints) {
                        throw new IllegalArgumentException("Insufficient movement points");
                    }
                    movementPoints -= movementCost;
                    break;
                case MAIN:
                    if (!mainActionAvailable) throw new IllegalArgumentException("Main action already spent");
                    mainActionAvailable = false;
                    break;
                case BONUS:
                    if (bonusActions <= 0) throw new IllegalArgumentException("No bonus actions remain");
                    bonusActions--;
                    break;
                case REACTION:
                    if (!reactionAvailable) throw new IllegalArgumentException("Reaction already spent");
                    reactionAvailable = false;
                    break;
                case FREE:
                    if (freeActions <= 0) throw new IllegalArgumentException("No free actions remain");
                    freeActions--;
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported action slot");
            }
        }
    }

    public static final class OpeningAction {
        public final String actionId;
        public final String actorId;
        public final String targetId;
        public final ActionKind kind;
        public final ActionSlot slot;

        public OpeningAction(String actionId, String actorId, String targetId,
                             ActionKind kind, ActionSlot slot) {
            this.actionId = requireId(actionId, "actionId");
            this.actorId = requireId(actorId, "actorId");
            this.targetId = requireId(targetId, "targetId");
            if (kind != ActionKind.MELEE && kind != ActionKind.RANGED && kind != ActionKind.ABILITY) {
                throw new IllegalArgumentException("Opening attack must be melee, ranged or an ability");
            }
            if (slot != ActionSlot.MAIN && slot != ActionSlot.BONUS) {
                throw new IllegalArgumentException("Opening attack must consume a main or bonus action");
            }
            this.kind = kind;
            this.slot = slot;
        }
    }

    public static final class ActionRecord {
        public final String actionId;
        public final String actorId;
        public final String targetId;
        public final ActionKind kind;
        public final ActionSlot slot;
        public final int round;
        public final boolean opening;

        private ActionRecord(String actionId, String actorId, String targetId,
                             ActionKind kind, ActionSlot slot, int round, boolean opening) {
            this.actionId = actionId;
            this.actorId = actorId;
            this.targetId = targetId;
            this.kind = kind;
            this.slot = slot;
            this.round = round;
            this.opening = opening;
        }
    }

    private final String encounterId;
    private final String playerId;
    private final List<String> hostileIds;
    private final List<String> initiative;
    private final List<String> turnOrder;
    private final Map<String, TurnBudget> baseBudgets;
    private final Map<String, TurnBudget> currentBudgets;
    private final Set<String> defeatedIds = new HashSet<>();
    private final Set<String> committedActionIds = new HashSet<>();
    private final List<ActionRecord> actionLog = new ArrayList<>();
    private final Trigger trigger;
    private int roundNumber = 1;
    private int turnIndex = 0;
    private Status status = Status.ACTIVE;
    private EndReason endReason;

    private SystemCombatEncounter(String encounterId, String playerId, List<String> hostileIds,
                                  List<String> initiative, Trigger trigger,
                                  Map<String, TurnBudget> budgets) {
        this.encounterId = encounterId;
        this.playerId = playerId;
        this.hostileIds = new ArrayList<>(hostileIds);
        this.initiative = new ArrayList<>(initiative);
        this.turnOrder = new ArrayList<>(initiative);
        this.trigger = trigger;
        this.baseBudgets = copyBudgets(budgets);
        this.currentBudgets = copyBudgets(budgets);
    }

    public static SystemCombatEncounter start(
            String encounterId,
            String playerId,
            List<String> hostileIds,
            Trigger trigger,
            Map<String, Integer> speeds,
            Map<String, TurnBudget> budgets,
            long seed,
            OpeningAction openingAction) {

        requireId(encounterId, "encounterId");
        requireId(playerId, "playerId");
        if (hostileIds == null || hostileIds.isEmpty()) {
            throw new IllegalArgumentException("At least one hostile is required");
        }
        if (trigger == null) throw new IllegalArgumentException("Combat trigger is required");

        List<String> hostiles = new ArrayList<>(hostileIds);
        if (hostiles.contains(null) || hostiles.contains("") || hostiles.contains(playerId)
                || new HashSet<>(hostiles).size() != hostiles.size()) {
            throw new IllegalArgumentException("Combatant IDs must be unique and hostiles cannot include the player");
        }
        for (String hostileId : hostiles) requireId(hostileId, "hostileId");
        Collections.sort(hostiles);

        List<String> actors = new ArrayList<>();
        actors.add(playerId);
        actors.addAll(hostiles);
        Set<String> actorSet = new HashSet<>(actors);

        if (speeds == null || !speeds.keySet().equals(actorSet)) {
            throw new IllegalArgumentException("A speed value is required for every combatant");
        }
        for (Integer speed : speeds.values()) {
            if (speed == null || speed < 0) throw new IllegalArgumentException("Combat speed cannot be negative");
        }
        if (budgets == null || !budgets.keySet().equals(actorSet)) {
            throw new IllegalArgumentException("A turn budget is required for every combatant");
        }
        for (TurnBudget budget : budgets.values()) {
            if (budget == null) throw new IllegalArgumentException("Turn budgets cannot be null");
        }

        if (trigger == Trigger.ENEMY_DETECTED_PLAYER && openingAction != null) {
            throw new IllegalArgumentException("Detection does not consume an opening attack");
        }
        if (trigger == Trigger.PLAYER_ATTACKED_HOSTILE) {
            if (openingAction == null
                    || !playerId.equals(openingAction.actorId)
                    || !hostiles.contains(openingAction.targetId)) {
                throw new IllegalArgumentException("Player-attack trigger must preserve the player's hostile attack");
            }
        }

        List<String> initiative = new ArrayList<>(actors);
        initiative.sort(new Comparator<String>() {
            @Override
            public int compare(String left, String right) {
                int speedCompare = Integer.compare(speeds.get(right), speeds.get(left));
                if (speedCompare != 0) return speedCompare;
                int tieCompare = tieKey(seed, encounterId, left).compareTo(tieKey(seed, encounterId, right));
                return tieCompare != 0 ? tieCompare : left.compareTo(right);
            }
        });

        SystemCombatEncounter encounter = new SystemCombatEncounter(
                encounterId, playerId, hostiles, initiative, trigger, budgets);

        if (openingAction != null) {
            encounter.currentBudgets.get(playerId).consume(openingAction.slot, 0);
            encounter.committedActionIds.add(openingAction.actionId);
            encounter.actionLog.add(new ActionRecord(
                    openingAction.actionId, openingAction.actorId, openingAction.targetId,
                    openingAction.kind, openingAction.slot, encounter.roundNumber, true));
        }
        return encounter;
    }

    public String encounterId() { return encounterId; }
    public String playerId() { return playerId; }
    public Trigger trigger() { return trigger; }
    public Status status() { return status; }
    public EndReason endReason() { return endReason; }
    public int roundNumber() { return roundNumber; }

    public String currentActorId() {
        if (status != Status.ACTIVE || turnOrder.isEmpty()) return null;
        return turnOrder.get(turnIndex);
    }

    public List<String> initiativeOrder() {
        return Collections.unmodifiableList(new ArrayList<>(initiative));
    }

    public List<String> turnOrder() {
        return Collections.unmodifiableList(new ArrayList<>(turnOrder));
    }

    public List<ActionRecord> actionLog() {
        return Collections.unmodifiableList(new ArrayList<>(actionLog));
    }

    public TurnBudget budgetFor(String actorId) {
        TurnBudget budget = currentBudgets.get(actorId);
        if (budget == null) throw new IllegalArgumentException("Unknown combatant: " + actorId);
        return budget.copy();
    }

    public ActionRecord commitAction(String actionId, String actorId, ActionKind kind,
                                     ActionSlot slot, String targetId, int movementCost) {
        requireActive();
        requireUniqueActionId(actionId);
        if (!actorId.equals(currentActorId())) throw new IllegalArgumentException("Actor does not own the current turn");
        if (defeatedIds.contains(actorId)) throw new IllegalArgumentException("Defeated actors cannot act");
        validateTarget(targetId);
        validateKindAndSlot(kind, slot, false);
        currentBudgets.get(actorId).consume(slot, movementCost);
        return record(actionId, actorId, kind, slot, targetId, false);
    }

    /** Reactions may be used outside the acting combatant's turn, once per round. */
    public ActionRecord commitReaction(String actionId, String actorId, ActionKind kind, String targetId) {
        requireActive();
        requireUniqueActionId(actionId);
        if (defeatedIds.contains(actorId) || !currentBudgets.containsKey(actorId)) {
            throw new IllegalArgumentException("Reaction actor is not active in this encounter");
        }
        validateTarget(targetId);
        if (kind == null || kind == ActionKind.MOVE
                || kind == ActionKind.WAIT || kind == ActionKind.FLEE) {
            throw new IllegalArgumentException("Unsupported reaction kind");
        }
        currentBudgets.get(actorId).consume(ActionSlot.REACTION, 0);
        return record(actionId, actorId, kind, ActionSlot.REACTION, targetId, false);
    }

    public void endTurn(String actorId) {
        requireActive();
        if (!actorId.equals(currentActorId())) throw new IllegalArgumentException("Actor does not own the current turn");
        advanceTurn();
    }

    public void markDefeated(String actorId) {
        requireActive();
        if (!playerId.equals(actorId) && !hostileIds.contains(actorId)) {
            throw new IllegalArgumentException("Unknown combatant: " + actorId);
        }
        if (!defeatedIds.add(actorId)) return;

        if (playerId.equals(actorId)) {
            finish(EndReason.PLAYER_DEFEATED);
            return;
        }
        if (defeatedIds.containsAll(hostileIds)) {
            finish(EndReason.HOSTILES_DEFEATED);
            return;
        }

        int oldIndex = turnOrder.indexOf(actorId);
        if (oldIndex >= 0) {
            turnOrder.remove(oldIndex);
            if (oldIndex < turnIndex) turnIndex--;
            if (turnIndex >= turnOrder.size()) {
                roundNumber++;
                turnIndex = 0;
                resetRoundBudgets();
                rebuildTurnOrder();
            }
        }
    }

    public void finish(EndReason reason) {
        requireActive();
        if (reason == null) throw new IllegalArgumentException("End reason is required");
        if (reason == EndReason.HOSTILES_DEFEATED && !defeatedIds.containsAll(hostileIds)) {
            throw new IllegalArgumentException("Cannot claim victory while hostiles remain");
        }
        if (reason == EndReason.PLAYER_DEFEATED && !defeatedIds.contains(playerId)) {
            throw new IllegalArgumentException("Player must be defeated before ending in defeat");
        }
        status = Status.ENDED;
        endReason = reason;
    }

    private ActionRecord record(String actionId, String actorId, ActionKind kind,
                                ActionSlot slot, String targetId, boolean opening) {
        committedActionIds.add(actionId);
        ActionRecord record = new ActionRecord(
                actionId, actorId, targetId, kind, slot, roundNumber, opening);
        actionLog.add(record);
        return record;
    }

    private void advanceTurn() {
        turnIndex++;
        if (turnIndex >= turnOrder.size()) {
            roundNumber++;
            turnIndex = 0;
            resetRoundBudgets();
            rebuildTurnOrder();
        }
    }

    private void rebuildTurnOrder() {
        turnOrder.clear();
        for (String actorId : initiative) {
            if (!defeatedIds.contains(actorId)) turnOrder.add(actorId);
        }
    }

    private void resetRoundBudgets() {
        currentBudgets.clear();
        for (Map.Entry<String, TurnBudget> entry : baseBudgets.entrySet()) {
            if (!defeatedIds.contains(entry.getKey())) {
                currentBudgets.put(entry.getKey(), entry.getValue().copy());
            }
        }
    }

    private void validateTarget(String targetId) {
        if (targetId != null
                && (!playerId.equals(targetId) && !hostileIds.contains(targetId)
                || defeatedIds.contains(targetId))) {
            throw new IllegalArgumentException("Target is not an active combatant");
        }
    }

    private void validateKindAndSlot(ActionKind kind, ActionSlot slot, boolean reaction) {
        if (kind == null || slot == null) throw new IllegalArgumentException("Action kind and slot are required");
        if (reaction != (slot == ActionSlot.REACTION)) {
            throw new IllegalArgumentException("Reaction actions must use the reaction slot");
        }
        if (kind == ActionKind.MOVE && slot != ActionSlot.MOVEMENT) {
            throw new IllegalArgumentException("Movement must use movement points");
        }
        if (kind != ActionKind.MOVE && slot == ActionSlot.MOVEMENT) {
            throw new IllegalArgumentException("Only movement can consume movement points");
        }
    }

    private void requireUniqueActionId(String actionId) {
        requireId(actionId, "actionId");
        if (committedActionIds.contains(actionId)) {
            throw new IllegalArgumentException("Action ID has already been committed");
        }
    }

    private void requireActive() {
        if (status != Status.ACTIVE) throw new IllegalStateException("Encounter is not active");
    }

    private static Map<String, TurnBudget> copyBudgets(Map<String, TurnBudget> source) {
        Map<String, TurnBudget> result = new HashMap<>();
        for (Map.Entry<String, TurnBudget> entry : source.entrySet()) {
            result.put(entry.getKey(), entry.getValue().copy());
        }
        return result;
    }

    private static String requireId(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value;
    }

    private static String tieKey(long seed, String encounterId, String actorId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(
                    (seed + ":" + encounterId + ":" + actorId).getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : digest) result.append(String.format(java.util.Locale.ROOT, "%02x", b & 0xff));
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }
}
