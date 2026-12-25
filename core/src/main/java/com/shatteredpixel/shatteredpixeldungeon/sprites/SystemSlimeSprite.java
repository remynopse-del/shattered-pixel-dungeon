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

/** Imported Slime art. Frame rates are provisional visual tuning only. */
public class SystemSlimeSprite extends ImportedMobSprite {

    public SystemSlimeSprite() {
        super();
        idle = registerAnimation("sprites/system/monster_slime/idle.png", 96, 96, 6, true, 6);
        run = registerAnimation("sprites/system/monster_slime/walk.png", 96, 96, 8, true, 8);
        attack = registerAnimation("sprites/system/monster_slime/attack1.png", 96, 96, 10, false, 8);
        die = registerAnimation("sprites/system/monster_slime/death.png", 96, 96, 8, false, 10);
        play(idle);
    }
}
