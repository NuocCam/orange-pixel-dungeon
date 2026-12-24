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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.frozen.RimeWarden;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.watabou.noosa.TextureFilm;

public class RimeWardenSprite extends MobSprite {

	private final TextureFilm film;
	//the arm held back before a quench
	private Animation wind;

	public RimeWardenSprite() {
		super();

		texture( Assets.Sprites.RIME_WARDEN );

		film = new TextureFilm( texture, 17, 21 );

		idle = new Animation( 4, true );
		run = new Animation( 12, true );
		attack = new Animation( 10, false );
		die = new Animation( 15, false );
		wind = new Animation( 1, true );
		row( false );

		play( idle );
	}

	//top row of the sheet is frozen, bottom row is thawed
	private void row( boolean thawed ) {
		//15 frames fit in a row
		int row = thawed ? 15 : 0;
		idle.frames( film, row, row+1 );
		run.frames( film, row+2, row+3, row+4, row+5 );
		attack.frames( film, row+6, row+7, row+8 );
		die.frames( film, row+9, row+10, row+11, row+12, row+13 );
		wind.frames( film, row+6 );
	}

	@Override
	public void idle() {
		if (ch instanceof RimeWarden && ((RimeWarden) ch).winding()) play( wind );
		else super.idle();
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		stand( ((RimeWarden) ch).thawed() );
		idle();
	}

	public void stand( boolean thawed ) {
		row( thawed );
		play( idle, true );
	}

	public void thaw() {
		row( true );
		if (visible) {
			Splash.at( center(), 0xFF5599CC, 12 );
			emitter().burst( Speck.factory( Speck.STEAM ), 6 );
			emitter().burst( FlameParticle.FACTORY, 6 );
		}
	}

	public void freeze() {
		row( false );
		if (curAnim == wind) play( wind, true );
		if (visible) Splash.at( center(), blood(), 12 );
	}

	@Override
	public int blood() {
		return 0xFFC4E4F2;
	}

}
