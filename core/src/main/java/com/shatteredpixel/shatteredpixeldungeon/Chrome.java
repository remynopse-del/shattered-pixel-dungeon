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

package com.shatteredpixel.shatteredpixeldungeon;

import com.watabou.noosa.NinePatch;

public class Chrome {

	public enum  Type {
		TOAST,
		TOAST_TR,
		TOAST_TR_HEAVY,
		TOAST_WHITE,
		WINDOW,
		WINDOW_SILVER,
		RED_BUTTON,
		GREY_BUTTON,
		GREY_BUTTON_TR,
		TAG,
		GEM,
		SCROLL,
		TAB_SET,
		TAB_SELECTED,
		TAB_UNSELECTED,
		BLANK
	}
	
	private static NinePatch tint(NinePatch patch, int color) {
		patch.hardlight(color);
		return patch;
	}

	public static NinePatch get( Type type ) {
		String Asset = Assets.Interfaces.CHROME;
		switch (type) {
		case WINDOW:
			return tint(new NinePatch( Asset, 0, 0, 20, 20, 6 ), 0x8AAEBB);
		case WINDOW_SILVER:
			return tint(new NinePatch( Asset, 86, 0, 22, 22, 7 ), 0xA3C7D0);
		case TOAST:
			return tint(new NinePatch( Asset, 20, 0, 9, 9, 4 ), 0x88B6C0);
		case TOAST_TR:
		case GREY_BUTTON_TR:
			return tint(new NinePatch( Asset, 20, 9, 9, 9, 4 ), type == Type.GREY_BUTTON_TR ? 0x70A6B6 : 0x76A9B8);
		case TOAST_TR_HEAVY:
			return tint(new NinePatch( Asset, 29, 9, 9, 9, 4 ), 0x5B8D9D);
		case TOAST_WHITE:
			return tint(new NinePatch( Asset, 29, 0, 9, 9, 4 ), 0xB5D5DC);
		case RED_BUTTON:
			return new NinePatch( Asset, 38, 0, 6, 6, 2 );
		case GREY_BUTTON:
			return tint(new NinePatch( Asset, 38, 6, 6, 6, 2 ), 0x84B7C4);
		case TAG:
			return tint(new NinePatch( Asset, 22, 18, 16, 14, 3 ), 0xC9B06F);
		case GEM:
			return tint(new NinePatch( Asset, 0, 32, 32, 32, 13 ), 0xBFA15E);
		case SCROLL:
			return tint(new NinePatch( Asset, 32, 32, 32, 32, 5, 11, 5, 11 ), 0x82AAB6);
		case TAB_SET:
			return tint(new NinePatch( Asset, 64, 0, 20, 20, 6 ), 0x6C99A7);
		case TAB_SELECTED:
			return tint(new NinePatch( Asset, 65, 22, 8, 13, 3, 7, 3, 5 ), 0xA9D8DF);
		case TAB_UNSELECTED:
			return tint(new NinePatch( Asset, 75, 22, 8, 13, 3, 7, 3, 5 ), 0x6F9CA9);
		case BLANK:
			return new NinePatch( Asset, 45, 0, 1, 1, 0, 0, 0, 0 );
		default:
			return null;
		}
	}
}
