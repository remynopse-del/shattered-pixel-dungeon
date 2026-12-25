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

/**
 * Imported Human Soldier art for a future NPC/ally use.
 * This is deliberately not a HeroSprite replacement; hero class, armor tier,
 * disguise, avatar and camera behaviour require a separate adapter.
 */
public class SystemHumanSoldierSprite extends ImportedMobSprite {

    public SystemHumanSoldierSprite() {
        super();
        idle = registerAnimation("sprites/system/human_soldier/idle.png", 96, 96, 6, true, 6);
        run = registerAnimation("sprites/system/human_soldier/walk.png", 96, 96, 8, true, 8);
        attack = registerAnimation("sprites/system/human_soldier/attack1.png", 96, 96, 10, false, 8);
        die = registerAnimation("sprites/system/human_soldier/death.png", 96, 96, 8, false, 10);
        play(idle);
    }
}
