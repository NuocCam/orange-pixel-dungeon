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
import com.watabou.noosa.TextureFilm;

public class GoldThiefSprite extends MobSprite {

	//the third row of the sheet, the crazy thief recolored gold
	private static final int ROW = 42;

	public GoldThiefSprite() {
		super();

		texture( Assets.Sprites.THIEF );
		TextureFilm film = new TextureFilm( texture, 12, 13 );

		idle = new Animation( 1, true );
		idle.frames( film, ROW, ROW, ROW, ROW+1, ROW, ROW, ROW, ROW, ROW+1 );

		run = new Animation( 15, true );
		run.frames( film, ROW, ROW, ROW+2, ROW+3, ROW+3, ROW+4 );

		die = new Animation( 10, false );
		die.frames( film, ROW+5, ROW+6, ROW+7, ROW+8, ROW+9 );

		attack = new Animation( 12, false );
		attack.frames( film, ROW+10, ROW+11, ROW+12, ROW );

		idle();
	}
}
