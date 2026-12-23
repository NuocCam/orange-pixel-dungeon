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
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.PointF;

//frostmane's snowball, 2x2 tiles and not a creature
public class SnowballSprite extends MovieClip {

	private Animation roll;
	private Animation burst;

	public SnowballSprite() {
		super( Assets.Sprites.SNOWBALL );

		TextureFilm frames = new TextureFilm( texture, 28, 28 );

		roll = new Animation( 10, true );
		roll.frames( frames, 0, 1, 2, 3 );

		burst = new Animation( 12, false );
		burst.frames( frames, 4, 5, 6 );

		play( roll );
	}

	//over the middle of the four tiles, the cell is the bottom left one
	private PointF over( int cell ) {
		int size = DungeonTilemap.SIZE;
		return new PointF( (cell % Dungeon.level.width() + 1) * size - width() / 2f,
				(cell / Dungeon.level.width()) * size - height() / 2f );
	}

	public void place( int cell ) {
		point( over( cell ) );
	}

	//up in his hands
	public void hold( int cell ) {
		place( cell );
		y -= 27;
	}

	public void roll( int cell ) {
		if (parent != null) parent.add( new PosTweener( this, over( cell ), 0.15f ) );
	}

	public void burst() {
		listener = new Listener() {
			@Override
			public void onComplete( Animation anim ) {
				killAndErase();
			}
		};
		play( burst );
	}

}
