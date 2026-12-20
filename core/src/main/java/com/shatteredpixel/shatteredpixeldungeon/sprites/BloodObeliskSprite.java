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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BloodObelisk;
import com.watabou.noosa.TextureFilm;

//the obelisk's red glow pulses, and goes dull once it has had its fill
public class BloodObeliskSprite extends MobSprite {

	private Animation spent;

	public BloodObeliskSprite() {
		super();

		texture( Assets.Sprites.BLOOD_OBELISK );
		TextureFilm frames = new TextureFilm( texture, 12, 16 );

		idle = new Animation( 6, true );
		idle.frames( frames, 0, 1, 2, 3, 2, 1 );

		spent = new Animation( 1, true );
		spent.frames( frames, 4 );

		run = idle.clone();
		attack = idle.clone();
		die = spent.clone();

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		if (ch instanceof BloodObelisk
				&& ((BloodObelisk) ch).spent()){
			spend();
		}
	}

	public void spend(){
		idle = spent;
		play( spent );
	}
}
