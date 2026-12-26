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
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Counterweight;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

//two plates too far apart for one person. An ally, a lured enemy or a dropped item can hold one
public class CounterweightVaultRoom extends OrangeVaultRoom {

	@Override
	protected void paintPuzzle( Level level ) {
		int u = depth() - 2;
		int v = halfAcross() - 1;
		for (Point p : new Point[]{ at( u, -v ), at( u, v ) }){
			Painter.set( level, p, Terrain.PEDESTAL );
			Blob.seed( level.pointToCell( p ), 1, Counterweight.class, level );
			RoomDecor.add( level, level.pointToCell( p ), RoomDecor.PLATE );
		}
	}
}
