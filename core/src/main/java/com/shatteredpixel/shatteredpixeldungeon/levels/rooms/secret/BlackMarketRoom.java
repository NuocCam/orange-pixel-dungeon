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
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.BlackMarketDealer;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

//once a run at most, somewhere from floor 7 to 19, behind a hidden door. Added by OrangeRooms
public class BlackMarketRoom extends SecretRoom {

	public static final int FIRST = 7, LAST = 19;

	//picked from the seed when the run starts: three runs in five have one
	public static int marketFloor(){
		long seed = Dungeon.seed;
		if ((seed / 41 % 5 + 5) % 5 >= 3) return -1;
		int floor = FIRST + (int)((seed / 13 % (LAST - FIRST + 1) + (LAST - FIRST + 1)) % (LAST - FIRST + 1));
		//never on a boss floor, the one after it will do
		if (Dungeon.bossLevel( floor )) floor++;
		return floor;
	}

	public static boolean rollFor( int depth ){
		return Dungeon.branch == 0 && depth == marketFloor();
	}

	@Override
	public int minWidth() { return 5; }
	@Override
	public int minHeight() { return 5; }
	@Override
	public int maxWidth() { return 7; }
	@Override
	public int maxHeight() { return 7; }

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Point c = center();
		RoomDecor.addBig( level, level.pointToCell( c ), RoomDecor.RUG );

		BlackMarketDealer dealer = new BlackMarketDealer();
		dealer.pos = level.pointToCell( c );
		dealer.stock();
		level.mobs.add( dealer );

		Door door = entrance();
		door.set( Door.Type.HIDDEN );

		//goods stacked in whichever corners the rug and the door leave free
		Point[] corners = { new Point(left+1, top+1), new Point(right-1, top+1),
				new Point(left+1, bottom-1), new Point(right-1, bottom-1) };
		int goods = 0;
		for (Point p : corners){
			//the bottom wall would hide most of it, so one row up when the rug leaves room
			if (p.y == bottom-1 && (Math.abs(p.x - c.x) > 1 || Math.abs(bottom-2 - c.y) > 1)) p.y = bottom-2;
			if (Math.max( Math.abs(p.x - c.x), Math.abs(p.y - c.y) ) <= 1
					|| Math.max( Math.abs(p.x - door.x), Math.abs(p.y - door.y) ) <= 1) continue;
			if (goods < 2) Painter.set( level, p, Terrain.CUSTOM_DECO );
			RoomDecor.add( level, level.pointToCell( p ),
					goods == 0 ? RoomDecor.CRATE : goods == 1 ? RoomDecor.SACKS : RoomDecor.CANDLES );
			goods++;
		}
	}
}
