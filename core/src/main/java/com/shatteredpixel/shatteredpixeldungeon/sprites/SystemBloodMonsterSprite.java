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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

/** Imported Blood Monster_A art. Frame rates are provisional visual tuning only. */
public class SystemBloodMonsterSprite extends ImportedMobSprite {

    public SystemBloodMonsterSprite() {
        super();
        idle = registerAnimation("sprites/system/blood_monster_a/idle.png", 100, 100, 6, true, 6);
        run = registerAnimation("sprites/system/blood_monster_a/walk.png", 100, 100, 8, true, 8);
        attack = registerAnimation("sprites/system/blood_monster_a/attack01.png", 100, 100, 10, false, 8);
        die = registerAnimation("sprites/system/blood_monster_a/death.png", 100, 100, 8, false, 4);
        play(idle);
    }
}
