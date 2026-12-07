/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

//one huge head, as tall as the hall. it is 160 wide and 144 tall, and the cell it stands on is the
//middle of the picture, on its bottom row
public class ElderShadowDragonSprite extends MobSprite {

	private Animation open;
	private Animation stunned;

	public ElderShadowDragonSprite() {
		super();

		texture( Assets.Sprites.ELDER_SHADOW_DRAGON );

		TextureFilm frames = new TextureFilm( texture, 160, 144 );

		//the mane and fur sway and the glow pulses over 6 frames
		idle = new Animation( 6, true );
		idle.frames( frames, 0, 1, 2, 3, 4, 5 );

		run = idle.clone();
		attack = idle.clone();
		die = idle.clone();

		//mouth wide while it lines up a claw or a breath, and slack when it is stunned
		open = new Animation( 10, true );
		open.frames( frames, 6, 7 );

		stunned = new Animation( 3, true );
		stunned.frames( frames, 8, 9 );

		play( idle );
	}

	public void open() {
		play( open );
	}

	public void stunned() {
		play( stunned );
	}

	public void calm() {
		play( idle );
	}

	@Override
	public void die() {
		//it never does
	}

}
