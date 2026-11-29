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

public class MausoleumRoom extends GraveyardRoom {

	@Override
	public void paint(Level level) {
		super.paint(level);

		for (int dx = 0; left+2+dx <= right-2-dx; dx += 3){
			for (int x : new int[]{left+2+dx, right-2-dx}){
				Painter.set(level, x, top+2, Terrain.WALL);
				Painter.set(level, x, bottom-2, Terrain.WALL);
			}
		}

		int middle = (top+bottom)/2;
		Painter.fill(level, left+3, middle, width()-6, 1, Terrain.EMPTY_SP);
		for (int x = left+3; x <= right-3; x += 2){
			Painter.set(level, x, middle, Terrain.REGION_DECO);
		}
	}
}
