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

public class SnufferSprite extends ThiefSprite {

	private final Animation snuff;

	public SnufferSprite() {
		super();
		texture( Assets.Sprites.SNUFFER );
		//attack frames, but nobody gets hit
		snuff = attack.clone();
		play( idle, true );
	}

	public void snuff( int cell ){
		turnTo( ch.pos, cell );
		play( snuff );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == snuff) idle();
		super.onComplete( anim );
	}
}
