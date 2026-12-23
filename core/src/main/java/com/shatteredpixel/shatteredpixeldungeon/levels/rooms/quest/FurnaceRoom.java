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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;

import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class FurnaceRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{1, 0, 0};
	}

	@Override
	public int minWidth() {
		return 7;
	}

	@Override
	public int maxWidth() {
		return 11;
	}

	@Override
	public int minHeight() {
		return 7;
	}

	@Override
	public int maxHeight() {
		return 11;
	}

	//the builder works with negative coords, where (left+right)/2 rounds the other way
	private int mid(){
		return left + (right - left)/2;
	}

	public int furnace( Level level ){
		return mid() + level.width()*(top+1);
	}

	@Override
	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY );

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int furnace = furnace( level );
		Painter.set( level, furnace, Terrain.CUSTOM_DECO );
		FrozenLevel.FurnaceTile vis = new FrozenLevel.FurnaceTile();
		vis.pos( furnace, level );
		level.customTiles.add( vis );

		//somewhere to stand in front of it
		Painter.fill( level, mid() - 1, top+2, 3, 1, Terrain.EMPTY_SP );

		//some statues in the corners, never against a door
		for (int x : new int[]{left+1, right-1}){
			for (int y : new int[]{top+1, bottom-1}){
				boolean clear = true;
				for (Door door : connected.values()){
					if (Math.abs(door.x - x) <= 1 && Math.abs(door.y - y) <= 1) clear = false;
				}
				if (clear && Random.Int(2) == 0){
					Painter.set( level, x, y, Terrain.REGION_DECO );
				}
			}
		}
	}

	//a top door can't be under the chimney, or next to it
	@Override
	public boolean canConnect( Point p ) {
		if (p.y == top && Math.abs(p.x - mid()) <= 1){
			return false;
		}
		return super.canConnect(p);
	}

	@Override
	public boolean canPlaceItem( Point p, Level l ) {
		//nothing on the spot you stand to light it, or right beside that
		return l.distance(l.pointToCell(p), furnace(l) + l.width()) > 1 && super.canPlaceItem(p, l);
	}

	@Override
	public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ) {
		return false;
	}

}
