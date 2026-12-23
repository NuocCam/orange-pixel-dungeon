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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PathFinder;

public class RimeCrystalSprite extends MobSprite {

	private Animation grow;
	private Animation warn;
	private Animation last;

	public RimeCrystalSprite() {
		super();

		texture( Assets.Sprites.RIME_CRYSTAL );

		TextureFilm frames = new TextureFilm( texture, 16, 16 );

		//a glint now and then
		idle = new Animation( 4, true );
		idle.frames( frames, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3 );

		grow = new Animation( 8, false );
		grow.frames( frames, 0, 1, 2 );

		warn = new Animation( 1, true );
		warn.frames( frames, 4 );

		last = new Animation( 1, true );
		last.frames( frames, 5 );

		run = attack = idle;

		die = new Animation( 10, false );
		die.frames( frames, 6, 7 );

		perspectiveRaise = 0;
		renderShadow = false;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		renderShadow = false;
		int left = ((RimeCrystal) ch).left();
		if (left == 10) play( grow );
		else            charge( left );
	}

	//violet as it gets close to bursting, white on the last turn
	public void charge( int left ) {
		if (left <= 1)      play( last );
		else if (left <= 3) play( warn );
	}

	//ice shards over everything it hits
	public void blast() {
		if (!visible) return;
		for (int ofs : PathFinder.NEIGHBOURS9){
			if (Dungeon.level.solid[ch.pos + ofs]) continue;
			Splash.at( ch.pos + ofs, 0xFF99DDFF, 5 );
			Splash.at( ch.pos + ofs, 0xFFF1FEFF, 3 );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == grow) idle();
		//gone as soon as it has burst, no body to fade out
		if (anim == die) killAndErase();
		else             super.onComplete( anim );
	}

	@Override
	public int blood() {
		return 0xFF99DDFF;
	}

}
