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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.graveyard;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

public class ChapelRoom extends GraveyardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{3, 1, 0};
	}

	public Point[] altar(){
		//candle spots, best first
		int aisle = (left+right)/2;
		return new Point[]{ new Point(aisle, top+2), new Point(aisle-2, top+2), new Point(aisle+2, top+2) };
	}

	@Override
	public void paint(Level level) {
		super.paint(level);
		int aisle = (left+right)/2;

		for (int y = top+4; y <= bottom-2; y += 2){
			Painter.drawLine(level, new Point(left+2, y), new Point(aisle-1, y), Terrain.REGION_DECO);
			Painter.drawLine(level, new Point(aisle+1, y), new Point(right-2, y), Terrain.REGION_DECO);
		}

		Painter.drawLine(level, new Point(aisle, top+2), new Point(aisle, bottom-1), Terrain.EMPTY_SP);
		Painter.set(level, aisle-1, top+2, Terrain.STATUE_SP);
		Painter.set(level, aisle+1, top+2, Terrain.STATUE_SP);
	}
}
