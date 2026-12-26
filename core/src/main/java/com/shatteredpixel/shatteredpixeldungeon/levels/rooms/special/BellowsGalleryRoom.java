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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BellowsWind;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GasCanister;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.RoomDecor;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//a long room where the wind always blows away from the door. Something sleeps by a chest at
// the far end, and a canister by the door holds one cloud of toxic gas
public class BellowsGalleryRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 11; }
	@Override
	public int maxWidth() { return 13; }
	@Override
	public int minHeight() { return 5; }
	@Override
	public int maxHeight() { return 7; }

	@Override
	public boolean canPlaceWater( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return false;
	}

	@Override
	public void paint( Level level ) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Door door = entrance();
		door.set( Door.Type.REGULAR );
		Point c = center();

		//the long way is across, so the wind runs left or right, away from the door's half
		int dx = door.x < c.x ? 1 : -1;
		if (door.x == c.x) dx = Random.Int( 2 ) == 0 ? 1 : -1;
		int farX = dx > 0 ? right - 1 : left + 1;
		int nearX = dx > 0 ? left + 1 : right - 1;

		//the old bellows stands in the upwind corner, or beside it if the door is there
		Point bellows = new Point( nearX, top + 1 );
		if (Math.abs( door.x - nearX ) + Math.abs( door.y - bellows.y ) == 1) bellows.x += dx;
		Painter.set( level, bellows, Terrain.CUSTOM_DECO );
		RoomDecor.add( level, level.pointToCell( bellows ), RoomDecor.BELLOWS );

		BellowsWind wind = null;
		for (int x = left + 1; x < right; x++){
			for (int y = top + 1; y < bottom; y++){
				Point p = new Point( x, y );
				if (!p.equals( bellows )) wind = Blob.seed( level.pointToCell( p ), 1, BellowsWind.class, level );
			}
		}
		if (wind != null) wind.blowing( dx, 0 );

		Item prize = Generator.random( Random.oneOf( Generator.Category.WEAPON, Generator.Category.ARMOR,
				Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT ) );
		prize.cursed = false;
		level.drop( prize, level.pointToCell( new Point( farX, c.y ) ) ).type = Heap.Type.CHEST;

		//the floor's own toughest, fast asleep
		ArrayList<Class<? extends Mob>> rotation = MobSpawner.getMobRotation( Dungeon.depth );
		Mob sleeper = Reflection.newInstance( rotation.get( rotation.size() - 1 ) );
		if (sleeper != null){
			sleeper.pos = level.pointToCell( new Point( farX - dx, c.y ) );
			sleeper.state = sleeper.SLEEPING;
			level.mobs.add( sleeper );
		}

		GasCanister canister = new GasCanister();
		int canY = door.y <= top + 1 ? c.y + 1 : c.y - 1;
		canister.pos = level.pointToCell( new Point( nearX + dx, canY ) );
		level.mobs.add( canister );
	}
}
