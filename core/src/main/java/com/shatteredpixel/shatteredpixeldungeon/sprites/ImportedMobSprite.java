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

import com.watabou.noosa.TextureFilm;

import java.util.IdentityHashMap;
import java.util.Map;
import com.watabou.utils.Callback;

/**
 * MobSprite adapter for imported characters whose animations are stored as
 * separate sprite-strip textures. Gameplay and actor timing remain unchanged.
 */
public abstract class ImportedMobSprite extends MobSprite {

    private final Map<Animation, String> animationTextures = new IdentityHashMap<>();
    private String currentTexturePath;

    protected Animation alternateAttack;
    protected Animation block;
    protected Animation hurt;
    protected Animation jumpFall;

    protected ImportedMobSprite() {
        super();
        // The imported source cells are normalized to compact character bounds.
        // Keep the renderer's ground shadow proportional to the visible sprite.
        shadowWidth = 0.5f;
        shadowHeight = 0.25f;
    }

    protected Animation registerAnimation(String texturePath, int frameWidth, int frameHeight,
                                          int fps, boolean looped, int frameCount) {
        if (texturePath == null || texturePath.isEmpty()) {
            throw new IllegalArgumentException("Animation texture path must not be empty");
        }
        if (frameWidth <= 0 || frameHeight <= 0 || fps <= 0 || frameCount <= 0) {
            throw new IllegalArgumentException("Frame size, FPS, and frame count must be positive");
        }

        TextureFilm film = new TextureFilm(texturePath, frameWidth, frameHeight);
        Object[] frameIds = new Object[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frameIds[i] = i;
        }

        Animation animation = new Animation(fps, looped);
        animation.frames(film, frameIds);
        animationTextures.put(animation, texturePath);
        return animation;
    }

    /** Plays a second authored attack animation without changing combat resolution. */
    public void playAlternateAttack(Callback callback) {
        if (alternateAttack == null) return;
        animCallback = callback;
        play(alternateAttack);
    }

    /** Presentation hook for a future rules-driven block/parry response. */
    public void playBlock() {
        if (block != null) play(block);
    }

    /** Presentation hook for a damage event already resolved by gameplay. */
    public void playHurt() {
        if (hurt != null) play(hurt);
    }

    @Override
    public void jump(int from, int to, float height, float duration, Callback callback) {
        super.jump(from, to, height, duration, callback);
        if (jumpFall != null) play(jumpFall);
    }

    @Override
    public void play(Animation animation) {
        // Preserve CharSprite's rule that a death animation cannot be interrupted.
        if (curAnim == die && animation != die) {
            super.play(animation);
            return;
        }

        String nextTexture = animationTextures.get(animation);
        if (nextTexture != null && !nextTexture.equals(currentTexturePath)) {
            texture(nextTexture);
            currentTexturePath = nextTexture;
        }
        super.play(animation);
    }
}
