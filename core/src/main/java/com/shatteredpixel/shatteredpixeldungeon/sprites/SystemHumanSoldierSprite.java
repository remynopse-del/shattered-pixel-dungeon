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
        idle = registerAnimation("sprites/system/human_soldier/idle.png", 49, 34, 6, true, 6);
        run = registerAnimation("sprites/system/human_soldier/walk.png", 49, 34, 8, true, 8);
        attack = registerAnimation("sprites/system/human_soldier/attack1.png", 49, 34, 10, false, 8);
        alternateAttack = registerAnimation("sprites/system/human_soldier/attack2.png", 49, 34, 10, false, 8);
        block = registerAnimation("sprites/system/human_soldier/block.png", 49, 34, 8, false, 6);
        hurt = registerAnimation("sprites/system/human_soldier/hurt.png", 49, 34, 8, false, 4);
        jumpFall = registerAnimation("sprites/system/human_soldier/jump_fall.png", 49, 34, 8, false, 6);
        die = registerAnimation("sprites/system/human_soldier/death.png", 49, 34, 8, false, 10);
        play(idle);
    }
}
