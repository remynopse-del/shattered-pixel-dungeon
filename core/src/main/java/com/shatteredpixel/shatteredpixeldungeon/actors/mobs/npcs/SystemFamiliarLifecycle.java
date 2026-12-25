/*
 * Shattered System Dungeon
 * Copyright (C) 2026 remynopse-del
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import java.util.ArrayList;

/** Reconciles durable ownership with the transient floor actor. */
public final class SystemFamiliarLifecycle {

    private SystemFamiliarLifecycle() {
    }

    public static void ensurePresent(Level level, int heroPos) {
        if (level == null || com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero == null
                || !com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.systemFamiliarRecord().isOwned()
                || !"SLIME".equals(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.systemFamiliarRecord().species())) {
            return;
        }

        SystemSlimeFamiliar existing = null;
        ArrayList<Mob> duplicates = new ArrayList<>();
        for (Mob mob : level.mobs) {
            if (mob instanceof SystemSlimeFamiliar) {
                if (existing == null) {
                    existing = (SystemSlimeFamiliar) mob;
                } else {
                    duplicates.add(mob);
                }
            }
        }
        level.mobs.removeAll(duplicates);

        if (existing != null && isSafeCell(level, existing.pos, heroPos, existing)) {
            return;
        }

        int destination = findSafeAdjacentCell(level, heroPos);
        if (destination < 0) {
            if (existing != null) {
                level.mobs.remove(existing);
            }
            return;
        }

        if (existing == null) {
            existing = new SystemSlimeFamiliar();
            level.mobs.add(existing);
        }
        existing.pos = destination;
        existing.setCommand(SystemSlimeFamiliar.Command.FOLLOW);
    }

    private static int findSafeAdjacentCell(Level level, int heroPos) {
        for (int offset : com.watabou.utils.PathFinder.NEIGHBOURS8) {
            int cell = heroPos + offset;
            if (isSafeCell(level, cell, heroPos, null)) {
                return cell;
            }
        }
        return -1;
    }

    private static boolean isSafeCell(Level level, int cell, int heroPos, Mob ignored) {
        if (cell < 0 || cell >= level.length() || cell == heroPos) {
            return false;
        }
        if (!level.passable[cell] || level.avoid[cell] || level.solid[cell]) {
            return false;
        }
        for (Mob mob : level.mobs) {
            if (mob != ignored && mob.pos == cell) {
                return false;
            }
        }
        return true;
    }
}
