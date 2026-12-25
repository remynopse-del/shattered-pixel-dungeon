/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SystemCharacterCreation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class HeroSprite extends CharSprite {
	
	private static final int FRAME_WIDTH	= 12;
	private static final int FRAME_HEIGHT	= 15;
	
	private static final int RUN_FRAMERATE	= 20;
	
	private static TextureFilm tiers;
	
	private Animation fly;
	private Animation read;
	private boolean useNatureSprites = false;

	public HeroSprite() {
		super();
		
		useNatureSprites = SystemCharacterCreation.natureSpriteRow(Dungeon.hero.systemNatureId) >= 0;
		if (useNatureSprites) {
			texture(SystemCharacterCreation.natureAnimationIndex(Dungeon.hero.systemNatureId) >= 0
					? Assets.Sprites.SYSTEM_NATURE_IDLE : Assets.Sprites.SYSTEM_NATURES);
		} else {
			texture(Dungeon.hero.heroClass.spritesheet());
		}
		updateArmor();
		
		link( Dungeon.hero );

		if (ch.isAlive())
			idle();
		else
			die();
	}

	public void disguise(HeroClass cls){
		useNatureSprites = false;
		texture( cls.spritesheet() );
		updateArmor();
	}
	
	public void updateArmor() {

		if (useNatureSprites) {
			int animationIndex = SystemCharacterCreation.natureAnimationIndex(Dungeon.hero.systemNatureId);
			if (animationIndex >= 0) {
				TextureFilm film = new TextureFilm(Assets.Sprites.SYSTEM_NATURE_IDLE, 20, 32);
				int[] frames = new int[9];
				for (int i = 0; i < frames.length; i++) frames[i] = i * 4 + animationIndex;

				idle = new Animation(5, true);
				idle.frames(film, frames);

				TextureFilm movementFilm = new TextureFilm(Assets.Sprites.SYSTEM_NATURE_MOVE, 20, 32);
				int[] movementFrames = new int[9];
				for (int i = 0; i < movementFrames.length; i++) movementFrames[i] = i * 4 + animationIndex;

				run = new Animation(RUN_FRAMERATE, true);
				run.frames(movementFilm, movementFrames);

				attack = new Animation(15, false);
				attack.frames(movementFilm, movementFrames[4], movementFrames[5], movementFrames[6], movementFrames[7], movementFrames[8]);
				zap = attack.clone();

				die = new Animation(20, false);
				die.frames(film, frames[8], frames[8], frames[8]);

				operate = new Animation(8, false);
				operate.frames(film, frames[0], frames[1], frames[0]);
				fly = new Animation(1, true);
				fly.frames(film, frames[8]);

				read = new Animation(8, false);
				read.frames(film, frames[0], frames[1], frames[2], frames[1]);
			} else {
				int row = SystemCharacterCreation.natureSpriteRow(Dungeon.hero.systemNatureId);
				TextureFilm film = new TextureFilm(Assets.Sprites.SYSTEM_NATURES, 16, 22);
				idle = new Animation(1, true);
				idle.frames(film, row);
				run = new Animation(RUN_FRAMERATE, true);
				run.frames(film, row);
				attack = new Animation(15, false);
				attack.frames(film, row, row, row);
				zap = attack.clone();
				die = new Animation(20, false);
				die.frames(film, row, row, row);
				operate = new Animation(8, false);
				operate.frames(film, row, row);
				fly = new Animation(1, true);
				fly.frames(film, row);
				read = new Animation(8, false);
				read.frames(film, row, row);
			}
		} else {
			TextureFilm film = new TextureFilm( tiers(), Dungeon.hero.tier(), FRAME_WIDTH, FRAME_HEIGHT );

			idle = new Animation( 1, true );
			idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );

			run = new Animation( RUN_FRAMERATE, true );
			run.frames( film, 2, 3, 4, 5, 6, 7 );

			die = new Animation( 20, false );
			die.frames( film, 8, 9, 10, 11, 12, 11 );

			attack = new Animation( 15, false );
			attack.frames( film, 13, 14, 15, 0 );

			zap = attack.clone();

			operate = new Animation( 8, false );
			operate.frames( film, 16, 17, 16, 17 );

			fly = new Animation( 1, true );
			fly.frames( film, 18 );

			read = new Animation( 20, false );
			read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );
		}

		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
	}

	@Override
	public void place( int p ) {
		super.place( p );
		if (Game.scene() instanceof GameScene) Camera.main.panFollow(this, 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		if (ch != null && ch.flying) {
			play( fly );
		}
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( fly );
		Camera.main.panFollow(this, 20f);
	}

	public synchronized void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.

		/*
		 * This is both for visual clarity, and also for content ratings regarding violence
		 * towards human characters. The heroes are the only human or human-like characters which
		 * participate in combat, so removing all blood associated with them is a simple way to
		 * reduce the violence rating of the game.
		 */
	}

	@Override
	public void update() {
		sleeping = ch.isAlive() && ((Hero)ch).resting;
		
		super.update();
	}
	
	public void sprint( float speed ) {
		run.delay = 1f / speed / RUN_FRAMERATE;
	}
	
	public static TextureFilm tiers() {
		if (tiers == null) {
			SmartTexture texture = TextureCache.get( Assets.Sprites.ROGUE );
			tiers = new TextureFilm( texture, texture.width, FRAME_HEIGHT );
		}
		
		return tiers;
	}

	public static Image avatar( Hero hero ){
		if (hero.buff(HeroDisguise.class) != null){
			return avatar(hero.buff(HeroDisguise.class).getDisguise(), hero.tier());
		} else {
			int animationIndex = SystemCharacterCreation.natureAnimationIndex(hero.systemNatureId);
			if (animationIndex >= 0) {
				return new Image(Assets.Sprites.SYSTEM_NATURE_IDLE, animationIndex * 20, 0, 20, 32);
			}
			int row = SystemCharacterCreation.natureSpriteRow(hero.systemNatureId);
			if (row >= 0) {
				return new Image(Assets.Sprites.SYSTEM_NATURES, row * 16, 0, 16, 22);
			}
			return avatar(hero.heroClass, hero.tier());
		}
	}
	
	public static Image avatar( HeroClass cl, int armorTier ) {
		
		RectF patch = tiers().get( armorTier );
		Image avatar = new Image( cl.spritesheet() );
		RectF frame = avatar.texture.uvRect( 1, 0, FRAME_WIDTH, FRAME_HEIGHT );
		frame.shift( patch.left, patch.top );
		avatar.frame( frame );
		
		return avatar;
	}
}
