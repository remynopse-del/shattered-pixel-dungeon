/*
 * Shattered System Dungeon
 * Copyright (C) 2026 remynopse-del
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.watabou.utils.Bundle;

/**
 * First engine-side familiar actor prototype.
 *
 * This deliberately reuses DirectableAlly's pathfinding and actor lifecycle.
 * Autonomous attacks are disabled until a player-action scheduling gate has
 * been implemented and tested. RatSprite is a temporary visual placeholder:
 * the imported Slime textures are not yet staged in the game's runtime assets.
 */
public class SystemSlimeFamiliar extends DirectableAlly {

    public enum Command {
        FOLLOW,
        HOLD,
        GUARD
    }

    private static final String COMMAND = "system_slime_command";

    private Command command = Command.FOLLOW;

    {
        spriteClass = RatSprite.class;

        HP = HT = 8;
        defenseSkill = 2;
        EXP = 0;
        maxLvl = 0;

        // Do not grant the familiar autonomous attacks until the scheduler
        // integration has an exactly-once action gate.
        attacksAutomatically = false;
    }

    public Command command() {
        return command;
    }

    /**
     * Changes the familiar's movement/stance preference.
     *
     * This method changes only companion state. The caller is responsible for
     * applying the game's normal action cost if the command is issued as an
     * in-world order. Opening a status/command window must not call this.
     */
    public void setCommand(Command next) {
        if (next == null) {
            throw new IllegalArgumentException("Familiar command cannot be null");
        }

        command = next;
        attacksAutomatically = false;

        switch (next) {
            case FOLLOW:
                followHero();
                break;

            case HOLD:
                holdPosition();
                break;

            case GUARD:
                setGuardPosition(pos);
                break;
        }
    }

    /** Sets a legal guard post. Movement uses DirectableAlly pathfinding. */
    public boolean setGuardPosition(int cell) {
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) {
            return false;
        }
        if (!Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell]) {
            return false;
        }
        Char occupant = Actor.findChar(cell);
        if (occupant != null && occupant != this) {
            return false;
        }
        command = Command.GUARD;
        attacksAutomatically = false;
        if (cell == pos) {
            holdPosition();
        } else {
            defendPos(cell);
        }
        return true;
    }

    /**
     * Shattered calls this when holding DirectableAlly instances for a floor
     * transition. Guard posts are floor-local, so the familiar resumes Follow
     * on the next floor instead of retaining a stale cell index.
     */
    @Override
    public void clearDefensingPos() {
        super.clearDefensingPos();
        command = Command.FOLLOW;
        attacksAutomatically = false;
    }

    private void holdPosition() {
        defendingPos = pos;
        movingToDefendPos = false;
        aggro(null);
        state = WANDERING;
    }

    @Override
    public void directTocell(int cell) {
        Char target = Actor.findChar(cell);
        if (target == null) {
            setGuardPosition(cell);
        } else if (target == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero) {
            setCommand(Command.FOLLOW);
        }
        // Enemy targeting is intentionally unavailable in this prototype.
    }

    @Override
    public void targetChar(Char target) {
        // Autonomous and commanded attacks remain disabled pending turn-gate tests.
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(COMMAND, command.name());
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);

        String savedCommand = bundle.getString(COMMAND);
        try {
            command = savedCommand == null || savedCommand.isEmpty()
                    ? Command.FOLLOW
                    : Command.valueOf(savedCommand);
        } catch (IllegalArgumentException ignored) {
            // Unknown values from a future/invalid save fail safely to Follow.
            command = Command.FOLLOW;
        }

        // This is intentionally not restored as true from any saved actor state.
        attacksAutomatically = false;

        if (command == Command.FOLLOW) {
            followHero();
        } else {
            // DirectableAlly restored the guard destination and movement flag.
            // Preserve an in-progress walk to a saved guard post.
            enemy = null;
            if (command == Command.HOLD || defendingPos < 0) {
                defendingPos = pos;
                movingToDefendPos = false;
            }
            state = WANDERING;
        }
    }

    @Override
    public int attackSkill(Char target) {
        return 0;
    }

    @Override
    public int damageRoll() {
        return 0;
    }
}
