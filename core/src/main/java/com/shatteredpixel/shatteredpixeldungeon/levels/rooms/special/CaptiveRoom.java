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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Captive;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

//a small cell where the region's captive is chained up. It comes on top of the floor's usual rooms,
// and its floor and pillars take the region's own look, like the alchemy room does
public class CaptiveRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	@Override
	public int minHeight() { return 7; }
	@Override
	public int maxWidth() { return 7; }
	@Override
	public int maxHeight() { return 7; }

	public static void spawn( ArrayList<Room> rooms ){
		if (Captive.spawnsAt( Dungeon.depth )) rooms.add( new CaptiveRoom() );
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Door door = entrance();
		door.set( Door.Type.REGULAR );

		//the region's pillars in the corners, but never one right inside the door
		Point[] corners = { new Point( left+1, top+1 ), new Point( right-1, top+1 ),
				new Point( left+1, bottom-1 ), new Point( right-1, bottom-1 ) };
		for (Point p : corners){
			if (Math.abs( p.x - door.x ) + Math.abs( p.y - door.y ) <= 1) continue;
			Painter.set( level, p, Terrain.REGION_DECO );
		}

		//a few cracked and stained tiles around where it's held
		Point center = center();
		for (int i = 0; i < 3; i++){
			Point p = new Point( center.x + Random.IntRange( -1, 1 ), center.y + Random.IntRange( -1, 1 ) );
			if (!p.equals( center )) Painter.set( level, p, Terrain.EMPTY_DECO );
		}

		Captive captive = new Captive().setKind( Captive.kindFor( Dungeon.depth ) );
		captive.pos = level.pointToCell( center );
		level.mobs.add( captive );
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceGrass( Point p ) {
		return false;
	}
}
