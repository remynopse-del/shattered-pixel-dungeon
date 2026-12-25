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

/** Imported Demon_A art. Frame rates are provisional visual tuning only. */
public class SystemDemonSprite extends ImportedMobSprite {

    public SystemDemonSprite() {
        super();
        idle = registerAnimation("sprites/system/demon_a/idle.png", 52, 29, 6, true, 6);
        run = registerAnimation("sprites/system/demon_a/walk.png", 52, 29, 8, true, 8);
        attack = registerAnimation("sprites/system/demon_a/attack01.png", 52, 29, 10, false, 7);
        alternateAttack = registerAnimation("sprites/system/demon_a/attack02.png", 52, 29, 10, false, 7);
        hurt = registerAnimation("sprites/system/demon_a/hurt.png", 52, 29, 8, false, 4);
        die = registerAnimation("sprites/system/demon_a/death.png", 52, 29, 8, false, 4);
        play(idle);
    }
}
